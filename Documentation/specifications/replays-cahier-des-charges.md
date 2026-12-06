# Replays de combats : cahier des charges

> **Dossier miroir** : identique dans `Phantasmon-Backend/Documentation/specifications/` et
> `Phantasmon-Client/Documentation/specifications/`.
>
> **Statut** : décisions validées le 2026-11-29 (toutes les propositions retenues, section 9). R1 (enregistrement et
> stockage) codé et vérifié en jeu le 2026-11-29 ; R2 (menu Replays, touche K) validé en jeu le 2026-11-30 ;
> R3 (lecteur de base) validé en jeu le 2026-11-30 ; R4 (contrôles, terrain aplani, équipes Battle Extras, barre au style du PC) validé en jeu le 2026-11-30 ; R5 (finitions) validé en jeu le 2026-12-01. Fonctionnalité terminée.
>
> **Note d'implémentation (2026-12-06)** : la touche K est supprimée ; le menu Replays s'ouvre par l'onglet
> **Replays** du menu Phantasmon (touche H), Échap y ramène, H ou la croix ferment tout.

## 1. Ce que veut le joueur

- Chaque combat Ghost joué est **enregistré** et **identifié**. Chaque joueur du combat en reçoit une copie, dont il
  est le **propriétaire**.
- Un **menu Replays**, ouvert par une **nouvelle touche** qui le referme aussi quand on la presse de nouveau.
- Deux catégories : **Mes replays** et **Partagés avec moi**. Elles sont triées du plus récent au plus ancien.
- Chaque carte de la liste montre :
  - la date ;
  - les deux adversaires, avec leur nom et leur tête de skin ;
  - le format, s'il y en avait un ;
  - le résultat (victoire, défaite ou égalité).
- **20 replays au plus** par catégorie. Un nouveau replay efface le plus ancien qui n'est pas en **favori**. Un favori
  est gardé tant que le joueur ne le retire pas lui-même.
- **Partage**, sur le modèle d'un mail : un bouton demande le pseudo d'un joueur, puis le replay arrive dans la
  catégorie « Partagés avec moi » de ce joueur.
- Un clic sur une carte la **sélectionne**. Le détail montre :
  - les deux équipes ;
  - la durée et le nombre de tours ;
  - l'image du terrain ou de la scène ;
  - un bouton **Lancer le replay**, animé.
- **Lecture** : deux faux dresseurs, avec le skin des vrais joueurs, rejouent le combat dans le monde, coup par coup.
  - Vitesse ×1, ×2 ou ×5.
  - Boutons précédent, pause et suivant.
  - En bas de l'écran, une barre de progression qui indique « Tour 40 / 100 ».

## 2. Ce qui existe déjà et sert de base

Un replay est exactement ce que voit un spectateur, mais rejoué plus tard. Tout le circuit spectateur existe déjà
(D-31) :

| Brique | Rôle aujourd'hui | Rôle pour les replays |
|---|---|---|
| `PokemonBattleSpectatorMixin` → `GhostBattles.onSpectatorUpdate` | L'hôte capte le flux public du combat que produit le moteur de Cobblemon. Il le relaie aux spectateurs seulement s'il y en a. | Ce même flux est **enregistré**, toujours. |
| `GhostBattles.spectatorCatchUp` | Donne l'état complet du combat à un instant donné, vu d'un spectateur : un `BattleInitializePacket` sans côté allié, puis le chat. | **Point de reprise** pris au début de chaque tour, pour revenir en arrière ou sauter un tour. |
| `LiveBattleController.onSpectatorPacket` | Rejoue chaque paquet dans l'interface de Cobblemon (en mode spectateur), dans `BattleVisuals` et dans Showtime. | Le lecteur de replay rejoue les paquets enregistrés par **le même chemin**. |
| `BattleVisuals.joinInProgress` | Pose les Pokémon déjà sortis quand un spectateur arrive en cours de combat. | Sert pour un saut de tour. |
| `HubAvatarEntity` / `HubAvatars` | Faux joueur côté client seulement, avec son skin récupéré chez Mojang. | Sert pour les **deux faux dresseurs**. |
| `LobbyPreviews` | Images des terrains, stadiums et ambiances. | Image de la carte du replay. |

Conséquences :

- **La cinématique Showtime est rejouée telle quelle** : caméra, attaques, intro et ambiance, puisque ce sont les mêmes
  paquets que pour un spectateur.
