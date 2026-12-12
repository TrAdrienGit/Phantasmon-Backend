#!/usr/bin/env bash
# Prepares a fresh VPS (Ubuntu 24.04 or 26.04, e.g. the PulseHeberg one) for the Phantasmon backend.
# Run ONCE on the VPS, as root, before the first scripts/deploy-ubuntu.sh to it:
#   scp scripts/vps/prepare-vm.sh root@<ip>:
#   ssh root@<ip> bash prepare-vm.sh --domain <name pointing to the VPS> [--email <for Let's Encrypt>]
# Idempotent: running it again changes nothing that is already right.
# What it does and why: Documentation/guides/deploying-vps.md.
#   - Java 21 and PostgreSQL 18 (the version of server-linux, so its dumps restore as they are);
#   - opens 80 and 443 in iptables when the image's INPUT chain ends with a REJECT (cloud images such as Oracle's);
#   - Caddy in front of the backend: HTTPS with an automatic Let's Encrypt certificate, WebSocket included;
#   - automatic security updates and fail2ban on SSH;
#   - the community file share (mods, resource packs): /srv/phantasmon-share served at /files/ by Caddy, filled over
#     SSH by the "share" user (same key as root's);
#   - writes /etc/phantasmon/public-proxy, so the deployment leaves Tailscale Funnel off on this machine.
set -euo pipefail

DOMAIN=""
EMAIL=""
while (($#)); do
	case "$1" in
		--domain) DOMAIN="${2:?--domain needs a name}"; shift ;;
		--email) EMAIL="${2:?--email needs an address}"; shift ;;
		*) echo "Unknown option: $1"; exit 1 ;;
	esac
	shift
done
[[ -n "$DOMAIN" ]] || { echo "Usage: sudo bash prepare-vm.sh --domain <name> [--email <address>]"; exit 1; }
[[ "$(id -u)" == 0 ]] || { echo "Run it as root (sudo)."; exit 1; }

log() { echo "==> [vps] $*"; }
export DEBIAN_FRONTEND=noninteractive

# ---------------------------------------------------------------- system
log "Updating the system..."
apt-get update -qq
apt-get upgrade -y -qq
apt-get install -y -qq curl ca-certificates gnupg debian-keyring debian-archive-keyring apt-transport-https \
	unattended-upgrades fail2ban netfilter-persistent iptables-persistent
timedatectl set-timezone Europe/Paris
systemctl enable --now unattended-upgrades fail2ban >/dev/null

# ---------------------------------------------------------------- Java 21
command -v java >/dev/null 2>&1 || apt-get install -y -qq openjdk-21-jre-headless
java -version 2>&1 | head -1

# ---------------------------------------------------------------- PostgreSQL 18
# Ubuntu 26.04 ships 18; 24.04 ships 16, which cannot read a dump of 18: then the PostgreSQL project's repository.
if [[ -z "$(apt-cache policy postgresql-18 2>/dev/null | awk '/Candidate:/ {print $2}' | grep -v none || true)" ]]; then
	log "Adding the PostgreSQL repository (apt.postgresql.org) for PostgreSQL 18..."
	install -d /usr/share/postgresql-common/pgdg
	curl -fsSL https://www.postgresql.org/media/keys/ACCC4CF8.asc -o /usr/share/postgresql-common/pgdg/apt.postgresql.org.asc
	. /etc/os-release
	echo "deb [signed-by=/usr/share/postgresql-common/pgdg/apt.postgresql.org.asc] https://apt.postgresql.org/pub/repos/apt ${VERSION_CODENAME}-pgdg main" \
		> /etc/apt/sources.list.d/pgdg.list
	apt-get update -qq
fi
# Only 18: the "postgresql" meta-package would also pull the newest (19) and start a second cluster.
apt-get install -y -qq postgresql-18 postgresql-client-18
systemctl enable --now postgresql >/dev/null

