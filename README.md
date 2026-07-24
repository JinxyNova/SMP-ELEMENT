# MythicSMP

Plugin Paper (1.21) pour serveur SMP ajoutant une petite économie interne et
quatre systèmes de contenu qui s'appuient dessus.

## ⚠️ À propos de la compilation

Ce projet a été reconstruit intégralement dans un environnement sans accès à
`repo.papermc.io` ni Maven Central (réseau restreint). Le code a donc été
écrit et relu à la main (imports croisés vérifiés un par un, signatures de
méthodes contrôlées) mais **n'a pas pu être compilé avec `mvn package`**
avant livraison. Avant de le mettre en prod :

```bash
mvn clean package
```

et corrige les éventuelles erreurs mineures de compilation (souvent des
imports oubliés ou des méthodes d'API légèrement différentes selon ta
version exacte de Paper).

## Systèmes inclus

### 1. Économie — "l'Or Brillant"
Monnaie interne au plugin (pas de Vault, pas d'argent réel), persistée dans
`data/economie.yml`.
- `/mythicsolde [joueur]` — consulte un solde.
- `/mythicargent <joueur> <montant>` — crédite un joueur (permission
  `mythicsmp.economy.admin`).

### 2. Forge d'Amélioration
Améliore n'importe quel objet mythique du registre d'un palier de rareté
(Commun → Rare → Épique → Légendaire → Mythique), en consommant matériaux +
Or Brillant, avec une chance de réussite qui diminue à mesure que l'objet
devient rare. En cas d'échec, les ressources sont perdues quand même — c'est
le risque de la forge. Le niveau de forge (+1 à +4) est stocké directement
dans l'objet (PersistentDataContainer), donc n'importe quel objet mythique
du registre est forgeable sans code dédié.
- `/mythicforge` — ouvre la GUI.

### 3. Boss custom "Le Roi Déchu"
Un Wither personnalisé invocable via un totem consommable
(`Totem du Roi Déchu`, clic droit au sol). Un seul boss actif à la fois,
cooldown de 30 minutes après sa mort. Trois capacités aléatoires déclenchées
toutes les 5 secondes (onde de choc qui repousse, invocation de sbires,
éclair ciblé sur un joueur proche). Boss bar visible par tous les joueurs du
monde. À sa mort, tous les joueurs ayant participé au combat reçoivent de
l'Or Brillant et ont une chance de recevoir un objet légendaire/mythique du
registre.

### 4. Marché entre Joueurs
Annonces à prix fixe, persistées dans `data/marche.yml` (les ItemStack sont
sérialisés en Base64 pour conserver tout le NBT). GUI paginée (45 annonces
par page).
- `/marche` — ouvre le marché.
- `/marchevendre <prix>` — met en vente l'objet actuellement en main.
- `/marcheretirer` — retire ta première annonce active et récupère l'objet.

### 5. Quêtes Journalières
3 quêtes aléatoires par joueur, régénérées automatiquement à chaque nouveau
jour (tuer des monstres, miner, pêcher, vaincre le Roi Déchu). Progression
suivie via les événements du jeu, réclamation des récompenses en Or Brillant
directement dans la GUI.
- `/mythicquetes` — ouvre tes quêtes du jour.

### Bonus : commande admin objets
- `/mythicitem <id> [joueur]` — donne un objet mythique par son id
  (permission `mythicsmp.item.admin`). Ids disponibles dans
  `items/Ids.java`.

## Structure du projet

```
src/main/java/com/merci/mythicsmp/
├── MythicSMP.java              # classe principale, câblage onEnable/onDisable
├── economy/                    # EconomyManager, EconomyCommand
├── items/                      # ItemRarity, MythicItem, GenericMythicItem,
│                                # ItemRegistry, Ids, ItemGiveCommand
├── utils/                      # ItemIdentifier (id persistant sur un ItemStack)
└── systems/
    ├── forge/                  # ForgeCost, ForgeManager, ForgeHolder, ForgeGUI,
    │                           # ForgeListener, ForgeCommand
    ├── boss/                   # BossManager, BossSummonListener, BossDefeatedEvent
    ├── market/                 # MarketListing, MarketManager, MarketHolder,
    │                           # MarketGUI, MarketListener, MarketCommand
    └── quests/                 # QuestType, Quest, QuestManager, QuestHolder,
                                 # QuestGUI, QuestListener, QuestCommand
```

## Note sur le registre d'objets

Pour rester autonome (sans dépendre de classes non fournies), `ItemRegistry`
n'utilise que `GenericMythicItem` : un objet mythique "passif" (nom, lore,
rareté, brillance, id persistant). Les comportements spéciaux au clic ou au
combat pour des objets spécifiques (ex: le grappin qui propulse, l'arc du
vent, etc.) ne sont **pas encore implémentés** — seul le totem d'invocation
du boss a un comportement branché (`BossSummonListener`). Pour ajouter un
comportement à un objet existant, crée un `Listener` qui vérifie l'id de
l'objet cliqué via `ItemIdentifier.getId(plugin, item)` et branche-le dans
`MythicSMP.onEnable()`, sur le modèle de `BossSummonListener`.

## Compte tenu des permissions par défaut

- `mythicsmp.economy.admin` → op
- `mythicsmp.item.admin` → op
