# Revue finale du projet : Orbit Invasion

Bilan des 5 sprints et revue du sprint 5
Revue faite par : Salah
Équipe : Zakariae, Amine, Bilal, Salah

## Résultat global

Le projet est terminé et jouable de bout en bout : écran titre → partie → game over → rejouer ou retour au menu. Le jeu propose 3 types d'ennemis (vitesses, points de vie et rayons de collision distincts), deux armes, une super attaque chargée par les ennemis tués, un cœur à ramasser sur l'orbite, des valeurs d'équilibrage dans un fichier `config.json`, des vagues dans `waves_config.json` et un jar qui démarre `GameApp`.

Le code est découpé en 33 classes dans `org.example`, sans dépendance à JavaFX dans le moteur : `GameEngine` ne connaît ni `Canvas` ni `Stage`, ce qui permet de le tester entièrement en JUnit. La suite compte **97 tests dans 12 classes**, tous verts.

## Définition de « terminé » (projet entier)

- [x] Le code compile : `javac` sur les 33 fichiers de `src/main/java` (JDK 21) ; `mvn clean compile` à relancer sous JDK 25 avant le merge
- [x] Les tests passent : 97/97 via la JUnit Console (JDK 21) ; `mvn clean test` à relancer sous JDK 25
- [x] Le jeu se lance : `mvn javafx:run` (documenté dans le README)
- [x] Le diagramme UML du sprint est à jour avec le code : `umldiagram/umlsprint5.png` (classes) et `umldiagram/sequencesuper.png` (séquence super attaque)
- [x] Le README reste valable : lancement, test console, construction du jar, `CREDITS` Kenney CC0
- [x] Le README documente les touches : fait par Bilal (`c3d0661`, PR #15) — titre, description du jeu, section `Touches`, section `Tests`
- [x] Commit sur sa branche, relecture rapide, merge sur `main`

## Bilan par sprint

| Sprint | Objectif | Statut | Points clés |
|---|---|---|---|
| 1 | Bases du jeu en console | Terminé | Moteur, `tick(delta)`, entités, `PolarPosition`, `Main` |
| 2 | Fenêtre graphique et contrôles | Terminé | JavaFX, `GameView`/`GraphicalView`, clavier, tir |
| 3 | Jeu jouable | Terminé | Collisions, ennemis échappés, vies, score, HUD |
| 4 | Variété des ennemis et vrais assets | Terminé | `EnemyFactory` + `MovementStrategy`, sprites, 60 FPS |
| 5 | Super attaque, cœur, menus, config, finitions | Terminé | `Explosion`, `Drop`, `GameState`, JSON, jar, sprite du cœur |

## Revue par tâche — sprint 5

| Tâche | Responsable | Statut | Remarque |
|---|---|---|---|
| Charge de la super attaque (`superCharge`, plafond 100) | Zakariae | Fait | Incrémentée dans `checkCollisions()` avec `config.superChargePerKill`, jamais par l'explosion |
| `activateSuper()` + `Explosion` et son effet | Zakariae | Fait | Refus si la barre n'est pas pleine ou après game over, rayon qui grandit de 12,5 par tick jusqu'à 300, ennemis tués dans le rayon et score ajouté |
| `GameConfig` + `ConfigLoader` + `waves_config.json` | Zakariae | Fait | Lecture disque → ressource embarquée → valeurs par défaut, `IOException` et JSON cassé gérés |
| Touche `S` + barre de charge dans le HUD | Amine | Fait | `ACTIVATE_SUPER` dans `KeyboardInputHandler`, `GameController` et `PlayingState`, barre qui change de couleur quand elle est pleine |
| Animation de l'explosion | Amine | Fait | Onde de choc qui grandit et s'estompe dans `GraphicalView` |
| `GameState` (sealed) + `MenuState` / `PlayingState` / `GameOverState` | Amine | Fait | `shouldTick()` vrai uniquement en jeu, transitions par `handleInput` |
| `Drop` + apparition aléatoire + `checkPickup()` + plafond de vies | Bilal | Fait | Un seul cœur à la fois, écart d'angle circulaire (`angularDistance`), plafonné par `Player.heal()` |
| Écran titre et écran game over | Bilal | Fait | Boutons dessinés et cliquables via `ScreenButtons` (mêmes rectangles pour le dessin et le clic), meilleur score de session |
| Sprite du cœur + clignotement et retour visuel | Salah | Fait | `images/heart.png` (128×128, fond transparent) chargé par `AssetLoader`, contour blanc, reflet, clignotement les 2 dernières secondes, forme de secours si l'image manque |
| Équilibrage + packaging du jar | Salah | Fait | `superChargePerKill` 20→10, `spawnInterval` 1,8→1,5, `heartInterval` 15→12, `mainClass` = `GameApp`, `config.json`/`waves_config.json` embarqués |
| README (titre, description, touches, tests) | Bilal | Fait | Commit `c3d0661` (PR #15) sur `main` : section `Touches` ajoutée, `R` retirée de `KeyboardInputHandler` (rejouer passe par Entrée) |
| Tests du sprint (super attaque, cœur, loader, intégration) | Salah | Fait | 19 tests écrits : `SuperAttackTest` (11), `ConfigLoaderTest` (7), `SuperAttackIntegrationTest` (1) ; `DropTest` (12) et `GameStateTest` (17) relus et exécutés avec les siens |
| UML du sprint 5 | Salah | Fait | `umlsprint5.png` + `sequencesuper.png` |
| Revue finale du projet | Salah | Fait | Ce document |

## Tests (97 tests, 12 classes)

| Classe de test | Tests | Couverture |
|---|---|---|
| `GameStateTest` | 17 | États, transitions, `shouldTick`, menu / jeu / game over |
| `GameEngineTest` | 16 | Tir, collisions, échappés, nettoyage, score, game over, spawn |
| `DropTest` | 12 | Placement sur l'orbite, ramassage, retrait, plafond de vies, expiration, clignotement, angle 0/2π |
| `SuperAttackTest` | 11 | Charge par tué, plafond, refus, activation, rayon, pas de recharge par l'explosion |
| `PlayerShootingTest` | 11 | Arme par défaut, tir simple, tir triple, convergence, bascule, blocage après game over |
| `EnemyFactoryTest` | 10 | Attributs de chaque type, tank à 3 PV, stratégie dédiée, spawn au centre |
| `ConfigLoaderTest` | 7 | Config complète, fichier manquant, config partielle, JSON cassé, disque prioritaire, vagues |
| `PlayerTest` | 4 | Rotation, bornes d'angle, dégâts, vies |
| `PolarPositionTest` | 3 | Coordonnées cartésiennes, distances |
| `MovementStrategyTest` | 3 | Les 3 stratégies pour un delta donné |
| `EnemyCollisionRadiusTest` | 2 | Rayon du tank, rayon par défaut |
| `SuperAttackIntegrationTest` | 1 | Partie complète : config sur disque → vagues → 10 tués → super → explosion avec témoins |

## Architecture

- **Interface scellée + `switch` exhaustif** : `GameEntity` (`Player`, `Enemy`, `Projectile`, `Explosion`, `Drop`) et `GameState` (`MenuState`, `PlayingState`, `GameOverState`). Ajouter une entité ou un état casse la compilation jusqu'à ce que la vue ou le moteur soit mis à jour, ce qui a évité les oublis entre les deux branches du sprint 5.
- **Fabrique** (`EnemyFactory`) et **stratégies** (`MovementStrategy` + 3 implémentations) : ajouter un type d'ennemi ne touche pas `GameEngine`.
- **État** (`GameState`) : le moteur ne teste plus `gameOver` partout, c'est l'état qui décide s'il faut faire avancer la simulation et quelles commandes sont acceptées.
- **Configuration externe** : `GameConfig` et `WavesConfig` remplis par `ConfigLoader` (disque, sinon ressource du jar, sinon valeurs par défaut). On peut équilibrer le jeu sans recompiler.
- **Chargement d'assets unique** : `AssetLoader` met les images en cache au démarrage ; chaque `draw*` a une forme de secours si une image manque.

## Bugs connus et points relevés

- **`GameConfig.difficulty` n'est utilisée nulle part** : la valeur est lue, testée par `ConfigLoaderTest`, mais le moteur ne la consulte jamais. Elle n'a donc aucun effet sur le jeu : à brancher (vitesse d'ennemis ou cadence de spawn) ou à retirer du fichier.
- **Constantes mortes dans `GameEngine`** : `COLLISION_THRESHOLD` (15,0) et `ENEMY_SPEED` (10,0) ne sont plus référencées depuis le sprint 4 ; `SPAWN_INTERVAL` (2,0) n'est plus utilisée que par `GameEngineTest`, le moteur passant par `config.spawnInterval`. À nettoyer pour ne pas laisser croire que ces valeurs pilotent le jeu.
- **`README.md` : touches documentées, écrans non** : Bilal a ajouté le titre, la description du jeu, la section `Touches` (←/→, Espace, W, S, Entrée, M/Échap, Q) et la section `Tests` (`c3d0661`, PR #15), donc le manque signalé au sprint 4 est réglé ; il ne décrit toujours pas le fonctionnement des écrans titre et game over ni la structure du projet. Dans le même commit, la touche `R` a été retirée de `KeyboardInputHandler` : rejouer passe uniquement par Entrée.
- **`ConsoleView` en retard** : elle n'affiche ni l'arme sélectionnée ni la charge de la super attaque (déjà signalé au sprint 4).
- **`GraphicalView.drawEnemy()`** : le commentaire dit que les sprites pointent vers le centre alors que les ennemis vont vers l'extérieur ; `drawProjectile()` ne fait toujours pas pivoter le sprite du laser selon son angle (point relevé au sprint 4, non corrigé).
- **`Vector2D`** : classe du sprint 1 « pour plus tard », jamais utilisée dans le code final.
- **`Drop` compte en ticks** : `LIFETIME_TICKS = 300` et `update()` ignore `delta`. Correct avec la boucle à 60 Hz de `GameApp`, mais la durée du cœur changerait si la cadence changeait.
- **Apparition du cœur non déterministe** : `heartRandom` n'est pas injectable (contrairement à `random`), donc `DropTest` appelle `spawnHeart()` directement et l'apparition automatique n'est pas couverte par un test.
- **Fin des vagues** : une fois `waves_config.json` épuisé, le moteur revient au spawn aléatoire à `config.spawnInterval`. Comportement volontaire, mais non documenté.
- **Équilibrage** : après une super attaque, des projectiles encore en vol peuvent tuer des ennemis et recharger la barre (charge remontée à 40 % constatée en test manuel). La règle « l'explosion ne recharge pas la barre » est respectée, mais ce cas limite rend la super un peu plus fréquente qu'annoncé.
- **Environnement de build** : le pom cible Java 25 ; `mvn clean package` doit être lancé avec un JDK 25 (Eclipse), pas le JDK 21 par défaut de la machine. JavaFX n'est pas embarqué dans le jar : lancement par `mvn javafx:run` ou avec `--module-path`, comme indiqué dans le README.

## Ce qui a bien marché

- Le découpage moteur / vue / contrôleur a tenu jusqu'au bout : le moteur reste testable sans JavaFX, ce qui a permis 97 tests sans interface graphique.
- Les interfaces scellées ont rendu les ajouts d'entités (`Explosion`, `Drop`) et d'états explicites : le compilateur signale les `switch` à compléter, ce qui a évité les régressions entre les branches de Zakariae, Bilal et Salah.
- La configuration JSON a permis d'équilibrer le jeu sans recompiler et de tester le moteur avec des valeurs connues (`ConfigLoaderTest`, `SuperAttackIntegrationTest`).
- Les formes de secours des `draw*` et le cache d'`AssetLoader` font que le jeu ne plante jamais à cause d'une image manquante.

## Ce qui peut être amélioré

- Brancher `difficulty` et supprimer les constantes mortes, pour que `config.json` soit la seule source des valeurs de jeu.
- Compléter le README sur les écrans (titre, game over) et la structure, et `ConsoleView` (arme, super).
- Faire pivoter le sprite du projectile et corriger le commentaire de `drawEnemy()`.
- Rendre `heartRandom` injectable pour tester l'apparition du cœur comme le reste du moteur.
- Idées en réserve du backlog : pause (`PausedState`), autres drops, ennemi boss, sauvegarde du meilleur score, sons.

## Conclusion

Le projet est validé : les 5 sprints sont livrés et fusionnés, le jeu est complet du menu au game over, l'équilibrage et le packaging du jar sont faits, et les 97 tests couvrent le moteur, les entités du sprint 5 et une partie complète. Les points restants (`difficulty`, constantes mortes, `ConsoleView`, écrans du README) sont des finitions et ne bloquent pas la livraison.
