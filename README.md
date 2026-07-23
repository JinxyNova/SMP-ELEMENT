# MythicSMP

Plugin Paper pour serveur SMP : 29 armes et objets uniques.

## Ce qui est dedans

**Armes de base**
- 3 lances lançables : `lance_fer`, `lance_netherite`, `lance_celeste` (dégâts et cooldown croissants)
- `epee_feu` — Épée du Brasier : enflamme la cible + anneau de feu au sol
- `epee_glace` — Épée du Frimas : ralentit fortement la cible + gèle l'eau autour

**Objets mythiques de base**
- `gemme_feu` / `gemme_glace` — à fusionner avec l'épée correspondante pour renforcer ses effets
- `tete_admin` — casque cosmétique, régénération passive tant qu'il est porté
- `coeur_phenix` — ressuscite une fois avant une mort fatale, se consume après usage

**Combat corps-à-corps** (voir `CombatEffectsListener`)
- `marteau_guerre` — repousse les ennemis proches à chaque coup
- `faux_moisson` — bonus d'XP + chance de loot rare/épique à chaque kill
- `hache_tonnerre` — chance d'invoquer la foudre sur la cible
- `dague_poison` — empoisonne, le poison s'accumule à chaque coup
- `bouclier_miroir` — renvoie une partie des dégâts en bloquant
- `fouet` — attire la cible visée vers toi
- `gantelet_explosif` — chaque coup à mains nues crée une mini-explosion sans casser de blocs

**Distance**
- `arc_vent` — les flèches tirées repoussent violemment leur cible (voir `RangedEffectsListener`)

**Objets à lancer** (voir `ThrowableItemsListener`)
- `bombe_gel` — gèle l'eau et ralentit à l'impact
- `grenade_fumigene` — nuage de fumée qui aveugle
- `totem_soin` — zone de soin temporaire pour toi et tes alliés

**Utilitaires actifs** (voir `UtilityItemsListener`)
- `ancre_teleportation` — sneak+clic = pose un point de retour, clic normal = y retourner
- `boussole_tresor` — pointe vers la structure connue la plus proche
- `grappin` — te propulse vers le bloc visé
- `baton_teleportation_ennemi` — téléporte un joueur touché à un endroit aléatoire proche
- `fragment_etoile` — se consume pour donner un objet légendaire aléatoire
- `sac_rangement` — ouvre un coffre personnel de 36 cases (voir limite plus bas)
- `oeil_wither` — rend les entités proches visibles à travers les murs quelques secondes (voir `WitherEyeListener`)

**Passifs / portés** (voir `PassiveEquipmentTask`)
- `amulette_temps` — ralentit les mobs proches tant qu'elle est dans l'inventaire
- `couronne_roi` — booste la chance/XP des alliés proches tant qu'elle est portée
- `lanterne_ame` — repousse les mobs hostiles à proximité
- `elytres_vent` — boost de vitesse régulier en vol plané

## Ce qui n'est PAS dans ce lot

Tout ce qui était sur ta liste de départ est fait, et on est même allés au-delà avec l'histoire ci-dessous.

## Quêtes & Histoire — `/mythicquests`

Un seul menu (permission `mythicsmp.quests`, accessible à tous) avec 3 sections : quêtes journalières, quêtes hebdomadaires, et l'histoire. Une quête (ou un chapitre) qui a atteint son objectif passe **"prête à réclamer"** — clique dessus dans le menu pour toucher la récompense ; la progression seule ne paie pas automatiquement.

**Quêtes journalières** : 3 tirées chaque jour parmi 5 possibles (`quests/QuestPool.java`, liste `DAILY`), les mêmes pour tout le serveur ce jour-là.

**Quêtes hebdomadaires** : 2 tirées chaque semaine parmi 5 possibles (même fichier, liste `WEEKLY`), objectifs et récompenses plus généreux.

Les deux partagent le même moteur (`quests/QuestTrack.java`) — seule la fréquence de rotation change — et suivent automatiquement : tuer des monstres, miner du fer/diamant, infliger des dégâts avec une arme mythique, réussir une amélioration à la Forge, et vendre au Marché Mythique (compté à la vente **conclue**, pas à la simple mise en vente). Sauvegardé dans `quests_daily.yml` et `quests_weekly.yml`.

**L'histoire : "L'Héritage du Gardien Écarlate"** — 6 chapitres séquentiels (`story/StoryPool.java`) qui font rejouer, dans l'ordre, chacun des systèmes du plugin :

