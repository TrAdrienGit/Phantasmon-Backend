# Catalogue des codes d'erreur

> Vérifié contre le code le 2026-10-03 (backend : `ApiException` et messages WebSocket ; client :
> `network/BackendErrorMessages.java`). Ajouter toute nouvelle erreur ici **et** sa traduction côté client
> (`BackendErrorMessages` + `lang/fr_fr.json` + `lang/en_us.json`).

## Format

```json
{ "error_code": "ERROR_LEGALITY_EV_TOTAL_EXCEEDED", "details": { "total": 528, "max": 510 } }
```

- REST : corps de la réponse, avec le statut HTTP indiqué.
- WebSocket : `data` du message `Error` (avec `details`), `TradeSessionError` ou `BattleSessionError` (sans `details`).
- Le client n'affiche **jamais** le code brut : il le traduit. Un code sans traduction tombe sur
  `phantasmon.error.unknown`.

Canaux : **REST**, **WS** (`Error`), **WS-T** (`TradeSessionError` ou `reason` de `TradeSessionCancelled`),
**WS-B** (`BattleSessionError`).

## Format de la requête

| Code | Statut | Canal | Signification | Clé de traduction client |
|---|---|---|---|---|
| `ERROR_VALIDATION_FAILED` | 400 | REST | Champ obligatoire manquant, vide ou hors bornes (`details.fields`, en snake_case) — DEBT-2 | `phantasmon.error.validation_failed` |
| `ERROR_MALFORMED_REQUEST` | 400 | REST | Corps JSON illisible, UUID de chemin invalide, paramètre de requête manquant (`details.parameter`) — DEBT-2 | `phantasmon.error.malformed_request` |

## Authentification

| Code | Statut | Canal | Signification | Clé de traduction client |
|---|---|---|---|---|
| `ERROR_AUTH_MOJANG_VERIFICATION_FAILED` | 401 | REST | Mojang ne confirme pas la session | `phantasmon.auth.error.mojang_verification_failed` |
| `ERROR_AUTH_UUID_MISMATCH` | 401 | REST | UUID annoncé ≠ UUID vérifié par Mojang | `phantasmon.auth.error.uuid_mismatch` |
| `ERROR_AUTH_INVALID_CHALLENGE` | 401 | REST | `server_id` qui n'est pas un défi émis par `POST /auth/challenge`, expiré ou déjà utilisé (SEC-1) | `phantasmon.auth.error.invalid_challenge` |
| `ERROR_AUTH_TOO_MANY_CHALLENGES` | 429 | REST | Plus de 10 000 défis en attente | `phantasmon.auth.error.too_many_challenges` |
| `ERROR_AUTH_INVALID_REFRESH_TOKEN` | 401 | REST | Refresh token invalide, expiré ou joueur inconnu | `phantasmon.auth.error.invalid_refresh_token` |

## Propriété et existence

| Code | Statut | Canal | Signification | Clé de traduction client |
|---|---|---|---|---|
| `ERROR_OWNERSHIP_MISMATCH` | 403 | REST, WS, WS-T | La ressource appartient à un autre joueur | `phantasmon.error.ownership_mismatch` |
| `ERROR_POKEMON_NOT_FOUND` | 404 | REST, WS, WS-T | Pokémon inexistant | `phantasmon.pokemon.error.not_found` |
| `ERROR_TRADE_NOT_FOUND` | 404 | REST | Échange inexistant | `phantasmon.trade.error.not_found` |
| `ERROR_BATTLE_NOT_FOUND` | 404 | REST | Session de combat inexistante | — |

## Pokémon et légalité