# ---------------------------------------------------------------- firewall (images whose INPUT chain ends with a REJECT)
# Their INPUT chain ends with a REJECT: the ACCEPTs go just before it.
for port in 80 443; do
	if ! iptables -C INPUT -p tcp -m state --state NEW --dport "$port" -j ACCEPT 2>/dev/null; then
		reject="$(iptables -L INPUT --line-numbers -n | awk '$2 == "REJECT" {print $1; exit}')"
		if [[ -n "$reject" ]]; then
			iptables -I INPUT "$reject" -p tcp -m state --state NEW --dport "$port" -j ACCEPT
		else
			iptables -A INPUT -p tcp -m state --state NEW --dport "$port" -j ACCEPT
		fi
		log "Port $port opened in iptables."
	fi
done
netfilter-persistent save >/dev/null

# ---------------------------------------------------------------- Caddy (HTTPS reverse proxy)
if ! command -v caddy >/dev/null 2>&1; then
	log "Installing Caddy (its official repository)..."
	curl -fsSL 'https://dl.cloudsmith.io/public/caddy/stable/gpg.key' | gpg --dearmor --yes -o /usr/share/keyrings/caddy-stable-archive-keyring.gpg
	curl -fsSL 'https://dl.cloudsmith.io/public/caddy/stable/debian.deb.txt' > /etc/apt/sources.list.d/caddy-stable.list
	apt-get update -qq
	apt-get install -y -qq caddy
fi
# The log folder must exist and belong to caddy, or the configuration is refused (the package does not create it).
install -d -o caddy -g caddy /var/log/caddy
install -d /etc/caddy/conf.d
GLOBAL=""
[[ -n "$EMAIL" ]] && GLOBAL=$'{\n\temail '"$EMAIL"$'\n}\n\n'
cat > /etc/caddy/Caddyfile <<EOF
${GLOBAL}# Phantasmon backend (scripts/vps/prepare-vm.sh). The backend listens on 127.0.0.1:8080 only; Caddy gets and
# renews the certificate for ${DOMAIN} by itself, and passes WebSockets (/ws) through as they are.
${DOMAIN} {
	encode zstd gzip
	# Other services on this machine (the community site) add their paths here: /etc/caddy/conf.d/<name>.caddy.
	import /etc/caddy/conf.d/*.caddy
	handle {
		reverse_proxy 127.0.0.1:8080
	}
	log {
		output file /var/log/caddy/phantasmon.log {
			roll_size 20MiB
			roll_keep 5
		}
	}
}
EOF
caddy validate --config /etc/caddy/Caddyfile --adapter caddyfile >/dev/null
# validate (run as root) creates the log file: give it back to caddy, or the service cannot open it.
chown -R caddy:caddy /var/log/caddy
systemctl enable caddy >/dev/null
systemctl reload-or-restart caddy

# ---------------------------------------------------------------- file share (/files/)
id share >/dev/null 2>&1 || useradd --create-home --home-dir /home/share --shell /bin/bash share
install -d -o share -g share -m 755 /srv/phantasmon-share "/srv/phantasmon-share/Anciennes versions" /srv/phantasmon-share/site
install -d -o share -g share -m 700 /home/share/.ssh /home/share/incoming
if [[ -f /root/.ssh/authorized_keys ]]; then
	install -o share -g share -m 600 /root/.ssh/authorized_keys /home/share/.ssh/authorized_keys
fi
cat > /etc/caddy/conf.d/phantasmon-share.caddy <<'CADDY'
# The mods and resource packs: /files/ lists (JSON with "Accept: application/json") and serves /srv/phantasmon-share.
redir /files /files/ 308
handle_path /files/* {
	root * /srv/phantasmon-share
	header Cache-Control "public, max-age=300"
	file_server browse
}
CADDY
caddy validate --config /etc/caddy/Caddyfile --adapter caddyfile >/dev/null
chown -R caddy:caddy /var/log/caddy
systemctl reload caddy

mkdir -p /etc/phantasmon
echo "caddy (https://${DOMAIN})" > /etc/phantasmon/public-proxy

log "Ready. Next, from the dev machine: PHANTASMON_DEPLOY_HOST=$(logname 2>/dev/null || echo ubuntu)@<this VM> scripts/deploy-ubuntu.sh"
log "Caddy asks Let's Encrypt for ${DOMAIN} as soon as the name points here and ports 80/443 are open in the VCN."
