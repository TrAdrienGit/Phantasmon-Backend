# Héberger le backend sur un VPS (production)

Fait le 2026-12-12 : le backend de production tourne sur un VPS PulseHeberg (offre CLASSIC-2, 5 € TTC par mois, 2 vCPU,
2 Go de RAM, Ubuntu 24.04), derrière Caddy, sur un nom de domaine en HTTPS. Oracle Cloud Always Free avait été essayé en
premier (branche `migration-oracle`) : aucune machine n'a pu être créée en deux jours, la région n'avait plus de capacité,
et l'idée est abandonnée.

Deux serveurs existent :

| | Dev | Prod |
|---|---|---|
| Machine | `server-linux` (chez soi), par Tailscale | le VPS |
| Adresse publique | Tailscale Funnel | Caddy, nom de domaine en HTTPS |
| Reçoit | tous les déploiements courants | une release, sur ordre |
| Secrets | `.env` | `.env.prod`, propres à la prod |

Le backend est le même (Java 21, PostgreSQL 18, add-on Events) : `scripts/deploy-ubuntu.sh` et
`scripts/ubuntu/setup-server.sh` ([`deploying-ubuntu.md`](deploying-ubuntu.md)) servent aux deux. Seules différences :
Caddy publie le HTTPS à la place de Tailscale Funnel, et l'utilisateur SSH est `root` avec une clé.

## 1. Choisir et commander

- Prix fixe prépayé (pas de facturation à l'usage), 2 Go de RAM au moins. Le backend utilise environ 450 Mo avec son
  PostgreSQL ; le reste sert de marge et à d'éventuels petits services annexes (le site de la communauté y tourne).
- Commander au mois d'abord, passer à l'année une fois la machine éprouvée. Passer à l'offre supérieure se fait depuis
  l'espace client, mais on ne peut plus redescendre.
- À la commande : Ubuntu 24.04, un nom d'hôte générique, **une clé SSH** (jamais le mot de passe). Noter l'adresse IP.

## 2. Un nom de domaine

Caddy a besoin d'un nom pour le certificat HTTPS (Let's Encrypt) : un sous-domaine gratuit (DuckDNS) ou le sien, avec
un enregistrement `A` vers l'IP du VPS. Choisir un nom sans lien avec son identité.

## 3. Préparer la machine (une fois)

Depuis Git Bash, à la racine de `Phantasmon-Backend` :

```bash
scp scripts/vps/prepare-vm.sh root@<ip>:
ssh root@<ip> bash prepare-vm.sh --domain <nom> --email <adresse pour Let's Encrypt, optionnelle>
```

Le script ([`scripts/vps/prepare-vm.sh`](../../scripts/vps/prepare-vm.sh), qui peut être relancé sans dégât) :
- met le système à jour, active les mises à jour de sécurité automatiques et `fail2ban` ;
- installe Java 21 et PostgreSQL 18 (seulement la 18 : le méta-paquet `postgresql` tirerait la plus récente) ;
- installe Caddy et écrit son `Caddyfile` : le backend sur `127.0.0.1:8080`, et les fichiers
  `/etc/caddy/conf.d/*.caddy` pour les autres services de la machine (le site de la communauté y ajoute ses chemins) ;
- ouvre 80 et 443 dans `iptables` si l'image les bloque ;
- écrit `/etc/phantasmon/public-proxy`, pour que le déploiement n'active pas Tailscale Funnel.

Ensuite, à la main : un fichier d'échange de 2 Go (`fallocate -l 2G /swapfile`, `mkswap`, `swapon`, ligne dans
`/etc/fstab`, `vm.swappiness=10`), filet de sécurité d'une machine à 2 Go.

Réglages faits ensuite sur le VPS de production (2026-12-12), à refaire sur une nouvelle machine :
- **SSH par clé seulement** : `/etc/ssh/sshd_config.d/00-phantasmon-hardening.conf` avec `PasswordAuthentication no`,
  `PermitRootLogin prohibit-password` et `KbdInteractiveAuthentication no` (le `00-` passe avant le fichier de
  cloud-init). Tester une deuxième connexion par clé avant de fermer la première.
- **Services inutiles coupés** : `multipathd` (et son socket), `ModemManager`, `udisks2` (environ 25 Mo).
- **BBR** : `tcp_bbr` dans `/etc/modules-load.d/bbr.conf`, et `net.core.default_qdisc=fq`,
  `net.ipv4.tcp_congestion_control=bbr` dans `/etc/sysctl.d/99-phantasmon-net.conf` (meilleur débit sur les liaisons
  lentes ou qui perdent des paquets).
- **PostgreSQL réduit** : `/etc/postgresql/18/main/conf.d/phantasmon.conf` avec `shared_buffers = 64MB` et
  `max_connections = 40` (la base fait quelques Mo).

Résultat : environ 840 Mo utilisés sur 2 Go avec le backend, le site et la base. Le processeur partagé, pas la
mémoire, serait le premier point faible avec beaucoup de joueurs.

## 4. Les secrets de la prod

La prod a ses propres secrets, jamais ceux du dev. Créer `.env.prod` à la racine de `Phantasmon-Backend` (ignoré par git,
comme tout `.env.*`), avec les clés du `.env.template` : `BDD_USER`, `BDD_PASSWORD`, `JWT_SECRET`,
`PHANTASMON_MIRROR_SERVER_TOKEN` et `PHANTASMON_DEPLOY_HOST`, chacune avec une valeur aléatoire propre
(`openssl rand -base64 64` pour `JWT_SECRET`).