| Code | Statut | Canal | Signification | Clé de traduction client |
|---|---|---|---|---|
| `ERROR_LEGALITY_IV_OUT_OF_RANGE` | 422 | REST | Un IV hors de [0, 31] | `phantasmon.pokemon.error.legality_iv` |
| `ERROR_LEGALITY_EV_OUT_OF_RANGE` | 422 | REST | Un EV hors de [0, 252] | `phantasmon.pokemon.error.legality_ev` |
| `ERROR_LEGALITY_EV_TOTAL_EXCEEDED` | 422 | REST | Total des EV > 510 (`details.total`, `details.max`) | `phantasmon.pokemon.error.legality_ev_total` |
| `ERROR_LEGALITY_NICKNAME_TOO_LONG` | 422 | REST | Surnom > 20 caractères (SEC-5) | `phantasmon.pokemon.error.nickname_too_long` |
| `ERROR_LEGALITY_INVALID_DATA` | 422 | REST | `ivs` / `evs` / `nickname` mal typés (`details.field`, SEC-9) | `phantasmon.pokemon.error.invalid_data` |
| `ERROR_POKEMON_DATA_TOO_LARGE` | 422 | REST | `data` > 16 Kio sérialisé (`details.max_bytes`, SEC-5) | `phantasmon.pokemon.error.data_too_large` |
| `ERROR_IDEMPOTENCY_KEY_REUSED` | 409 | REST | `request_uuid` déjà utilisé par un autre joueur ou sur une autre route (SEC-7) | `phantasmon.error.request_reused` |
| `ERROR_POKEMON_SLOT_OCCUPIED` | 409 | REST | Emplacement demandé déjà pris (création) ou conflit d'index résiduel | `phantasmon.pokemon.error.slot_occupied` |
| `ERROR_POKEMON_PC_FULL` | 409 | REST | Plus aucune case libre (480/480) | `phantasmon.pokemon.error.pc_full` |
| `ERROR_POKEMON_INCOMPLETE_BOX_DESTINATION` | 422 | REST | Un seul de `box_id` / `box_slot` fourni | `phantasmon.pokemon.error.incomplete_box_destination` |
| `ERROR_POKEMON_IN_PENDING_TRADE` | 409 | REST | Suppression d'un Pokémon engagé dans un échange `PENDING` | `phantasmon.pokemon.error.in_pending_trade` |
| `ERROR_POKEMON_NOT_IN_TEAM` | — | WS | `SendOutGhost` sur un Pokémon du PC | `phantasmon.ghost.error.not_in_team` |
| `ERROR_GHOST_IN_BATTLE` | — | WS | `SendOutGhost` pendant un combat Ghost | `phantasmon.ghost.error.in_battle` |

## Échanges

| Code | Statut | Canal | Signification | Clé de traduction client |
|---|---|---|---|---|
| `ERROR_TRADE_SELF` | 409 | REST, WS-T | Échange avec soi-même | `phantasmon.trade.error.self` |
| `ERROR_TRADE_INVALID_RECIPIENT_POKEMON` | 409 | REST | Le Pokémon demandé n'appartient pas au destinataire | `phantasmon.trade.error.invalid_recipient_pokemon` |
| `ERROR_TRADE_INVALID_STATE` | 409 | REST | L'échange n'est plus `PENDING` | `phantasmon.trade.error.invalid_state` |
| `ERROR_TRADE_OWNERSHIP_CHANGED` | 409 | REST, WS-T | Un Pokémon a changé de propriétaire entre-temps | `phantasmon.trade.error.ownership_changed` |
| `ERROR_TRADE_PARTNER_UNAVAILABLE` | — | WS-T | La cible n'est pas connectée au WebSocket | `phantasmon.trade.error.partner_unavailable` |
| `ERROR_TRADE_PARTNER_BUSY` | — | WS-T | La cible est déjà dans un échange | `phantasmon.trade.error.partner_busy` |
| `ERROR_TRADE_ALREADY_IN_SESSION` | — | WS-T | L'appelant est déjà dans un échange | `phantasmon.trade.error.already_in_session` |
| `ERROR_TRADE_INVITE_NOT_FOUND` | — | WS-T | Invitation inconnue, destinée à un autre ou expirée (60 s) | `phantasmon.trade.error.invite_not_found` |
| `ERROR_TRADE_NOT_IN_SESSION` | — | WS-T | Action d'échange hors session | `phantasmon.trade.error.not_in_session` |
| `ERROR_TRADE_OFFER_NOT_IN_TEAM` | 409 | WS-T | L'offre n'est pas dans l'équipe active | `phantasmon.trade.error.offer_not_in_team` |
| `ERROR_TRADE_OFFERS_INCOMPLETE` | — | WS-T | « Prêt » alors qu'une offre manque | `phantasmon.trade.error.offers_incomplete` |
| `ERROR_UNKNOWN` | — | WS-T | Échec inattendu de l'exécution finale (`reason` de `TradeSessionCancelled`) | `phantasmon.error.unknown` |

## Combats

