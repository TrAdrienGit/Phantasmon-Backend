# Bugs connus et TODO

> **Document miroir** : identique dans `Phantasmon-Backend/Documentation/project/` et
> `Phantasmon-Client/Documentation/project/`. Toute modification doit être reportée dans les deux.
>
> Mis à jour le 2026-12-07. Une entrée résolue n'est pas supprimée : elle passe dans §5 avec la date de résolution.

Identifiants : `BUG-n` (comportement incorrect), `SEC-n` (sécurité, voir [`security-audit.md`](security-audit.md)), `TODO-n` (action à faire), `DEBT-n` (dette technique),
`LIM-n` (limite connue, assumée pour l'instant). Priorité : **haute** (bloque une publication), **moyenne**,
**basse**.

## 1. Bugs connus

| ID | Priorité | Dépôt | Description | Piste |
|---|---|---|---|---|
| BUG-7 | basse | Backend | `LiveBattleWebSocketIntegrationTest.theLobbyOffersTheFormatsAndStartsFree` échoue (branche `migration-oracle`, fusionnée dans `main` le 2026-12-04) : il attend 20 formats dans le lobby, le backend en propose 50 (constaté le 2026-12-01, aussi sur le code commité). Au démarrage du serveur, un avertissement signale aussi qu'un format proposé n'existe plus dans les données de Showdown. | Vérifier que le catalogue complet (« catalogue of every compatible Showdown format ») est bien voulu dans le lobby, puis aligner le test. |
| BUG-14 | basse | Events (test) | `TournamentDatesIntegrationTest.datesOutOfOrderAreRefused` échoue de temps en temps (constaté le 2026-12-10) : il calcule deux fois « dans 60 s » et les dates diffèrent si la seconde change entre les deux. | Calculer la date une seule fois dans le test. |

## 2. TODO

> **En suspens (2026-10-06)** : TODO-16 attend la phase 10 ; TODO-21 est un polissage au fil de l'eau.

| ID | Priorité | Dépôt | Action |
|---|---|---|---|
| TODO-16 | moyenne | Serveur Ubuntu | **Sauvegarde quotidienne en place depuis le 2026-10-19** (timer `phantasmon-backup`, 14 jours + hebdomadaires 92 jours, `guides/deploying-ubuntu.md`). Reste : copier les dumps hors du serveur (autre machine ou cloud), une panne de disque les emporterait avec la base. |
| TODO-21 | basse | Client | Effets sonores : premiers sons faits (PC, boutons de confirmation, journal §4.87) embarqués dans le mod (`assets/phantasmon/sounds/sfx/`) ; d'autres à venir. |
| TODO-29 | basse | Client + Backend | Network : Hubs privés (Anchor ou Hub réservé à un groupe, par code d'invitation). Jalon 1 = un seul Hub public (cahier des charges Network §5.3). |
| TODO-30 | basse | Backend | Network : instances multiples du Hub au-delà de 50 joueurs (aujourd'hui : refus `ERROR_HUB_FULL`). |
| TODO-34 | basse | Client + Backend | Network, vocal du hub (D-36) : la voix passe par le WebSocket (TCP) ; sur un réseau qui perd des paquets elle prend du retard au lieu de sauter. Si besoin : canal UDP / WebRTC dédié. |
| TODO-39 | basse | Client + Backend | Combats contre des joueurs de Pokémon Showdown en ligne : plan dans `research/Phantasmon_Showdown_Integration_Plan.md` (backend adaptateur, Showdown arbitre, POC à deux comptes sur un serveur local d'abord). |
| TODO-40 | basse | Client + Events | Augmenter le nombre de cosmétiques (2026-11-11) : nouveaux filtres, auras, intros et ambiances réservées, à donner en récompense (TODO-37). |
| TODO-41 | basse | Client + Events + Showtime | Se libérer des droits d'auteur de tiers (idée du 2026-11-27, pas pour maintenant) : remplacer par nos propres créations ce qui vient d'autres projets, pour pouvoir tout publier sous notre licence. À recenser d'abord. Déjà connus : les modèles du pack « Phantasmon Megas » (Mega Showdown, CC BY-NC-SA, publication interdite sans accord, D-42) et les packs de musique (hors jars, voir `publication/audit-plateformes.md`). Méthode : partir des artworks officiels. On peut lire leurs fichiers pour noter les techniques, avec nos propres mots, mais on modélise sans les avoir ouverts, en gardant les fichiers de travail datés comme preuve de création indépendante. Le design des Pokémon reste à Nintendo dans tous les cas. |

## 3. Dette technique

| ID | Dépôt | Description |
|---|---|---|
| DEBT-3 | Backend | Pas de révocation des refresh tokens (décision D-16). |

## 4. Limites connues (assumées)

| ID | Description |
|---|---|
| LIM-1 | Un client hôte modifié peut fausser le résultat d'un combat (CAD Partie 2 §9.2, décision D-05). |
| LIM-2 | Sur un client pur, seules les action effects des jars de mods sont chargées, pas celles des datapacks du monde. |
| LIM-3 | Cobblemon 1.8.1 ne contient ni Méga-Gemmes, ni Cristaux Z, ni Energy Booster. Les Méga-Gemmes viennent de DeltaClient (modpack) et sont reconnues ; les Cristaux Z sont tenus « virtuellement » par les Ghost (TODO-28) ; l'Energy Booster reste indisponible (le sélecteur d'objets le proposera si un mod l'ajoute). |
| LIM-4 | Le Ghost n'a pas de pathfinding, traverse son propriétaire, et peut apparaître à des positions légèrement différentes selon les clients. |
| LIM-5 | Instance backend unique : présence, échanges en direct et combats en cours sont en mémoire et perdus au redémarrage. |
| LIM-6 | Derrière un proxy (Velocity/BungeeCord), deux serveurs partageant la même adresse seraient regroupés (empreinte de serveur). |
| LIM-7 | Les échanges ne se font qu'en direct (roue d'interaction, joueur présent) : l'échange asynchrone par commandes a été retiré (TODO-22) ; l'API REST `/trades` existe toujours côté backend, sans interface. |
| LIM-8 | Pas d'archivage WAL : la restauration revient à la dernière sauvegarde (jusqu'à 24 h de pertes avec une sauvegarde quotidienne). |
| LIM-9 | Positions visibles par tout le groupe (SEC-6, décision D-21) : quiconque connaît l'adresse d'un serveur peut rejoindre son groupe et recevoir chaque seconde la position des joueurs ayant un Ghost sorti. Assumé pour des serveurs entre joueurs de confiance. |
| LIM-10 | Ghost contre Pokémon normal (D-22) : la copie d'équipe Cobblemon vient du client du joueur ; elle est bornée et validée comme un Ghost, mais un client modifié pourrait annoncer une équipe qu'il ne possède pas (aucun accès aux données du serveur Minecraft). |
| LIM-12 | Network : un joueur qui quitte le Hub (sort du cube de l'Anchor) pendant un échange ou un combat avec un joueur d'un autre serveur n'a plus d'avatar chez l'autre ; la session continue, l'affichage retombe sur « adversaire non chargé » (pas de placement face à lui, caméra sur soi). |
| LIM-13 | Network : les modèles affichés (Ghost, combat, Méga, formes) viennent des packs de ressources de **chaque** client. Deux joueurs de serveurs différents peuvent avoir des modpacks ou des packs différents : un modèle absent chez l'un s'y affiche avec le modèle de base (cas du 2026-10-07 : pack CCC 2.2 non activé sur l'instance de TestPlayer2 → Méga-Tyranitar et Kyurem au modèle de base chez lui). |
| LIM-14 | Network, construction du Hub (D-34) : les faux blocs n'existent pas pour le serveur Minecraft. Debout sur le faux sol, le joueur flotte pour lui : avec `allow-flight=false`, le serveur peut l'expulser (« Flying is not enabled ») ; un anti-triche peut réagir. Les mobs et les joueurs sans Phantasmon traversent la salle. Risque accepté le 2026-10-08. |
| LIM-15 | Network, vocal du hub (D-36) : Simple Voice Chat n'enregistre et ne joue la voix que connecté à un serveur vocal ; un joueur dont le serveur (ou le monde) n'a pas Simple Voice Chat est dans le hub sans vocal. Accepté le 2026-10-09. |
| LIM-11 | Dialga s'affiche à l'envers dans le monde (Ghost sorti, combat), chromatique ou non — aussi un vrai Dialga Cobblemon : vient du modpack (modèle du pack CCC et/ou rendu modifié par DeltaClient), pas de Phantasmon. Rien modifié côté mod (2026-10-05). |

## 5. Résolu

| ID | Date | Résolution |
|---|---|---|
| — | 2026-10-03 | Licence : **GPL 3.0** retenue. Documentation et README alignés. |
| BUG-1 | 2026-10-03 | `fabric.mod.json` : licence passée de `CC0-1.0` à `GPL-3.0-only`. |
| BUG-2 | 2026-10-03 | `fabric.mod.json` : `"cobblemon": ">=1.8.1"` ajouté dans `depends` (Fabric Loader affiche un message clair si Cobblemon manque). |
| BUG-3 | 2026-10-03 | Indicateur `[Ghost]` : le Ghost sorti porte le surnom `[Ghost] <surnom ou espèce>`, affiché par l'étiquette native de Cobblemon (avec le niveau) quand on le regarde. `GhostEntitySpawn` transporte `nickname`. |
| BUG-4 | 2026-10-03 | Confirmé par test. Le balayage TTL ne retire plus la présence lui-même (`PresenceService.findExpired`) : `PhantasmonWebSocketHandler.expire` quitte le groupe comme un `LeaveServerGroup` (le Ghost disparaît chez les autres) puis ferme la session. Test `PresenceTtlSweepIntegrationTest`. |
| BUG-5 | 2026-10-03 | Confirmé par test, cause différente du soupçon : pas d'échange partiel (le `@Transactional` de `transferOwnership` rendait la transaction rollback-only), mais une erreur 500 (`UnexpectedRollbackException`) au lieu de `ERROR_POKEMON_PC_FULL`. `TradeService.requirePcRoom` vérifie la place des deux côtés avant tout transfert ; l'échange reste `PENDING`. Test `acceptWithTheInitiatorsPcFullFailsCleanlyAndChangesNothing`. |
| BUG-6 | 2026-12-01 | Hub entre un monde solo et un serveur (avatar invisible d'un côté, 2026-11-10) : jamais reproduit ni revu depuis, considéré comme corrigé. |
| BUG-8 | 2026-12-04 | Events ne compilait pas sur la branche `migration-oracle` (versions de Phantasmon et de Showtime périmées, 2026-12-01) : branche fusionnée dans `main` le 2026-12-04, qui demande `phantasmon_version=0.1.133` et `showtime_version=1.7.94` et construit le bundle (proposé sur la page de téléchargement depuis le 2026-12-05). |
| BUG-12 | 2026-12-07 | Events exigeait `"phantasmon": ">=0.1.66 <0.2.0"` et aurait refusé Phantasmon 0.2.0 : borne passée à `>=0.2.0 <0.3.0` pour la publication 0.2.0. |
| BUG-13 | 2026-12-07 | Bulle anglaise du bouton ⇄ du PC Phantasmon : « Cobblemon PC » au lieu de « PC Cobblemon ». |
| BUG-9 | 2026-12-01 | Combat double Ghost : après un choix refusé pour le 2e Pokémon, le choix déjà accepté du 1er restait chez Cobblemon (`BattleActor.setActionResponses`) ; au choix suivant, l'attaque du 1er partait pour le 2e (« Can't move: Your Krookodile doesn't have a move 0 »). `ChoiceRollback` retire ce qu'un choix refusé avait ajouté (choix des joueurs, chrono, IA). Test `ChoiceRollbackTest` ; validé en jeu le 2026-12-01. |
| BUG-10 | 2026-12-03 | Joueur sans adresse de backend : la page Tournois d'Events restait visible et son ouverture plantait le jeu (`NullPointerException` dans `PhantasmonApi.get`, `BASE_URL` nul). Tant qu'aucune adresse n'est saisie, plus rien du mod n'agit (`network/BackendGate`) : le menu H ne montre que les Paramètres, P, K, la touche des tournois et les touches du jeu de trahison affichent un message dans le chat, les commandes `/phantasmon` et `/hc` n'existent pas, la roue d'interaction et l'overlay de l'équipe Phantasm sont absents ; `PhantasmonApi.get/post/delete` renvoient une erreur au lieu de planter. La page Tournois exige en plus d'être connecté. Validé en jeu le 2026-12-03. |
| BUG-11 | 2026-12-03 | Events, League Reborn : sur un serveur qui fait tourner Cobblemon Delta (Cobblemon Academy), le terrain ne changeait jamais à l'écran (bandeau, stade, ambiance) ; seul le journal de combat le disait. DeltaClient, actif seulement sur ces serveurs, annule `BattleMessageHandler.handle` en tête pour son propre écran de combat, avant `BattleMessageFieldMixin` qui avait la priorité par défaut. Mixin passé en priorité 500, comme ceux de Showtime. Validé le 2026-12-03. |
| TODO-1 | 2026-10-03 | URL du backend configurable : `backend_url` dans `config/phantasmon.json` (créé au premier lancement, défaut = machine de dev, lu au lancement). Test `BackendUrlFileTest`. |
| TODO-4 | 2026-12-07 | Version unique **0.2.0** (première publication) : client et Events (`gradle.properties`), backend et module serveur d'Events (`build.gradle`), `phantasmon.version.current`. `min-supported` reste à 0.1.0 tant que le protocole ne change pas. Le correctif monte seul à chaque build local. |
| TODO-5 | 2026-10-03 | Sauvegardes : `scripts/backup-database.ps1` (base native ou conteneur Docker, détection automatique ; rotation 14 jours / hebdomadaire 92 jours) et `scripts/test-restore.ps1` (restauration dans un conteneur jetable), testés sur les deux sources. Reste la planification (TODO-16) ; WAL non fait (LIM-8). |
| TODO-6 | 2026-10-03 | PostgreSQL natif de la machine de dev : `listen_addresses = 'localhost'` (fait à la main, copie `postgresql.conf.bak-2026-10-03`). Vérifié : écoute sur `127.0.0.1` et `::1` seulement, port 5432 injoignable via Tailscale, backend `/health` UP. |
| TODO-8 | 2026-10-03 | Commentaires de code et de configuration pointent vers les nouveaux documents (19 références, sections vérifiées). Seule exception, volontaire : `V7__trades_pokemon_history_without_fk.sql` garde `PHANTASMON_DB_SCHEMA.md §6` (migration appliquée, somme de contrôle Flyway) ; c'est `reference/database-schema.md` §6. |
| TODO-9 | 2026-10-03 | Javadocs corrigées : `ClientCommonPacketListenerImplMixin` (premier des 7 Mixins), `PhantasmonKeybinds` (4 touches : P, O, G, B), `BackendHealthPinger` (URL de `config/phantasmon.json`), `RequestLoggingFilter` / `LogRetentionService` (`SessionLogFileEnvironmentPostProcessor`, pas de `logback-spring.xml`), `PhantasmonWebSocketHandler` (messages `Battle*` routés vers `LiveBattleService`). En plus : `&` brut dans `PokemonUpdateRequest` qui faisait échouer `./gradlew javadoc`. |
| TODO-10 | 2026-10-03 | 20 fichiers supprimés de `textures/gui/sprites/pc/` (10 sprites nine-slice de l'ancien PC + leurs `.mcmeta`), aucune référence dans le code ; seul `star.png` reste (`PhantasmonCanvasScreen.SPRITE_STAR`). Récupérables par git. |
| TODO-11 | 2026-10-03 | Export Showdown côté client : boutons EXPORTER du PC (équipe) et de l'éditeur (Pokémon affiché), `/phantasmon pokemon export [uuid]` ; noms anglais de Cobblemon ; `Hidden Power [Type]` géré à l'export et à l'import. Aller-retour couvert par `ShowdownExporterTest`. |
| TODO-12 | 2026-10-04 | Formes spéciales en combat : `BattleVisuals` écrit les aspects reçus dans `PokemonEntity.ASPECTS` (comme les Ghost dans le monde) ; `GhostBattlePokemonFactory` force les aspects de forme en dernier, avec chromatique et sexe. |
| TODO-14 | 2026-10-04 | Au démarrage d'un combat Ghost, le backend rappelle les Ghost des deux joueurs (`GhostEntityDespawn` à leur groupe) ; jusqu'à la fin, `SendOutGhost` répond `ERROR_GHOST_IN_BATTLE` (vérifié sous le verrou du combat). Rappel factorisé dans `GhostRecall` (aussi utilisé par `RecallGhost` et l'échange en direct). Tests `startingABattleRecallsBothPlayersGhosts`, `noGhostCanBeSentOutWhileTheBattleLasts`. |
| TODO-13 | 2026-10-04 | Les Ghost sont connus d'office : `PokemonRendererMixin` fait afficher `[Ghost] <nom>` au-dessus des entités Phantasmon (Ghost dans le monde et Pokémon de combat Ghost, suivis par `PhantasmonEntities`) même si l'espèce n'est pas au Pokédex du joueur. Nom lu sur le `Pokemon` et non via `getName()` (que le mod catchindicator du modpack remplace par « ??? »). Niveau de l'étiquette synchronisé (`LABEL_LEVEL`, affichait « N. 1 »). Les vrais Pokémon et le Pokédex du joueur ne sont pas touchés. |
| TODO-15 | 2026-10-04 | Audit de sécurité fait : [`security-audit.md`](security-audit.md). 9 points : 8 corrigés le même jour, SEC-6 assumé comme limite (LIM-9, D-21) ; détail ci-dessous. |
| SEC-1 | 2026-10-04 | Corrigé le 2026-10-04 : `POST /auth/challenge` (`AuthChallengeService`, 128 bits, 60 s, usage unique, 10 000 en attente au plus) ; `/auth/session` refuse tout autre `server_id` (`ERROR_AUTH_INVALID_CHALLENGE`) sans interroger Mojang ; le client demande le défi avant `joinServer`. Tests `AuthChallengeServiceTest`, `AuthControllerTest`. |
| SEC-2 | 2026-10-04 | Corrigé le 2026-10-04 : `RelayedPacketPolicy` (client) n'accepte que `cobblemon:battle_*` et `phantasmon:action_effect`, vérifié avant décodage. Test `RelayedPacketPolicyTest`. |
| SEC-3 | 2026-10-04 | Corrigé le 2026-10-04 : `POST /battles` et `POST /battles/{uuid}/result` retirés (seul `GET /battles/{uuid}` reste). Test `BattleControllerTest`. |
| SEC-4 | 2026-10-04 | Corrigé le 2026-10-04 : `JoinServerGroup` / `PositionUpdate` refusent une empreinte ou une dimension absente, vide ou > 128 caractères (`ERROR_WS_MALFORMED_MESSAGE`) ; comparaison des groupes tolérante au `null`. Tests WebSocket. |
| SEC-5 | 2026-10-04 | Corrigé le 2026-10-04 : `data` ≤ 16 Kio, surnom ≤ 20 caractères, chaînes de la requête bornées (`@Size`) ; 40 messages WebSocket par seconde par connexion, rafales jusqu'à 200 (`MessageRateLimiter`, `ERROR_WS_RATE_LIMITED`). |
| SEC-7 | 2026-10-04 | Corrigé le 2026-10-04 : réponse rejouée seulement pour le même joueur et la même route, sinon `409 ERROR_IDEMPOTENCY_KEY_REUSED`. Test `IdempotencyServiceTest`. |
| SEC-8 | 2026-10-04 | Corrigé le 2026-10-04 : une nouvelle connexion ferme la précédente ; la fermeture d'une connexion remplacée ne touche plus à rien ; l'expiration TTL fait elle-même le nettoyage complet. Test WebSocket. |
| SEC-9 | 2026-10-04 | Corrigé le 2026-10-04 : `ERROR_LEGALITY_INVALID_DATA` (422) sur `ivs` / `evs` / `nickname` mal typés. Test `PokemonLegalityServiceTest`. |
| SEC-6 | 2026-10-04 | Limite assumée (option « documenter ») : décision D-21, suivie en LIM-9. |
| — | 2026-10-04 | Logs du 2026-10-04 (déconnexion en combat, pas de reconnexion) : le client rouvre seul le WebSocket perdu (2 s → 30 s, `/phantasmon login` pour forcer) ; `JoinServerGroup` envoyé seulement une fois la socket ouverte (il pouvait être jeté et jamais renvoyé) ; le backend ne crée plus d'utilisateur en mémoire (mot de passe généré écrit dans le log à chaque démarrage). Cause de la coupure : disque USB (TODO-17). |
| DEBT-2 | 2026-10-04 | Erreurs de format au format structuré : `400 ERROR_VALIDATION_FAILED` (`details.fields`) et `400 ERROR_MALFORMED_REQUEST` (`ApiExceptionHandler`). Tests `AuthControllerTest`, `PokemonControllerTest`. |
| DEBT-4 | 2026-10-04 | Idempotence sûre en concurrence : la clé est réservée par `INSERT … ON CONFLICT DO NOTHING` avant l'action, dans la même transaction ; un doublon simultané attend puis rejoue la réponse ; une action en échec libère la clé. Test `IdempotencyConcurrencyTest`. |
| DEBT-5 | 2026-10-04 | Version réelle de Cobblemon enregistrée à la création et à l'édition (`PATCH` accepte `cobblemon_data_version`) ; Pokémon non reconnu signalé au joueur et exclu de la sortie et des combats, données intactes (`PokemonRecognition`). Tests `CobblemonDataVersionTest`, `PokemonControllerTest`. |
| DEBT-1 | 2026-10-04 | Clés de `pokemon.data` en snake_case : migration Flyway V9 (`heldItem` → `held_item`, `teraType` → `tera_type`, aussi dans les réponses d'idempotence), client mis à jour en même temps. Test `SnakeCaseDataKeysMigrationTest` ; validée sur une copie des données réelles (25 / 10 Pokémon, reste des données identique, rejouable). |
| — | 2026-10-04 | Puissance Cachée (retour de test) : Cobblemon n'a qu'une capacité `hiddenpower` (les variantes de Showdown partagent cet identifiant, l'entrée du registre garde le type Eau). Badges de la fiche et de l'éditeur calculés depuis les IV ; migration V10 : variantes stockées (`hiddenpowerice`…) → `hiddenpower`, ce qui rend ces Pokémon de nouveau reconnus et utilisables en combat. Test `HiddenPowerMigrationTest`. |
| — | 2026-10-04 | Combat qui ne démarrait pas quand l'hôte est un client pur (invité LAN) avec un Pokémon portant un objet : `swapHeldItem` publiait un événement qui exige un serveur ; l'objet est désormais posé directement. |
| — | 2026-10-04 | Match nul si le backend est perdu (CAD Partie 1 §44) : arrêt du backend → combats conclus en nul `BACKEND_LOST` et annoncés avant la fermeture des connexions ; plantage → sessions `ACTIVE` conclues en nul au redémarrage ; client : messages « match nul, aucun vainqueur ». Tests dans `LiveBattleWebSocketIntegrationTest`. |
| — | 2026-10-04 | Ghost contre Pokémon normal (CAD Partie 1 §31) : chaque joueur combat avec ses Ghost ou une copie de son équipe Cobblemon (décision D-22). Tests dans `LiveBattleWebSocketIntegrationTest`. |
| TODO-18 | 2026-10-05 | Overlay de l'équipe Ghost repris sur celui de Cobblemon (mêmes cases, positions et éléments) avec ses textures recolorées à la palette Phantasmon ; validé en jeu. |
| TODO-19 | 2026-10-05 | PC : double-clic sur un Pokémon d'une boîte = premier emplacement libre de l'équipe ; sur un membre de l'équipe = premier emplacement libre du PC ; validé en jeu. |
| TODO-23 | 2026-10-05 | Touches d'équipe de Cobblemon (haut / bas, R) reprises pour l'équipe Ghost quand son overlay est affiché ; verrou de R corrigé ; validé en jeu. |
| TODO-22 | 2026-10-05 | Plus de commande ni de touche pour le PC, les échanges et les combats : roue de Cobblemon pour échanges et combats, touche P pour le PC (D-24). `join` / `decline` / `timer` gardées pour les boutons du chat. |
| TODO-20 | 2026-10-05 | Caméra de combat mise en scène (`BattleCameraDirector`) : plans d'ambiance aléatoires pendant les choix, plans d'action sur les attaques, touche K caméra libre ⇄ mise en scène ; validé en jeu. |
| TODO-24 | 2026-10-06 | Formats de combat Smogon (20 formats, National Dex et Gen 9 en simple) choisis en commun dans le lobby, règles de Pokémon Showdown mises à jour à chaque démarrage du backend, Pokémon hors format entourés en rouge (D-25) ; validé en jeu. |
| TODO-28 | 2026-10-06 | Cristaux Z : aucun objet dans le modpack ; tenus « virtuellement » par les Ghost (`GhostZCrystals`, fournisseur d'objet de Cobblemon), choisissables dans l'éditeur, reconnus à l'import, effet de puissance Z en combat. |
| TODO-25 | 2026-10-06 | Rôle administrateur (D-26) : `admins.txt`, commandes `/phantasmon admin` (PC d'un joueur, arrêt de combat, redémarrage du backend, ping, débogage). |
| TODO-26 | 2026-10-06 | 5 intros de combat (X/Y, Épée/Bouclier, Diamant/Perle, Émeraude, Noir/Blanc), tirée au sort par le backend, la même pour les deux joueurs ; aperçu `/phantasmon admin debug intro`. |
| TODO-7 | 2026-11-01 | Sans objet : la machine « production-server » (`192.0.2.30`) n'est plus utilisée ; les deux instances de test (MystAria_, TestPlayer2) sont sur la machine de développement et le script de déploiement les sert toutes deux en local. Le backend se déploie en SSH sur le serveur Ubuntu (`root@192.0.2.20`, `scripts/deploy-ubuntu.sh`), accès vérifié le 2026-11-01. |
| TODO-2 | 2026-11-03 | `/phantasmon admin debug fingerprint` retirée : les tests se font sur notre serveur dédié (même adresse, même empreinte pour tous), plus en LAN. |
| TODO-3 | 2026-11-03 | `fabric.mod.json` : `homepage` / `sources` → `https://github.com/TrAdrienGit/Phantasmon-Client` ; lien de mise à jour (`AuthService`) → les versions GitHub du projet, en attendant une page Modrinth ou CurseForge. |
| — | 2026-10-30 | Licence : **Apache 2.0** (remplace la GPL 3.0), avec un fichier `NOTICE` créditant l'auteur ; `fabric.mod.json` déclare `Apache-2.0`. |
| TODO-33 | 2026-11-01 | Sol du hub : la couche du bas du schematic se pose un bloc sous les pieds, à la place du vrai sol, et ses blocs client masquent ceux du serveur (`HubBuildLayout`). |
| TODO-31 | 2026-11-02 | Modération du chat du hub par les admins : `/phantasmon admin hub mute <joueur> <durée>`, `unmute`, `lock` (chat verrouillé), annonces dans le hub (V21 `hub_chat_mutes`). L'exclusion d'un joueur du hub n'a pas été faite. |
| TODO-27 | 2026-11-10 | Combats scénarisés : relèvent de Phantasmon Events, pas de Phantasmon. À reprendre dans la doc d'Events. |
| TODO-35 | 2026-11-10 | Phantasmon Events séparé de Phantasmon (D-41) : points d'extension `addon` du backend, types de hub (V25), module `Phantasmon-Events/backend` chargé depuis `addons/` avec ses propres migrations, IA expert / Reborn dans le mod Events (`PhantasmonApi.registerBattleAi`), doc du module dans `Phantasmon-Events/Documentation/backend-reference.md`. Déployé ; IA validées en jeu. |
| TODO-32 | 2026-11-10 | Émotes dans le hub : les emotes Emotecraft d'un joueur sont jouées sur son avatar, animation complète transmise (trame binaire `0x02`), visibles même par ceux qui ne l'ont pas ; aussi la pose de Crawl et l'empilement de Player Ladder. |
| — | 2026-11-10 | Validés en jeu : vocal du hub (D-36), terrain d'un combat visible sans le regarder (D-33, à revoir une fois), blocs fantômes des hubs miroirs (D-38), debug de l'IA des PNJ. |
| TODO-36 | 2026-11-11 | Équipes dans le PC (D-03) : boîtes vrac ou équipes (une équipe par ligne, une couleur par ligne, double-clic = échange avec l'équipe), type gardé côté client (`config/phantasmon-pc-boxes.json`). Validé en jeu. |
| TODO-38 | 2026-11-11 | PC : recherche par mots (nom, type, shiny, objet, talent, nature, attaques ; les autres Pokémon grisés, sans tri) et boîtes nommées. Validé en jeu. |
| TODO-37 | 2026-11-11 | Apparences et contenu de combat gagnés, jamais choisis librement : collection par joueur (`player_rewards`, V26-V27) donnée par un admin (page Récompenses), pour toutes les espèces ou une seule ; filtres en textures recolorées, coques lumineuses animées qui suivent la pose, taille, sceau d'admin ; intros et ambiances réservées (Showtime 1.2.0, `RewardsChanged`), la vedette de l'intro à droite sur les deux écrans. Premier contenu : intro « Champion d'arène » et ambiance « Arène du champion » (Phantasmon Events). Validé en jeu. |
| — | 2026-11-27 | Combat hébergé terminé en « match nul » dès qu'un objet était consommé ou pris (Baie Sitrus mangée après un Séisme, en double) : `Pokemon.swapHeldItem` publiait `HeldItemEvent`, dont le contexte MoLang appelle `server()!!` et plantait sur un client connecté au serveur dédié. `PokemonHeldItemSwapMixin` pose l'objet directement sur les copies de combat (`GhostBattlePokemonFactory.isBattleCopy`). |
