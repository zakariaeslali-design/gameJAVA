package org.example;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class DropTest {

    private static long count(GameEngine engine) {
        return engine.getEntities().stream().filter(e -> e instanceof Drop).count();
    }

    @Test
    void heartIsPlacedOnTheOrbit() {
        Drop drop = new Drop(1.0);
        assertEquals(Player.ORBIT_RADIUS, drop.getPosition().rayon());
        assertEquals(1.0, drop.getPosition().angle());
        assertTrue(drop.isAlive());
    }

    @Test
    void pickupAddsOneLife() {
        Player player = new Player(0.0, 3);
        GameEngine engine = new GameEngine(player);
        player.takeDamage(); // 2 vies
        engine.spawnHeart(0.0);

        engine.checkPickup();

        assertEquals(3, player.getHealth());
        assertTrue(engine.getEntities().stream().noneMatch(e -> e instanceof Drop d && d.isAlive()));
    }

    @Test
    void pickupRemovesTheHeart() {
        GameEngine engine = new GameEngine(new Player(0.0, 3));
        engine.spawnHeart(0.0);

        engine.checkPickup();
        engine.cleanupEntities();

        assertEquals(0, count(engine));
    }

    @Test
    void pickupDoesNotExceedMaxHealth() {
        Player player = new Player(0.0, 3); // vies pleines
        GameEngine engine = new GameEngine(player);
        engine.spawnHeart(0.0);

        engine.checkPickup();

        assertEquals(3, player.getHealth());
    }

    @Test
    void heartTooFarIsNotPickedUp() {
        Player player = new Player(0.0, 3);
        GameEngine engine = new GameEngine(player);
        player.takeDamage();
        engine.spawnHeart(Math.PI);

        engine.checkPickup();

        assertEquals(2, player.getHealth());
        assertEquals(1, count(engine));
    }

    @Test
    void pickupWorksOnBothSidesOfAngleZero() {
        // joueur juste avant 2PI, cœur juste après 0 (et inversement)
        Player player = new Player(2 * Math.PI - 0.05, 3);
        GameEngine engine = new GameEngine(player);
        player.takeDamage();
        engine.spawnHeart(0.05);
        engine.checkPickup();
        assertEquals(3, player.getHealth());

        Player player2 = new Player(0.05, 3);
        GameEngine engine2 = new GameEngine(player2);
        player2.takeDamage();
        engine2.spawnHeart(2 * Math.PI - 0.05);
        engine2.checkPickup();
        assertEquals(3, player2.getHealth());
    }

    @Test
    void angularDistanceIsCircular() {
        assertEquals(0.1, GameEngine.angularDistance(0.05, 2 * Math.PI - 0.05), 1e-9);
        assertEquals(Math.PI, GameEngine.angularDistance(0.0, Math.PI), 1e-9);
    }

    @Test
    void expiredHeartDisappears() {
        GameEngine engine = new GameEngine(new Player(Math.PI, 3));
        engine.spawnHeart(0.0);
        Drop drop = (Drop) engine.getEntities().stream().filter(e -> e instanceof Drop).findFirst().orElseThrow();

        for (int i = 0; i < Drop.LIFETIME_TICKS; i++) {
            drop.update();
        }
        assertFalse(drop.isAlive());

        engine.cleanupEntities();
        assertEquals(0, count(engine));
    }

    @Test
    void heartBlinksOnlyAtTheEndOfItsLife() {
        Drop drop = new Drop(0.0);
        assertFalse(drop.isBlinking());
        for (int i = 0; i < Drop.LIFETIME_TICKS - Drop.BLINK_TICKS; i++) {
            drop.update();
        }
        assertTrue(drop.isBlinking());
        assertTrue(drop.isAlive());
    }

    @Test
    void heartAppearsAfterTheConfiguredInterval() {
        GameConfig cfg = new GameConfig();
        cfg.heartInterval = 1.0; // entre 0,5 s et 1,5 s
        cfg.spawnInterval = 1000.0; // pas d'ennemis pendant le test
        GameEngine engine = new GameEngine(new Player(Math.PI, 3), new java.util.Random(1), cfg);

        for (int i = 0; i < 100; i++) { // 100 / 60 = 1,67 s
            engine.tick(1.0 / 60.0);
        }

        assertEquals(1, count(engine));
    }

    @Test
    void onlyOneHeartAtATime() {
        GameConfig cfg = new GameConfig();
        cfg.heartInterval = 0.1;
        cfg.spawnInterval = 1000.0;
        GameEngine engine = new GameEngine(new Player(Math.PI, 3), new java.util.Random(1), cfg);

        for (int i = 0; i < 120; i++) {
            engine.tick(1.0 / 60.0);
        }

        assertEquals(1, count(engine));
    }

    @Test
    void playerHealIsCappedAndReported() {
        Player player = new Player(0.0, 2);
        assertFalse(player.heal());
        player.takeDamage();
        assertTrue(player.heal());
        assertEquals(2, player.getHealth());
        assertEquals(2, player.getMaxHealth());
    }
}
