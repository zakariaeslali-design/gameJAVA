# Revue du sprint 4 : Orbit Invasion

Sprint 4 : variété des ennemis et vrais assets
Revue faite par : Amine
Équipe : Zakariae, Amine, Bilal, Salah

## Résultat global

Toutes les tâches prévues au sprint 4 (y compris les améliorations ajoutées en cours de sprint : fond spatial, passage à 60 FPS et visée affinée) sont terminées et fusionnées sur `main`. Le jeu propose désormais 3 types d'ennemis aux trajectoires, points de vie et tailles distincts, deux modes de tir (simple et triple à trajectoire courbe) ainsi que des sprites complets issus du pack Kenney.

## Définition de « terminé »

- [x] Le code compile : `mvn clean compile`
- [x] Les tests passent : `mvn clean test` (7 classes de tests unitaires actives via surefire 3.2.5)
- [x] Le jeu se lance : `mvn javafx:run`
- [x] Le diagramme UML du sprint est à jour avec le code (`umldiagram/umlsprint4.png`)
- [x] Le README reste valable et inclut la section `CREDITS` (Kenney CC0)
- [x] Commit sur sa branche, relecture rapide, merge sur `main`

## Revue par tâche

| Tâche | Responsable | Statut | Remarque |
|---|---|---|---|
| `MovementStrategy` + `Radial`, `Sinuous`, `Accelerated` | Zakariae | Fait | Implémentations découplées et branchées dans `Enemy.update()` |
| Tests des 3 stratégies (`MovementStrategyTest`) | Zakariae | Fait | 3 tests unitaires validant chaque calcul de déplacement |
| Revue du sprint 3 (`review-sprint3.md`) | Zakariae | Fait | Validée et présente à la racine du dépôt |
| `EnemyType` + `EnemyFactory` | Amine | Fait | Enum (`BASIQUE`, `RAPIDE`, `TANK`), fabrique non instanciable avec `switch` exhaustif Java 25, PV multiples pour le tank |
| `AssetLoader` + sprite joueur + fond spatial | Amine | Fait | Préchargement unique en cache (`src/main/resources/images/`), orientation du vaisseau vers le centre, fond en mosaïque, formes de secours si image absente, crédits dans `README.md` |
| Passage à 60 FPS et rotation affinée | Amine | Fait | Boucle à pas fixe `1/60s` dans `GameApp`, recalibrage des vitesses, `ROTATION_STEP = Math.PI / 36` dans `GameController` |
| Sprites ennemis + sprite projectile | Salah | Fait | Un sprite par `EnemyType` dimensionné selon le rayon de collision + sprite projectile avec fallback |
| Rayons de collision par type | Salah | Fait | `BASIQUE = 15.0`, `RAPIDE = 12.0`, `TANK = 30.0`, utilisé dans `GameEngine.checkCollisions()` + `EnemyCollisionRadiusTest` (2 tests) |
| Tirs du joueur (`WeaponType`, tir simple / triple, touche `W`) | Bilal | Fait | Tir triple à trajectoire courbe convergente dans `Projectile`, changement d'arme dans `GameEngine`/`GameController`/`KeyboardInputHandler` et affiché dans le HUD |
| Tests du sprint 4 (`EnemyFactoryTest`, `PlayerShootingTest`) | Bilal | Fait | 10 tests sur la fabrique et le tank + 11 tests sur les armes et les trajectoires courbes |
| UML du sprint 4 (`umldiagram/umlsprint4.png`) | Bilal | Fait | Diagramme de classes complet incluant Factory, Strategy, `WeaponType` et `AssetLoader` |

## Tests (testeur du sprint : Bilal)

- [x] `MovementStrategyTest` (3 tests) : `RadialMovement`, `SinuousMovement`, `AcceleratedMovement`
- [x] `EnemyFactoryTest` (10 tests) : attributs de chaque type, taille du tank, spawn au centre, stratégie dédiée par ennemi, 3 PV du tank, vie non négative, accélération, constructeur privé
- [x] `PlayerShootingTest` (11 tests) : arme par défaut, tir simple, tir triple partant de la position du joueur, écart latéral et convergence au centre, bascule d'arme (`switchWeapon`), blocage après game over, collision sur les côtés, `GameController`
- [x] `EnemyCollisionRadiusTest` (2 tests) : impact à distance 25 sur rayon 30, raté sur rayon par défaut 15
- [x] Non-régression des sprints 1 à 3 : `PolarPositionTest` (3), `PlayerTest` (4), `GameEngineTest` (16)

## Ce qui a bien marché

- L'architecture orientée objet (`EnemyFactory` + `MovementStrategy`) a permis d'ajouter 3 types d'ennemis et leurs rayons de collision sans complexifier `GameEngine`.
- La création rapide de `AssetLoader` et de `EnemyType` a permis à Salah et Bilal d'enchaîner leurs tâches sans blocage.
- Le passage à 60 FPS avec pas de rotation à 5° et tir triple courbe a nettement amélioré les sensations de jeu.

## Bugs connus et points relevés

- **Constantes inutilisées dans `GameEngine`** : `COLLISION_THRESHOLD` (`15.0`) et `ENEMY_SPEED` (`10.0`) ne sont plus référencées depuis le passage à `enemy.getCollisionRadius()` et `EnemyFactory`. À nettoyer au sprint 5.
- **Commentaire inexact dans `GraphicalView.drawEnemy()`** : le commentaire indique que les sprites ennemis pointent vers le centre alors qu'ils avancent vers l'extérieur ; de plus, `drawProjectile()` ne fait pas encore pivoter le sprite laser selon son angle.
- **Synchronisation mineure de l'UML (`umlsprint4.png`)** : `Projectile` y conserve ses anciens attributs sans `startRadius`, `targetAngle` et `angleOffset` ajoutés lors de la mise à jour du tir triple courbe. À intégrer dans l'UML final du sprint 5.
- **`ConsoleView` et `README.md`** : `ConsoleView` n'affiche pas encore l'arme sélectionnée, et `README.md` ne documente pas encore les touches de contrôle (prévu dans le README final du sprint 5).
- **`mainClass` du `pom.xml`** : `maven-jar-plugin` pointe toujours sur `org.example.Main` au lieu de `org.example.GameApp` (planifié au sprint 5).

## Points d'attention pour le sprint 5

- **Coordination obligatoire sur `GameEntity` (`sealed`) et `GraphicalView`** : Zakariae (`Explosion`) et Bilal (`Drop`) vont ajouter de nouvelles classes dans `permits`. Celui qui modifie `GameEntity` doit ajouter un `case` temporaire dans le `switch` de `GraphicalView` pour que `main` reste toujours compilable.
- **Priorité sur `GameState`** : livrer l'interface scellée `GameState` et ses 3 états en début de sprint pour débloquer les écrans Titre et Game Over de Bilal.
- **Faire valider les diagrammes UML du sprint 5** (états `GameState`, séquence super attaque, classes `Drop`/`Explosion`) par l'enseignant avant de coder.
- **Penser au `git pull`** avant toute modification sur `GameEngine`, `GameApp`, `GraphicalView`, `GameEntity` et `pom.xml`.

## Conclusion

Le sprint 4 est validé : les patterns Factory et Strategy sont en place, le rendu utilise des sprites complets à 60 FPS et la couverture de tests unitaires est solide. On peut démarrer le sprint 5 (super attaque, drop cœur, états/menus, configuration JSON et finitions).