- Seules les informations **publiques** sont enregistrées : aucun PV exact, aucun objet ni talent caché qui n'a pas été
  révélé. Un replay partagé ne trahit donc pas l'équipe d'un joueur.

## 3. Enregistrement (client hôte)

- Une nouvelle classe `ReplayRecorder`, côté client, du côté de l'hôte seulement, puisque c'est lui qui fait tourner le
  moteur.
- **Début** : un point de reprise, c'est-à-dire l'état du combat vu d'un spectateur, ainsi que les métadonnées :
  - les joueurs, avec leur uuid et leur nom ;
  - le format ;
  - l'ambiance, le terrain ou le stadium du lobby ;
  - un résumé des deux équipes pour l'affichage (espèce, forme, shiny, objet, niveau, Téra).
- **Pendant le combat** : chaque paquet du flux spectateur, horodaté en millisecondes depuis le début. Cela inclut
  `phantasmon:action_effect` et les changements de forme.
- **À chaque nouveau tour**, détecté sur le fil du moteur quand `battle.turn` change :
  - un marqueur de tour ;
  - un nouveau point de reprise.
- **Avant chaque action** (attaque, changement, objet), un marqueur d'action. C'est ce qui permet de rejouer « coup
  par coup ».
- **Fin** : le vainqueur, la durée et le nombre de tours. Le fichier est compressé en gzip puis **envoyé au backend**
  par une requête REST, pas par la WebSocket, qui n'est pas faite pour quelques centaines de Ko.
- **Si l'envoi échoue**, le fichier attend dans `phantasmon/replays/pending/` et part à la prochaine connexion.

**Format du fichier** (`.phr`, version 1) :

- un en-tête JSON : métadonnées, version de Cobblemon, de Phantasmon et de Showtime ;
- puis des **trames** de la forme `[t_ms, kind, data]`, où `kind` vaut `packet`, `turn`, `action`, `checkpoint` ou
  `end`.

**Taille estimée** : quelques dizaines à quelques centaines de Ko par combat une fois compressé, points de reprise
compris. Mesurée le 2026-12-01 dans les journaux du serveur : 2,2 Ko pour 5 tours, soit environ 450 octets par
tour (25 Ko pour un long combat de 50 tours). Les plafonds restent : 4 Mo par replay, 20 récents et 50 favoris par
catégorie.

**Combat abandonné** (déconnexion, forfait) : il est enregistré jusqu'à l'abandon et marqué « interrompu ».

## 4. Stockage (backend)

Une migration Flyway (V28) crée deux tables, à reporter dans `reference/database-schema.md`.

**`battle_replays`** : le combat, stocké **une seule fois**, quel que soit le nombre de joueurs qui l'ont.

| Colonne | Contenu |
|---|---|
| `uuid` | identifiant du replay |
| `battle_session_uuid` | le combat d'origine (nul pour les combats sans session, voir les décisions) |
| `player_a`, `player_a_name`, `player_b`, `player_b_name` | les adversaires |
| `winner_uuid` | nul en cas d'égalité ou d'interruption |
| `format`, `scene` | l'identifiant du format et `<ambiance>\|<terrain>` : l'ambiance du lobby et le terrain League Reborn, `none` pour rien |
| `teams` | JSONB : le résumé d'affichage des deux équipes |
| `turns`, `duration_ms`, `played_at` | |
| `versions` | JSONB : les versions des mods au moment de l'enregistrement |
| `data` | bytea : le fichier `.phr` compressé |
| `size_bytes` | |

**`replay_entries`** : la copie d'un joueur, c'est-à-dire ce qui apparaît dans sa liste.

| Colonne | Contenu |
|---|---|
| `id` | |
| `replay_uuid` | clé étrangère vers `battle_replays`, effacement en cascade |
| `owner_uuid` | |
| `kind` | `OWN` ou `SHARED` |
| `shared_by_uuid`, `shared_by_name` | pour `SHARED` |
| `favourite` | booléen |
| `title` | nom personnalisé, facultatif |
| `seen` | pour le badge « nouveau » sur un replay reçu |
| `added_at` | |

**Règles :**

- Après chaque ajout pour un joueur et une catégorie, les entrées non favorites au-delà de la 20e sont effacées, de la
  plus ancienne à la plus récente.
