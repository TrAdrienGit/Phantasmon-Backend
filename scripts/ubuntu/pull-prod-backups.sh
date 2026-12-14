#!/usr/bin/env bash
# Nightly copy of the production server's database dumps to the dev server (TODO-16, decided 2026-12-13), run as root
# by phantasmon-prod-backup-pull.timer on the dev server. One way only: the dev fetches, the production has no access to
# the dev, and the dev itself is not backed up.
# The production keeps its own dumps (backup-database.sh, 4 am); this pulls them over SSH with a read-only key: the
# production's backup-pull user can only run rrsync -ro on /opt/phantasmon/backups (scripts/vps/setup-backup-pull.sh).
# Same rotation as on the production: daily/ kept 14 days, weekly/ 92 days. Nothing is deleted because the production
# deleted it (no rsync --delete): a wiped production server leaves the copies here.
# Settings: /etc/phantasmon/prod-backup-pull.conf (PROD_HOST, the production's address; DEST, optional). No secret.
set -euo pipefail

CONF_FILE=/etc/phantasmon/prod-backup-pull.conf
[[ -f "$CONF_FILE" ]] || { echo "Missing $CONF_FILE (run scripts/vps/setup-backup-pull.sh)."; exit 1; }
# shellcheck disable=SC1090
source "$CONF_FILE"
: "${PROD_HOST:?PROD_HOST missing in $CONF_FILE}"
DEST="${DEST:-/data/backups/phantasmon-prod}"
KEY=/root/.ssh/phantasmon-prod-backup
KNOWN=/root/.ssh/phantasmon-prod-backup.known_hosts
SSH="ssh -i $KEY -o BatchMode=yes -o ConnectTimeout=20 -o IdentitiesOnly=yes -o UserKnownHostsFile=$KNOWN -o StrictHostKeyChecking=accept-new"

mkdir -p "$DEST/daily" "$DEST/weekly"
chmod 700 "$DEST"
for folder in daily weekly; do
	# The dumps hold real player data: readable by root only.
	rsync -a --no-owner --no-group --chmod=D700,F600 --exclude '*.partial' -e "$SSH" "backup-pull@$PROD_HOST:$folder/" "$DEST/$folder/"
done

latest="$(ls -t "$DEST/daily"/phantasmon_*.dump 2>/dev/null | head -1 || true)"
[[ -n "$latest" ]] || { echo "No dump copied from the production."; exit 1; }
# A dump older than two days: the production's own backup has stopped.
if [[ -n "$(find "$latest" -mmin +2880)" ]]; then
	echo "Latest production dump is more than 2 days old: $latest"
	exit 1
fi
echo "Latest production dump: $latest ($(du -h "$latest" | cut -f1))"

find "$DEST/daily" -name 'phantasmon_*.dump' -mtime +14 -print -delete
find "$DEST/weekly" -name 'phantasmon_*.dump' -mtime +92 -print -delete
