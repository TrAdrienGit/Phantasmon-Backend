# Journal des décisions d'architecture

> **Document miroir** : identique dans `Phantasmon-Backend/Documentation/architecture/` et
> `Phantasmon-Client/Documentation/architecture/`. Toute modification doit être reportée dans les deux.

Ce journal recense les décisions qui **précisent, complètent ou s'écartent** du cahier des charges
([`specifications/`](../specifications/README.md)). Chaque entrée suit le même format : contexte, décision,
conséquences. Une décision n'est jamais supprimée : si elle est remplacée, son statut passe à « Remplacée par D-xx ».

Pour ajouter une décision : prendre le numéro suivant, dater, et mettre à jour l'index ci-dessous.

## Index

| N° | Décision | Statut | Date |
|---|---|---|---|
| D-01 | Aucun mod serveur : architecture « pair-à-pair via backend » | Acceptée | 2026-09-23 |
| D-02 | Légalité vérifiée par le backend limitée aux IV/EV | Acceptée | 2026-09-26 |
| D-03 | Une seule équipe active par joueur, sans équipes nommées | Acceptée | 2026-09-26 |
| D-04 | PC et équipe exclusifs, déplacement-ou-échange uniforme, boîtes 6×5 | Acceptée | 2026-09-27 |
| D-05 | Combat : le client hôte exécute la pile de combat de Cobblemon | Acceptée | 2026-10-03 |
| D-06 | Échange en direct par WebSocket, en plus de l'échange REST asynchrone | Acceptée | 2026-10-02 |
| D-07 | Historique des échanges sans clé étrangère vers `pokemon` (V7) | Acceptée | 2026-10-02 |
| D-08 | `POST /battles` : équipe adverse dérivée côté serveur | Caduque (route retirée, SEC-3) | 2026-09-26 |
| D-09 | Pas d'endpoints `team`, `import-showdown`, `export` côté backend | Acceptée | 2026-09-26 |
| D-10 | Seul un Pokémon de l'équipe peut sortir ; `sendout` = emplacement 1 | Acceptée | 2026-09-29 |
| D-11 | Le mouvement du Ghost suit `PositionUpdate` et est lissé côté client | Acceptée | 2026-10-03 |
| D-12 | Accès au PC par touche et commande, pas par un bloc | Remplacée par D-43 | 2026-09-27 |
| D-13 | Interfaces graphiques dessinées sur un canevas maison 1600×900 | Acceptée | 2026-10-02 |
| D-14 | Correspondance Showdown → Cobblemon par normalisation algorithmique | Acceptée | 2026-09-26 |
| D-15 | Mixins autorisés, en échec explicite au démarrage | Acceptée | 2026-10-03 |
| D-16 | Pas de révocation des refresh tokens en V1 | Acceptée | 2026-09-25 |
| D-17 | Spring Boot 4.1 au lieu de 3.x | Acceptée | 2026-09-23 |
| D-18 | Empreinte de serveur = SHA-256 de l'adresse ; surcharge de test | Acceptée | 2026-09-29 |
| D-19 | `PATCH /pokemon` remplace `data` en entier | Acceptée | 2026-09-26 |
| D-20 | Fonctions d'administration et limitation de débit reportées | Acceptée, débit WebSocket ajouté (SEC-5) | 2026-09-26 |
| D-21 | Positions des joueurs visibles par tout leur groupe : limite assumée | Acceptée | 2026-10-04 |
| D-22 | Ghost contre Pokémon normal = copie de l'équipe Cobblemon d'un joueur | Acceptée | 2026-10-04 |
| D-23 | Lobby de combat (aperçu d'équipe, lead caché) avant chaque combat en direct | Acceptée | 2026-10-04 |
| D-24 | Échanges et combats uniquement par la roue, PC uniquement par sa touche | Acceptée ; accès au PC remplacé par D-43 | 2026-10-05 |
| D-25 | Formats de combat : règles de Pokémon Showdown, vérifiées par le backend | Acceptée | 2026-10-06 |
| D-26 | Rôle administrateur : fichier de pseudos, commandes client, contrôles côté backend | Acceptée | 2026-10-06 |
| D-27 | Phantasmon Network développé sur `dev` | Acceptée | 2026-10-07 |
| D-28 | Hub Anchors créables par tout joueur | Acceptée | 2026-10-07 |
| D-29 | Entrée dans le Global Hub sur consentement explicite | Acceptée | 2026-10-07 |
| D-30 | Hub Anchors partagés au sein d'un serveur, jamais entre serveurs | Acceptée | 2026-10-07 |
| D-31 | Spectateurs d'un combat Ghost | Acceptée | 2026-10-07 |
| D-32 | Combat solo d'un admin contre un miroir de son équipe | Acceptée | 2026-10-07 |
| D-33 | Terrain d'un combat Ghost visible par les joueurs alentour | Acceptée | 2026-10-07 |
| D-34 | Construction du Global Hub par un schematic en blocs client | Acceptée | 2026-10-08 |
| D-35 | Plusieurs hubs créés par les admins, chacun espace séparé | Acceptée | 2026-10-08 |
| D-36 | Vocal dans les hubs par Simple Voice Chat, dépendance facultative | Acceptée | 2026-10-09 |
| D-37 | Mise en scène des combats sortie dans le mod Cobblemon Battle Showtime | Acceptée | 2026-10-29 |
| D-38 | Hubs miroirs : terrain d'un serveur copié dans un monde solo (Phantasmon Events) | Acceptée | 2026-10-29 |
| D-39 | Le moins de commandes possible, toutes sous `/phantasmon` | Acceptée | 2026-10-30 |
| D-40 | Cobblemon Spectacle devient Cobblemon Battle Showtime | Acceptée | 2026-11-05 |
| D-41 | Phantasmon Events, add-on facultatif : module chargé par le backend Phantasmon | Acceptée | 2026-11-10 |
| D-42 | Nouvelles Méga-Évolutions (Légendes Z-A / Champions) par le moteur Phantasmon seul | Acceptée | 2026-11-26 |
| D-43 | Le PC Phantasmon s'ouvre depuis le PC de Cobblemon | Acceptée, à valider en jeu | 2026-12-06 |
| D-44 | Backend de la communauté proposé sur le serveur Cobblemon Academy | Acceptée, validée en jeu | 2026-12-10 |
| D-45 | Suppression de compte et politique de confidentialité | Acceptée, validée en jeu | 2026-12-10 |
| D-46 | Annonce des nouvelles versions, lues sur GitHub | Acceptée, validée en jeu | 2026-12-10 |

---

## D-01 — Aucun mod serveur : architecture « pair-à-pair via backend »

- **Contexte** : la Partie 1 du CAD décrivait un « Ghost Server Addon » installé sur le serveur Minecraft.
- **Décision** : aucun code Phantasmon sur le serveur Minecraft. Chaque client parle directement au backend
  (REST + WebSocket), qui est la seule autorité. Validée dans la Partie 2 du CAD.
- **Conséquences** : les Ghost sont des entités locales à chaque client ; le regroupement des joueurs se fait
  par empreinte de serveur (D-18) ; le combat doit être exécuté par un client (D-05). Les schémas d'architecture
  de la Partie 1 (§2, §27, §41, §42, §46, §49, §53) sont obsolètes.

## D-02 — Légalité vérifiée par le backend limitée aux IV/EV

- **Contexte** : la Partie 3 §B demande aussi la cohérence attaques/talent avec l'espèce. Le backend n'a aucune
  donnée Cobblemon (principe de non-duplication).
- **Décision** : `PokemonLegalityService` vérifie IV ∈ [0, 31], EV ∈ [0, 252] et total EV ≤ 510. La cohérence
  avec l'espèce est assurée côté client par l'éditeur : seuls les talents de l'espèce, les objets de combat
  (tag `#cobblemon:held/is_held_item`) et des attaques distinctes sont proposés.
- **Conséquences** : un client modifié peut enregistrer une combinaison incohérente. Le moteur Cobblemon la
  joue telle quelle en combat. Accepté pour la V1 (le système n'est pas classé).

## D-03 — Une seule équipe active par joueur, sans équipes nommées

- **Contexte** : la Partie 1 §15 évoque « plusieurs équipes » ; la Partie 2, l'OpenAPI et le schéma ne modélisent
  qu'une équipe active.
- **Décision** : l'équipe est portée par `pokemon.team_slot` (1 à 6). Pas de table `teams`.
- **Conséquences** : des équipes multiples nommées nécessiteraient une nouvelle table et une migration. Point à
  reconfirmer si le besoin réapparaît.

## D-04 — PC et équipe exclusifs, déplacement-ou-échange uniforme, boîtes 6×5

- **Contexte** : la première version permettait à un Pokémon d'être à la fois dans le PC et dans l'équipe.
- **Décision** : un Pokémon a **soit** `box_id`/`box_slot`, **soit** `team_slot`. `PATCH /pokemon/{uuid}` avec
  une destination (`team_slot` ou `box_id`+`box_slot`) déplace le Pokémon ; si la destination est occupée, les
  deux Pokémon **échangent** leur place, quelle que soit la combinaison (PC↔PC, PC↔équipe, équipe↔équipe).
  Boîtes réduites de 6×6 à **6×5** (30 cases, 480 au total), migration `V6`.
- **Conséquences** : l'échange respecte l'index unique en libérant d'abord l'ancienne place (flush), puis en
  occupant la nouvelle. L'écran PC et ses glisser-déposer n'ont besoin d'aucune logique serveur supplémentaire.

## D-05 — Combat : le client hôte exécute la pile de combat de Cobblemon

- **Contexte** : sans mod serveur, le moteur de combat Cobblemon (serveur) ne peut pas être utilisé normalement
  (CAD Partie 2 §9).
- **Décision** : l'un des deux clients (l'**hôte**) fait tourner la pile serveur de Cobblemon elle-même
  (`PokemonBattle`, Showdown via GraalJS, interpréteur) sur un thread dédié. L'interface affichée est celle de
  Cobblemon. Le backend relaie les paquets Cobblemon encodés (`BattlePacket`) et les choix de l'invité
  (`BattleChoice`), désigne l'hôte en **alternance** entre deux mêmes joueurs (`battle_sessions.host_uuid`, V8),
  et enregistre le résultat. Chrono optionnel de 90 s, activable une fois par l'un ou l'autre joueur.
- **Écart avec le CAD** : une déconnexion termine le combat en `ABORTED` sans vainqueur (le CAD parle de « match
  nul ») ; les messages `BattleAction`/`BattleState` prévus sont remplacés par le relais de paquets.
- **Conséquences** : un client hôte modifié peut fausser un résultat (limitation assumée, Partie 2 §9.2). Le
  client a besoin de Mixins pour intercepter les choix et les animations (D-15).

## D-06 — Échange en direct par WebSocket, en plus de l'échange REST asynchrone

- **Contexte** : l'échange par commandes (UUID du joueur + deux UUID de Pokémon) a été jugé « très pénible » au
  premier test à deux comptes (2026-09-29).
- **Décision** : ajout d'un échange en direct (écran dédié). Négociation en mémoire (`LiveTradeService`), seule
  l'exécution finale est transactionnelle. Seuls les Pokémon de l'**équipe active** sont échangeables, et chacun
  prend **l'emplacement d'équipe** de celui qu'il remplace. Tout changement d'offre remet « prêt » à faux pour les
  deux. L'échange REST asynchrone (CAD Partie 3 §D) reste disponible.
- **Conséquences** : chaque échange en direct crée une ligne `trades` `COMPLETED` (historique commun aux deux modes).

## D-07 — Historique des échanges sans clé étrangère vers `pokemon` (V7)

- **Contexte** : les FK `trades.offered_pokemon`/`requested_pokemon → pokemon` (`ON DELETE RESTRICT`)
  empêchaient de supprimer tout Pokémon ayant déjà été échangé (erreur 500).
- **Décision** : migration `V7` qui retire ces deux FK et indexe les colonnes. La seule protection utile (ne pas
  supprimer un Pokémon engagé dans un échange `PENDING`) est appliquée par le code :
  `ERROR_POKEMON_IN_PENDING_TRADE` (409).
- **Conséquences** : les lignes terminées sont un historique, comme `battle_sessions.team_a`/`team_b`.

## D-08 — `POST /battles` : équipe adverse dérivée côté serveur

- **Contexte** : la requête ne contient qu'une équipe, mais `battle_sessions` exige `team_a` et `team_b`.
- **Décision** : `team` est toujours l'équipe de l'appelant (propriété revérifiée). L'équipe adverse est lue en
  base (Pokémon de l'adversaire avec `team_slot` non nul). La session démarre `ACTIVE`.
- **Conséquences** : aucun joueur ne peut imposer l'équipe de l'autre. Cet endpoint REST n'est pas utilisé par le
  combat en direct (D-05), qui crée sa propre ligne `battle_sessions`.
- **Caduque (2026-10-04)** : `POST /battles` et `POST /battles/{uuid}/result` ont été retirés (audit de sécurité,
  SEC-3) : ils permettaient d'ouvrir un combat sans l'accord de l'adversaire et de déclarer le vainqueur depuis
  n'importe quel participant.

## D-09 — Pas d'endpoints `team`, `import-showdown`, `export` côté backend

- **Décision** :
  - `GET/PUT /players/{uuid}/team` : inutile, le client filtre `team_slot` dans `GET /players/{uuid}/pokemon` et
    déplace par `PATCH`.
  - `POST /pokemon/import-showdown` : l'analyse du format Showdown et la conversion des identifiants se font côté
    client (qui a les données Cobblemon), puis `POST /pokemon` classique.
  - `GET /pokemon/{uuid}/export` : remplacé par un export **côté client** (2026-10-03, TODO-11) : le client a déjà
    les Pokémon et les noms anglais de Cobblemon (que le backend n'a pas) ; voir `architecture/showdown-import.md`
    (dépôt Client).
- **Conséquences** : l'OpenAPI ne décrit que l'existant ; les éléments manquants sont suivis dans `project/status.md`.

## D-10 — Seul un Pokémon de l'équipe peut sortir ; `sendout` = emplacement 1

- **Décision** : `SendOutGhost` refuse un Pokémon du PC (`ERROR_POKEMON_NOT_IN_TEAM`). Côté client,
  `/phantasmon sendout` et la touche **O** basculent sortie/rappel du Pokémon en **emplacement 1** de l'équipe
  (plus d'UUID à saisir).

## D-11 — Le mouvement du Ghost suit `PositionUpdate` et est lissé côté client

- **Décision** : pas de message « déplacement de Ghost » dédié. La position du propriétaire (envoyée chaque
  seconde) déclenche `GhostEntityMove`. Chaque client fait suivre le Ghost en douceur, à partir de l'entité
  joueur locale quand elle est chargée (sans latence), sinon de la dernière position reçue. Après 5 s
  d'immobilité du propriétaire, le Ghost se promène dans un rayon de 10 blocs. Le Ghost ne pousse pas et n'est
  pas poussé (`noPhysics`).
- **Conséquences** : aucune autorité serveur sur la position (CAD Partie 3 §G). Deux clients peuvent voir le
  Ghost à des positions légèrement différentes.

## D-12 — Accès au PC par touche et commande, pas par un bloc

- **Contexte** : CAD Partie 1 §13 privilégie un bloc PC dans le monde, avec repli sur une touche.
- **Décision** : repli retenu, car un bloc nécessiterait du contenu serveur (D-01). Touche **P** ou `/phantasmon pc`.
- **Statut** : remplacée par D-43 (2026-12-06) : le PC Phantasmon s'ouvre depuis le PC de Cobblemon (bloc PC de
  Cobblemon, bouton ⇄) ; la touche reste, sans touche par défaut.

## D-13 — Interfaces graphiques dessinées sur un canevas maison 1600×900

- **Décision** : PC, éditeur et échange héritent de `PhantasmonCanvasScreen` : mise en page dans l'espace
  1600×900 px de la maquette, mise à l'échelle unique (80 % de la fenêtre), textures générées depuis le CSS de
  la maquette, aucun widget vanilla. Couleurs de type : palette officielle des jeux actuels.
- **Conséquences** : rendu fidèle à la maquette et cohérent entre écrans ; champs de saisie et listes déroulantes
  réimplémentés à la main.

## D-14 — Correspondance Showdown → Cobblemon par normalisation algorithmique

- **Contexte** : CAD Partie 4, phase 6 : « la table de correspondance se construit à cette phase ».
- **Décision** : pas de table figée. Espèces, formes et attaques : minuscules sans séparateurs (`Body Slam` →
  `bodyslam`) ; talents et objets : minuscules avec `_` (`Assault Vest` → `assault_vest`) ; courte liste
  d'exceptions pour les espèces à tiret (Ho-Oh, Porygon-Z, Nidoran-M/F, Jangmo-o…). Règles vérifiées sur les
  fichiers de données de Cobblemon.

## D-15 — Mixins autorisés, en échec explicite au démarrage

- **Décision** : 9 Mixins côté client (interception des choix de combat, exécution de Showdown sans serveur,
  animations d'attaque, roue d'interaction, nom des Ghost toujours affiché, Ghost jamais pris pour des Pokémon sauvages). `defaultRequire = 1` : si une cible change après une mise à jour de
  Cobblemon ou de Minecraft, le jeu refuse de démarrer avec une erreur Mixin explicite, plutôt que de se
  comporter faussement en silence.
- **Conséquences** : chaque mise à jour de Cobblemon impose de revalider la liste des Mixins
  (`Phantasmon-Client/Documentation/architecture/mixins.md`).

## D-16 — Pas de révocation des refresh tokens en V1

- **Décision** : `POST /auth/refresh` émet un nouveau couple de jetons, mais l'ancien refresh token reste valide
  jusqu'à son expiration (7 jours). Une vraie révocation demanderait un stockage côté backend.

## D-17 — Spring Boot 4.1 au lieu de 3.x

- **Contexte** : le CAD indiquait Spring Boot 3.x ; le projet a été généré en 4.1.1.
- **Conséquences connues** : certaines auto-configurations sont dans des modules séparés à déclarer
  explicitement (`spring-boot-flyway`, `spring-boot-restclient`, `spring-boot-webmvc-test`). Sans eux, la
  fonctionnalité est **silencieusement** inactive. Jackson 3 : `ObjectMapper` est dans `tools.jackson.databind`.

## D-18 — Empreinte de serveur = SHA-256 de l'adresse ; surcharge de test

- **Décision** : `server_fingerprint` = SHA-256 de l'adresse saisie pour rejoindre le serveur, ou
  `"singleplayer"` pour un monde local.
- **Conséquences** : lors d'un test « Ouvrir au LAN », l'hôte (`singleplayer`) et l'invité (hash) ne sont pas
  regroupés. Commande de test `/phantasmon debug fingerprint <valeur>` (devenue `/phantasmon admin debug fingerprint`, D-26 ; persistée dans
  `config/phantasmon-fingerprint-override.txt`) ; à retirer quand un vrai serveur dédié sera utilisé. Derrière un
  proxy (Velocity/BungeeCord), deux serveurs partageant la même adresse seraient fusionnés (limite CAD Partie 2 §4).

## D-19 — `PATCH /pokemon` remplace `data` en entier

- **Décision** : si `data` est fourni, il **remplace** tout le JSONB (pas de fusion champ par champ). L'éditeur
  client renvoie donc le `data` complet en conservant les clés qu'il ne gère pas.

## D-20 — Fonctions d'administration et limitation de débit reportées

- **Décision** : les routes `/admin/*`, le rôle admin dans le JWT (CAD Partie 2 §13/§16) et la limitation de débit
  par joueur ne sont pas implémentés. La conversion Ghost → Pokémon réel reste une procédure manuelle d'OP avec les
  commandes de Cobblemon (CAD Partie 3 §A.2), sans code.
- **Mise à jour (2026-10-04, SEC-5)** : une limite de débit existe désormais sur le WebSocket (40 messages par
  seconde et par connexion, rafales jusqu'à 200, `ERROR_WS_RATE_LIMITED`). Rien côté REST, pas de rôle admin.

## D-21 — Positions des joueurs visibles par tout leur groupe : limite assumée

- **Contexte** : audit de sécurité, SEC-6. L'empreinte d'un serveur est le SHA-256 de son adresse (D-18),
  calculable par n'importe qui. Un joueur authentifié peut donc rejoindre le groupe d'un serveur sans y être
  connecté et recevoir chaque seconde la position des joueurs qui ont un Ghost sorti (`GhostEntitySpawn` /
  `GhostEntityMove`).
- **Options écartées** : n'envoyer la position qu'aux membres qui se déclarent proches (les positions viennent des
  clients, donc contournable) ; arrondir les positions (Ghost moins bien placé).
- **Décision** : limite **assumée et documentée** (LIM-9). Phantasmon vise des serveurs entre joueurs de
  confiance ; un joueur qui ne veut pas être localisable ne sort pas de Ghost.
- **Conséquences** : à revoir avant toute ouverture à des serveurs publics.

## D-22 — Ghost contre Pokémon normal = copie de l'équipe Cobblemon d'un joueur

- **Contexte** : la Partie 1 §31 souhaite des combats Ghost ↔ Pokémon normal ; la Partie 3 §A (prioritaire) exclut tout
  combat contre un Pokémon sauvage réel et garde le système Ghost fermé. Sans mod serveur, un vrai Pokémon (entité et
  combats côté serveur) ne peut pas entrer dans un combat Ghost.
- **Options écartées** : Ghost contre Pokémon sauvage réel (impossible sans mod serveur, exclu par la Partie 3) ;
  entraînement solo seul.
- **Décision** : en combat en direct, chaque joueur choisit ses Ghost **ou une copie** de sa vraie équipe
  Cobblemon, lue sur son client. Le combat se joue sur des copies jetables : aucune XP, aucun dégât gardé, rien n'est
  écrit côté serveur — la Partie 3 reste respectée. Même protocole, même moteur, même hôte.
- **Conséquences** : la copie est validée comme un Ghost (bornes, légalité) mais vient du client : un client modifié
  pourrait annoncer une équipe qu'il n'a pas (LIM-10, dans la lignée de LIM-1).

## D-23 — Lobby de combat (aperçu d'équipe, lead caché) avant chaque combat en direct

- **Contexte** : demande du 2026-10-04, reprise du « Team Preview » de Showdown. Jusque-là, accepter une
  invitation lançait le combat aussitôt, avec l'équipe choisie dans le chat.
- **Décision** : une invitation acceptée ouvre un lobby (même direction artistique que l'écran d'échange). Chaque
  joueur voit son équipe complète et seulement le **modèle et le nom** des Pokémon adverses (ni niveau, ni objet, ni
  capacités, ni IV/EV — filtrés par le backend, pas par l'écran), choisit Ghost ou équipe Cobblemon, choisit son lead
  (jamais transmis à l'adversaire) et se déclare prêt. Règles choisies par Claude et annoncées : changer
  d'équipe retire le « prêt » de l'adversaire ; être prêt verrouille équipe et lead ; le timer du lobby (150 s)
  donne le premier Pokémon comme lead à qui n'est pas prêt, puis active d'office le chrono de combat (90 s). Les
  Ghost sont rappelés dès l'ouverture du lobby.
- **Conséquences** : nouveaux messages `BattleLobby*` ; `BattleSessionStarted` part quand les deux sont prêts, équipes
  réordonnées lead en premier. L'animation de lancement et la musique viendront plus tard.

## D-24 — Échanges et combats uniquement par la roue, PC uniquement par sa touche

- **Contexte** : TODO-22, demande du 2026-10-05 : se libérer des touches et commandes en double.
- **Décision** : plus aucune commande ni touche pour ouvrir le PC, inviter à un échange ou à un combat, ni de
  commande `sendout` / `recall` (touche H et overlay Ghost à la place). Échanges et
  combats démarrent depuis la roue d'interaction de Cobblemon ; le PC s'ouvre avec sa touche (P). Les commandes
  `trade join|decline` et `battle join|decline|timer` restent, uniquement pour les boutons cliquables du chat
  (choix retenu). L'échange asynchrone par commandes est retiré du client ; l'API REST reste.
- **Conséquences** : touches G et B supprimées ; il faut être assez près de l'autre joueur pour ouvrir la roue sur lui.

## D-25 — Formats de combat : règles de Pokémon Showdown, vérifiées par le backend

- **Contexte** : TODO-24 (étude `research/smogon-regulations.md` côté client). Pas d'API Smogon ; Pokémon Showdown
  publie ses formats, tiers et données en JavaScript public (licence MIT).
- **Décision** : dans le lobby, les deux joueurs choisissent ensemble un format parmi 20 : « Libre » (défaut,
  sans règle) puis 8 formats National Dex et 11 formats Gen 9 en simple (OU, Ubers, UU, RU, NU, PU, ZU, LC, Monotype,
  1v1, Anything Goes). Le backend télécharge les données de Showdown à chaque démarrage (mise à jour journalisée,
  copie en cache, copie de secours livrée), résout les règles comme Showdown et vérifie les équipes ; les Pokémon qui
  enfreignent le format sont entourés en rouge et « Prêt » est refusé. Les règles que le moteur applique lui-même
  (Sleep Clause Mod, Terastal Clause…) et le niveau du format (100, 5 en LC ; choix de Claude, faute de
  tranché) sont transmis à l'hôte. En 1v1, seul le lead combat.
- **Limites** : sous-ensemble du validateur de Showdown — les movesets ne sont pas revérifiés contre les learnsets,
  les bannissements combinés (« A + B ») sont ignorés.

## D-26 — Rôle administrateur : fichier de pseudos, commandes client, contrôles côté backend

- **Contexte** : TODO-25 (D-20 avait reporté les fonctions d'administration).
- **Décision** : comme les ops d'un serveur Minecraft, un fichier `admins.txt` à côté du backend, un pseudo
  par ligne. Pas de touche, seulement des commandes `/phantasmon admin` : ouvrir et manipuler le PC d'un joueur comme
  le sien, arrêter le combat ou le lobby d'un joueur (match nul), redémarrer le backend, plus les commandes de
  ping et de débogage déplacées ici.
- **Mise en œuvre** : le backend décide (pseudo de dernière connexion ; fichier relu dès qu'il change) et vérifie
  chaque requête ; le client ne fait que montrer les commandes (`GET /admin/me`). Les modifications d'un admin
  passent par les règles normales du service, au nom du propriétaire. Redémarrage dans le même processus (le backend
  est lancé à la main, sans superviseur pour le relancer).
- **Conséquence** : un pseudo est réattribuable après un changement de nom Mojang ; tenir le fichier à jour.

## D-27 — Phantasmon Network développé sur `dev`

- **Contexte** : le Core est déclaré terminé (2026-10-07) ; seul du polish UI / VFX / SFX / animations continue.
  La note de recherche `Phantasmon_Evolution_InterServeurs.md` prévoyait un « fork » pour expérimenter Network sans
  déstabiliser le Core.
- **Décision** : ni nouveaux dépôts, ni branche dédiée ; Network est développé directement sur `dev`, dans
  `Phantasmon-Client` et `Phantasmon-Backend`, en même temps que le polish du Core.
- **Conséquences** : pas de fusion ni de report entre branches. Network arrive sur `dev` par étapes ; tant
  qu'aucun Anchor n'existe, il ne change rien au comportement du Core, donc aucun interrupteur n'est prévu. Chaque
  étape doit laisser `dev` compilable et ses tests verts. Cahier des charges :
  [`specifications/network-cahier-des-charges.md`](../specifications/network-cahier-des-charges.md).

## D-28 — Hub Anchors créables par tout joueur

- **Contexte** : sans mod serveur, rien ne permet de vérifier qu'un joueur a le droit de poser un point d'accès au
  Global Hub sur un serveur donné.
- **Décision** : tout joueur authentifié peut créer un Anchor, sans rôle particulier, mais **un seul**.
- **Garde-fous** : un Anchor par joueur, nom unique par serveur, suppression par le créateur ou par un admin
  (D-26), entrée dans le Hub uniquement sur consentement (D-29).
- **Limite assumée** : le backend ne peut pas vérifier que le créateur se trouvait réellement sur ce serveur à cette
  position.

## D-29 — Entrée dans le Global Hub sur consentement explicite

- **Contexte** : conséquence de D-28 ; un Anchor posé par un inconnu ne doit pas suffire à diffuser la présence des
  joueurs qui le traversent.
- **Décision (proposée par Claude, retenue dans le cahier des charges Network)** : entrer dans un Anchor affiche une
  invitation ; le joueur rejoint le Hub seulement s'il accepte, ou s'il a activé l'acceptation automatique pour cet
  Anchor.
- **Conséquence** : aucune position n'est transmise au Hub sans action du joueur ; le Hub ne transmet que des
  coordonnées relatives à l'Anchor, jamais l'adresse du serveur.

## D-30 — Hub Anchors partagés au sein d'un serveur, jamais entre serveurs

- **Contexte** : précision du 2026-10-07 après le premier test des avatars. Exemple : quatre joueurs, deux
  serveurs ; J1 et J2 sur S1, J3 et J4 sur S2. Chacun pose son Anchor (J1 pose A1 sur S1, etc.).
- **Décision** :
  - J2 voit l'Anchor de J1 et peut l'utiliser pour entrer dans le Hub : **un serveur partage ses Anchors entre ses
    joueurs** ;
  - J3 et J4 ne voient pas A1 : **deux serveurs ne se partagent jamais leurs Anchors** ; de même, l'Anchor créé par
    J4 sur S2 sert à J3 et J4 ;
  - chaque joueur ne pose qu'un Anchor (D-28).
- **Ce que cela corrige** : la première version (N2) n'envoyait jamais l'avatar d'un joueur aux membres de même
  empreinte et même dimension, en supposant qu'ils se voyaient déjà pour de vrai. Au test du 2026-10-07, les deux
  comptes partageaient l'empreinte `testsession` : aucun avatar. Or deux joueurs d'un même serveur peuvent être dans
  le Hub par deux Anchors différents, loin l'un de l'autre. Une première correction, le même jour, avait rendu les
  Anchors strictement personnels (migration `V12`) : c'était un contresens, annulé par `V13`.
- **Mise en œuvre** :
  - backend : `GET /hub/anchors?server_fingerprint=…&dimension=…` liste les Anchors du serveur ; `HubJoin
    { anchor_uuid }` accepte n'importe quel Anchor du serveur et de la dimension de la présence du joueur
    (`ERROR_HUB_ANCHOR_WRONG_SERVER` sinon) ; nom unique par serveur (`V12` avait retiré les index, `V13` les remet,
    en numérotant d'abord les noms en double) ;
  - visibilité : chaque membre du Hub reçoit **tous** les autres. Un avatar montre où son joueur se tient dans le
    Hub ; le client ne le masque (avec son Ghost) que si le vrai joueur est chargé et se tient dans le cube de
    l'Anchor par lequel ce client est entré : ils sont alors dans le même Anchor et se voient pour de vrai — choix de
    Claude (la règle « à moins de 2 blocs de l'emplacement de l'avatar » du premier jet ratait ce cas, voir le journal
    client §4.96) ;
  - client : l'entité d'un avatar porte un UUID dérivé de celui du joueur, pour ne jamais entrer en conflit avec le
    vrai joueur chargé dans le même monde.
- **Conséquences** : D-28 et D-29 restent valables telles quelles.

## D-31 — Spectateurs d'un combat Ghost

- **Contexte** : demande du 2026-10-07 : pouvoir regarder un combat « comme dans Cobblemon ». Cobblemon gère
  ses spectateurs côté serveur (`SpectateBattleHandler`) ; un combat Ghost tourne sur le client hôte, sans serveur.
- **Décision** :
  - entrée « Regarder le combat Ghost » dans la roue d'interaction (R sur un joueur ou sur un avatar du Global Hub),
    comme l'entrée « Regarder » de Cobblemon ; le backend vérifie que la cible est en combat Ghost ;
  - le moteur de l'hôte fournit le contenu : son flux spectateur (`PokemonBattle.sendSpectatorUpdate`, intercepté par
    `PokemonBattleSpectatorMixin`) et, pour chaque nouveau spectateur, le même rattrapage que Cobblemon
    (`BattleInitializePacket` sans camp + historique du chat) ; le backend recopie à chaque spectateur
    (`BattleSpectatorPacket`), jamais le relais privé de l'invité ;
  - le spectateur rejoue ces paquets dans l'interface de Cobblemon, qui s'ouvre en mode spectateur ; la scène (Pokémon
    devant chaque dresseur, animations, Méga / Z / Téra) est reconstruite localement comme chez les joueurs ; musique
    de combat du pack ; le bouton Retour de Cobblemon arrête de regarder ;
  - regarder occupe le joueur (ni invitation ni lobby pendant ce temps) ; les deux joueurs voient « X regarde le
    combat ».
- **Choix de Claude** : pas de limite de spectateurs ni de distance au-delà de la portée de la roue (10 blocs, mur
  exclu) ; l'hôte n'envoie le flux spectateur que s'il y a au moins un spectateur.

## D-32 — Combat solo d'un admin contre un miroir de son équipe

- **Contexte** : demande du 2026-10-07 : une commande admin pour « lancer un combat contre soi-même ».
- **Décision (interprétation de Claude)** : `/phantasmon admin battle solo` démarre un vrai combat Ghost contre un
  miroir de l'équipe Ghost de l'admin, joué par l'IA aléatoire de Cobblemon sur son client (l'hôte). Sans lobby, format
  Libre, intro normale. C'est un combat en direct pour le backend (`LiveBattle` dont hôte et invité sont l'admin) :
  on peut le regarder, l'arrêter (`admin stopbattle`) ; il n'est **pas** stocké (`battle_sessions` interdit un joueur
  contre lui-même). Le miroir a son propre uuid (dérivé de celui de l'admin) : l'interface de Cobblemon distingue ainsi
  les deux camps.

## D-33 — Terrain d'un combat Ghost visible par les joueurs alentour

- **Contexte** : bug signalé le 2026-10-07 : dans le Hub, les Pokémon d'un joueur en combat n'apparaissaient
  que chez ceux qui regardaient le combat en spectateur. Dans Cobblemon, les Pokémon d'un combat sont de vraies
  entités que tout joueur proche voit.
- **Décision (choix entre deux options)** :
  - sont **témoins** d'un combat les joueurs du même serveur et de la même dimension que l'hôte ou l'invité, et, si
    l'un des deux est dans le Global Hub, tous les membres du Hub ; ni les deux joueurs ni les spectateurs. Exemple :
    J1 (serveur S1, dans le Hub) combat J3 (serveur S2) ; J2 sur S1 hors Hub et J4 dans le Hub voient le terrain ;
  - les témoins voient la **scène complète** — Pokémon devant leur dresseur (ou son avatar du Hub), sorties, rappels,
    K.O., animations d'attaque, Méga / Primo / Z / Téra — sans écran de combat, caméra, chat ni musique ;
  - le backend tient la liste des témoins (réévaluée chaque seconde) et recopie le flux spectateur de l'hôte
    (`BattleFieldPacket`) ; chaque nouveau témoin reçoit de l'hôte le terrain tel qu'il est.
- **Choix de Claude** : un dresseur absent chez le témoin (autre serveur hors Hub, miroir du combat solo) : ses
  Pokémon se placent à 7 blocs devant l'autre dresseur, face à lui ; si aucun dresseur n'est chargé, les sorties
  attendent qu'un des deux le soit. Les Méga / Z / Téra vus de loin se réduisent à leur apogée (éclair, gerbe,
  changement de modèle, lueur Téra), entendue depuis le Pokémon.
- **Conséquences** : l'hôte envoie son flux spectateur dès qu'il y a un spectateur **ou** un témoin ; plusieurs
  combats peuvent être vus en même temps (une scène par combat, `BattleFieldScenes`). Depuis le 2026-12-08, chaque
  scène se déclare à Showtime (`ShowtimeHooks.stageDistantBattle`) : avec la caméra Animation du témoin, ses Pokémon
  se déplacent sur le terrain comme dans ses propres combats. Un spectateur d'un combat Phantasmon est signalé à
  Showtime (`BattleCameraDirector.setSpectating`), qui le filme depuis le bord du terrain.

## D-34 — Construction du Global Hub par un schematic en blocs client

- **Contexte** : demande du 2026-10-08 : que le Global Hub ait un aspect : poser un Anchor y construit, chez chaque
  client, une salle ou une arène tirée d'un schematic, en « faux » blocs que le serveur Minecraft ne connaît pas.
- **Décision (règles demandées)** :
  - un seul schematic `.schem` ou `.litematic` dans `hub_schematics/hub_global/` du backend, de la taille d'un Anchor
    (21 × 21 × 21) ; sinon le backend refuse de démarrer ;
  - ancrage : centre de la couche du bas sur le bloc d'où l'Anchor est posé ; rotation avec l'Anchor ;
  - poser un Anchor exige un cube entièrement vide (air) ;
  - construction visible par tout joueur Phantasmon du serveur et de la dimension dont les chunks sont chargés ;
  - faux blocs incassables ; portes, trappes et portillons ouvrables localement ; le reste inerte ;
  - risque d'expulsion par le serveur (vol) accepté pour le moment.
- **Choix de Claude** : seuls les blocs non-air du schematic sont posés (l'air n'efface jamais un vrai bloc, contre
  lequel le serveur buterait encore) ; un clic droit sur un faux bloc n'est jamais envoyé au serveur (il poserait un
  vrai bloc dans le vide) ; blocs inconnus → air ; cache client par SHA-256 ; un générateur
  (`scripts/generate_hub_schematics.py`) fournit une arène par défaut, à remplacer.
- **Conséquences** : le backend ne démarre pas sans schematic valide ; les blocs ne dépendent que de la liste des
  Anchors (restent affichés si le backend devient injoignable) ; deux mixins client (`ClientLevelHubBuildMixin`,
  `MultiPlayerGameModeHubBuildMixin`) ; LIM-14.

## D-35 — Plusieurs hubs créés par les admins, chacun espace séparé

- **Contexte** : demande du 2026-10-08 : que les admins créent des hubs (nom, longueur, largeur, hauteur), chacun avec
  son dossier de schematics, et que les joueurs posent un Anchor **par hub** avec `hub anchor create <hub>`, les noms
  des hubs apparaissant dans la commande dès leur création ; les admins suppriment un hub par son nom.
- **Décision (choix retenu)** :
  - commande admin `/phantasmon admin hub create <nom> <longueur> <largeur> <hauteur>` : hub en base (table `hubs`)
    et dossier `hub_schematics/hub_<nom>/` ; `delete <nom>` ; `reload <nom>` relit le dossier sans redémarrer ;
  - un hub sans schematic fonctionne sans construction ; le backend ne refuse de démarrer que pour un dossier avec
    plusieurs fichiers, un fichier illisible ou de mauvaise taille ; un rechargement refusé garde l'ancienne
    construction ;
  - **espaces séparés** : chaque hub a ses membres, avatars, Ghost, chat et sa limite de 50 joueurs ;
  - un Anchor par joueur et par hub ; deux Anchors (tous hubs confondus) ne se chevauchent jamais ;
  - supprimer un hub supprime ses Anchors (membres sortis) et archive son dossier en `hub_<nom>.deleted-<date>`.
- **Choix de Claude** : l'ancien Global Hub devient le hub `global` (21 × 21 × 21, Anchors existants rattachés, V14) ;
  noms de hub en minuscules, chiffres et `_` (2 à 32, c'est un nom de dossier) ; tailles de 3 à 64 ; largeur = en
  travers de l'Anchor (x), longueur = vers son avant (z) ; centre = bloc `taille / 2` ; nom d'Anchor facultatif
  (par défaut `<hub>-<joueur>`) ; suggestions de la commande tirées de `GET /hubs`, relu toutes les 10 s au plus et à
  chaque `HubCatalogChanged` (diffusé à tous les clients) ; `/phantasmon hub list` ; un combat vu de loin (D-33) l'est
  par les membres du hub de chaque joueur seulement.
- **Conséquences** : `phantasmon.hub.anchor-size` disparaît ; `GET /hub/schematic` est remplacé par `GET /hubs` et
  `/hubs/{name}/schematic/file` ; `GET /hub/anchors/mine` renvoie une liste ; `HubCoordinates`/`HubBuildLayout`
  acceptent des zones non cubiques.

## D-36 — Vocal dans les hubs par Simple Voice Chat, dépendance facultative

- **Contexte** : demande du 2026-10-09 : que les joueurs d'un hub s'entendent comme sur un même serveur avec Simple
  Voice Chat (présent dans le modpack), en passant par le backend ; la dépendance doit être **facultative et non
  bloquante** : sans le mod, on entre dans le hub sans vocal.
- **Constat** (code de Simple Voice Chat 2.5.35 / 2.6) : son client n'enregistre le micro et ne joue les voix que
  connecté à un serveur vocal Simple Voice Chat — le serveur Minecraft du joueur (ou son monde solo) doit l'avoir.
- **Décision (choix retenu)** :
  - limite acceptée : le vocal du hub marche quand Simple Voice Chat est connecté sur le serveur du joueur ; sinon le
    joueur est dans le hub sans vocal (ni parler ni entendre), avec un message ;
  - voix en 3D depuis l'avatar de l'orateur, à la distance du serveur vocal, comme la voix de proximité.
- **Choix de Claude** :
  - uniquement l'API publique de Simple Voice Chat (`voicechat-api` 2.5.0, compilée, jamais embarquée), chargée par
    son point d'entrée `voicechat` ; `"suggests"` dans `fabric.mod.json` ; aucune autre classe Phantasmon n'y touche ;
  - capture : `ClientSoundEvent` (ce que le joueur envoie à son propre serveur, donc ses réglages : appuyer pour
    parler, activation vocale, muet) encodé en Opus par le codec de Simple Voice Chat ; restitution : canal d'entité
    sur l'avatar, catégorie de volume « Hub Phantasmon » ; respect du mode sourdine (`isDisabled`) ;
  - transport en trames WebSocket **binaires** (ni JSON ni base64), relayées aux seuls membres du hub qui ont la voix,
    budget de 60 trames/s à part ; un joueur dont l'avatar est masqué (vrai joueur présent) n'est pas rejoué, son
    serveur le porte déjà ;
  - les envois WebSocket du client sont désormais sérialisés (le client Java refuse un envoi tant que le précédent
    n'est pas fini — risque latent avec plusieurs threads) ; trames de voix abandonnées au-delà de 10 en attente.
- **Conséquences** : LIM-15 (dépend du serveur de chacun) ; la voix passe par TCP (WebSocket) : une perte réseau
  retarde au lieu de couper (TODO-34 : UDP / WebRTC si besoin).

## D-37 — Mise en scène des combats sortie dans le mod Cobblemon Battle Showtime

- **Contexte** : constat du 2026-10-29 : Phantasmon devient un fourre-tout (Ghost, mise en scène, hubs, bientôt des
  événements) et veut le découper en mods qu'il fera évoluer un par un. Le premier découpage : la mise en scène des
  combats, qui doit aussi servir aux combats Cobblemon classiques **et** rester toujours compatible avec Phantasmon.
- **Décision (choix retenu)** :
  - nouveau mod client **Cobblemon Battle Showtime** (`Cobblemon-Battle-Showtime`, mod id `cobblemon_battle_showtime`), qui ne dépend
    que de Cobblemon et d'aucun backend ;
  - **deux jars séparés** : Phantasmon le déclare obligatoire (`"cobblemon_battle_showtime": ">=0.1.0 <0.2.0"`) et ne
    l'embarque pas ;
  - combats classiques mis en scène plus tard (phase S2) : joueur contre joueur et dresseurs PNJ, pas les sauvages ;
    intros en PvP seulement.
- **Choix de Claude** :
  - partent dans Showtime : `BattleCinematic` + les 5 intros (`BattleIntroScreen`), `BattleCameraDirector`,
    `BattleShowtime` + `ShowtimeOverlay`, la colonne de boutons de l'écran de combat et 4 mixins (`CameraMixin`,
    `GameRendererShowtimeMixin`, `BattleGuiShowtimeMixin`, `EntityGlowMixin`) ; restent dans Phantasmon le moteur
    sur l'hôte, le relais, les entités locales (`BattleVisuals`, `BattleFieldScenes`) et la relecture des
    animations d'attaque (`ActionEffectPlayer`, propre aux combats sans serveur) ;
  - contrat : l'API de Showtime (`BattleStage`, `Transformation`, `BattleButton`, `ShowtimeHooks`) et les méthodes
    publiques de ses trois classes ; Phantasmon donne sa scène au démarrage du combat, ses avatars de hub et ses
    halos gardés par `ShowtimeHooks`, ajoute ses boutons musique et chrono, et démarre lui-même sa musique
    d'intro (`startIntro(..., onIntroEnd)`) ;
  - Phantasmon se compile contre le jar publié dans le Maven local (`publishToMavenLocal`) : un changement d'API qui
    le casse casse sa compilation ; le script de déploiement construit et installe les deux jars ;
  - les aperçus `/phantasmon admin debug intro|spectacle` deviennent `/showtime preview intro|<effet>`, ouverts à
    tous (l'aperçu d'intro n'a plus de musique).
- **Complément (2026-10-29)** : les musiques de combat vont aussi dans Showtime (`BattleMusic`, réglages
  `MusicSettings`, `MusicManagerMixin`, bouton « musique suivante ») ; Showtime joue lui-même la musique d'intro
  puis de combat ; Phantasmon garde la main sur le lobby, la victoire, la défaite et l'arrêt, et garde son écran de
  musiques (touche N), qui utilise ceux de Showtime. Le pack de ressources devient « Cobblemon Battle Showtime Music »
  (`assets/cobblemon_battle_showtime/`), l'ancien `assets/phantasmon/` reste lu.
- **Conséquences** : Phantasmon passe à 16 mixins (5 dans Showtime) ; la CI de Phantasmon récupère le dépôt `Cobblemon-Battle-Showtime`
  avant de compiler ; le plan du découpage, terminé, a été retiré de la documentation de Showtime (sa suite est dans `Cobblemon-Battle-Showtime/Documentation/roadmap.md`).

## D-38 — Hubs miroirs : terrain d'un serveur copié dans un monde solo (Phantasmon Events)

- **Contexte** : demande du 2026-10-29 : animer des événements depuis un monde solo (tous les droits) sur le terrain
  réel d'une zone d'un serveur multijoueur, sans mod serveur (D-01) : les blocs vont du serveur vers le monde solo,
  jamais l'inverse. Add-on séparé `Phantasmon-Events`, qui dépend de Phantasmon et de Cobblemon Battle Showtime.
- **Décision (choix retenu)** :
  - un hub peut être **miroir** (`hubs.mirror`) : créé, redimensionné, supprimé par les admins seulement
    (`/events hub create <nom> <rayon>`, `resize <hub> <±N>`, `delete <hub>`) ;
  - taille par **rayon**, sans limite haute (responsabilité des admins) : un carré de côté `2 × rayon + 1` autour du
    bloc où l'Anchor est posé, **toute la hauteur du monde** (y -64 à 319) ; le redimensionnement garde le centre ;
  - Anchors des admins seulement, posés par `/events hub anchor <hub>` : sur un serveur multijoueur, **source**
    (`SOURCE`, une par hub) ; dans un monde solo, **copie** (`COPY`, une par admin) ; jamais tournés, ramenés à
    y -64 (mêmes hauteurs des deux côtés), sans contrôle de zone vide ni de chevauchement ;
  - **tout joueur Phantasmon** présent sur la zone source l'alimente : chaque colonne de 16 × 16 blocs est lue à
    l'arrivée de ses chunks et envoyée si son empreinte diffère de celle du backend (`EventsMirrorTile`), puis seuls
    les blocs que le serveur change (`EventsMirrorBlocks`) ; le backend n'accepte que les joueurs du serveur et de la
    dimension de la source ;
  - le monde solo construit la copie en **vrais blocs** (serveur intégré), colonne par colonne
    (`GET /events/mirror/{hub}`, `/tile/{tx}/{tz}`), puis suit les changements ; un bloc modifié à la main est écrasé
    au prochain changement du même bloc sur le serveur ;
  - la zone source et ses copies forment un même hub (avatars, vocal, combats Ghost) ; les avatars d'un hub miroir
    sont placés à la hauteur exacte du joueur (`y` dans `HubMove`).
- **Conséquences** : migrations V15 à V17 (`hubs.mirror`, `hubs.radius`, `hub_anchors.role`) ; terrain gardé par le
  backend dans `hub_schematics/hub_<nom>/mirror.bin` ; Phantasmon expose aux add-ons `client/api/PhantasmonApi`
  (hubs, messages `Events*`, `GET` authentifié) ; le contenu des coffres et les entités ne sont pas copiés ; plan dans
  `Phantasmon-Events/Documentation/plan.md`.

## D-39 — Le moins de commandes possible, toutes sous `/phantasmon`

- **Date** : 2026-10-30.
- **Contexte** : le modpack a déjà beaucoup de touches ; Phantasmon passe par la roue d'interaction de Cobblemon, le
  PC et des menus. Il restait des commandes décommissionnées (`/phantasmon pokemon *`, échange asynchrone, invitation
  au Hub), des commandes qui ne servaient qu'aux boutons du chat, et des commandes d'Events sous `/events`.
- **Décision** :
  - les boutons du chat lancent une **action** (`ChatActions`, `phantasmon-action:<nom>`), plus une commande :
    rien à taper, rien dans la complétion ;
  - joueurs : `/phantasmon login`, `/phantasmon hub list | anchor create/info/delete | leave | chat`, `/hc` ;
    admins : `/phantasmon admin ...` ;
  - Phantasmon Events sous `/phantasmon event` : `tournament` ouvre le menu des tournois (tout s'y fait, joueurs et
    admins), `hub ...` pour les hubs miroirs (admins) ;
  - supprimés : `/phantasmon pokemon *` (tout se fait dans le PC), `trade *`, `battle *`, `hub join | decline |
    always | autojoin` (on entre dans un Hub sans invitation), `/phantasmon tournament *`, `/events *`.
- **Conséquences** : `PokemonCommandHandler` devient `PcOpener` ; `TradeCommandHandler`, `TradeClient` et leurs DTO
  sont retirés ; la portée de visée des avatars du Hub passe de 10 à 20 blocs (la roue des vrais joueurs suit
  Cobblemon, 64 blocs).

## D-40 — Cobblemon Spectacle devient Cobblemon Battle Showtime

- **Date** : 2026-11-05.
- **Contexte** : le mod ajoute à un combat tout ce qui le rend plus spectaculaire, à la vue comme à l'oreille :
  animations des dresseurs, des Pokémon et des attaques, caméra, effets, musique. « Stage » a été écarté, car il
  évoque une arène de combat, à laquelle le mod ne touche pas.
- **Décision** : nom officiel **Cobblemon Battle Showtime**, mod id `cobblemon_battle_showtime`, package
  `com.mystaria.showtime`, commande `/showtime`, dépôt `Cobblemon-Battle-Showtime`.
- **Conséquences** : au premier lancement, `LegacySettings` déplace les réglages `config/cobblemon_spectacle*.json`
  vers le nouveau nom ; le namespace `cobblemon_spectacle` reste lu pour les packs de musique déjà créés ; le script
  de déploiement retire l'ancien jar. Le mot « spectacle » reste un nom commun dans les docs en français, et la
  migration Flyway V20, déjà appliquée, garde l'ancien nom dans son commentaire.

## D-41 — Phantasmon Events, add-on facultatif : module chargé par le backend Phantasmon

- **Date** : 2026-11-10.
- **Contexte** : du code d'Events (hubs miroirs, tournois, PNJ d'événements et leurs IA) vit dans les dépôts
  Phantasmon. Un admin qui ne veut que Phantasmon l'embarque quand même : tables, routes, IA.
- **Décision** : Events est **facultatif**. Le backend Phantasmon reste un seul processus ; la partie serveur
  d'Events devient un **module** (`Phantasmon-Events/backend/`, pas de nouveau dépôt) que le backend charge s'il est
  posé dans son dossier `addons/`. Les IA des PNJ passent dans le mod Events. Le cœur ne connaît Events que par des
  points d'extension génériques (package `addon`) ; il n'importe jamais une classe d'Events.
- **Conséquences** : plan en étapes E0-E5 dans `Phantasmon-Events/Documentation/plan-separation.md`, suivi en
  TODO-35. E1 (2026-11-10) : package `addon` (`WsMessageHandler`, `NpcOpponentProvider`, `TournamentHook`,
  `HubListener`, `PublicRoutesProvider`), le cœur ne référence plus `events` (garde-fou `CoreIndependenceTest`).
  E4 (2026-11-10) : IA expert / Reborn dans le mod Events (`PhantasmonApi.registerBattleAi`). E2 (2026-11-10, choix
  retenu : « type de hub » dans le cœur) : `hubs.kind` (V25), point d'extension `HubKind`, module
  `Phantasmon-Events/backend` (même package `events`, Flyway propre `db/events`), jar du cœur en `PropertiesLauncher`
  (`Loader-Path: addons/`), `GET /version` liste les add-ons, `deploy-ubuntu.sh` installe le module (`--no-events`).

## D-42 — Nouvelles Méga-Évolutions (Légendes Z-A / Champions) par le moteur Phantasmon seul

- **Date** : 2026-11-26.
- **Contexte** : Légendes Pokémon Z-A et Pokémon Champions ajoutent 49 formes Méga, 45 Méga-Gemmes et 7 talents.
  Le moteur Showdown embarqué par Cobblemon 1.8.1 n'en connaît aucune ; aucun pack (CCC compris) n'a leurs modèles.
- **Décision** : les combats Phantasmon les ont, sans rien installer côté serveur Minecraft. Le client hôte les
  ajoute à son moteur par une extension (`NewMegas`, données Showdown MIT à un commit figé, générées par
  `tools/new_megas.py`, testées dans le moteur de Cobblemon par `tools/new_megas_test.js`) ; les gemmes sont
  virtuelles (`VirtualItems`). L'extension n'ajoute que ce que le moteur ignore : si Cobblemon, Academy ou un mod les
  apporte, les leurs jouent. Modèles : construits par `tools/mega_pack.py` depuis Mega Showdown (CC BY-NC-SA 4.0),
  jamais publiés sur Modrinth / CurseForge. D'abord pack privé « Phantasmon Megas » ; depuis le 2026-12-13, rangés
  avec les musiques du hall dans le pack unique « Phantasmon Additional Resources », partagé sans usage commercial sur
  le cloud de la communauté et la page de téléchargement, avec `CREDITS.txt` et `LICENSE.md`. Backend : permises dans les formats
  Champions de Showdown (mod `champions`) et en « Libre », refusées dans les formats Smogon ; une Méga-Gemme tenue
  par une autre espèce que la sienne est refusée (`itemUser`), anciennes gemmes comprises.
- **Conséquences** : 40 formes ont un modèle ; Heatran, Darkrai, Zeraora, Tatsugiri (×3), Magearna (×2) et Zygarde
  gardent leur modèle normal (la mise en scène Showtime joue). Aspect `mega_z` (Absol, Carchacrok, Lucario Z). Depuis
  le 2026-11-27, le lobby propose Champions OU, UU et National Dex : les équipes y sont vérifiées avec les données du
  mod `champions` de Showdown (règles seulement, le combat reste en Gen 9 ; pas de Téracristallisation).
  Les noms français des 7 talents restent à trouver (anglais en attendant). Plan :
  `Phantasmon-Client/Documentation/research/nouvelles-megas-plan.md`.

## D-43 — Le PC Phantasmon s'ouvre depuis le PC de Cobblemon

- **Date** : 2026-12-06.
- **Contexte** : le PC Phantasmon s'ouvrait par sa touche (P, U avec LeagueWay), faute de bloc à nous (D-01). Avant la
  publication, on retire les touches par défaut (le modpack en a assez) et on veut que le PC se trouve là où le joueur
  l'attend.
- **Décision** : un bloc PC de Cobblemon (ou `/pc`) ouvre le PC de Cobblemon comme toujours ; Phantasmon y ajoute, en
  haut à droite, un bouton ⇄ qui le remplace par le PC Phantasmon, lequel a le même bouton ⇄, hors de son cadre en
  haut à droite, pour revenir (`PcSwap`, client seul, aucun paquet à nous). Le lien du serveur au PC reste ouvert
  pendant l'échange ; fermer le PC Phantasmon le libère par le paquet de Cobblemon (`UnlinkPlayerFromPCPacket`), comme
  son propre PC. Le bouton n'apparaît que connecté au backend, et pas sur les écrans PC de choix d'un Pokémon. La
  touche « Ouvrir le PC » existe toujours, sans touche par défaut.
- **Conséquences** : remplace D-12 ; le PC ouvert par la touche ou par un admin n'a pas de bouton ⇄. Le menu de
  Showtime (D-37) n'a plus de touche par défaut non plus, et les replays n'ont plus la leur (K) : ils s'ouvrent par
  l'onglet Replays du menu H.

## D-44 — Backend de la communauté proposé sur le serveur Cobblemon Academy

- **Date** : 2026-12-10.
- **Contexte** : depuis le 2026-11-25, le mod n'a aucune adresse par défaut, pour n'envoyer les données d'un joueur
  nulle part sans son choix. Les joueurs d'Academy, la première communauté, devaient donc taper l'adresse à la main.
- **Décision** : sur `play.cobblemon.academy` (le serveur enregistré par le modpack), un joueur sans adresse de backend
  voit une fenêtre qui propose la nôtre, dit ce qui est envoyé et à qui ; un clic l'enregistre et le connecte. Rien
  n'est envoyé avant son accord. Une adresse déjà saisie n'est jamais remplacée ; oui ou non, la réponse est retenue ;
  Échap ne répond pas, la question revient au prochain lancement du jeu. Choix écartés : adresse mise sans demander
  (RGPD, règle 1.11 de Modrinth), adresse ajoutée au build hors du dépôt (lisible dans le jar de toute façon).
- **Conséquences** : l'adresse publique du backend est dans le code public, à un seul endroit
  (`network/CommunityBackend`), exception voulue à la règle « aucune adresse dans le dépôt ». Si le backend déménage,
  la changer là et publier une version ; les joueurs déjà inscrits gardent l'ancienne adresse dans leur fichier. La
  page de publication décrit cette question. Depuis le 2026-12-12, l'adresse proposée est celle de la **production**
  (VPS, nom de domaine en HTTPS) et non plus celle du serveur de dev ; ceux qui avaient accepté avant restent sur le dev.

## D-45 — Suppression de compte et politique de confidentialité

- **Date** : 2026-12-10.
- **Contexte** : le backend proposé sur Academy (D-44) reçoit les données de joueurs que l'hébergeuse ne connaît pas, et
  rien ne permettait de supprimer un compte.
- **Décision** : le joueur supprime son compte dans Paramètres (pseudo retapé), un admin peut le faire pour un joueur qui
  n'a plus le mod. Ses données propres sont effacées, ainsi que les replays de ses combats chez tout le monde (nom et UUID
  sont dans le fichier). Échanges, combats, tournois et parties finies restent, sous un joueur anonyme « Joueur supprimé »
  créé pour chaque suppression : un seul joueur anonyme partagé casserait les contraintes « pas contre soi-même » et
  mélangerait les classements. Les journaux du backend sont gardés 30 jours au plus. Politique : `PRIVACY.md` du dépôt
  Client, résumée dans l'onglet Confidentialité de Paramètres.
- **Conséquences** : toute nouvelle table liée à un joueur doit être traitée par `AccountDeletionService` (cœur) ou par le
  `PlayerDataEraser` d'un add-on ; `AccountDeletionTest` cherche l'UUID et le pseudo dans toutes les tables. Refusée à un
  admin encore dans la liste et pendant une partie de trahison. Une sauvegarde restaurée ramène les comptes supprimés
  depuis : les supprimer de nouveau. Supprimer son compte lève aussi un silence du chat. Changer une durée ou une donnée
  envoyée demande de mettre à jour `PRIVACY.md` et l'onglet.

## D-46 — Annonce des nouvelles versions, lues sur GitHub

- **Date** : 2026-12-10.
- **Contexte** : les mods sont publiés sur CurseForge ; un joueur doit savoir qu'une version plus récente existe. L'API de
  CurseForge exige une clé secrète, impossible à mettre dans un mod public.
- **Décision** : le mod compare sa version à la dernière release GitHub et renvoie vers la page CurseForge. Une fois par
  lancement, seulement si une adresse de backend est saisie (sans adresse, Phantasmon ne contacte personne), avec un
  réglage pour la couper.
- **Conséquences** : le tag d'une release est `v` + la version du mod. Publier la release GitHub après l'acceptation du
  fichier par CurseForge, sinon le message arrive trop tôt.