- Un replay qui n'a plus aucune entrée est effacé lui aussi. Partager ne duplique donc jamais les données.
- Seul quelqu'un qui possède une entrée peut télécharger les données d'un replay.
- **Upload** : le backend vérifie que l'envoyeur est bien **l'hôte** de cette `battle_session` et que le combat est
  terminé. C'est la même confiance que pour le résultat du combat (D-05). Il crée ensuite une entrée `OWN` pour chacun
  des deux joueurs.

**API** (à détailler dans `reference/rest-api.md` et `websocket-protocol.md`) :

| Appel | Rôle |
|---|---|
| `POST /replays` | l'hôte envoie le fichier, en multipart avec `battle_uuid` |
| `GET /replays?kind=OWN\|SHARED` | la liste, avec les métadonnées et sans les données |
| `GET /replays/{uuid}/data` | le fichier, mis en cache côté client dans `phantasmon/replays/cache/` |
| `PATCH /replay-entries/{id}` | `favourite` ou `title` |
| `DELETE /replay-entries/{id}` | retire le replay de **ma** liste seulement |
| `POST /replay-entries/{id}/share` `{ "player_name" }` | partage avec ce joueur |
| WS `ReplayShared` | prévient le destinataire s'il est en ligne (message dans le chat et badge) |

Nouvelles erreurs : `ERROR_REPLAY_NOT_FOUND`, `ERROR_REPLAY_PLAYER_UNKNOWN` (pseudo jamais vu par Phantasmon),
`ERROR_REPLAY_SHARE_LIMIT`.

## 5. Menu Replays (canvas 1600×900, même design system que le PC)

- **Touche** : nouvelle touche, configurable, qui ouvre et referme le menu. Le même menu est aussi accessible depuis le
  menu Phantasmon (H).
- **À gauche** : deux onglets, « Mes replays » et « Partagés avec moi » (avec un badge du nombre de replays non vus).
  Un compteur « 12 / 20 » indique la place restante.
