# DArena

**Arènes PvP structurées** : région définie, kit imposé, combat en
free-for-all sans jamais de vraie mort. Comble volontairement le vide
laissé par [DDuel](../DDuel), qui n'a délibérément aucune arène — ceux
qui veulent un vrai combat encadré (kit, zone dédiée, plusieurs joueurs)
ont DArena, ceux qui veulent un duel spontané là où ils se trouvent ont
DDuel.

## Fonctionnalités

- **`/arena create <nom>`** (admin) : crée une arène à partir de ta
  sélection [DWorldEdit](../DWorldEdit) courante (les deux coins de la
  région) — même principe que [DGuard](../DGuard) pour ses régions
  protégées.
- **`/arena setkit <nom>`** (admin) : le kit de l'arène = ton inventaire
  actuel (prépare-le, puis lance la commande).
- **`/arena setspawn <nom>`** (admin) : point d'apparition = ta position.
- **`/arena join <nom>`** : ton inventaire est sauvegardé, tu reçois le
  kit, tu es téléporté au spawn de l'arène.
- **Jamais de vraie mort** : tout dégât fatal en arène est intercepté
  (comme DDuel) — le joueur est éliminé (renvoyé, inventaire restauré,
  soigné), pas tué pour de vrai. Sortir des limites de l'arène à pied
  déclenche aussi une élimination automatique.
- **`/arena leave`** : quitte volontairement, inventaire restauré.

## Intégration DAPI

DArena **dépend directement** de DAPI (`depend: [DAPI]`) : c'est le seul
moyen pour un autre plugin de savoir si un joueur combat en arène.
`softdepend: [DWorldEdit]` influence l'ordre de chargement pour que
`SelectionService` soit prêt au moment où un admin utilise
`/arena create`.

- **Consomme `SelectionService`** (DWorldEdit, optionnel) : uniquement
  pour `/arena create` — sans DWorldEdit, impossible de créer de
  *nouvelles* arènes, mais celles déjà créées continuent de fonctionner
  normalement (join/leave/combat).
- **Fournit `ArenaService`** : `isInArena(playerId)` — un futur DCombat
  pourrait s'en servir pour exclure les kills d'arène des vraies
  statistiques PvP, ou DBounty pour refuser une réclamation de prime
  en arène. Pas encore branché ailleurs, brique prête à l'emploi.

## Commandes

| Commande | Description |
|---|---|
| `/arena join <nom>` | Rejoint une arène. |
| `/arena leave` | Quitte l'arène en cours. |
| `/arena list` | Liste les arènes. |
| `/arena create <nom>` | Crée depuis ta sélection DWorldEdit (admin). |
| `/arena setkit <nom>` | Kit = ton inventaire actuel (admin). |
| `/arena setspawn <nom>` | Point d'apparition = ta position (admin). |
| `/arena delete <nom>` | Supprime une arène (admin). |

## Permissions

| Permission | Défaut | Description |
|---|---|---|
| `darena.use` | `true` | Rejoindre et quitter une arène. |
| `darena.admin` | `op` | Créer, configurer et supprimer des arènes. |

## Configuration (`config.yml`)

```yaml
storage:
  type: local   # local ou mysql
```

## Compiler le projet

Dépend de l'API Spigot 26.1.2 et, en `provided`, de DAPI :

```
cd ../DAPI && mvn install
cd ../DArena && mvn clean package
```

Pour créer des arènes, il faut aussi [DWorldEdit](../DWorldEdit) installé.
Voir [`libs/README.md`](libs/README.md) pour la mise en place de l'API Spigot.

## Roadmap / idées d'extension

- Modes équipe (pas seulement FFA) et files d'attente avec seuil minimum
  de joueurs.
- Classement `/arena top` (victoires par élimination), via un stockage
  dédié aux stats plutôt qu'à la définition des arènes.

## Licence

MIT — voir [`LICENSE`](LICENSE).