| Code | Statut | Canal | Signification | Clé de traduction client |
|---|---|---|---|---|
| `ERROR_BATTLE_SELF` | — | WS-B | Combat contre soi-même | `phantasmon.battle.error.self` |
| `ERROR_BATTLE_INVALID_RESULT` | — | WS-B | Vainqueur hors participants | `phantasmon.battle.error.invalid_result` |
| `ERROR_BATTLE_ALREADY_IN_BATTLE` | — | WS-B | L'appelant est déjà en combat | `phantasmon.battle.error.already_in_battle` |
| `ERROR_BATTLE_PARTNER_UNAVAILABLE` | — | WS-B | La cible n'est pas connectée au WebSocket | `phantasmon.battle.error.partner_unavailable` |
| `ERROR_BATTLE_PARTNER_BUSY` | — | WS-B | La cible est déjà en combat | `phantasmon.battle.error.partner_busy` |
| `ERROR_BATTLE_INVITE_NOT_FOUND` | — | WS-B | Invitation inconnue ou expirée (60 s) | `phantasmon.battle.error.invite_not_found` |
| `ERROR_BATTLE_EMPTY_TEAM` | — | WS-B | Se déclarer prêt (lobby) sans aucun Pokémon dans l'équipe choisie | `phantasmon.battle.error.empty_team` |
| `ERROR_BATTLE_LOBBY_LOCKED` | — | WS-B | Changer d'équipe ou de lead dans le lobby en étant prêt | `phantasmon.battle.error.lobby_locked` |
| `ERROR_ADMIN_REQUIRED` | 403 | REST | Requête d'administration par un non-admin | `phantasmon.admin.error.required` |
| `ERROR_PLAYER_NOT_FOUND` | 404 | REST | Aucun joueur Phantasmon de ce pseudo (admin) | `phantasmon.admin.error.player_not_found` |
| `ERROR_ADMIN_NOTHING_TO_STOP` | 404 | REST | Le joueur n'est ni en combat ni dans un lobby | `phantasmon.admin.error.nothing_to_stop` |
| `ERROR_ADMIN_NAME_INVALID` | 400 | REST | `POST /admin/admins` : pas un pseudo Minecraft (3 à 16 lettres, chiffres ou `_`) | `phantasmon.admin.error.name_invalid` |
| `ERROR_ADMIN_ALREADY` | 409 | REST | `POST /admin/admins` : ce pseudo est déjà admin | `phantasmon.admin.error.already` |
| `ERROR_ADMIN_NOT_FOUND` | 404 | REST | `DELETE /admin/admins/{name}` : ce pseudo n'est pas admin | `phantasmon.admin.error.not_found` |
| `ERROR_ADMIN_SELF` | 409 | REST | Un admin ne peut pas se retirer lui-même de la liste | `phantasmon.admin.error.self` |
| `ERROR_ACCOUNT_ADMIN` | 409 | REST | Suppression du compte d'un joueur encore dans la liste des admins | `phantasmon.account.error.admin` |
| `ERROR_ACCOUNT_IN_GAME` | 409 | REST | Suppression du compte d'un joueur dans une partie de trahison en cours (Events) | `phantasmon.account.error.in_game` |
| `ERROR_ADMIN_FILE` | 500 | REST | Fichier des admins illisible ou impossible à écrire | `phantasmon.admin.error.file` |
| `ERROR_BATTLE_TEAM_NOT_ALLOWED` | — | WS-B | « Prêt » alors que son équipe enfreint le format choisi | `phantasmon.battle.error.team_not_allowed` |
| `ERROR_BATTLE_UNKNOWN_FORMAT` | — / 400 | WS-B, REST | Format de combat inconnu (lobby, ou `format_id` de `POST /battles/validate`) | `phantasmon.battle.error.unknown_format` |
| `ERROR_BATTLE_FORMAT_LOCKED` | — | WS-B | Changer le format d'un lobby de tournoi ou de dresseur PNJ, où il est imposé | `phantasmon.battle.error.format_locked` |
| `ERROR_BATTLE_FIELD_LOCKED` | — | WS-B | Changer le terrain d'un lobby où il est imposé (tournoi, ou terrain fixé) | `phantasmon.battle.error.field_locked` |
| `ERROR_BATTLE_FIELD_NOT_ALLOWED` | — | WS-B | Poser un terrain que le joueur n'a pas le droit d'utiliser | `phantasmon.battle.error.field_not_allowed` |
| `ERROR_BATTLE_TOURNAMENT_PAIRED` | — | WS-B | Inviter quelqu'un d'autre que son adversaire de tournoi appairé | `phantasmon.battle.error.tournament_paired` |
| `ERROR_BATTLE_PARTNER_IN_TOURNAMENT` | — | WS-B | Inviter un joueur appairé à un autre adversaire de tournoi | `phantasmon.battle.error.partner_in_tournament` |
| `ERROR_BATTLE_LOBBY_NOT_FOUND` | — | WS-B | Action de lobby hors lobby ou mauvais `lobby_uuid` | `phantasmon.battle.error.lobby_not_found` |
| `ERROR_BATTLE_INVALID_PARTY` | — | WS-B | Copie d'équipe Cobblemon refusée : `team` inconnu, 0 ou plus de 6 membres, champ manquant ou trop long, IV/EV illégaux, UUID en double | `phantasmon.battle.error.invalid_party` |
| `ERROR_BATTLE_NOT_IN_BATTLE` | — | WS-B | Action hors combat ou mauvais `battle_uuid` (ignoré silencieusement par le client) | `phantasmon.battle.error.not_battling` |
| `ERROR_BATTLE_NOT_HOST` | — | WS-B | `BattlePacket` / `BattleResult` envoyé par l'invité | `phantasmon.battle.error.not_host` |
| `ERROR_BATTLE_NOT_GUEST` | — | WS-B | `BattleChoice` envoyé par l'hôte | `phantasmon.battle.error.not_guest` |
| `ERROR_BATTLE_SPECTATE_NOT_BATTLING` | — | WS-B | `BattleSpectate` sur un joueur qui n'est pas en combat Ghost | `phantasmon.battle.error.spectate_not_battling` |

