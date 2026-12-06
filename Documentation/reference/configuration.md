# Configuration du backend

> Source : `src/main/resources/application.properties`, `.env.template`, `docker-compose.yml`.
> Vérifié le 2026-12-07 contre le code. Toute nouvelle propriété ou variable met à jour ce fichier et
> [`guides/running.md`](../guides/running.md).

## 1. Variables d'environnement

Lues depuis l'environnement système, ou depuis un fichier `.env` à la racine du projet en développement
(copié de `.env.template`, jamais commité).

| Variable | Obligatoire | Défaut | Rôle |
|---|---|---|---|
| `BDD_HOST` | non | `localhost` | Hôte PostgreSQL |
| `BDD_PORT` | non | `5432` | Port PostgreSQL (`5433` pour le conteneur Docker) |
| `BDD_NAME` | non | `db_phantasmon` | Nom de la base |
| `BDD_USER` | **oui** | — | Rôle PostgreSQL applicatif |
| `BDD_PASSWORD` | **oui** | — | Mot de passe du rôle |
| `JWT_SECRET` | **oui** | — | Clé HMAC-SHA256 des JWT. Générer par exemple avec `openssl rand -base64 64`. Sans elle, le démarrage échoue. |
| `LOGGING_ENABLED` | non | `true` | Un fichier de log par démarrage dans `log/` |
| `PHANTASMON_HUB_SCHEMATICS_DIR` | non | `hub_schematics` | Dossier des constructions des hubs (D-34, D-35), relatif au dossier de lancement |
| `BDD_DOCKER_PORT` | non | `5433` | Utilisée **uniquement** par `docker-compose.yml` (port publié sur `127.0.0.1`) |
| `PHANTASMON_DEPLOY_HOST` | pour déployer | — | `utilisateur@hôte` visé par `scripts/deploy-ubuntu.sh` ; le backend ne la lit pas |
| `PHANTASMON_OLD_HOST` | pour migrer | — | `utilisateur@hôte` du serveur que l'on quitte, lu seulement par `scripts/oracle/migrate-from-server-linux.sh` ([`deploying-oracle.md`](../guides/deploying-oracle.md) §5) ; le backend ne la lit pas |
| `PHANTASMON_SHOWDOWN_UPDATE` | non | `true` | Voir `phantasmon.showdown.update-on-start` (dernier tableau) |
| `PHANTASMON_SHOWDOWN_CACHE_DIR` | non | `showdown-data` | Voir `phantasmon.showdown.cache-dir` (dernier tableau) |
| `PHANTASMON_DOWNLOADS_SHARE_BASE` | non | — | Adresse du partage des téléchargements, lue par le module Phantasmon Events (voir `Phantasmon-Events/Documentation/backend-reference.md`) |
| `PHANTASMON_MIRROR_SERVER_TOKEN` | non | — | Jeton du serveur dédié des hubs miroirs, lu par le module Phantasmon Events ; c'est un secret |

`JWT_SECRET` et `BDD_PASSWORD` sont des secrets : ne jamais les commiter, les afficher ou les journaliser.

## 2. Propriétés applicatives

| Propriété | Valeur | Rôle |
|---|---|---|
| `spring.application.name` | `phantasmon-backend` | |
| `spring.datasource.url` | `jdbc:postgresql://${BDD_HOST}:${BDD_PORT}/${BDD_NAME}` | Connexion |
| `spring.datasource.username` / `password` | `${BDD_USER}` / `${BDD_PASSWORD}` | |
| `spring.jpa.hibernate.ddl-auto` | `none` | Le schéma est géré uniquement par Flyway |
| `spring.flyway.ignore-migration-patterns` | `*:missing` | D-41 : V18-V19 et V22-V24 sont passées dans les migrations du module Events ; le cœur ignore leur trace dans l'historique des bases qui les avaient appliquées |
| `spring.jpa.open-in-view` | `false` | |
| `spring.jpa.properties.hibernate.jdbc.time_zone` | `UTC` | |
| `spring.jackson.property-naming-strategy` | `SNAKE_CASE` | Noms de champs JSON de toute l'API |
| `phantasmon.jwt.secret` | `${JWT_SECRET}` | |
| `phantasmon.jwt.access-ttl` | `PT20M` | Durée de vie de l'access token (`expires_in` = 1200) |
| `phantasmon.jwt.refresh-ttl` | `P7D` | Durée de vie du refresh token |
| `phantasmon.auth.challenge-ttl` | `PT60S` | Durée de validité d'un défi de connexion (`POST /auth/challenge`, usage unique) |
| `phantasmon.logging.enabled` | `${LOGGING_ENABLED:true}` | |
| `phantasmon.logging.directory` | `log` | Relatif au répertoire de lancement |
| `phantasmon.logging.max-total-bytes` | `5368709120` (5 Gio) | Plafond du dossier de logs |
| `phantasmon.version.current` | `0.2.0` | Renvoyée par `GET /version` |
| `phantasmon.version.min-supported` | `0.1.0` | En dessous, le client refuse de se connecter |
| `phantasmon.presence.ttl` | `PT30S` | Délai sans heartbeat avant retrait de la présence |
| `phantasmon.presence.sweep-interval-ms` | `10000` | Période du balayage TTL |
| `phantasmon.trade.invite-ttl` | `PT60S` | Expiration d'une invitation d'échange |
| `phantasmon.battle.invite-ttl` | `PT60S` | Expiration d'une invitation de combat |
| `phantasmon.battle.lobby-timer` | `PT150S` | Chrono du lobby de combat, une fois lancé par un joueur : celui qui n'est pas prêt à la fin part avec son premier Pokémon |
| `phantasmon.hub.capacity` | `50` | Joueurs simultanés **par hub** ; au-delà `ERROR_HUB_FULL`. La taille de chaque hub est en base (`hubs`, D-35), plus en propriété |
| `phantasmon.hub.schematics-dir` | `${PHANTASMON_HUB_SCHEMATICS_DIR:hub_schematics}` | Dossier des constructions des hubs (D-34, D-35) : un sous-dossier `hub_<nom>/` par hub (créé avec le hub), **au plus un** `.schem` / `.litematic` de la taille du hub ; plusieurs fichiers, fichier illisible ou mauvaise taille : le backend refuse de démarrer |

