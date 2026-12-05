## Lancer le jeu

```bash
git pull
mvn javafx:run
```

## Lancer le test console

```bash
mvn compile
java -cp target/classes org.example.Main
```

## Construire le jar

```bash
mvn clean package
```

Le jar `target/app-1.0-SNAPSHOT.jar` demarre `org.example.GameApp`.

Les valeurs de jeu sont dans `config.json` et `waves_config.json` (a la racine du depot) :
elles sont lues en priorite depuis le dossier courant, sinon depuis les copies embarquees
dans le jar. Le jeu demarre donc meme si les fichiers ne sont pas a cote du jar.

JavaFX n'est pas inclus dans le jar : pour le lancer, ajouter les modules JavaFX au module
path (ou utiliser simplement `mvn javafx:run`) :

```bash
java --module-path <dossier-des-jars-javafx> --add-modules javafx.controls,javafx.graphics -jar target/app-1.0-SNAPSHOT.jar
```

## CREDITS

* Assets graphiques : **Space Shooter Redux** par Kenney (https://kenney.nl/assets/space-shooter-redux), licence CC0 1.0 Universal.
