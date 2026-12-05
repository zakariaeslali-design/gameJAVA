package org.example;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Random;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Test d'integration du sprint 5 : les configs JSON sont chargees, le moteur fait
 * apparaitre les vagues, le joueur tire, les tues chargent la super attaque,
 * l'explosion nettoie l'ecran et la barre repart de zero.
 */
class SuperAttackIntegrationTest {

    @TempDir
    Path dossier;

    @Test
    void unePartieCourteChargeLaSuperPuisLExplosionNettoieLEcran() throws IOException {
        // 1. Les deux configs du sprint viennent de vrais fichiers JSON
        Path configFile = dossier.resolve("config.json");
        Files.writeString(configFile, """
                { "spawnInterval": 1.5, "superChargePerKill": 10,
                  "heartInterval": 12.0, "difficulty": 1.0 }
                """, StandardCharsets.UTF_8);
        Path wavesFile = dossier.resolve("waves.json");
        Files.writeString(wavesFile, """
                { "waves": [ { "type": "BASIQUE", "count": 30, "interval": 0.1 } ] }
                """, StandardCharsets.UTF_8);

        GameConfig config = ConfigLoader.load(configFile);
        WavesConfig waves = ConfigLoader.loadWaves(wavesFile);
        Player player = new Player(0.0, 5);
        GameEngine engine = new GameEngine(player, new Random(7), config);
        engine.setWaves(waves);

        // 2. Boucle de jeu : a chaque tick on vise un ennemi different, donc les
        //    projectiles arrivent en rafale une cinquantaine de ticks plus tard
        Set<Enemy> vises = Collections.newSetFromMap(new IdentityHashMap<>());
        for (int tick = 0; tick < 400 && !engine.isSuperReady(); tick++) {
            Enemy cible = ennemiLePlusEloigneNonVise(engine, vises);
            if (cible != null) {
                viser(player, cible.getPosition().getAngle());
                engine.playerShoot();
                vises.add(cible);
            }
            engine.tick(0.1);
        }

        assertTrue(engine.isSuperReady(), "10 ennemis tues doivent charger la super attaque");
        assertEquals(GameEngine.SUPER_MAX, engine.getSuperCharge());
        assertTrue(engine.getScore() >= 10, "Au moins 10 ennemis doivent etre tombes");
        assertFalse(engine.isGameOver(), "Aucun ennemi ne doit avoir atteint l'orbite");
        assertTrue(engine.getEntities().stream().noneMatch(e -> e instanceof Enemy && !e.isAlive()),
                "Les ennemis morts doivent etre nettoyes par le tick");

        // 2b. On laisse les derniers tirs en vol arriver au centre : sinon ils
        //     tueraient encore des ennemis pendant l'explosion et rechargeraient la barre
        for (int tick = 0; tick < 120 && resteDesProjectiles(engine); tick++) {
            engine.tick(0.1);
        }
        assertFalse(resteDesProjectiles(engine));

        // 3. Deux temoins immobiles pour rendre le rayon de l'explosion deterministe
        Enemy dedans = new Enemy(100.0, 0.0, 0.0);
        Enemy dehors = new Enemy(295.0, 0.0, 0.0);
        engine.addEntity(dedans);
        engine.addEntity(dehors);
        int scoreAvant = engine.getScore();

        engine.activateSuper();

        assertEquals(0, engine.getSuperCharge(), "La super se vide quand on l'utilise");
        assertEquals(1, nombreExplosions(engine));

        // 4. L'explosion grandit et tue ce qui est dans son rayon, pas au-dela
        for (int tick = 0; tick < 23; tick++) {
            engine.tick(0.1); // rayon = 23 x 12.5 = 287.5
        }

        assertFalse(dedans.isAlive(), "L'ennemi a r = 100 est dans le rayon de l'explosion");
        assertTrue(dehors.isAlive(), "L'ennemi a r = 295 est encore hors du rayon");
        assertTrue(engine.getScore() >= scoreAvant + dedans.getScorePoints(),
                "Les tues de l'explosion rapportent leurs points");

        // 5. Pas de seconde super : la barre est vide
        engine.activateSuper();

        assertEquals(0, engine.getSuperCharge());
        assertEquals(1, nombreExplosions(engine), "Une super vide ne cree pas d'explosion");
    }

    /** Tourne le joueur pour que son tir parte dans la direction de l'ennemi. */
    private static void viser(Player player, double angle) {
        double delta = angle - player.getPosition().getAngle();
        while (delta > Math.PI) {
            delta -= 2 * Math.PI;
        }
        while (delta < -Math.PI) {
            delta += 2 * Math.PI;
        }
        player.move(delta);
    }

    private static Enemy ennemiLePlusEloigneNonVise(GameEngine engine, Set<Enemy> vises) {
        Enemy meilleur = null;
        for (GameEntity e : engine.getEntities()) {
            if (e instanceof Enemy ennemi && ennemi.isAlive() && !vises.contains(ennemi)
                    && (meilleur == null
                        || ennemi.getPosition().getRayon() > meilleur.getPosition().getRayon())) {
                meilleur = ennemi;
            }
        }
        return meilleur;
    }

    private static boolean resteDesProjectiles(GameEngine engine) {
        return engine.getEntities().stream().anyMatch(e -> e instanceof Projectile && e.isAlive());
    }

    private static long nombreExplosions(GameEngine engine) {
        return engine.getEntities().stream().filter(e -> e instanceof Explosion).count();
    }
}