Constantes du code (non configurables) : chrono de combat 90 s (`LiveBattleService.TIMER_SECONDS`), taille
maximale d'un message WebSocket 1 Mio, 16 boîtes × 30 cases, équipe de 6, rétention des logs vérifiée toutes les
heures. Le port HTTP est celui de Spring Boot par défaut (8080), modifiable avec `server.port`.

### Performances (audit du 2026-11-26)

Réglages issus de [`project/audit-performance.md`](../project/audit-performance.md), pour une petite machine.

| Propriété | Valeur | Rôle |
|---|---|---|
| `server.compression.enabled` | `true` | Compression des réponses JSON et des pages web |
| `server.compression.mime-types` | `application/json,text/html,text/css,application/javascript,text/plain` | Les schematics (`application/octet-stream`, déjà en gzip) ne sont pas recompressés |
| `server.compression.min-response-size` | `2KB` | |
| `server.tomcat.threads.max` / `min-spare` | `64` / `4` | 200 / 10 par défaut dans Spring Boot |
| `spring.datasource.hikari.maximum-pool-size` / `minimum-idle` | `8` / `2` | Connexions PostgreSQL (10 par défaut) |
| `spring.jpa.properties.hibernate.query.plan_cache_max_size` | `256` | Cache des plans de requêtes (2048 par défaut) |
| `spring.jpa.properties.hibernate.query.in_clause_parameter_padding` | `true` | Listes `IN` complétées à une puissance de deux, pour partager les plans |
| `spring.jpa.properties.hibernate.jdbc.batch_size` | `32` | Insertions et mises à jour groupées |
| `spring.jpa.properties.hibernate.order_inserts` / `order_updates` | `true` / `true` | |

## 3. Surcharger une propriété

Toute propriété peut être surchargée au lancement, sans modifier le fichier :

```bash
java -jar build/libs/phantasmon-backend-<version>.jar --phantasmon.jwt.access-ttl=PT3M --server.port=8081
```

Exemples utiles pour les tests manuels : raccourcir `phantasmon.jwt.access-ttl` (garder au moins `PT3M`, le client
vérifie toutes les 60 s avec une marge de 30 s) pour voir le refresh automatique ; monter
`phantasmon.version.min-supported` au-dessus de la version du client pour tester le refus de version.

## 4. Fichiers de configuration

| Fichier | Suivi par git | Rôle |
|---|---|---|
| `.env.template` | oui | Modèle des variables, sans aucune valeur : celles qui ont un défaut (§1) sont commentées |
| `.env` | **non** | Valeurs locales, chargé par `DotenvEnvironmentPostProcessor` si présent dans le répertoire de lancement |
| `docker-compose.yml` | oui | PostgreSQL 18 en conteneur, lit le même `.env` |
| `src/main/resources/application.properties` | oui | Propriétés ci-dessus |
| `.github/workflows/build.yml` | oui | CI : JDK 21 Temurin, build, tests avec `JWT_SECRET` factice, jar en artefact |

## Administration et formats (2026-10-06)

| Propriété | Défaut | Rôle |
|---|---|---|
| `phantasmon.admin.file` | `admins.txt` | Fichier des admins (un pseudo Minecraft par ligne), relu à chaque modification (TODO-25) |
| `phantasmon.showdown.update-on-start` | `true` (`PHANTASMON_SHOWDOWN_UPDATE`) | Télécharger les règles de Pokémon Showdown au démarrage (TODO-24) |
| `phantasmon.showdown.cache-dir` | `showdown-data` (`PHANTASMON_SHOWDOWN_CACHE_DIR`) | Copie locale des règles |

