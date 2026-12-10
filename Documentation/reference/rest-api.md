# Référence de l'API REST

> **Document vivant** : décrit ce qui est **réellement implémenté**. Toute modification d'un endpoint met à jour
> ce fichier, [`openapi.yaml`](openapi.yaml) et, si besoin, [`error-codes.md`](error-codes.md) dans le même
> changement. Vérifié contre le code le 2026-10-03.
>
> Protocole temps réel : [`websocket-protocol.md`](websocket-protocol.md).

## Conventions

| Sujet | Règle |
|---|---|
| URL de base | `http://<hôte>:8080` (pas de préfixe de version) |
| Format | JSON, noms de champs en **snake_case** |
| Authentification | `Public` : aucun en-tête. `Bearer` : `Authorization: Bearer <access_token>`. Un jeton absent ou invalide sur une route `Bearer` est refusé par Spring Security (403 par défaut, sans `error_code`). Un `refresh_token` présenté comme `access_token` est refusé. |
| Propriétaire | Toujours déduit du JWT, jamais du corps de la requête. Sur `/players/{uuid}/…`, `{uuid}` doit être le joueur authentifié, sinon `403 ERROR_OWNERSHIP_MISMATCH`. |
| Erreurs métier | `{"error_code": "ERROR_…", "details": {…}}` (catalogue : [`error-codes.md`](error-codes.md)) |
| Erreurs de validation | Champ obligatoire manquant ou hors bornes : `400 ERROR_VALIDATION_FAILED` (`details.fields` = champs fautifs, en snake_case) ; corps JSON illisible, UUID de chemin invalide ou paramètre de requête manquant : `400 ERROR_MALFORMED_REQUEST` (`details.parameter` le cas échéant) |
| Idempotence | `POST /pokemon` et `POST /trades` exigent un `request_uuid` (UUID généré par le client). Rejouer la même requête (même joueur, même route) renvoie la réponse d'origine sans rien recréer ; le même `request_uuid` présenté par un autre joueur ou sur une autre route est refusé (`409 ERROR_IDEMPOTENCY_KEY_REUSED`). |

## Sommaire

