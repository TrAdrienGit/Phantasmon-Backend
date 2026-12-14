# État du projet

> **Document miroir** : identique dans `Phantasmon-Backend/Documentation/project/` et
> `Phantasmon-Client/Documentation/project/`. Toute modification doit être reportée dans les deux.
>
> **État au 2026-12-10.** À mettre à jour à chaque fin de phase, fonctionnalité livrée ou limite découverte.

## 1. Avancement par phase

Plan de référence : [`specifications/cad-4-plan-developpement.md`](../specifications/cad-4-plan-developpement.md).

| Phase | Périmètre | Statut | Validation |
|---|---|---|---|
| 0 | Fondations : dépôts, squelettes, CI, OpenAPI, PostgreSQL local | ✅ Terminée | `docker-compose.yml` ajouté le 2026-10-03 ; licence Apache 2.0 depuis le 2026-10-30 (GPL 3.0 avant) |
| 1 | Backend : joueurs, auth Mojang → JWT, CRUD Pokémon, légalité, idempotence, PC | ✅ Terminée | Légalité limitée aux IV/EV ([D-02](../architecture/decisions.md#d-02--légalité-vérifiée-par-le-backend-limitée-aux-ivev)) |
| 2 | Backend : présence, WebSocket, heartbeat/TTL, `GET /version` | ✅ Terminée | Tests d'intégration WebSocket réels |
| 3 | Backend : échanges REST atomiques | ✅ Terminée | |
| 4 | Backend : sessions de combat et garde-fous | ✅ Terminée | |
| 5 | Client : connexion, JWT en mémoire, handshake de version, i18n | ✅ Terminée | Validée en jeu (2026-09-26) |
| 6 | Client : PC, équipe, édition, import Showdown | ✅ Terminée | PC graphique et éditeur validés (2026-10-02) ; export Showdown ajouté (2026-10-03) |
| 7 | Client : rendu des Ghost, sortie/rappel, cycle de vie | ✅ Terminée | Validée à deux comptes (2026-09-29) |
| 8 | Client : interface d'échange | ✅ Terminée | Échange en direct validé à deux comptes (2026-10-02) |
| 9 | Client + backend : combat Ghost (client hôte) | ✅ Terminée (2026-10-06) | Cœur validé à deux comptes, hôte LAN et hôte client pur (2026-10-03) ; puis lobby, formats Smogon, intros, caméra, musique, Méga / Z / Téra, rôle admin, tous validés en jeu |
| 10 | Durcissement et publication | ⏳ Non commencée | Voir §3 |

Fonctionnement en jeu des phases 1 à 8 confirmé le 2026-10-03, et phase 9 déclarée terminée le
2026-10-06. Les TODO restants sont mis en suspens (voir `known-issues.md`) : la plupart concernent la machine de
production (phase 10), qui n'est pas montée pour l'instant (tout reste sur la machine de développement).

**2026-10-07 — Core déclaré terminé.** Seul du polish (UI, VFX, SFX, animations) continue sur `dev`.
Le projet passe à **Phantasmon Network** (couche inter-serveurs), développé directement sur `dev`
([D-27](../architecture/decisions.md#d-27--phantasmon-network-développé-sur-dev)) selon
[`specifications/network-cahier-des-charges.md`](../specifications/network-cahier-des-charges.md).
**Jalon 1 (« Hub social minimal ») et jalon 2 (« Interactions » : échange et combat entre serveurs) terminés et
validés en jeu le 2026-10-07.**

**2026-10-30 — Une seule branche.** Depuis le découpage en mods (Showtime, Events, Trahison), chaque dépôt vit sur `main` uniquement ; `dev` a été fusionnée puis supprimée.

**2026-12-01 — Dépôts publics sans information personnelle** (déployé et validé le 2026-12-01). Noms, adresses et chemins remplacés par le pseudo et des valeurs d'exemple. La cible du déploiement et l'adresse du partage de téléchargements se règlent dans le `.env` du Backend. Les commentaires des migrations déjà appliquées restent tels quels.

**Découpage en mods (depuis le 2026-10-29).** La mise en scène des combats est le mod **Cobblemon Battle Showtime**
(D-37, D-40), dont Phantasmon dépend (`>=1.8.0 <2.0.0` depuis la 0.3.0). **Phantasmon Events** est un add-on qui dépend de Phantasmon
(`>=0.3.0 <0.4.0` depuis la 0.3.0). **Séparé le 2026-11-10 (D-41, TODO-35)** : le backend Phantasmon ne connaît Events que par
ses points d'extension (`addon`) et charge le module `Phantasmon-Events/backend` depuis son dossier `addons/` ;
sans lui, Phantasmon tourne seul. Les IA des PNJ sont dans le mod Events.
**Depuis le 2026-11-10, les tests se font sans Events** : backend déployé avec `--no-events`, clients
Cobblemon Academy (MystAria_, TestPlayer2) sur notre serveur Minecraft ; les hubs miroirs restent en base, masqués par
le cœur tant que le module n'est pas chargé.

**Novembre 2026.** Modération du chat du hub (TODO-31), sol du hub (TODO-33), import d'équipe complète (Méga et
Primo importés sous leur forme de base), vrais objets tenus, talents importés et amitié dans les combats Ghost,
compatibilité avec Battle Extras (3 mixins), musique du lobby jouée par Showtime. Validés en jeu : vocal du hub
(D-36), terrain visible sans regarder (D-33, à revoir), blocs fantômes des hubs miroirs (D-38), debug de l'IA des PNJ.

**Du 2026-11-10 au 2026-11-24, tout validé en jeu.**

- Menu Phantasmon (touche **H**) refait dans le style de Showtime : hubs, musique, réglages (adresse du backend),
  gestionnaire des hubs pour tous les joueurs ; PC, éditeur, échange et lobby refaits dans le même style (V2).
- PC : boîtes vrac ou équipes (TODO-36), recherche et boîtes nommées (TODO-38), fenêtre d'import (collage,
  vérification en direct, aperçu du modèle), sélection multiple, équipe entière dans une ligne, barres de défilement
  à la souris, aide (2026-11-21).
- Apparences et récompenses gagnées (TODO-37) : filtres, coques lumineuses, auras, taille ; intros et ambiances
  réservées.
- Lobby de combat : choix de l'intro, panneau de scène (préréglages, stades, ambiances de Showtime), choix du terrain
  (League Reborn, par les extensions Showdown), format, intro et ambiance verrouillés pour les matchs de tournoi et
  les PNJ d'événement.
- Compatibilité LeagueWay (touche du PC sur **U** ; plus de touche par défaut depuis le 2026-12-06, D-43), objets tenus virtuels ouverts aux add-ons (`VirtualItems`).
- Spectateurs (2026-11-22) : la caméra filme du côté de l'hôte, un combat rejoint en cours montre ses Pokémon déjà
  sortis, le bouton Retour de Cobblemon termine bien le spectacle ; les combats vus de loin gardent l'ambiance de
  leur terrain.
- Pokémon téracristallisés d'office (2026-11-24) : case dans l'éditeur, téracristallisation à la première entrée,
  plus d'autre téracristallisation pour l'équipe, contrôle dans le lobby. Backend redéployé avec ce contrôle le
  2026-11-25.

**Du 2026-11-25 au 2026-12-01.**

- Nouvelles Méga-Évolutions de Légendes Z-A et de Champions dans les combats Ghost (D-42), validées en jeu le
  2026-11-27. IA Reborn des PNJ avec ses réglages (équipe ouverte, lead automatique, terrains Reborn), validée le
  2026-11-27.
- Formats Champions et combats en double (choix VGC de 4 sur 6), combats aléatoires ; le double reste à tester en
  jeu.
- Lobby de combat refait (fenêtres de choix avec aperçus, badges de ligue en attendant l'API de Leagueway, détail du
  lead) ; rangées d'équipe du PC nommées et vérifiées contre leur format (2026-11-28).
- **Replays de combats** (R1 à R5) : enregistrement des combats Ghost, menu Replays (touche **K** à l'époque ;
  listes, partage, favoris), lecteur en jeu avec barre de tours, vitesses et sauts ; tout validé en jeu le 2026-12-01
  ([cahier des charges](../specifications/replays-cahier-des-charges.md)).
- Le backend des replays, d'abord sur la branche `migration-oracle` du dépôt Backend (avec les scripts de migration
  vers Oracle Cloud), est fusionné dans `main` depuis le 2026-12-04 (Events aussi).

**Du 2026-12-02 au 2026-12-06, avant la première publication (version 0.2.0).**

- Rien du mod n'agit sans adresse de backend (`network/BackendGate`, BUG-10) ; choix refusé en combat double annulé
  proprement (BUG-9) ; terrain League Reborn visible avec DeltaClient (BUG-11) : validés en jeu.
- Plus aucune touche par défaut sauf **H** (2026-12-06, à valider en jeu) : le PC Phantasmon s'ouvre
  depuis le PC de Cobblemon par un bouton ⇄ (`gui/PcSwap`, D-43), sa touche reste à attribuer ; les replays s'ouvrent
  par l'onglet Replays du menu H (touche K supprimée) ; le menu de Showtime n'a plus de touche par défaut. Ordre des
  onglets du menu H : Replays, Hubs, pages `MAIN` des add-ons (Tournois), Musique, pages `TOOLS` (maître du jeu de
  trahison), Récompenses, Admins, Paramètres (`PhantasmonApi.MenuSlot`).
- Publication préparée : un seul projet « Phantasmon » sur CurseForge (Modrinth abandonné le 2026-12-14), fichier principal = le bundle
  (Events avec Phantasmon imbriqué), Phantasmon seul en fichier additionnel
  (`Phantasmon-Client/Documentation/publication/release-checklist.md`).

**2026-12-14 — Release 0.3.0** : Phantasmon, Events et backend 0.3.0, Showtime 1.8.0, publiés sur CurseForge et GitHub ;
dev et prod en 0.3.0.

**2026-12-13 — Préparation de la 0.3.0** (validé en jeu du 2026-12-13 au 2026-12-14). Menu avec emblème, titre et icônes
d'onglets ; musiques rangées par jeu sous des séparateurs repliables ; packs de ressources réunis en « Phantasmon
Additional Resources » ; bouton retour de Cobblemon masqué pendant un replay ; BUG-7, BUG-14 et BUG-15 corrigés ;
copie quotidienne des sauvegardes de la prod vers le serveur de dev ; versions 0.3.0 (Showtime 1.8.0 exigé). Plan :
`Phantasmon-Client/Documentation/publication/preparation-release-0.3.0.md`.

**2026-12-10 — Déconnexion sans quitter le monde** (validé en jeu le 2026-12-12). Adresse effacée ou changée, compte supprimé ou session
expirée : hubs, avatars, PNJ, ambiances, roue, équipe Ghost, combats et échanges s'arrêtent aussitôt, et reviennent à la
reconnexion. Même chose après 30 s de connexion perdue. Journal §4.116.

**2026-12-10 — Annonce des nouvelles versions** (D-46, validé en jeu le 2026-12-10). Un message par lancement quand une release plus
récente existe, avec le lien CurseForge ; réglage dans Paramètres.

**2026-12-10 — Suppression de compte et confidentialité** (D-45, validé en jeu le 2026-12-10). Paramètres : se déconnecter et effacer
l'adresse, ou supprimer aussi son compte et ses données ; onglet Confidentialité ; `PRIVACY.md` ; commande d'admin
`deleteplayer` ; journaux du backend gardés 30 jours.

**2026-12-10 — Backend proposé sur Cobblemon Academy** (D-44, validé en jeu le 2026-12-10). Sur `play.cobblemon.academy`, un joueur
sans adresse de backend se voit proposer celle de la communauté, en un clic (`gui/menu/CommunityOfferScreen`).

| Étape Network | Périmètre | Statut |
|---|---|---|
| N0 | Cahier des charges, décisions D-27 à D-29 | ✅ Validé (2026-10-07) |
| N1 | Backend : Hub Anchors (V11, REST, quotas, droits) | ✅ Terminée (2026-10-07) : `hub/`, `V11`, 8 tests d'intégration ; docs de référence à jour |
| N2 | Backend : `HubService` (capacité 50, `HubJoin` / `HubMove`, chat, TTL) | ✅ Terminée (2026-10-07) : 7 tests WebSocket réels (2 empreintes, capacité, anti-doublon, chat, sorties) |
| N3 | Client : commandes et affichage des Anchors, consentement, transformation de coordonnées, chat | ✅ Terminée, validée en jeu (2026-10-07) |
| N4 | Client : avatars des joueurs distants | ✅ Validée en jeu (2026-10-07), avec skin complet, cape et collisions |
| N5 | Les deux : Ghost dans le Hub ; validation du jalon 1 en jeu | ✅ Terminée, validée en jeu (2026-10-07) — **jalon 1 terminé** |
| N6 | Client : roue Ghost sur un avatar (jalon 2) | ✅ Terminée, validée en jeu (2026-10-07) |
| N7 | Client : avatar comme adversaire (combat, caméra, lobby, intro) | ✅ Terminée, validée en jeu (2026-10-07) |
| N8 | Les deux : validation du jalon 2 (échange et combat entre deux serveurs) | ✅ Validée (2026-10-07) — **jalon 2 terminé** |

## 2. Fonctionnalités disponibles

| Domaine | Fonctionnalité | Accès joueur |
|---|---|---|
| Connexion | Auto-login à l'entrée dans un monde si le backend répond `UP` ; refresh automatique | `/phantasmon login` en secours |
| PC | 16 boîtes × 30 cases, équipe de 6, boîtes vrac ou équipes, boîtes nommées, recherche, glisser-déposer (déplacer ou échanger, sélection multiple), fiche complète, suppression avec confirmation | Bouton ⇄ du PC de Cobblemon (D-43), ou sa touche si attribuée |
| Création | Import Showdown (plusieurs Pokémon à la fois) dans une fenêtre de collage, vérifié en direct, avec aperçu du modèle | Bouton IMPORTER du PC |
| Édition | Surnom, niveau, sexe, chromatique, talent, objet, nature, Téracristal, téracristallisé d'office, IV/EV, 4 attaques, aperçu en direct | Bouton ÉDITER du PC |
| Ghost | Sortie/rappel du Pokémon en emplacement 1, suivi fluide, balade, animations de Poké Ball, formes, sexe et chromatique | Overlay Ghost (O, puis haut / bas, R) |
| Échange en direct | Invitation, choix des offres, double confirmation, échange atomique | Roue Cobblemon (**R**) uniquement |
| Échange asynchrone | Offre par UUID, acceptation ou annulation plus tard | Retiré du client (TODO-22) ; API REST conservée |
| Combat | Combat Ghost contre Ghost avec l'interface de Cobblemon, lobby (format Smogon ou Champions, simple ou double — double à tester en jeu —, intro, scène, terrain), mise en scène de Cobblemon Battle Showtime, chrono optionnel, abandon | Roue Cobblemon (**R**) uniquement |
| Spectateurs | Regarder un combat Ghost en cours, comme dans Cobblemon (D-31), aussi entre serveurs via le Global Hub ; rejoint en cours, il montre les Pokémon déjà sortis | Roue Cobblemon (**R**) → « Regarder le combat Ghost » |
| Construction du Hub | Chaque Anchor bâtit chez les clients du serveur le schematic de son hub en blocs client, incassables (D-34) | Automatique (`hub_schematics/hub_<nom>/`) |
| Plusieurs hubs | Créés / supprimés / rechargés par les admins, espaces séparés, un Anchor par hub et par joueur, sans chevauchement (D-35) | Gestionnaire des hubs (touche **H**) |
| Vocal du hub | Les membres d'un hub s'entendent en 3D depuis les avatars, avec Simple Voice Chat (facultatif, connecté sur le serveur de chacun) (D-36) ; validé en jeu | Touches de Simple Voice Chat |
| Modération du chat du hub | Rendre muet pour une durée, rétablir, verrouiller le chat, annonces (TODO-31) | `/phantasmon admin hub mute / unmute / lock` |
| Terrain visible alentour | Les joueurs du même serveur et, si un joueur y est, du Global Hub voient les Pokémon d'un combat sans le regarder (D-33) ; validé en jeu, à revoir | Automatique |
| Combat solo (admin) | Combat contre un miroir de son équipe, joué par l'IA de Cobblemon, regardable, non stocké (D-32) | `/phantasmon admin battle solo` |
| Avatars du hub : compatibilités | Icônes de Simple Voice Chat à côté du pseudo, pose du mod Crawl, empilement de Player Ladder, emotes d'Emotecraft (tous facultatifs) | 2026-11-10 |
| Gestionnaire des hubs | Joueurs : hubs (taille, construction, date, ancres), leurs ancres, pose avec aperçu (verte / rouge, boutons [Accepter] / [Annuler] du chat), suppression. Admins : en plus renommer, envoyer, copier depuis la zone en jeu ou retirer le schematic, relire, supprimer, créer, toutes les ancres de tous les serveurs ; onglets ajoutables par les add-ons. Remplace les commandes de gestion des hubs et des ancres | Touche **H** |
| API pour add-ons | `PhantasmonApi` : session, requêtes au backend, messages WebSocket, équipe Cobblemon, roues d'interaction sur d'autres entités, combat contre un PNJ, onglets du gestionnaire des hubs | Utilisée par Phantasmon Events |
| Apparences et récompenses | Filtres, coques lumineuses, auras, taille, intros et ambiances réservées, donnés par un admin (TODO-37) | Page Récompenses du menu |
| Replays | Chaque combat Ghost enregistré pour ses deux joueurs, liste des récents et favoris, partage à un joueur, lecture en jeu (pause, action ou tour précédent et suivant, ×1, ×2, ×5) | Menu **H** → Replays |
| Langues | Français et anglais | Langue du jeu |

## 3. Non implémenté (prévu par le CAD)

| Élément | Référence CAD | Commentaire |
|---|---|---|
| Limitation de débit par joueur | Partie 2 §13 | WebSocket limité (40 messages/s par connexion, SEC-5) ; rien côté REST (D-20) |
| Sauvegardes hors serveur | Partie 3 §I, Phase 10 | Backend en production sur Ubuntu (2026-10-19) avec sauvegarde quotidienne locale ; copie hors serveur à faire (TODO-16) ; pas d'archivage WAL (LIM-8) |
| Publication sur Modrinth | Partie 3 §J, Phase 10 | Publié sur CurseForge (un seul projet, bundle en fichier principal) ; Modrinth abandonné le 2026-12-14. Liste de contrôle dans `Phantasmon-Client/Documentation/publication/` |

## 4. Bugs connus, TODO et dette technique

Suivis dans [`known-issues.md`](known-issues.md) (identifiants `BUG-n`, `TODO-n`, `DEBT-n`, `LIM-n`).

## 5. Pistes envisagées (non engagées)

- Pathfinding Cobblemon pour les Ghost (actuellement : déplacement direct avec saut d'un bloc).
- Écran de connexion dédié ; autres paramètres (chrono par défaut…). L'adresse du backend se règle dans l'écran de paramètres (2026-11-10).
- Équipes multiples nommées (D-03).
- Hébergement définitif du backend (VPS ou autre) et stratégie de sauvegarde associée.

## 6. Indicateurs

| | Backend | Client |
|---|---|---|
| Tests automatisés 254 méthodes de test (JUnit 5 + Testcontainers, 2026-12-01) ; module Events : 519 (avec le jeu de trahison) | 82 méthodes de test (logique pure) |
| Migrations Flyway | V1 à V28 (V18-V19 et V22-V24 passés dans le module Events, qui a ses propres V1 à V14, D-41) | — |
| Mixins | — | 25 (dont 1 accesseur, 3 pour Battle Extras et 3 pour les apparences) ; ceux de la mise en scène sont dans Cobblemon Battle Showtime (D-37) |
| Langues | — | `fr_fr`, `en_us` (760 clés) |