## 5. Déployer

```bash
PHANTASMON_DEPLOY_HOST=<ip ou alias SSH> bash scripts/deploy-ubuntu.sh --env-file .env.prod
```

Un déploiement sur la prod se fait pour une release, ou sur ordre. `--restore-dump` et `--migrate-db` y remplacent la
base : ils demandent toujours confirmation.

## 6. Copier les données du dev vers la prod

```bash
bash scripts/vps/copy-dev-to-prod.sh <cible SSH de la prod> <cible SSH du dev>
```

Le script ([`scripts/vps/copy-dev-to-prod.sh`](../../scripts/vps/copy-dev-to-prod.sh)) :
1. fait un `pg_dump` de la base du dev, **sans l'arrêter**, et une archive de `hub_schematics/` (constructions,
   terrains des hubs miroirs, salles et exports du jeu de trahison), `admins.txt` et `showdown-data/` ;
2. copie tout sur la prod et y déploie avec ce dump et `.env.prod` : la base de la prod est **remplacée** (confirmation
   demandée, `--yes` en troisième argument pour ne pas la demander) ;
3. vérifie `/health`.

La copie est un cliché : ce qui est écrit ensuite sur le dev n'arrive pas sur la prod. Le dump et l'archive contiennent
les données réelles des joueurs : ils passent par un dossier temporaire privé, supprimé à la fin.

## 7. Les clients

Le mod propose l'adresse de la prod aux joueurs du serveur Cobblemon Academy (D-44, `network/CommunityBackend`). Un
joueur déjà inscrit garde dans son fichier l'adresse qu'il avait acceptée. Une instance de test se règle dans
l'écran de réglages de Phantasmon. Le serveur Minecraft des hubs miroirs (`mirror-server` d'Events) doit avoir un
`backend_url` qui vise le backend de son environnement.

## 8. Le site de la communauté

Le site (projet privé `Phantasmon-Site`) tourne en deux exemplaires : sur le dev, publié par Funnel, et sur la prod, où
Caddy lui envoie ses chemins. Chacun lit les tournois du backend de sa propre machine.

## 9. Le partage de fichiers (mods et packs de ressources)

Depuis le 2026-12-12 les jars et les packs de ressources sont publics sur le VPS, plus sur Nextcloud :
- Dossier `/srv/phantasmon-share` (propriétaire `share`), servi par Caddy sur `https://<domaine>/files/` (liste en JSON
  avec `Accept: application/json`, que le site lit). `prepare-vm.sh` le crée. Les anciennes versions vont dans
  `Anciennes versions/`, les fichiers modifiables de la ligue dans `site/` (`ligue.json`, `ligue.png`).
- Envoi : le script Gradle de la machine de développement (`~/.gradle/init.d/phantasmon-cloud-upload.gradle`, hors dépôt)
  envoie le jar par SSH, utilisateur `share`, alias `phantasmon-share` de `~/.ssh/config`, dans `/home/share/incoming`
  puis renommé dans le dossier (jamais de fichier à moitié envoyé dans la liste).
- Ce dossier n'est pas sauvegardé par le `pg_dump` : les jars se refont par un build.

## 10. Sauvegardes

Le `pg_dump` quotidien (4 h, `phantasmon-backup.timer`) reste sur la machine (`/opt/phantasmon/backups`, 14 jours en
`daily/`, 92 jours en `weekly/`).

**Copie vers le dev** (depuis le 2026-12-14, sens unique) : chaque nuit à 5 h, `server-linux` vient chercher les dumps
et les garde dans `/data/backups/phantasmon-prod/` (lisible par root seulement, même rotation). La prod n'a aucun accès
au dev, et le dev n'est pas sauvegardé. Rien n'est effacé sur le dev parce que la prod l'a effacé : une prod perdue
laisse ses copies.

- Installation, depuis la machine de dev (Git Bash), relançable sans dégât :
  `bash scripts/vps/setup-backup-pull.sh phantasmon-prod root@<adresse du dev>`.
- Sur la prod : l'utilisateur `backup-pull` (sans mot de passe, groupe `postgres` pour lire les dumps) n'accepte que la
  clé du dev, forcée à `rrsync -ro /opt/phantasmon/backups` : pas de shell, rien hors du dossier, aucune écriture.
- Sur le dev : clé `/root/.ssh/phantasmon-prod-backup`, réglages `/etc/phantasmon/prod-backup-pull.conf` (adresse de la
  prod, sans secret), script `/opt/phantasmon/pull-prod-backups.sh`, `phantasmon-prod-backup-pull.timer`. Le service
  échoue si le dernier dump a plus de deux jours (la sauvegarde de la prod s'est arrêtée) :
  `systemctl status phantasmon-prod-backup-pull`.
- Restaurer une copie : `pg_restore --no-owner --no-acl -d <base vide> <dump>` (essai fait le 2026-12-14 dans une base
  jetable du dev : 26 tables, base supprimée ensuite).
- Défaire : sur le dev, `systemctl disable --now phantasmon-prod-backup-pull.timer` ; sur la prod,
  `userdel -r backup-pull`.

## 11. Revenir en arrière

Le dev n'est jamais arrêté ni modifié par ces scripts : en cas de problème, remettre l'ancienne adresse dans les clients
suffit. Les données écrites entre-temps sur la prod ne sont pas recopiées sur le dev.