| Méthode | Chemin | Auth | Rôle |
|---|---|---|---|
| `GET` | [`/health`](#get-health) | Public | Disponibilité du backend et de la base |
| `GET` | [`/version`](#get-version) | Public | Versions client courante et minimale |
| `POST` | [`/auth/challenge`](#post-authchallenge) | Public | Défi de connexion à usage unique |
| `POST` | [`/auth/session`](#post-authsession) | Public | Preuve Mojang → JWT |
| `POST` | [`/auth/refresh`](#post-authrefresh) | Public | Renouvellement des jetons |
| `POST` | [`/pokemon`](#post-pokemon) | Bearer | Créer un Pokémon |
| `GET` | [`/players/{uuid}/pokemon`](#get-playersuuidpokemon) | Bearer | Tous les Pokémon du joueur |
| `GET` | [`/players/{uuid}/pc?box={n}`](#get-playersuuidpcboxn) | Bearer | Une boîte du PC |
| `PATCH` | [`/pokemon/{uuid}`](#patch-pokemonuuid) | Bearer | Modifier ou déplacer |
| `DELETE` | [`/pokemon/{uuid}`](#delete-pokemonuuid) | Bearer | Supprimer |
| `POST` | [`/pokemon/{uuid}/clone`](#post-pokemonuuidclone) | Bearer | Cloner |
| `POST` | [`/trades`](#post-trades) | Bearer | Proposer un échange asynchrone |
| `POST` | [`/trades/{uuid}/accept`](#post-tradesuuidaccept) | Bearer | Accepter |
| `POST` | [`/trades/{uuid}/cancel`](#post-tradesuuidcancel) | Bearer | Annuler |
| `GET` | [`/trades/{uuid}`](#get-tradesuuid) | Bearer | Détail |
| `GET` | [`/players/{uuid}/trades`](#get-playersuuidtrades) | Bearer | Échanges du joueur |
| `GET` | [`/battles/{uuid}`](#get-battlesuuid) | Bearer | Détail |
| `GET` | [`/battles/formats`](#get-battlesformats) | Bearer | Formats proposés (PC) |
| `POST` | [`/battles/validate`](#post-battlesvalidate) | Bearer | Vérifier une ligne d'équipe du PC |
| `GET` | [`/admin/me`](#administration) | Bearer | L'appelant est-il admin ? |
| `GET` | [`/admin/admins`](#administration) | Admin | Liste des admins |
| `POST` | [`/admin/admins`](#administration) | Admin | Ajouter un admin |
| `DELETE` | [`/admin/admins/{name}`](#administration) | Admin | Retirer un admin |
| `GET` | [`/admin/players/{name}`](#administration) | Admin | Joueur par pseudo |
| `DELETE` | [`/admin/players/{name}`](#administration) | Admin | Supprimer le compte d'un joueur |
| `DELETE` | [`/account`](#administration) | Bearer | Supprimer son propre compte |
| `POST` | [`/admin/battles/stop`](#administration) | Admin | Arrêter le combat / le lobby d'un joueur |
| `POST` | [`/admin/reboot`](#administration) | Admin | Redémarrer le backend |
| `POST` | [`/admin/hub/mute`](#administration) | Admin | Rendre un joueur muet dans le chat des hubs, pour un temps |
| `POST` | [`/admin/hub/unmute`](#administration) | Admin | Lever ce silence |
| `POST` | [`/admin/hub/lock`](#administration) | Admin | Verrouiller / déverrouiller le chat des hubs |
| `GET` | [`/hub/anchors`](#get-hubanchors) | Bearer | Anchors d'un serveur et d'une dimension |
| `POST` | [`/hub/anchors`](#post-hubanchors) | Bearer | Créer son Anchor |
| `GET` | [`/hub/anchors/mine`](#get-hubanchorsmine) | Bearer | Ses Anchors (un par hub au plus) |
| `DELETE` | [`/hub/anchors/{uuid}`](#delete-hubanchorsuuid) | Bearer | Supprimer un Anchor (créateur ou admin) |
| `GET` | [`/hubs`](#get-hubs) | Bearer | Les hubs : taille, construction |
| `GET` | [`/hubs/{name}/schematic/file`](#get-hubsnameschematicfile) | Bearer | Construction d'un hub : le fichier |
| `POST` | [`/admin/hubs`](#post-adminhubs) | Bearer admin | Créer un hub |
| `DELETE` | [`/admin/hubs/{name}`](#delete-adminhubsname) | Bearer admin | Supprimer un hub et ses Anchors |
| `POST` | [`/admin/hubs/{name}/reload`](#post-adminhubsnamereload) | Bearer admin | Relire le dossier de schematics d'un hub |
| `GET` | [`/hubs/overview`](#gestionnaire-des-hubs-admins) | Bearer | Gestionnaire des hubs d'un joueur : hubs joignables, sans leur auteur |
| `GET` | [`/admin/hubs`](#gestionnaire-des-hubs-admins) | Bearer admin | Gestionnaire des hubs : tous les hubs, création, ancres |
| `GET` | [`/admin/hubs/{name}/anchors`](#gestionnaire-des-hubs-admins) | Bearer admin | Les ancres d'un hub, sur tous les serveurs |
| `POST` | [`/admin/hubs/{name}/rename`](#gestionnaire-des-hubs-admins) | Bearer admin | Renommer un hub |
| `PUT` | [`/admin/hubs/{name}/schematic`](#gestionnaire-des-hubs-admins) | Bearer admin | Donner son schematic à un hub classique |
| `DELETE` | [`/admin/hubs/{name}/schematic`](#gestionnaire-des-hubs-admins) | Bearer admin | Retirer la construction d'un hub |

---

## Santé et version

### `GET /health`

Exécute un `SELECT 1` sur PostgreSQL à chaque appel. Utilisé par le client avant l'auto-login.

```json
200 OK
{ "status": "UP", "database": "UP" }
```
```json
503 Service Unavailable
{ "status": "DOWN", "database": "DOWN" }
```

### `GET /version`

Appelé par le client **avant** l'authentification (CAD Partie 3 §E). Valeurs : `phantasmon.version.current` et
`phantasmon.version.min-supported`.

```json
200 OK
{ "current_version": "0.2.0", "min_supported_version": "0.1.0", "addons": { "phantasmon_events": "0.2.0" } }
```

Côté client : version < `min_supported_version` → refus avec lien de mise à jour ; version <
`current_version` → avertissement non bloquant. `addons` (D-41) : les modules chargés depuis le dossier `addons/` du
backend, identifiant → version ; `{}` pour Phantasmon seul.

---

## Authentification

### `POST /auth/challenge`

Première étape de la connexion. Sans corps, sans authentification.

```json
200 OK
{ "challenge": "3f9c2a7e5b1d4c8a9e0f6b2d7a4c1e8f" }
```

128 bits aléatoires (hexadécimal), valables `phantasmon.auth.challenge-ttl` (60 s), **à usage unique**. Gardés en
mémoire (10 000 au plus en même temps, au-delà `429 ERROR_AUTH_TOO_MANY_CHALLENGES`).

### `POST /auth/session`

Le client a d'abord appelé `joinServer` chez Mojang avec, comme `server_id`, un défi obtenu par
`POST /auth/challenge` ; le backend consomme le défi puis vérifie via `hasJoined`
(`https://sessionserver.mojang.com/session/minecraft/hasJoined`). En cas de succès, le joueur est créé ou mis à
jour (`last_username`, `last_seen_at`).

Pourquoi un défi (SEC-1, [`project/security-audit.md`](../project/security-audit.md)) : tout serveur Minecraft que
rejoint un joueur reçoit une preuve `hasJoined` pour **son** `server_id` ; sans défi émis par le backend, ce serveur
pourrait la rejouer ici et obtenir un jeton au nom du joueur.

```json
Requête
{
  "uuid": "b1a4c2b0-1234-4d5e-8f90-abcdef123456",
  "username": "Bichou",
  "server_id": "a1b2c3d4e5f6"
}
```
```json
200 OK
{
  "access_token": "eyJhbGciOiJIUzI1NiJ9...",
  "refresh_token": "eyJhbGciOiJIUzI1NiJ9...",
  "expires_in": 1200
}
```

`expires_in` est la durée de vie de l'`access_token` en secondes (`phantasmon.jwt.access-ttl`, 20 min par
défaut). Le `refresh_token` vit 7 jours (`phantasmon.jwt.refresh-ttl`).

| Statut | `error_code` | Cas |
|---|---|---|
| 401 | `ERROR_AUTH_INVALID_CHALLENGE` | `server_id` qui n'est pas un défi émis par le backend, expiré ou déjà utilisé (Mojang n'est pas interrogé) |
| 401 | `ERROR_AUTH_MOJANG_VERIFICATION_FAILED` | Mojang ne confirme pas la session (`details.username`) |
| 401 | `ERROR_AUTH_UUID_MISMATCH` | L'UUID annoncé diffère de celui confirmé par Mojang (`details.claimed_uuid`, `details.verified_uuid`) |
| 400 | `ERROR_VALIDATION_FAILED` | `uuid` manquant, `username` ou `server_id` vide |

### `POST /auth/refresh`

Le `refresh_token` sert lui-même de preuve. Ne recontacte pas Mojang ; relit le joueur en base et met à jour
`last_seen_at`. Les deux jetons sont renouvelés (l'ancien refresh token reste toutefois valide jusqu'à son
expiration, voir décision D-16).

```json
Requête
{ "refresh_token": "eyJhbGciOiJIUzI1NiJ9..." }
```

Réponse `200` : même forme que `POST /auth/session`.

| Statut | `error_code` | Cas |
|---|---|---|
| 401 | `ERROR_AUTH_INVALID_REFRESH_TOKEN` | Jeton invalide, expiré, de type `access`, ou joueur introuvable |

---

## Pokémon

### Objet `Pokemon`

```json
{
  "uuid": "9f8e7d6c-5432-1abc-def0-123456789abc",
  "owner_uuid": "b1a4c2b0-1234-4d5e-8f90-abcdef123456",
  "species": "samurott",
  "form": "hisui",
  "level": 100,
  "nature": "timid",
  "ability": "torrent",
  "is_shiny": true,
  "box_id": 1,
  "box_slot": 1,
  "team_slot": null,
  "cobblemon_data_version": "1.8.1",
  "data": {
    "nickname": "Bichou",
    "gender": "M",
    "tera_type": "grass",
    "ivs": { "hp": 31, "atk": 31, "def": 31, "spa": 31, "spd": 31, "spe": 31 },
    "evs": { "hp": 0, "atk": 144, "def": 64, "spa": 0, "spd": 136, "spe": 0 },
    "moves": ["avalanche", "aquatail", "bodyslam", "darkpulse"],
    "held_item": "assault_vest"
  }
}
```

- Un Pokémon a **soit** `box_id` + `box_slot` (PC : boîtes 1-16, cases 1-30), **soit** `team_slot` (1-6).
- `data` est un JSONB libre. Clés utilisées par le client : `nickname`, `gender` (`"M"`/`"F"`, absente =
  aléatoire), `tera_type`, `ivs`, `evs`, `moves`, `held_item`, `friendship`. Seuls `ivs` et `evs` sont validés par le
  backend. **Attention** : ces clés sont en camelCase (ce sont des clés de `Map`, que la stratégie snake_case de
  Jackson ne renomme pas), contrairement à tous les autres champs de l'API.
- Les identifiants suivent les conventions de Cobblemon (voir `Phantasmon-Client/Documentation/architecture/showdown-import.md`).

### `POST /pokemon`

```json
Requête
{
  "request_uuid": "0f3c8d1e-6a2b-4c5d-9e8f-112233445566",
  "species": "pikachu",
  "form": null,
  "level": 50,
  "nature": "timid",
  "ability": "static",
  "is_shiny": false,
  "cobblemon_data_version": "1.8.1",
  "data": { "ivs": { "...": 31 }, "evs": { "...": 0 }, "moves": ["thunderbolt"] }
}
```

| Champ | Obligatoire | Contraintes |
|---|---|---|
| `request_uuid` | oui | UUID |
| `species`, `nature`, `ability`, `cobblemon_data_version` | oui | non vides ; 64 caractères au plus (`nature`, `cobblemon_data_version` : 32) |
| `level` | oui | 1 à 100 |
| `data` | oui | objet de 16 Kio au plus une fois sérialisé ; `data.nickname` : texte de 20 caractères au plus ; `ivs` / `evs` : objets de nombres |
| `form`, `is_shiny` | non | `form` : 64 caractères au plus ; `is_shiny` faux par défaut |
| `box_id` + `box_slot` | non | 1-16 et 1-30 |
| `team_slot` | non | 1-6 |

Sans emplacement fourni, le Pokémon va dans la **première case libre du PC**.

| Statut | `error_code` | Cas |
|---|---|---|
| 201 | — | Créé, renvoie un `Pokemon` |
| 422 | `ERROR_LEGALITY_IV_OUT_OF_RANGE`, `ERROR_LEGALITY_EV_OUT_OF_RANGE`, `ERROR_LEGALITY_EV_TOTAL_EXCEEDED` | IV ∉ [0, 31], EV ∉ [0, 252] ou total EV > 510 |
| 422 | `ERROR_LEGALITY_NICKNAME_TOO_LONG`, `ERROR_LEGALITY_INVALID_DATA`, `ERROR_POKEMON_DATA_TOO_LARGE` | Surnom > 20 caractères ; `ivs` / `evs` / `nickname` mal typés (`details.field`) ; `data` > 16 Kio (mêmes règles pour `PATCH`) |
| 400 | `ERROR_VALIDATION_FAILED` | Champ obligatoire manquant ou chaîne trop longue |
| 409 | `ERROR_IDEMPOTENCY_KEY_REUSED` | `request_uuid` déjà utilisé par un autre joueur ou une autre route |
| 409 | `ERROR_POKEMON_SLOT_OCCUPIED` | L'emplacement demandé est pris |
| 409 | `ERROR_POKEMON_PC_FULL` | Les 480 cases du PC sont occupées |

### `GET /players/{uuid}/pokemon`

Tous les Pokémon du joueur (PC et équipe), tableau de `Pokemon`. Le client en déduit l'équipe (`team_slot` non nul).

### `GET /players/{uuid}/pc?box={n}`

Contenu de la boîte `n` (1 à 16), tableau de `Pokemon`. Le paramètre `box` est obligatoire.

### `PATCH /pokemon/{uuid}`

Mise à jour partielle : seuls les champs présents sont appliqués.

| Champ | Effet |
|---|---|
| `level` | 1 à 100 |
| `nature`, `ability`, `is_shiny` | Remplacés tels quels |
| `cobblemon_data_version` | Version de Cobblemon du client qui modifie (32 caractères au plus) ; conservée si absente. Le client l'envoie à chaque édition complète (CAD Partie 2 §6.1 : version de création **ou de dernière modification**) |
| `data` | **Remplace tout** le JSONB (pas de fusion), puis contrôle de légalité IV/EV |
| `team_slot` | Déplace vers cet emplacement d'équipe |
| `box_id` + `box_slot` | Déplace vers cette case du PC (les deux ensemble) |

Règle de déplacement : une destination vide → déplacement ; une destination occupée par un autre Pokémon du
joueur → **les deux échangent leur place**, quelle que soit la combinaison PC/équipe. Déplacer un Pokémon vers sa
propre place ne fait rien. Une destination d'équipe efface la place PC et inversement.

```json
{ "team_slot": 2 }
{ "box_id": 3, "box_slot": 12 }
{ "nature": "jolly", "ability": "intimidate", "is_shiny": true }
```

| Statut | `error_code` | Cas |
|---|---|---|
| 200 | — | `Pokemon` mis à jour |
| 403 | `ERROR_OWNERSHIP_MISMATCH` | Le Pokémon appartient à un autre joueur |
| 404 | `ERROR_POKEMON_NOT_FOUND` | Pokémon inexistant |
| 422 | `ERROR_POKEMON_INCOMPLETE_BOX_DESTINATION` | Un seul de `box_id`/`box_slot` fourni |
| 422 | `ERROR_LEGALITY_*` | `data` illégal |
| 409 | `ERROR_POKEMON_SLOT_OCCUPIED` | Conflit résiduel sur un index unique |

### `DELETE /pokemon/{uuid}`

Suppression définitive (pas de corbeille). `204 No Content`.

| Statut | `error_code` | Cas |
|---|---|---|
| 403 / 404 | `ERROR_OWNERSHIP_MISMATCH` / `ERROR_POKEMON_NOT_FOUND` | Comme `PATCH` |
| 409 | `ERROR_POKEMON_IN_PENDING_TRADE` | Engagé dans un échange `PENDING` (offert ou demandé) : l'annuler d'abord |

### `POST /pokemon/{uuid}/clone`

Copie avec un nouvel UUID, placée dans la première case libre du PC. `201` + `Pokemon`. Erreurs : comme `PATCH`,
plus `409 ERROR_POKEMON_PC_FULL`.

---

## Échanges asynchrones

> Le mode principal est l'**échange en direct** par WebSocket ([`websocket-protocol.md`](websocket-protocol.md#4-échange-en-direct)).
> Un échange en direct terminé crée aussi une ligne `COMPLETED`, visible par les deux `GET` ci-dessous.

### Objet `Trade`

```json
{
  "uuid": "…",
  "initiator_uuid": "…",
  "recipient_uuid": "…",
  "offered_pokemon": "…",
  "requested_pokemon": "…",
  "status": "PENDING"
}
```

`status` ∈ `PENDING`, `ACCEPTED`, `CANCELLED`, `COMPLETED` (`ACCEPTED` est prévu par le schéma mais jamais
produit : une acceptation réussie donne directement `COMPLETED`).

### `POST /trades`

```json
{
  "request_uuid": "…",
  "recipient_uuid": "…",
  "offered_pokemon_uuid": "…",
  "requested_pokemon_uuid": "…"
}
```

`201` + `Trade` `PENDING`. Notifie le destinataire par WebSocket (`TradeProposed`) s'il est connecté.

| Statut | `error_code` | Cas |
|---|---|---|
| 403 | `ERROR_OWNERSHIP_MISMATCH` | `offered_pokemon_uuid` n'appartient pas à l'appelant |
| 404 | `ERROR_POKEMON_NOT_FOUND` | Un des Pokémon n'existe pas |
| 409 | `ERROR_TRADE_INVALID_RECIPIENT_POKEMON` | `requested_pokemon_uuid` n'appartient pas au destinataire |
| 409 | `ERROR_TRADE_SELF` | Destinataire = appelant |

### `POST /trades/{uuid}/accept`

Réservé au **destinataire**. Une transaction : propriétaires échangés, chaque Pokémon placé dans la première case
libre du PC de son nouveau propriétaire, statut `COMPLETED`. Notifie les deux joueurs (`TradeAccepted`).

| Statut | `error_code` | Cas |
|---|---|---|
| 403 | `ERROR_OWNERSHIP_MISMATCH` | L'appelant n'est pas le destinataire |
| 404 | `ERROR_TRADE_NOT_FOUND` | Échange inexistant |
| 409 | `ERROR_TRADE_INVALID_STATE` | L'échange n'est plus `PENDING` |
| 409 | `ERROR_TRADE_OWNERSHIP_CHANGED` | Un des Pokémon a changé de propriétaire : l'échange passe `CANCELLED`, aucun transfert |
| 409 | `ERROR_POKEMON_PC_FULL` | Le PC d'un des deux joueurs est plein (vérifié avant tout transfert) : aucun transfert, l'échange reste `PENDING` |

### `POST /trades/{uuid}/cancel`

Initiateur ou destinataire, tant que `PENDING`. `200` + `Trade` `CANCELLED`, notification `TradeCancelled` aux
deux. Erreurs : `403`, `404`, `409 ERROR_TRADE_INVALID_STATE`.

### `GET /trades/{uuid}`

Réservé aux deux participants (`403` sinon, `404 ERROR_TRADE_NOT_FOUND`).

### `GET /players/{uuid}/trades`

Échanges initiés ou reçus par le joueur, tous statuts confondus.

---

## Sessions de combat (REST)

> Les sessions de combat sont créées, relayées et conclues **uniquement** par le combat en direct (WebSocket,
> [`websocket-protocol.md`](websocket-protocol.md#5-combat-en-direct)), qui choisit l'hôte et applique les
> garde-fous. Les anciennes routes `POST /battles` et `POST /battles/{uuid}/result` ont été **retirées** le
> 2026-10-04 (SEC-3) : elles permettaient d'ouvrir un combat contre n'importe qui sans son accord et de déclarer le
> vainqueur depuis n'importe quel participant, y compris l'invité d'un combat en direct.

### Objet `BattleSession`

```json
{
  "uuid": "…",
  "player_a": "…",
  "player_b": "…",
  "team_a": ["…"],
  "team_b": ["…"],
  "status": "ACTIVE",
  "result": null,
  "created_at": "2026-10-03T12:00:00Z",
  "finished_at": null
}
```

`status` ∈ `PENDING`, `ACTIVE`, `FINISHED`, `ABORTED`. `host_uuid` (colonne V8) n'est pas exposé.

### `GET /battles/{uuid}`

Réservé aux deux joueurs (`403`), `404 ERROR_BATTLE_NOT_FOUND`.

### `GET /battles/formats`

Les formats qu'un joueur peut choisir, comme dans le sélecteur du lobby (2026-11-28 : formats des lignes d'équipe du PC) :
`[{ "id", "name", "game_type", "column", "natdex", "champions", "random_team", "adjust_level", "picked_team_size", "max_team_size" }]`.

### `POST /battles/validate`

`{ "format_id", "pokemon": [uuid | null] }` → `{ "issues": [[{ "code", "subject" }]] }` : une ligne d'équipe du PC
vérifiée dans ce format, comme l'équipe du lobby (mêmes codes, `TeamValidator`). Une entrée par case, dans l'ordre ; une case vide
ou un Pokémon qui n'est pas à l'appelant donne une liste vide. Format inconnu : `400 ERROR_BATTLE_UNKNOWN_FORMAT`.

---

## Administration

TODO-25. Admin = joueur dont le pseudo de dernière connexion figure dans `admins.txt`
(`phantasmon.admin.file`, un pseudo par ligne, insensible à la casse, `#` pour les commentaires, relu dès qu'il
change ; créé vide au premier démarrage). Sinon `403 ERROR_ADMIN_REQUIRED`.

- `GET /admin/me` → `{ "admin": bool }`.
- Admins (2026-11-25, page Admins du menu) : la liste reste le fichier `admins.txt`, réécrit avec ses commentaires.
  - `GET /admin/admins` → `{ "admins": ["<pseudo>", ...] }` (dans l'ordre du fichier) ;
  - `POST /admin/admins` `{ "player": "<pseudo>" }` → la liste : un pseudo Minecraft (3 à 16 lettres, chiffres, `_`),
    même jamais connecté ; `400 ERROR_ADMIN_NAME_INVALID`, `409 ERROR_ADMIN_ALREADY` ;
  - `DELETE /admin/admins/{name}` → la liste ; `404 ERROR_ADMIN_NOT_FOUND`, `409 ERROR_ADMIN_SELF` (on ne se retire
    pas soi-même : la liste ne peut pas perdre son dernier admin) ; `500 ERROR_ADMIN_FILE` si le fichier est illisible ;
  - après un ajout ou un retrait, le joueur concerné, s'il est connecté, reçoit `AdminChanged` (WebSocket, sans
    données) : son client redemande `/admin/me`, le menu et les commandes d'admin suivent sans reconnexion.
- `GET /admin/players/{name}` → `{ "uuid", "name" }` ; `404 ERROR_PLAYER_NOT_FOUND`.
- Suppression d'un compte (D-45), définitive : `DELETE /account` (le joueur appelant) → `{ "deleted": true }` ;
  `DELETE /admin/players/{name}` (admin) → `{ "deleted": true, "player" }`. Le joueur est déconnecté (combat, échange et
  hub terminés), ses jetons sont refusés, ses données effacées, son historique anonymisé. `404 ERROR_PLAYER_NOT_FOUND`,
  `409 ERROR_ACCOUNT_ADMIN` (le retirer d'abord des admins), `409 ERROR_ACCOUNT_IN_GAME` (Events, partie de trahison en
  cours).
- `POST /admin/battles/stop` `{ "player": "<pseudo>" }` → `{ "stopped": "BATTLE" | "LOBBY", "player" }` : combat
  terminé en match nul (`reason` `ADMIN_STOPPED`) ou lobby annulé ; `404 ERROR_ADMIN_NOTHING_TO_STOP`.
- `POST /admin/reboot` → `202 { "rebooting": true }` : le contexte Spring est fermé puis relancé dans le même
  processus une demi-seconde plus tard.
- Modération du chat des hubs (TODO-31) :
  - `POST /admin/hub/mute` `{ "player": "<pseudo>", "minutes": n }` → `{ "player", "until" }` : muet jusqu'à
    `until` (remplace un silence en cours ; table `hub_chat_mutes`, gardé au redémarrage) ; `400 ERROR_HUB_MUTE_DURATION`
    hors de 1 minute à 365 jours ; le joueur reçoit `HubChatMuted` ;
  - `POST /admin/hub/unmute` `{ "player": "<pseudo>" }` → `{ "player", "was_muted" }` ;
  - `POST /admin/hub/lock` → `{ "locked" }` : bascule le verrou global (seuls les admins écrivent ; en mémoire, levé
    au redémarrage) ; tous les membres des hubs reçoivent `HubChatLock`.
- PC d'un autre joueur : les routes Pokémon habituelles acceptent un admin — `GET /players/{uuid}/pokemon` et
  `.../pc` pour n'importe quel joueur ; `PATCH` / `DELETE` / `clone` agissent au nom du propriétaire du Pokémon ;
  `POST /pokemon?owner={uuid}` crée dans le PC de ce joueur (`403 ERROR_ADMIN_REQUIRED` pour un non-admin).

## Hub Anchors (Phantasmon Network)

Étape N1 de [`specifications/network-cahier-des-charges.md`](../specifications/network-cahier-des-charges.md) (§5.2,
D-28, D-35). Un Anchor mène à un **hub** ; c'est une zone de la taille de ce hub (`size.x` de large, `size.y` de haut,
`size.z` de long vers l'avant de l'Anchor) posée sur un serveur Minecraft : centrée sur le bloc de `origin` en `x` /
`z`, à partir de `origin.y` (arrondi au bloc supérieur) en hauteur, tournée par `yaw`. Le serveur n'est connu que par
son empreinte (D-18). Tout joueur peut en créer **un par hub** ; un Anchor est partagé par tous les joueurs de son
serveur et de sa dimension, jamais visible depuis un autre serveur (D-30) ; deux Anchors ne se chevauchent jamais.

### Objet `HubAnchor`

```json
{
  "uuid": "…",
  "owner_uuid": "…",
  "hub": "global",
  "name": "Place du marché",
  "server_fingerprint": "3f9a…",
  "dimension": "minecraft:overworld",
  "origin": { "x": 120.5, "y": 64.0, "z": -33.5 },
  "yaw": 90,
  "size": { "x": 21, "y": 21, "z": 21 },
  "created_at": "2026-10-07T15:53:52Z"
}
```

`yaw` ∈ `0`, `90`, `180`, `270` : l'orientation envoyée est arrondie au quart de tour le plus proche (les cubes
restent alignés sur la grille des blocs).

### `GET /hub/anchors`

Paramètres obligatoires `server_fingerprint` et `dimension` → liste des Anchors correspondants, triés par nom : ce
que voient les joueurs de ce serveur. Paramètre manquant : `400 ERROR_MALFORMED_REQUEST`.

### `POST /hub/anchors`

```json
{
  "request_uuid": "…",
  "hub": "global",
  "name": "Place du marché",
  "server_fingerprint": "3f9a…",
  "dimension": "minecraft:overworld",
  "origin": { "x": 120.5, "y": 64.0, "z": -33.5 },
  "yaw": 97.3
}
```

`201` + `HubAnchor`. Idempotent (`request_uuid`, comme `POST /pokemon`).

| Statut | `error_code` | Cas |
|---|---|---|
| 400 | `ERROR_VALIDATION_FAILED` | Nom hors format (3 à 32 lettres, chiffres, espaces, `-`, `_`, sans espace au bord), empreinte ou dimension vide ou > 128 caractères, coordonnées absentes ou hors limites du monde, `yaw` absent |
| 404 | `ERROR_HUB_NOT_FOUND` | Aucun hub de ce nom (`details.hub`) |
| 409 | `ERROR_HUB_ANCHOR_QUOTA` | L'appelant a déjà un Anchor dans ce hub (`details.anchor_uuid`, `details.name`, `details.hub`) |
| 409 | `ERROR_HUB_ANCHOR_NAME_TAKEN` | Un Anchor de ce serveur porte déjà ce nom, casse ignorée (`details.name`) |
| 409 | `ERROR_HUB_ANCHOR_OVERLAP` | La zone chevaucherait celle d'un Anchor du même serveur et de la même dimension, quel que soit son hub (`details.anchor_uuid`, `details.name`, `details.hub`) |

### `GET /hub/anchors/mine`

`200` + liste de `HubAnchor` (un par hub au plus, triés par nom), vide si l'appelant n'en a pas.

### `DELETE /hub/anchors/{uuid}`

`204`. Réservé au créateur ou à un admin (D-26) : sinon `403 ERROR_HUB_ANCHOR_FORBIDDEN` ; inconnu :
`404 ERROR_HUB_ANCHOR_NOT_FOUND`. Le créateur peut ensuite en poser un autre.

## Hubs (D-35)

Les hubs sont créés par les admins, chacun avec sa taille et sa construction (D-34) : un dossier
`hub_schematics/hub_<name>/` qui contient au plus un `.schem` (Sponge v1 à v3) ou `.litematic` de la taille du hub.
Un hub sans construction fonctionne (zone seule). Chaque création, suppression ou rechargement est annoncé à tous les
clients connectés (`HubCatalogChanged`, [`websocket-protocol.md`](websocket-protocol.md)).

### `GET /hubs`

```json
[
  { "name": "global", "size": { "x": 21, "y": 21, "z": 21 }, "kind": "NORMAL",
    "schematic": { "name": "phantasmon_default_hub.schem", "format": "SCHEM", "sha256": "9f2c…", "bytes": 540 } },
  { "name": "arene", "size": { "x": 31, "y": 12, "z": 41 }, "kind": "NORMAL", "schematic": null }
]
```

`size` : `x` largeur, `y` hauteur, `z` longueur. `schematic` : `null` sans construction ; `format` `SCHEM` ou
`LITEMATIC` ; le client garde le fichier en cache sous son `sha256`. `kind` (D-41) : `NORMAL`, ou le type d'un add-on,
qui ajoute ses propres champs au même niveau (hub miroir de Phantasmon Events : `"kind": "MIRROR", "mirror": true,
"radius": 50`). Les Anchors (`/hub/anchors`) portent le même `kind` et les mêmes champs ajoutés.

### `GET /hubs/{name}/schematic/file`

`200`, `application/octet-stream` : le fichier tel quel (NBT compressé gzip), avec `ETag` = son SHA-256. Hub inconnu :
`404 ERROR_HUB_NOT_FOUND` ; sans construction : `404 ERROR_HUB_SCHEMATIC_NONE`. Nom insensible à la casse.

### `POST /admin/hubs`

```json
{ "name": "arene", "length": 41, "width": 31, "height": 12 }
```

`201` + le hub (comme dans `GET /hubs`) ; crée aussi le dossier `hub_schematics/hub_arene/`. Le nom est mis en
minuscules. Un corps qu'un type de hub d'add-on reconnaît (D-41) crée un hub de ce type, taillé par lui : avec
Phantasmon Events, `{ "name": "village", "mirror": true, "radius": 50 }` crée un hub miroir (sans le module :
hub ordinaire, donc `ERROR_HUB_INVALID_SIZE`).

| Statut | `error_code` | Cas |
|---|---|---|
| 400 | `ERROR_HUB_INVALID_NAME` | Nom hors format : 2 à 32 minuscules, chiffres ou `_` |
| 400 | `ERROR_HUB_INVALID_SIZE` | Une dimension absente ou hors de 3 à 64 (`details.min`, `details.max`) |
| 403 | `ERROR_ADMIN_REQUIRED` | Appelant non admin |
| 409 | `ERROR_HUB_NAME_TAKEN` | Un hub porte déjà ce nom, casse ignorée |

### `DELETE /admin/hubs/{name}`

`200` + `{ "hub", "anchors_deleted", "archived_as" }` : les Anchors du hub sont supprimés (leurs membres sortent du
hub, `HubLeft` `ANCHOR_DELETED`), le dossier est renommé `hub_<name>.deleted-<aaaaMMjj-HHmmss>` (`archived_as`,
`null` s'il n'existait pas). `403 ERROR_ADMIN_REQUIRED`, `404 ERROR_HUB_NOT_FOUND`.

### `POST /admin/hubs/{name}/reload`

`200` + le hub : le dossier est relu avec les contrôles du démarrage (au plus un fichier, lisible, de la taille du
hub). Refusé : `422 ERROR_HUB_SCHEMATIC_INVALID` (`details.reason`), la construction précédente reste.
`403 ERROR_ADMIN_REQUIRED`, `404 ERROR_HUB_NOT_FOUND`.

### Gestionnaire des hubs (admins)

Routes de l'écran « Gestionnaire des hubs » du client (2026-11-10). Pour tous les joueurs : `GET /hubs/overview`, même
contenu que `GET /admin/hubs` mais seulement les hubs classiques (`kind` `NORMAL` : jamais ceux d'un add-on, comme les
hubs miroirs d'Events) et sans `created_by` / `created_by_name`
(toujours `null`) ; leurs ancres : `GET /hub/anchors/mine`, supprimées par `DELETE /hub/anchors/{uuid}`. Les autres
routes ci-dessous : `403 ERROR_ADMIN_REQUIRED` hors admin.

- `GET /admin/hubs` → tous les hubs, de tous les types, même ceux dont l'add-on n'est pas chargé :
  `[{ "name", "kind", "size": { "x", "y", "z" }, "schematic", "available", "created_at", "created_by",
  "created_by_name", "anchors", "online", ...champs du type }]` (`online` : joueurs dans le hub en ce moment). `available` : `false` pour un hub caché aux joueurs (D-41) ;
  `anchors` : nombre d'ancres qui y mènent, tous serveurs confondus ; `created_by_name` : `null` pour `global`.
- `GET /admin/hubs/{name}/anchors` → `[{ "uuid", "name", "owner_uuid", "owner_name", "server_fingerprint",
  "dimension", "x", "y", "z", "yaw", "role", "created_at" }]`, de la plus ancienne à la plus récente. Une ancre se
  supprime par `DELETE /hub/anchors/{uuid}` (un admin peut supprimer celle de n'importe qui).
- `POST /admin/hubs/{name}/rename` `{ "name": "<nouveau>" }` → le hub ; même règle de nom qu'à la création
  (`400 ERROR_HUB_INVALID_NAME`, `409 ERROR_HUB_NAME_TAKEN`). Le dossier `hub_<ancien>/` devient `hub_<nouveau>/`
  (`409 ERROR_HUB_FOLDER_TAKEN` s'il existe déjà, `500 ERROR_HUB_FOLDER_MOVE` si le déplacement échoue : rien n'est
  changé) ; ancres et membres restent ; `HubCatalogChanged` est diffusé.
- `PUT /admin/hubs/{name}/schematic?file_name=<nom>.schem|.litematic`, corps = le fichier (`application/octet-stream`,
  16 Mio au plus) → le hub. Vérifié comme au démarrage avant tout changement : `400 ERROR_HUB_SCHEMATIC_KIND` (hub d'un
  add-on), `400 ERROR_HUB_SCHEMATIC_NAME` (nom : lettres, chiffres, espace, `_ . ( ) -`, extension `.schem` ou
  `.litematic`), `413 ERROR_HUB_SCHEMATIC_TOO_LARGE`, `422 ERROR_HUB_SCHEMATIC_INVALID` (illisible ou mauvaise taille,
  `details.reason`). Accepté : l'ancien fichier part dans `hub_<nom>/replaced/<date>-<fichier>`, le nouveau prend sa
  place, le hub est relu et `HubCatalogChanged` diffusé.
- `DELETE /admin/hubs/{name}/schematic` → le hub, sans construction (fichier rangé dans `replaced/` de la même façon).

## Récompenses (apparences, TODO-37)

Les apparences des Pokémon se gagnent : un admin les donne, un joueur choisit parmi les siennes.

- `GET /rewards/mine` → `[{ "uuid", "kind", "value", "species", "note", "granted_at" }]` (le joueur appelant).
- `GET /admin/players/{name}/rewards` → `{ "player_uuid", "player_name", "rewards": [...] }` ; admin, `404 ERROR_PLAYER_NOT_FOUND`.
- `POST /admin/players/{name}/rewards` `{ "kind": "FILTER"|"AURA"|"SCALE"|"INTRO"|"AMBIANCE"|"FIELD", "value", "species"?, "note"? }`
  → `201` + la récompense ; `species` absent = toutes les espèces ; `400 ERROR_REWARD_INVALID`, `409 ERROR_REWARD_DUPLICATE`.
  `INTRO` et `AMBIANCE` (2026-11-11) : une intro ou une ambiance de combat réservée, `value` = son identifiant Showtime
  avec espace de noms (`phantasmon_events:gym_leader`), jamais pour une espèce (`species` refusé). Le client du joueur
  la montre alors dans le menu de Showtime et dans le lobby ; le backend ne contrôle pas ce choix.
  `FIELD` (2026-11-18) : un terrain League Reborn que le joueur peut poser dans ses lobbies (champion d'arène),
  `value` = l'id du terrain (`burning`…), refusé s'il est inconnu ou sans add-on qui fournit des terrains ; jamais pour une espèce.
- `DELETE /admin/rewards/{uuid}` → `204` ; `404 ERROR_REWARD_NOT_FOUND`. Les Pokémon qui la portent la gardent.

L'apparence d'un Pokémon est dans son `data.look` (`filter`, `aura`, `scale` 50-200, `sealed`). `POST /pokemon` et
`PATCH /pokemon/{uuid}` la contrôlent : un admin peut tout mettre et sceller ; un joueur ne peut que retirer une partie
ou mettre ce que ses récompenses couvrent pour cette espèce (`403 ERROR_LOOK_NOT_OWNED`), jamais toucher une apparence
scellée (`403 ERROR_LOOK_SEALED`) ; format invalide : `400 ERROR_LOOK_INVALID`. Purement esthétique : les combats ne
la lisent pas.

## Replays de combats (2026-11-29)

Voir `specifications/replays-cahier-des-charges.md`. Un replay se lit par ses entrées : chaque joueur n'accède qu'aux
replays de ses listes (`OWN` : ses combats, `SHARED` : reçus). Chaque liste garde ses 20 entrées non favorites les plus
récentes ; 50 favoris au plus par liste.

- `POST /replays` `{ "battle_uuid", "format"?, "scene"?, "teams", "turns", "duration_ms", "versions"?, "data" }`
  (`data` : base64 du fichier `.phr` gzip, 4 Mio au plus) → `201` + l'entrée de l'appelant. **Hôte seulement**
  (`403 ERROR_BATTLE_NOT_HOST`), combat terminé (`409 ERROR_REPLAY_BATTLE_NOT_OVER`), entre deux joueurs, pas en solo
  ni contre un PNJ (`400 ERROR_REPLAY_NOT_ALLOWED`), une seule fois (`409 ERROR_REPLAY_DUPLICATE`) ;
  `400 ERROR_REPLAY_INVALID` (`details.field`), `413 ERROR_REPLAY_TOO_LARGE`. Crée une entrée `OWN` pour chacun des
  deux joueurs ; joueurs, pseudos, vainqueur et `interrupted` viennent de la session de combat.
- `GET /replays?kind=OWN|SHARED` → `{ "kind", "limit": 20, "favourite_limit": 50, "entries": [...] }`, du plus récent
  au plus ancien. Une entrée : `{ "entry_uuid", "replay_uuid", "kind", "favourite", "title", "seen", "added_at",
  "shared_by_name", "player_a_uuid", "player_a_name", "player_b_uuid", "player_b_name", "winner_uuid", "result_reason",
  "interrupted", "format", "scene", "teams", "turns", "duration_ms", "played_at", "versions", "size_bytes" }`.
- `GET /replays/{replay_uuid}/data` → le fichier (`application/octet-stream`) ; `404 ERROR_REPLAY_NOT_FOUND` s'il n'est
  dans aucune liste de l'appelant.
- `PATCH /replay-entries/{uuid}` `{ "favourite"?, "title"?, "seen"? }` → l'entrée ; `title` vide = aucun, 40 caractères
  au plus ; `409 ERROR_REPLAY_FAVOURITE_LIMIT` ; `404 ERROR_REPLAY_NOT_FOUND` (pas à lui).
- `DELETE /replay-entries/{uuid}` → `204` : retiré de **sa** liste ; le replay est effacé quand plus personne ne l'a.
- `POST /replay-entries/{uuid}/share` `{ "player_name" }` → `{ "recipient_name" }` : une entrée `SHARED` (non vue) chez
  ce joueur, qui reçoit `ReplayShared` s'il est connecté. Un replay reçu peut être partagé à son tour.
  `404 ERROR_REPLAY_PLAYER_UNKNOWN`, `400 ERROR_REPLAY_SHARE_SELF`, `409 ERROR_REPLAY_ALREADY_OWNED`,
  `429 ERROR_REPLAY_SHARE_LIMIT` (20 envois par 24 h).

## Profils d'animation des dresseurs (Cobblemon Battle Showtime E3)

Chaque joueur choisit dans Showtime une animation par moment du combat ; Phantasmon l'envoie ici et lit celles des
dresseurs que le client voit (adversaire, combats regardés, avatars de hub). Moments : `guard`, `send_out`,
`recall`, `attack`, `victory`, `defeat` ; une animation s'appelle `<moment>_<style>` (minuscules, chiffres, `_`, 64
caractères au plus). Le reste est ignoré sans erreur ; un moment absent = l'animation par défaut.

### `POST /trainer-profile`

Corps : `{ "guard": "guard_poised", "send_out": "send_out_spin", ... }`. Remplace le profil de l'appelant.
`200` + le profil retenu.

### `GET /trainer-profiles?players=<uuid>,<uuid>`

`200` + `{ "<uuid>": { "guard": "guard_poised", ... }, ... }` : les joueurs sans profil sont absents. 64 joueurs au
plus : `400 ERROR_TOO_MANY_PLAYERS` (`details.max`).

## Prévu par le CAD, non implémenté

`GET/PUT /players/{uuid}/team`, `POST /pokemon/import-showdown`, `GET /pokemon/{uuid}/export`, et les routes `/admin/*` du CAD (celles d'aujourd'hui sont décrites plus haut).
Raisons : décisions D-09 et D-20 ([`architecture/decisions.md`](../architecture/decisions.md)).

## Phantasmon Events

Les routes du module Phantasmon Events (D-41 : dresseurs PNJ, tournois, hubs miroirs, copie du serveur dédié),
chargé depuis le dossier `addons/` du backend, sont décrites dans [`Phantasmon-Events/Documentation/backend-reference.md`](../../../Phantasmon-Events/Documentation/backend-reference.md).
Le combat contre un PNJ reste un message du cœur (`BattleNpcStart`, [websocket-protocol.md](websocket-protocol.md)).