- **Liste** : une carte par replay, avec :
  - la date (« aujourd'hui 14:32 » ou « 27 nov. ») ;
  - la tête du skin de chaque joueur, avec son nom et un « VS » entre les deux ;
  - une pastille pour le format ;
  - une couronne sur le vainqueur ;
  - une étoile de favori, cliquable directement ;
  - pour un replay reçu, « de <pseudo> ».
- **Détail** (à droite, une fois la carte sélectionnée) :
  - l'image de la scène (terrain, stadium ou ambiance, avec un dégradé si elle manque) ;
  - les deux équipes en modèles 3D, comme les lignes d'équipe du PC ;
  - la durée et le nombre de tours ;
  - les boutons **Lancer** (reflet qui balaye et lueur qui pulse), **Partager**, **Favori**, **Renommer** et
    **Supprimer** (avec confirmation).
- **Partager** : une fenêtre avec un champ pour le pseudo. Elle propose les pseudos connus (joueurs croisés, amis du
  Hub), puis affiche « Envoyé à X ✔ » ou l'erreur.
- **Replay d'une ancienne version** : si les versions de Cobblemon ou de Showtime diffèrent, un avertissement s'affiche
  (« enregistré avec une autre version, l'affichage peut différer »). Le replay se lance quand même.

## 6. Lecteur

- **Où** : sur place, autour du joueur, comme un combat regardé en spectateur.
- **Les faux dresseurs** : ce sont deux `HubAvatarEntity`, placés face à face devant lui avec le skin des deux joueurs.
  `BattleVisuals` les utilise comme dresseurs, ce qui lui donne le lancer de Poké Ball et l'animation de rappel.
- **L'ambiance** : celle du combat (terrain, stadium) est reconstruite par Showtime, et la musique de combat est jouée.
- **L'interface** : celle de Cobblemon en mode spectateur, avec la barre du replay par-dessus, en bas de l'écran.
- **Barre de lecture** :
  - `⏮` / `⏯` / `⏭` ;
  - vitesse `×1` / `×2` / `×5` ;
  - « Tour 40 / 100 » sur une barre graduée par tour, sur laquelle on peut cliquer pour aller à un tour ;
  - `Quitter` (Échap).
  - La barre s'efface après quelques secondes sans bouger la souris et revient au moindre mouvement.
- **Précédent et suivant** : ils avancent d'**une action** (une attaque ou un changement) à l'intérieur du tour.
  - **Revenir en arrière** : le lecteur recharge le point de reprise du tour, avec `joinInProgress` et les Pokémon déjà
    posés, puis avance **sans animation** jusqu'à l'action voulue.
  - Un appui long, ou un clic sur la barre, saute directement d'un tour à l'autre.
- **Vitesse** : à ×2 et ×5, les pauses entre les paquets sont raccourcies. Le temps de réflexion des joueurs est
  toujours ramené à une seconde au plus, même à ×1. Les effets de Showtime sont accélérés grâce à un **facteur de
  vitesse ajouté à l'API publique de Showtime**. C'est un ajout, compatible avec l'existant, donc une version mineure.
- **Restrictions** :
  - Le lecteur est interdit pendant un combat, un lobby ou en spectateur.
  - Il se ferme proprement si une invitation à combattre est acceptée.
  - Rien n'est envoyé au serveur Minecraft : tout reste local.

## 7. Ce que j'ajoute à la demande

- **Le résultat sur la carte**, avec une couronne sur le vainqueur.
- **Nom personnalisé** d'un replay (« Finale contre X »).
- **Badge « nouveau »** et message dans le chat quand quelqu'un te partage un replay.
- **Avance action par action** dans un tour, et pas seulement tour par tour.
- **Clic sur la barre** pour aller directement à un tour.
- **Barre qui se cache toute seule** pour regarder le combat sans rien devant.
- **Envoi différé** : un replay dont l'envoi a échoué part à la connexion suivante, rien ne se perd.
- **Avertissement de version** pour les replays anciens.
- **Les informations cachées restent cachées** : on ne partage que ce qu'un spectateur aurait vu.

## 8. Jalons

1. **R1, enregistrement et stockage** :
   - `ReplayRecorder` ;
   - le format `.phr` ;
   - la migration V28 ;
   - l'upload ;
   - la liste et le téléchargement (sans menu, testés par les tests du backend).
   - **Codé le 2026-11-29** : `replay/ReplayFile`, `ReplayRecorder`, `ReplayClient` (client) ; `replay/` et V28 (backend).
2. **R2, menu Replays** : touche, liste, détail, favoris, renommage, suppression, partage, badge.
3. **R3, lecteur de base** : lecture à ×1 avec les faux dresseurs, l'ambiance et la barre de tours.
4. **R4, contrôles** : pause, précédent et suivant par action, saut de tour, vitesses ×2 et ×5 (avec le facteur de
   vitesse de Showtime).
5. **R5, finitions** : animations, avertissement de version, envoi différé, mesure de la taille réelle.
   - **Codé le 2026-11-30, validé en jeu le 2026-12-01** :
     - la barre se range après 3 s sans mouvement de la souris (glisse vers le bas), reste en pause et à la fin ;
     - Échap quitte le replay ;
     - musique de victoire à la fin (de défaite pour le joueur qui a perdu), musique de combat en revenant en arrière ;
     - le compteur de tour de Battle Extras suit les sauts ;
     - « Autre version » dans le détail si Cobblemon ou Showtime diffèrent (majeure.mineure : chaque build change le
       dernier chiffre) ;
     - la taille de chaque replay dans le détail, pour mesurer les vrais combats.
   - Déjà là depuis R1-R2 : l'envoi différé (`replays/pending/`, retenté à la connexion, 7 jours au plus) et
     l'animation du bouton Lancer (reflet qui balaye).
   - Taille mesurée le 2026-12-01 (section 4) : les plafonds actuels suffisent largement.

## 9. Décisions

À cocher. Ma proposition est en premier.

- [x] **Touche par défaut** : `K` (libre dans le modpack ; à vérifier en jeu) — ou une autre :
- [x] **Combats enregistrés** : les combats Ghost entre joueurs seulement — ou aussi les combats contre une IA ou un PNJ
  d'Events et de la Ligue Reborn (une seule entrée, pour le joueur).
- [x] **Plafond des favoris** : 50 par catégorie — ou pas de plafond.
- [x] **Re-partage** : un replay reçu peut être partagé de nouveau — ou non.
- [x] **Limite de partage** : 20 envois par jour et par joueur, contre le spam — ou aucune.
- [x] **Spectateurs** : un spectateur ne reçoit pas le replay (il peut se le faire partager) — ou il le reçoit aussi.
- [x] **Précédent / suivant** : par action, avec un appui long pour passer au tour — ou par tour seulement.