1. Éliminer 10 créatures
2. Achever un ennemi avec une arme mythique → offre une Gemme du Brasier
3. Réussir une amélioration à la Forge Mythique
4. Fusionner une gemme élémentaire sur une épée
5. Vendre un objet au Marché Mythique
6. Vaincre Le Gardien Écarlate → offre un Cœur du Phénix, fin de l'histoire (annoncée à tout le serveur)

Un joueur ne progresse que sur son chapitre courant ; les suivants restent verrouillés jusqu'à réclamation du précédent. Sauvegardé dans `story.yml`.

**Où sont branchés les hooks** : `QuestProgressListener` pour tout ce qui reste un event Bukkit générique (kill, minage, dégâts) ; directement dans `BossManager` (mort du boss), `ForgeManager` (amélioration réussie), `GemFusionListener` (fusion réussie) et `AuctionGuiListener` (vente conclue, côté vendeur) pour le reste — chacun appelle `questManager.addProgress(...)` et `storyManager.addProgress(...)` sans que le comportement existant de ces systèmes ait changé.

Pour ajouter une quête : une `QuestDefinition` de plus dans `QuestPool.java` (DAILY ou WEEKLY). Pour ajouter un chapitre : un `StoryChapter` de plus dans `StoryPool.java`. Si le type utilisé existe déjà, aucun autre changement de code n'est nécessaire.

## Le tableau de bord (scoreboard latéral)

