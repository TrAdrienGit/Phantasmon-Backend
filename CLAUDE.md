# Phantasmon Backend : contexte pour Claude

Service Spring Boot autonome (PostgreSQL, Flyway), source de vérité de Phantasmon.

## Fiche du projet
| Réglage | Valeur |
|---|---|
| Diffusion | GitHub public |
| Branche principale | main |
| Commit | après validation |
| Push | avec le commit |
| Déploiement | automatique, sauf `--migrate-db` (demander) |
| Release | sur ordre |
| Version | `build.gradle` |
| Langue du code et des commits | anglais |
| Langue de la documentation | français |
| Licence | Apache-2.0 |

## Commandes
- Tests : `./gradlew test` (Testcontainers, Docker lancé).
- `./gradlew publishToMavenLocal` avant de compiler le module d'Events.
- Déploiement : `scripts/deploy-ubuntu.sh` (`--no-events` retire les add-ons). Avant un changement de schéma, sauvegarder
  la base du serveur.

## Règle propre
Chaque migration Flyway met à jour `Documentation/reference/database-schema.md` (tableaux, diagramme, historique) dans
le même changement. Ne jamais modifier une migration appliquée, même un commentaire.

Dépôt public : aucun nom civil, adresse, chemin local ni secret dans les fichiers.

## Règles pour les agents
@Documentation/agents/backend-agent-context.md
