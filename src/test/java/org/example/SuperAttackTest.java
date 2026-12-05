package org.example;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.Test;

/**
 * Tests de la super attaque du sprint 5 : charge (+10 par tue), refus sous 100,
 * remise a zero apres activation, et explosion qui tue dans son rayon mais pas dehors.
 */
class SuperAttackTest {

    private static final int CHARGE_PAR_TUE = 10;

    private static GameEngine moteur() {
        return moteur(3);
    }

    private static GameEngine moteur(int vies) {
        GameConfig config = new GameConfig();
        config.superChargePerKill = CHARGE_PAR_TUE;
        return new GameEngine(new Player(0.0, vies), new Random(0), config);
    }

    /** Ennemi immobile a r = 50, projectile a 10 unites de lui : le tir le tue. */
    private static void tuerUnEnnemi(GameEngine engine) {
        engine.addEntity(new Enemy(50.0, 0.0, 0.0));
        engine.addEntity(new Projectile(60.0, 0.0, 5.0));
        engine.checkCollisions();
        engine.cleanupEntities();
    }

    /** 10 ennemis tues = barre pleine (SUPER_MAX / charge par tue). */
    private static void chargerLaSuper(GameEngine engine) {
        for (int i = 0; i < GameEngine.SUPER_MAX / CHARGE_PAR_TUE; i++) {
            tuerUnEnnemi(engine);
        }
    }

    private static Explosion explosion(GameEngine engine) {
        List<Explosion> explosions = engine.getEntities().stream()
                .filter(e -> e instanceof Explosion)
                .map(e -> (Explosion) e)
                .toList();
        assertEquals(1, explosions.size(), "Le moteur doit contenir exactement une explosion");
        return explosions.getFirst();
    }

    // ---------- Charge de la barre ----------

    @Test
    void chaqueEnnemiTueAjouteDixPointsDeCharge() {
        GameEngine engine = moteur();
        assertEquals(0, engine.getSuperCharge());

        tuerUnEnnemi(engine);

        assertEquals(CHARGE_PAR_TUE, engine.getSuperCharge());
        assertEquals(1, engine.getScore());

        tuerUnEnnemi(engine);
        tuerUnEnnemi(engine);
        assertEquals(30, engine.getSuperCharge());
        assertEquals(3, engine.getScore());
    }

    @Test
    void laChargeVientDeLaConfigEtPasDuDefaut() {
        GameConfig config = new GameConfig();
        config.superChargePerKill = 25;
        GameEngine engine = new GameEngine(new Player(0.0, 3), new Random(0), config);

        tuerUnEnnemi(engine);

        assertEquals(25, engine.getSuperCharge(),
                "Le gain par tue doit venir de config.json, pas des 20 du GameConfig");
    }

    @Test
    void laChargePlafonneACent() {
        GameEngine engine = moteur();
        chargerLaSuper(engine);

        tuerUnEnnemi(engine); // 11e tue

        assertEquals(GameEngine.SUPER_MAX, engine.getSuperCharge(),
                "La barre ne doit jamais depasser SUPER_MAX");
    }

    @Test
    void laSuperNestPasPreteSousCent() {
        GameEngine engine = moteur();
        for (int i = 0; i < 9; i++) {
            tuerUnEnnemi(engine);
        }

        assertEquals(90, engine.getSuperCharge());
        assertFalse(engine.isSuperReady());
    }

    @Test
    void laSuperEstPreteACent() {
        GameEngine engine = moteur();
        chargerLaSuper(engine);

        assertEquals(GameEngine.SUPER_MAX, engine.getSuperCharge());
        assertTrue(engine.isSuperReady());
    }

    // ---------- Refus sous 100 ----------

    @Test
    void activerLaSuperSousCentNeFaitRien() {
        GameEngine engine = moteur();
        for (int i = 0; i < 9; i++) {
            tuerUnEnnemi(engine);
        }
        int entitesAvant = engine.getEntities().size();

        engine.activateSuper();

        assertEquals(90, engine.getSuperCharge(), "La charge ne doit pas bouger");
        assertEquals(entitesAvant, engine.getEntities().size(), "Aucune explosion ne doit apparaitre");
        assertTrue(engine.getEntities().stream().noneMatch(e -> e instanceof Explosion));
        assertFalse(engine.isSuperReady());
    }

    @Test
    void activerLaSuperRemetLaChargeAZero() {
        GameEngine engine = moteur();
        chargerLaSuper(engine);

        engine.activateSuper();

        assertEquals(0, engine.getSuperCharge(), "La barre se vide quand la super part");
        assertFalse(engine.isSuperReady());
        explosion(engine);
    }

    @Test
    void pasDeSuperApresLeGameOver() {
        GameEngine engine = moteur(1);
        chargerLaSuper(engine);
        engine.damagePlayer();
        assertTrue(engine.isGameOver());

        engine.activateSuper();

        assertEquals(GameEngine.SUPER_MAX, engine.getSuperCharge(), "La charge est conservee");
        assertTrue(engine.getEntities().stream().noneMatch(e -> e instanceof Explosion));
    }

    // ---------- Explosion : dedans / dehors ----------

    @Test
    void lExplosionTueDedansEtPasDehors() {
        GameEngine engine = moteur();
        chargerLaSuper(engine);
        engine.activateSuper();
        Explosion explosion = explosion(engine);
        Enemy dedans = new Enemy(100.0, 0.0, 0.0);   // immobile, a 100 du centre
        Enemy dehors = new Enemy(200.0, 0.0, 0.0);   // immobile, a 200 du centre
        engine.addEntity(dedans);
        engine.addEntity(dehors);
        int scoreAvant = engine.getScore();

        // Rayon = 0 a la naissance : personne n'est touche
        engine.checkExplosions();
        assertTrue(dedans.isAlive());
        assertTrue(dehors.isAlive());

        for (int i = 0; i < 10; i++) {
            explosion.update(); // 10 x 12.5 = rayon 125
        }
        engine.checkExplosions();

        assertFalse(dedans.isAlive(), "L'ennemi a r = 100 est dans le rayon de 125");
        assertTrue(dehors.isAlive(), "L'ennemi a r = 200 est hors du rayon de 125");
        assertEquals(scoreAvant + dedans.getScorePoints(), engine.getScore(),
                "L'ennemi tue par l'explosion rapporte ses points");
    }

    @Test
    void lesEnnemisTuesParLExplosionNeRechargentPasLaSuper() {
        GameEngine engine = moteur();
        chargerLaSuper(engine);
        engine.activateSuper();
        Explosion explosion = explosion(engine);
        engine.addEntity(new Enemy(100.0, 0.0, 0.0));

        for (int i = 0; i < 10; i++) {
            explosion.update();
        }
        engine.checkExplosions();

        assertEquals(0, engine.getSuperCharge(),
                "Sinon la super serait permanente : elle ne se recharge pas toute seule");
    }

    @Test
    void lExplosionGranditPuisDisparaitAuRayonMax() {
        GameEngine engine = moteur();
        chargerLaSuper(engine);
        engine.activateSuper();
        Explosion explosion = explosion(engine);
        assertEquals(0.0, explosion.getRadius(), 1e-9);

        for (int i = 0; i < 23; i++) {
            explosion.update();
        }
        assertTrue(explosion.isAlive());
        assertEquals(Explosion.MAX_RADIUS - Explosion.GROWTH_PER_TICK, explosion.getRadius(), 1e-9);

        explosion.update();

        assertFalse(explosion.isAlive(), "L'explosion s'arrete a MAX_RADIUS");
        assertEquals(Explosion.MAX_RADIUS, explosion.getRadius(), 1e-9);
    }
}
