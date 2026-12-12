# Dragon Queen — Étapes 1 à 4 (base, origine, progression, HUD, arbre de compétences)

## Statut honnête
- Code **écrit mais NON compilé et NON testé** (pas de réseau pour Gradle dans la session de génération).
- `gradle.properties` contient `REMPLACER` pour Loader / Loom / Fabric API / Java : à remplir avec les valeurs
  de https://fabricmc.net/develop pour Minecraft 26.3. Aucune version n'a été inventée.
- Les noms de classes suivent les noms officiels Mojang (Minecraft 26.x non obfusqué). Points les plus
  susceptibles de demander un ajustement :
  1. `OriginSelectionScreen.render(...)` / `GuiGraphics` (API de rendu)
  2. `ModPackets` (`Identifier`, `StreamCodec`) et `PayloadTypeRegistry.playS2C()/playC2S()`
  3. `DragonQueenCommand.isAdmin(...)` (API de permissions)
  4. `build.gradle` : id du plugin Loom (`net.fabricmc.fabric-loom`) et déclarations de dépendances

Conseil : génère un projet vide avec le générateur de template de fabricmc.net/develop, garde son
`build.gradle`, `gradle.properties` et son wrapper, et copie seulement `src/` de ce zip dedans.

## Ce que fait l'étape 1
- Premier lancement dans un monde : écran noir/violet « HUMAIN / DRAGON » (Échap désactivé).
- Choix validé **côté serveur** (origine valide, impossible de changer une fois choisie), sauvegardé immédiatement.
- Sauvegarde : un JSON par joueur dans `<monde>/dragonqueen/players/`, écriture atomique, copie `.bak`,
  fichier corrompu mis de côté (`.corrupt-…`), sauvegarde groupée toutes les 5 min, à la déconnexion et à l'arrêt.
- Synchronisation de l'origine serveur -> client à la connexion et après chaque changement.
- Commandes (opérateur niveau 2) : `/dragonqueen race get <joueur>`, `race set <joueur> human|dragon`,
  `race reset <joueur>` puis `race reset <joueur> confirm`, `/dragonqueen help`.
  Journal des actions admin : `<monde>/dragonqueen/admin-actions.log`.

## Ajouté aux étapes 2-3
- Progression Dragon de naissance : 5 stades, niveaux 1-100, XP (gagnée en tuant des mobs, plafonnée par kill),
  points de compétence (1 par niveau, +2 par stade), évolution automatique selon le niveau (10 / 25 / 45 / 70).
- Énergie draconique : max selon le stade, régénération 1x/s, sauvegardée, synchronisée.
- Humain : aucune progression possible (vérifié aussi au chargement : un fichier truqué est remis à zéro).
- HUD noir/violet (stade, niveau, énergie, XP, points) pour les Dragons uniquement.
- Sauvegarde à chaque niveau/stade, au changement de dimension, déconnexion, arrêt, et toutes les 5 min.
- Commandes : `evolve <joueur> 1-5`, `xp add|set`, `level set`, `skillpoints add`, `info` (+ `race`, `help`).
- `tests/ProgressionCheck.java` : 13 vérifications de la logique de progression, PASSÉES (javac + java,
  sans Minecraft). Lancer : `javac -d out src/main/java/com/dragonqueen/data/Origin.java
  src/main/java/com/dragonqueen/data/PlayerData.java src/main/java/com/dragonqueen/progression/Progression.java
  tests/ProgressionCheck.java && java -cp out ProgressionCheck`
- Points API à vérifier à la compilation : `HudElementRegistry`/`VanillaHudElements` (HUD),
  `ServerEntityCombatEvents.AFTER_KILLED_OTHER_ENTITY`, `ServerEntityWorldChangeEvents`,
  `ServerPlayer.sendSystemMessage`.

## Étape 4 : lisibilité + arbre de compétences
- Écran de choix et HUD refaits : une information par ligne, texte blanc sur fond sombre, plus de chevauchement.
- Touche **H** (catégorie « Dragon Queen » dans Options > Commandes) : ouvre l'arbre, Dragons de naissance seulement.
- 6 branches, 28 compétences, prérequis (stade, niveau, compétence précédente), coûts, achat et
  réinitialisation (avec confirmation) **validés côté serveur**, sauvegarde immédiate à chaque achat.
- **Seules 2 compétences ont un effet réel pour l'instant** : Réserve draconique (+10 % d'énergie max/niveau)
  et Flux draconique (+10 % de régénération/niveau). Les 26 autres sont affichées « Bientôt disponible »
  et refusées par le serveur : elles seront activées avec le pouvoir correspondant.
- Pas encore : animation de déblocage, coût de réinitialisation configurable (la réinitialisation rend
  tous les points), arbre de l'Humain infecté, liens dessinés entre compétences.
- `tests/SkillsCheck.java` : 20 vérifications passées (achats, prérequis, remboursement, triche, données corrompues).

## Étape 5 : arbre en réseau
- L'arbre (touche H) est maintenant une carte : glisser pour déplacer, molette pour zoomer, mini-carte
  en bas à gauche, nœuds reliés par des lignes, 6 raretés (petit, moyen, majeur, rare, légendaire, ultime).
- Les positions sont calculées automatiquement depuis les prérequis (`skills/SkillLayout.java`) :
  ajouter une compétence dans `Skills.java` suffit à la placer sur la carte.
- Le réseau compte 28 nœuds pour l'instant ; il grossira avec les pouvoirs réels. Seuls 2 nœuds ont un effet.
- `tests/SkillLayoutCheck.java` : vérifie positions, absence de chevauchement, prérequis, 6 raretés.
- API à surveiller à la compilation : `MouseButtonEvent` (clic, glisser), `mouseScrolled`.

## Étape 6 : correctifs
- Un nouveau Dragon reçoit 3 points de compétence au départ (les Dragons déjà créés : `/dragonqueen skillpoints add @s 10`).
- 6 compétences réelles : Réserve et Flux draconiques (énergie), Griffes acérées (+10 % dégâts), Agilité draconique
  (+6 % vitesse), Vitalité royale (+1 cœur), Écailles royales (+1 armure). Appliquées côté serveur via les attributs
  Minecraft (`effects/SkillEffects.java`), idempotent, rafraîchi chaque seconde (couvre mort, dimension, reconnexion).
- Chaque stade donne +1 cœur et +0,5 dégât (stades 2 à 5).
- Aura de particules violettes autour des Dragons, plus dense à chaque stade (visible de tous).
- Interface : style commun `client/UiStyle.java` (cadre à double bordure, dégradés, barres graduées, coins dorés).
- PAS ENCORE FAIT : skin / modèle 3D qui évolue (cornes, queue, ailes). C'est l'étape suivante.

## Pas encore fait (étapes suivantes)
Pouvoirs, Queen's Blade, vol, dragon, arbre de compétences, infection,
modèles 3D, touches, commandes `infection`, `power`, `blade`, `dragon`, `reload`/config.

## Test à faire (étape 1)
1. `./gradlew build` puis `./gradlew runClient`.
2. Créer un monde : l'écran de choix doit apparaître. Choisir DRAGON.
3. `/dragonqueen race get @s` -> `dragon`. Quitter, rouvrir : pas de nouvel écran, même origine.
4. `/dragonqueen race reset @s` puis `... confirm` : au prochain rejoin, l'écran revient.
5. Serveur dédié : `./gradlew runServer`, vérifier le dossier `dragonqueen/players/` dans le monde.