Affiché automatiquement à la connexion, rafraîchi toutes les 5 secondes (`scoreboard/ScoreboardTask.java`) et instantanément après une réclamation de quête. Affiche :
- Le niveau du joueur (niveau d'XP vanilla)
- Le temps de jeu total (basé sur la statistique vanilla, donc déjà fiable même sans notre plugin)
- Les 3 quêtes du jour avec une coche (☐ en cours, ✔ vert prête à réclamer, ✔ grisée déjà réclamée)

C'est un affichage, pas un menu cliquable — pour agir sur les quêtes, `/mythicquests` reste le menu à utiliser. Pour changer ce qui s'affiche, tout est dans `ScoreboardManager.buildLines()`.

## Le Marché Mythique (économie entre joueurs)

Trois commandes, toutes en `mythicsmp.auction` (accessible à tous par défaut) :

- `/mythicsell <prix>` — met en vente l'objet tenu en main (toute la pile), le retire de ton inventaire
- `/mythicauction` — ouvre le marché en GUI, paginé automatiquement au-delà de 45 annonces. Clic sur une annonce d'un autre joueur = achat immédiat si tu as les fonds. Clic sur ta propre annonce = récupération gratuite (annulation)
- `/mythicbalance` — affiche ton solde

**La monnaie** est interne au plugin (pas de dépendance à Vault ou à un autre plugin d'économie) : tout le monde commence à 100 pièces, gagnées/dépensées uniquement via le marché pour l'instant. Fichiers de sauvegarde dans le dossier de données du plugin : `balances.yml` (soldes) et `auctions.yml` (annonces actives, y compris l'objet complet — donc rien n'est perdu si le serveur redémarre pendant qu'une annonce est en ligne).

Si tu veux relier ces pièces à d'autres sources (récompense de quête, vente de récolte, etc.), le point d'entrée est `EconomyManager.deposit(uuid, montant)` — appelable depuis n'importe quel autre listener.

## Le boss : Le Gardien Écarlate

`/mythicboss` (permission `mythicsmp.boss`, OP par défaut) l'invoque à ta position.

- Un seul exemplaire peut être en vie à la fois sur tout le serveur (évite le spam)
- 200 PV, dégâts renforcés, épée de netherite en main
- Barre de vie visible pour tous les joueurs à moins de 40 blocs
- Toutes les 3 secondes environ : 25% de chance de foudroyer un joueur proche au hasard, 15% de chance d'invoquer 2 zombified piglins en renfort
- À sa mort : loot garanti d'un objet Légendaire ou Mythique du registre, message annoncé à tout le serveur, 50 XP

Pour changer le boss plus tard (santé, apparence, capacités) : tout est dans `boss/BossManager.java` (stats de spawn) et `boss/BossAbilityTask.java` (les capacités pendant le combat). Pour ajouter un deuxième boss différent, dupliquer ces deux classes avec un autre `NamespacedKey` et une autre commande.

## La Forge Mythique

Clic droit sur une **table de forge (Smithing Table)** → ouvre notre menu à la place du menu vanilla.

- Case du milieu (rangée 2) : l'objet à améliorer
- Deux cases à côté : les matériaux requis
- L'enclume à droite : valide la recette

Deux types de recettes (voir `ForgeRecipeRegistry.java`) :
- **Progression de tier** : `lance_fer` → `lance_netherite` (2 débris de netherite + 4 lingots d'or), puis `lance_netherite` → `lance_celeste` (1 étoile du Nether + 4 diamants)
- **Amélioration en place** (3 diamants + 1 lingot de netherite) pour les 8 armes de combat restantes : marteau, faux, hache tonnerre, dague, bouclier miroir, fouet, gantelet, arc du vent — chacune devient strictement plus forte (knockback, chance de foudre, poison, reflet de dégâts, etc., voir le code de `CombatEffectsListener`/`RangedEffectsListener` pour le détail des valeurs)

Les épées élémentaires ne passent pas par la forge : elles gardent leur propre système de fusion de gemmes vu plus haut, pour ne pas avoir deux façons différentes de faire la même chose sur le même objet.

Pour ajouter une recette de tier plus tard : un `ForgeRecipe` de plus dans `ForgeRecipeRegistry`. Pour rendre un nouvel objet améliorable en place : ajouter son id dans `GENERIC_UPGRADE_IDS` du même fichier, puis lire `MythicItem.upgradedKey(plugin)` dans le listener concerné pour scaler l'effet.

## Commandes

- `/mythicgive <joueur> <id> [quantité]` — donne un objet (permission `mythicsmp.give`, OP par défaut)
- `/mythiclist` — liste tous les ids disponibles (accessible à tous)
- `/mythicboss` — invoque Le Gardien Écarlate (permission `mythicsmp.boss`, OP par défaut)
- `/mythicsell <prix>`, `/mythicauction`, `/mythicbalance` — voir la section Marché Mythique plus bas
- `/mythicquests` — voir la section Quêtes Journalières plus bas

## Comment fusionner une gemme avec une épée

1. Tiens la gemme en main principale
2. Mets l'épée élémentaire correspondante en main secondaire (offhand, touche F par défaut)
3. Sneak (accroupi) + clic droit

## Compiler le plugin (sans rien installer chez toi)

Comme pour ton projet précédent, tout passe par GitHub Actions :

1. Crée un repo GitHub et mets-y tout ce dossier (`pom.xml`, `.github/`, `src/`)
2. Push sur la branche `main`
3. Onglet **Actions** du repo → l'action "Build MythicSMP" tourne automatiquement
4. Une fois terminée (icône verte), ouvre le run → section **Artifacts** en bas de page → télécharge `MythicSMP-plugin`, ça contient `MythicSMP.jar`
5. Mets ce `.jar` dans le dossier `plugins/` de ton serveur Paper, relance le serveur

## Limite connue : le Sac de Rangement

Son contenu est gardé en mémoire tant que le serveur tourne, mais **n'est pas sauvegardé sur disque** — un redémarrage du serveur le vide. Le brancher sur une vraie sauvegarde (fichier ou base de données) serait une bonne prochaine étape si tu comptes l'utiliser sérieusement.

## Où ajouter un nouvel objet plus tard

1. Crée sa classe dans `items/weapons/` ou `items/mythic/` (copie une classe existante comme modèle, ex: `FireSwordItem.java`)
2. Ajoute une ligne `register(new TonNouvelItem(plugin));` dans `ItemRegistry.java`
3. Si l'objet a un comportement actif (au clic, à l'impact, etc.), ajoute la logique dans un listener existant ou crée-en un nouveau dans `listeners/` et enregistre-le dans `MythicSMP.onEnable()`

Rien d'autre à toucher — le registre et les commandes s'adaptent automatiquement.

## Notes techniques

- Ciblé pour Paper API `1.21.4` (compatible 26.2, l'API plugin n'a pas changé depuis la 1.21 selon Mojang)
- Tout l'état des objets (id, amélioration de gemme) est stocké en `PersistentDataContainer`, jamais dans le nom affiché — donc renommer un item en enclume ne casse rien
- Si le premier build GitHub Actions échoue, regarde le log de l'étape "Build with Maven" : ce sera probablement un nom de particule ou d'enchantement à ajuster selon la version exacte de Paper que tu utilises (ces noms bougent parfois d'une version à l'autre)
