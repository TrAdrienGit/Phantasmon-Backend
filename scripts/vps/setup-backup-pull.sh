#!/usr/bin/env bash
# Sets up the nightly copy of the production server's database dumps to the dev server (TODO-16, decided 2026-12-13),
# from the dev machine (Git Bash):
#   scripts/vps/setup-backup-pull.sh <prod ssh target> <dev ssh target>
#   e.g. scripts/vps/setup-backup-pull.sh phantasmon-prod root@<dev address>
# One way only: the dev fetches, the production gets no access to the dev, and the dev itself is not backed up.
#   1. dev: a dedicated SSH key, /root/.ssh/phantasmon-prod-backup (made once, kept on later runs);
#   2. production: a backup-pull user whose only right is that key running rrsync -ro on /opt/phantasmon/backups
#      (no shell, no forwarding); it reads the dumps through the postgres group;
#   3. dev: /etc/phantasmon/prod-backup-pull.conf, pull-prod-backups.sh and its timer (5 am), then a first copy.
# Can be run again: each step checks what is already there. Undo: see Documentation/guides/deploying-vps.md, §10.
set -euo pipefail

PROD="${1:?Usage: setup-backup-pull.sh <prod ssh target> <dev ssh target>}"
DEV="${2:?Usage: setup-backup-pull.sh <prod ssh target> <dev ssh target>}"
HERE="$(cd "$(dirname "$0")/.." && pwd)"
KEY=/root/.ssh/phantasmon-prod-backup

log() { echo "==> $*"; }

ssh -n -o BatchMode=yes -o ConnectTimeout=10 "$PROD" true || { echo "Cannot SSH to $PROD."; exit 1; }
ssh -n -o BatchMode=yes -o ConnectTimeout=10 "$DEV" true || { echo "Cannot SSH to $DEV."; exit 1; }
ssh -n "$PROD" 'test -x /usr/bin/rrsync && test -d /opt/phantasmon/backups' \
	|| { echo "$PROD has no rrsync or no /opt/phantasmon/backups."; exit 1; }
# The address the dev server will use: the one this machine's SSH config gives for the production.
PROD_HOST="$(ssh -G "$PROD" | awk '$1 == "hostname" { print $2; exit }')"
[[ -n "$PROD_HOST" ]] || { echo "Cannot tell the address of $PROD."; exit 1; }

log "[dev] SSH key"
PUB="$(ssh -n "$DEV" "test -f $KEY || ssh-keygen -q -t ed25519 -N '' -C phantasmon-prod-backup -f $KEY; cat $KEY.pub")"
[[ "$PUB" == ssh-ed25519\ * ]] || { echo "Unexpected public key from $DEV."; exit 1; }

log "[prod] backup-pull user, read-only rsync of the backups"
ssh "$PROD" "PUB='$PUB' bash -s" <<'REMOTE'
set -euo pipefail
id backup-pull >/dev/null 2>&1 || useradd --system --create-home --home-dir /var/lib/backup-pull --shell /bin/sh backup-pull
passwd -l backup-pull >/dev/null
# /opt/phantasmon/backups is postgres:postgres 750: the group gives read access, nothing else is reachable through rrsync.
usermod -aG postgres backup-pull
install -d -m 700 -o backup-pull -g backup-pull /var/lib/backup-pull/.ssh
echo "command=\"/usr/bin/rrsync -ro /opt/phantasmon/backups\",restrict $PUB" > /var/lib/backup-pull/.ssh/authorized_keys
chown backup-pull:backup-pull /var/lib/backup-pull/.ssh/authorized_keys
chmod 600 /var/lib/backup-pull/.ssh/authorized_keys
REMOTE

log "[dev] pull script and timer"
scp -q "$HERE/ubuntu/pull-prod-backups.sh" "$HERE/ubuntu/phantasmon-prod-backup-pull.service" \
	"$HERE/ubuntu/phantasmon-prod-backup-pull.timer" "$DEV:/tmp/"
ssh "$DEV" "PROD_HOST='$PROD_HOST' bash -s" <<'REMOTE'
set -euo pipefail
install -d -m 755 /opt/phantasmon /etc/phantasmon
install -m 755 /tmp/pull-prod-backups.sh /opt/phantasmon/pull-prod-backups.sh
install -m 644 /tmp/phantasmon-prod-backup-pull.service /tmp/phantasmon-prod-backup-pull.timer /etc/systemd/system/
rm -f /tmp/pull-prod-backups.sh /tmp/phantasmon-prod-backup-pull.service /tmp/phantasmon-prod-backup-pull.timer
printf 'PROD_HOST=%s\nDEST=/data/backups/phantasmon-prod\n' "$PROD_HOST" > /etc/phantasmon/prod-backup-pull.conf
chmod 600 /etc/phantasmon/prod-backup-pull.conf
systemctl daemon-reload
systemctl enable --now phantasmon-prod-backup-pull.timer
REMOTE

log "[dev] first copy"
ssh "$DEV" 'systemctl start phantasmon-prod-backup-pull.service && journalctl -u phantasmon-prod-backup-pull --since "-2 min" --no-pager -o cat | tail -5'
log "Done. Next copy: $(ssh -n "$DEV" 'systemctl list-timers phantasmon-prod-backup-pull.timer --no-pager | sed -n 2p')"
