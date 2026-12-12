#!/usr/bin/env bash
# Replaces the production server's data by a fresh copy of the dev server's, from the dev machine (Git Bash):
#   scripts/vps/copy-dev-to-prod.sh <prod ssh target> <dev ssh target> [--yes]
#   e.g. scripts/vps/copy-dev-to-prod.sh phantasmon-prod root@<dev address>
# The dev backend keeps running: its database is dumped live (pg_dump is a consistent snapshot) and only copied.
#   1. dumps the dev database (pg_dump -Fc) and packs its data: hub_schematics/ (builds, mirror hubs' terrain, betrayal
#      game rooms and exports), admins.txt, showdown-data/;
#   2. copies the data to the production server, then deploys there with that dump
#      (scripts/deploy-ubuntu.sh --env-file .env.prod --restore-dump): the production database IS REPLACED;
#   3. checks /health on the production server.
# Needs .env.prod (the production's own secrets, never the dev's) and a prepared server (scripts/vps/prepare-vm.sh).
# The dump and the archive hold real player data: they only go through a private temporary folder, deleted at the end.
set -euo pipefail

PROD="${1:?Usage: copy-dev-to-prod.sh <prod ssh target> <dev ssh target> [--yes]}"
DEV="${2:?Usage: copy-dev-to-prod.sh <prod ssh target> <dev ssh target> [--yes]}"
ASSUME_YES=0
[[ "${3:-}" == "--yes" ]] && ASSUME_YES=1
ROOT="$(cd "$(dirname "$0")/../.." && pwd)"
APP=/opt/phantasmon
DB_NAME=db_phantasmon

log() { echo "==> $*"; }

[[ -f "$ROOT/.env.prod" ]] || { echo "No .env.prod at $ROOT: the production needs its own secrets (see deploying-vps.md)."; exit 1; }
ssh -n -o BatchMode=yes -o ConnectTimeout=10 "$DEV" true || { echo "Cannot SSH to $DEV."; exit 1; }
ssh -n -o BatchMode=yes -o ConnectTimeout=10 "$PROD" true || { echo "Cannot SSH to $PROD."; exit 1; }
ssh -n "$PROD" 'test -f /etc/phantasmon/public-proxy' || { echo "$PROD is not prepared: run scripts/vps/prepare-vm.sh there first."; exit 1; }

if ((!ASSUME_YES)); then
	echo "The database and data of $PROD (production) will be REPLACED by a copy of $DEV's."
	read -r -p "Type 'yes' to continue: " answer
	[[ "$answer" == "yes" ]] || { echo "Aborted."; exit 1; }
fi

WORK="$(mktemp -d)"
chmod 700 "$WORK"
trap 'rm -rf "$WORK"' EXIT

log "Dumping database $DB_NAME on $DEV..."
ssh -n "$DEV" "cd /tmp && sudo -u postgres pg_dump -Fc '$DB_NAME'" > "$WORK/dev.dump"
[[ -s "$WORK/dev.dump" ]] || { echo "Empty dump."; exit 1; }

log "Packing the data of $DEV..."
ssh -n "$DEV" "cd $APP && tar -cf - --ignore-failed-read hub_schematics admins.txt showdown-data" > "$WORK/data.tar"

log "Copying the data to $PROD..."
REMOTE_HOME="$(ssh -n "$PROD" 'echo $HOME')"
SUDO="$(ssh -n "$PROD" '[ "$(id -u)" = 0 ] || echo sudo')"
scp -q "$WORK/data.tar" "$PROD:$REMOTE_HOME/phantasmon-data.tar"
ssh -n "$PROD" "$SUDO mkdir -p $APP && $SUDO tar -xf '$REMOTE_HOME/phantasmon-data.tar' -C $APP && rm -f '$REMOTE_HOME/phantasmon-data.tar'"

log "Deploying on $PROD with the dev database..."
PHANTASMON_DEPLOY_HOST="$PROD" "$ROOT/scripts/deploy-ubuntu.sh" --env-file .env.prod --restore-dump "$WORK/dev.dump" --yes

log "Checking the backend on $PROD..."
ssh -n "$PROD" "curl -fsS http://127.0.0.1:8080/health" && echo
log "Done. $DEV was only read: its backend is untouched."