Les codes marqués « — » côté client concernent des routes REST que le client actuel n'appelle pas.

## Hub (Phantasmon Network)

| Code | Statut | Canal | Signification | Clé de traduction client |
|---|---|---|---|---|
| `ERROR_HUB_ANCHOR_QUOTA` | 409 | REST | Le joueur a déjà un Anchor dans ce hub (un par hub, D-35) | `phantasmon.hub.error.anchor_quota` |
| `ERROR_HUB_ANCHOR_OVERLAP` | 409 | REST | La zone chevaucherait celle d'un autre Anchor du serveur et de la dimension (D-35) | `phantasmon.hub.error.anchor_overlap` |
| `ERROR_HUB_ANCHOR_NAME_TAKEN` | 409 | REST | Nom déjà utilisé sur ce serveur (casse ignorée) | `phantasmon.hub.error.anchor_name_taken` |
| `ERROR_HUB_ANCHOR_NOT_FOUND` | 404 | REST, WS | Anchor inconnu | `phantasmon.hub.error.anchor_not_found` |
| `ERROR_HUB_ANCHOR_FORBIDDEN` | 403 | REST | Suppression par un autre que le créateur ou un admin | `phantasmon.hub.error.anchor_forbidden` |
| `ERROR_HUB_ANCHOR_WRONG_SERVER` | — | WS | `HubJoin` sans présence, ou par un Anchor d'un autre serveur ou d'une autre dimension (D-30) | `phantasmon.hub.error.anchor_wrong_server` |
| `ERROR_HUB_ANCHOR_ROLE` | 400 | REST | Rôle d'Anchor autre que `NORMAL` demandé pour un hub classique (D-35) | `phantasmon.hub.error.anchor_role` |
| `ERROR_HUB_FULL` | — | WS | Ce hub compte déjà `details.capacity` joueurs (50 par hub ; `details.hub`) | `phantasmon.hub.error.full` |
| `ERROR_HUB_NOT_JOINED` | — | WS | `HubMove` / `HubChat` / `HubVoiceState` hors du Hub | `phantasmon.hub.error.not_joined` |
| `ERROR_HUB_OUT_OF_BOUNDS` | — | WS | `HubMove` hors de la zone du hub (\|x\| > largeur / 2, \|z\| > longueur / 2) ou `y_offset` hors de 0 à la hauteur (`details.half_size_x`, `half_size_z`, `height`) | `phantasmon.hub.error.out_of_bounds` |
| `ERROR_HUB_CHAT_TOO_LONG` | — | WS | Message du chat du Hub de plus de 256 caractères | `phantasmon.hub.error.chat_too_long` |
| `ERROR_HUB_CHAT_RATE_LIMITED` | — | WS | Plus d'un message du chat du Hub par seconde | `phantasmon.hub.error.chat_rate_limited` |
| `ERROR_HUB_CHAT_MUTED` | — | WS | Joueur rendu muet par un admin dans le chat des hubs (`details.until`) | `phantasmon.hub.error.chat_muted` |
| `ERROR_HUB_CHAT_LOCKED` | — | WS | Chat des hubs verrouillé par un admin (seuls les admins écrivent) | `phantasmon.hub.error.chat_locked` |
| `ERROR_NPC_NOT_FOUND` | 404 | REST, WS | Dresseur PNJ inconnu, ou son événement est fermé (joueur) | `phantasmon.battle.error.npc_not_found` |
| `ERROR_NPC_EMPTY_TEAM` | — | WS | `BattleNpcStart` : ce PNJ n'a pas encore d'équipe | `phantasmon.battle.error.npc_empty_team` |
| `ERROR_NPC_BUSY` | — | WS | `BattleNpcStart` : ce PNJ est déjà en combat avec quelqu'un (un combat à la fois) | `phantasmon.battle.error.npc_busy` |
| `ERROR_HUB_KIND_UNAVAILABLE` | 409 | REST | `POST /hub/anchors` dans un hub d'un type dont l'add-on n'est pas chargé (D-41 ; hub miroir sans Phantasmon Events), ou `HubJoin` vers un tel hub | `phantasmon.hub.error.kind_unavailable` |
| `ERROR_HUB_MUTE_DURATION` | 400 | REST | `POST /admin/hub/mute` : durée hors de 1 minute à 365 jours (`details.max_minutes`) | `phantasmon.admin.hub.bad_duration` |
| `ERROR_HUB_NOT_FOUND` | 404 | REST | Aucun hub de ce nom (`details.hub`) | `phantasmon.hub.error.not_found` |
| `ERROR_TOO_MANY_PLAYERS` | 400 | REST | `GET /trainer-profiles` : plus de 64 joueurs demandés (`details.max`) | — (jamais montré : Phantasmon demande par petits groupes) |
| `ERROR_HUB_NAME_TAKEN` | 409 | REST | Admin : un hub porte déjà ce nom | `phantasmon.hub.error.name_taken` |
| `ERROR_HUB_INVALID_NAME` | 400 | REST | Admin : nom de hub hors format (2 à 32 minuscules, chiffres, `_`) | `phantasmon.hub.error.invalid_name` |
| `ERROR_HUB_INVALID_SIZE` | 400 | REST | Admin : dimension absente ou hors de 3 à 64 | `phantasmon.hub.error.invalid_size` |
| `ERROR_HUB_SCHEMATIC_INVALID` | 422 | REST | Admin, rechargement : dossier refusé (plusieurs fichiers, illisible, mauvaise taille ; `details.reason`), l'ancienne construction reste | `phantasmon.hub.error.schematic_invalid` (le client affiche `details.reason`) |
| `ERROR_HUB_SCHEMATIC_NONE` | 404 | REST | Fichier demandé pour un hub sans construction | `phantasmon.hub.error.schematic_none` |
| `ERROR_LOOK_NOT_OWNED` | 403 | REST | Apparence (`data.look`) que le joueur n'a pas gagnée pour cette espèce, ou `sealed` posé par un non-admin (TODO-37) | `phantasmon.look.error.not_owned` |
| `ERROR_LOOK_SEALED` | 403 | REST | Apparence scellée par un admin : un joueur ne peut plus la changer | `phantasmon.look.error.sealed` |
| `ERROR_LOOK_INVALID` | 400 | REST | `data.look` mal formé (clé inconnue, identifiant invalide, taille hors de 50-200) | `phantasmon.look.error.invalid` |
| `ERROR_REWARD_INVALID` | 400 | REST | Récompense mal formée (`details.field` : `kind`, `value`, `species`) | `phantasmon.rewards.error.invalid` |
| `ERROR_REWARD_DUPLICATE` | 409 | REST | Le joueur a déjà cette récompense (même type, même valeur, même espèce) | `phantasmon.rewards.error.duplicate` |
| `ERROR_REWARD_NOT_FOUND` | 404 | REST | Récompense inconnue (déjà retirée) | `phantasmon.rewards.error.not_found` |
| `ERROR_REPLAY_NOT_FOUND` | 404 | REST | Replay ou entrée absent des listes de l'appelant | `phantasmon.replay.error.not_found` |
| `ERROR_REPLAY_INVALID` | 400 | REST | Replay ou modification mal formé (`details.field`) | `phantasmon.replay.error.invalid` |
| `ERROR_REPLAY_TOO_LARGE` | 413 | REST | Enregistrement de plus de 4 Mio (`details.max_bytes`) | — (envoi automatique, journalisé) |
| `ERROR_REPLAY_BATTLE_NOT_FOUND` | 404 | REST | `POST /replays` : combat inconnu | — (envoi automatique, journalisé) |
| `ERROR_REPLAY_BATTLE_NOT_OVER` | 409 | REST | `POST /replays` : le combat n'est pas fini | — (le client réessaie plus tard) |
| `ERROR_REPLAY_NOT_ALLOWED` | 400 | REST | `POST /replays` : combat solo ou contre un PNJ, pas enregistré | — (envoi automatique, journalisé) |
| `ERROR_REPLAY_DUPLICATE` | 409 | REST | `POST /replays` : ce combat a déjà son replay | — (le client oublie son envoi en attente) |
| `ERROR_REPLAY_PLAYER_UNKNOWN` | 404 | REST | Partage : aucun joueur Phantasmon de ce pseudo | `phantasmon.replay.error.player_unknown` |
| `ERROR_REPLAY_SHARE_SELF` | 400 | REST | Partage avec soi-même | `phantasmon.replay.error.share_self` |
| `ERROR_REPLAY_ALREADY_OWNED` | 409 | REST | Ce joueur a déjà ce replay (`details.name`) | `phantasmon.replay.error.already_owned` |
| `ERROR_REPLAY_SHARE_LIMIT` | 429 | REST | Plus de 20 partages en 24 h (`details.limit`) | `phantasmon.replay.error.share_limit` |
| `ERROR_REPLAY_FAVOURITE_LIMIT` | 409 | REST | Déjà 50 favoris dans cette liste (`details.limit`) | `phantasmon.replay.error.favourite_limit` |
| `ERROR_HUB_SCHEMATIC_KIND` | 400 | REST | Schematic envoyé à un hub d'add-on (seuls les hubs classiques en reçoivent) | `phantasmon.hub.error.schematic_kind` |
| `ERROR_HUB_SCHEMATIC_NAME` | 400 | REST | Nom de fichier refusé (caractères, extension `.schem` / `.litematic`) | `phantasmon.hub.error.schematic_name` |
| `ERROR_HUB_SCHEMATIC_TOO_LARGE` | 413 | REST | Schematic vide ou de plus de 16 Mio | `phantasmon.hub.error.schematic_too_large` |
| `ERROR_HUB_FOLDER_TAKEN` | 409 | REST | Renommage : un dossier `hub_<nouveau nom>/` existe déjà sur le backend | `phantasmon.hub.error.folder_taken` |
| `ERROR_HUB_FOLDER_MOVE` | 500 | REST | Renommage : le dossier du hub n'a pas pu être déplacé (rien n'est changé) | `phantasmon.hub.error.folder_move` |

## Protocole WebSocket

| Code | Canal | Signification |
|---|---|---|
| `ERROR_WS_MALFORMED_MESSAGE` | WS | JSON illisible, enveloppe invalide ou champ attendu manquant (dont `server_fingerprint` / `dimension` absents, vides ou > 128 caractères, SEC-4) |
| `ERROR_WS_RATE_LIMITED` | WS | Plus de 40 messages par seconde en continu (rafales jusqu'à 200) : messages ignorés, une erreur par série (SEC-5) |
| `ERROR_WS_UNKNOWN_MESSAGE_TYPE` | WS | `type` inconnu (`details.type`) |

## Erreurs propres au client

Messages affichés par le client sans code backend (extraits) : `phantasmon.error.not_authenticated` (commande
utilisée avant connexion), `phantasmon.error.network` (backend injoignable), `phantasmon.auth.network_error`,
`phantasmon.pokemon.import.parse_error` (texte Showdown illisible), `phantasmon.ghost.error.no_team_lead`
(emplacement 1 vide), `phantasmon.battle.error.engine` (moteur de combat non démarré).
