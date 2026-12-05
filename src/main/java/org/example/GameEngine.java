package org.example;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;


public class GameEngine {

    private int score;
    private final Player player;
    private final List<GameEntity> entities;
    private boolean gameOver;
    private WeaponType weapon = WeaponType.SIMPLE;
    static final double COLLISION_THRESHOLD = 15.0;
    static final double ENEMY_SPEED = 10.0;
    static final double PROJECTILE_SPEED = 5.0;
    static final double SPAWN_INTERVAL = 2.0;
    // Ecart d'angle entre les 3 projectiles du tir triple (15 degres)
    static final double TRIPLE_SHOT_SPREAD = Math.PI / 12;

    private final Random random;
    private double spawnTimer;
    static final int SUPER_MAX = 100;
    private int superCharge;
    private final GameConfig config;
    private WavesConfig waves;
    private int waveIndex;
    private int spawnedInWave;
    private GameState state = new PlayingState();
    private int bestScore;
    private boolean quitRequested;

    // Drop cœur : apparition à intervalle aléatoire autour de config.heartInterval
    static final double PICKUP_ANGLE = 0.12; // écart d'angle (rad) sous lequel le joueur ramasse le cœur
    private final Random heartRandom = new Random();
    private double heartTimer;
    private double nextHeartInterval = -1;

    public GameEngine(Player player) {
        this(player, new Random(), new GameConfig());
    }

    public GameEngine(Player player, Random random) {
        this(player, random, new GameConfig());
    }

    public GameEngine(Player player, Random random, GameConfig config) {
        this.player = player;
        this.random = random;
        this.config = config;
        this.entities = new ArrayList<>();
        this.entities.add(player);
        this.gameOver = false;
    }
    
    public Player getPlayer() {
        return player;
    }

    public List<GameEntity> getEntities() {
        return Collections.unmodifiableList(entities);
    }

    public void addEntity(GameEntity entity) {
        entities.add(entity);
    }

    public boolean isGameOver() {
        return gameOver;
    }

    public void setGameOver(boolean gameOver) {
        this.gameOver = gameOver;
    }

    public int getScore() {
        return score;
    }

    public void damagePlayer() {
        if (gameOver) {
            return;
        }
        player.takeDamage();
        if (!player.isAlive()) {
            gameOver = true;
            setState(new GameOverState());
        }
    }

    public void addScore(int points) {
        score += points;
    }

    public void tick(double delta) {
        if (gameOver || !state.shouldTick()) {
            return;
        }

        for (GameEntity entity : entities) {
            entity.update();
        }

        // Toutes les 2 secondes, un nouvel ennemi apparaît
        spawnTimer += delta;
        double interval = currentInterval();
        if (spawnTimer >= interval) {
            spawnNext();
            spawnTimer -= interval;
        }

        updateHeartSpawn(delta);
        checkPickup();
        checkCollisions();
        checkExplosions();
        checkEscapes();
        cleanupEntities();
    }

    public WeaponType getWeapon() {
        return weapon;
    }

    // Passe a l'arme suivante (SIMPLE -> TRIPLE -> SIMPLE ...)
    public void switchWeapon() {
        WeaponType[] weapons = WeaponType.values();
        weapon = weapons[(weapon.ordinal() + 1) % weapons.length];
    }

    // Tire avec l'arme choisie : 1 projectile (SIMPLE) ou 3 projectiles (TRIPLE)
    public void playerShoot() {
        if (gameOver) {
            return;
        }

        PolarPosition playerPos = player.getPosition();
        switch (weapon) {
            case SIMPLE -> spawnProjectile(playerPos.angle());
            case TRIPLE -> {
                // Les trois tirs partent de la position du joueur ; les deux lateraux
                // derivent en courbe (angleOffset) puis se rejoignent au centre
                spawnProjectile(playerPos.angle(), -TRIPLE_SHOT_SPREAD);
                spawnProjectile(playerPos.angle(), 0.0);
                spawnProjectile(playerPos.angle(), TRIPLE_SHOT_SPREAD);
            }
        }
    }

    // Cree un projectile qui part de la position du joueur avec l'angle donne
    private void spawnProjectile(double angle) {
        spawnProjectile(angle, 0.0);
    }

    private void spawnProjectile(double angle, double angleOffset) {
        entities.add(new Projectile(Player.ORBIT_RADIUS, angle, PROJECTILE_SPEED, angleOffset));
    }

    void checkCollisions() {
        for (GameEntity a : entities) {
            if (!(a instanceof Projectile projectile) || !projectile.isAlive()) {
                continue;
            }
            for (GameEntity b : entities) {
                if (!(b instanceof Enemy enemy) || !enemy.isAlive()) {
                    continue;
                }
                double d = projectile.getPosition().distanceTo(enemy.getPosition());
                if (d <= enemy.getCollisionRadius()) {
                    projectile.deactivate();
                    enemy.takeDamage();
                    if (!enemy.isAlive()) {
                        addScore(enemy.getScorePoints());
                        superCharge = Math.min(SUPER_MAX, superCharge + config.superChargePerKill);
                    }
                    break;
                }
            }
        }
    }

    // Crée un ennemi au centre du cercle
    void spawnEnemy(double angle) {
        EnemyType[] types = EnemyType.values();
        EnemyType type = types[random.nextInt(types.length)];
        entities.add(EnemyFactory.creerEnemy(type, angle));
    }

    // Si un ennemi atteint le bord du cercle : il meurt et le joueur perd une vie
    void checkEscapes() {
        for (GameEntity e : entities) {
            if (e instanceof Enemy enemy
                    && enemy.isAlive()
                    && enemy.getPosition().getRayon() >= Player.ORBIT_RADIUS) {
                enemy.die();
                damagePlayer();
            }
        }
    }

    void cleanupEntities() {
        entities.removeIf(e -> !(e instanceof Player) && !e.isAlive());
    }
    public int getSuperCharge() {
        return superCharge;
    }

    public boolean isSuperReady() {
        return superCharge >= SUPER_MAX;
    }

    public void activateSuper() {
        if (gameOver || !isSuperReady()) {
            return;
        }
        entities.add(new Explosion());
        superCharge = 0;
    }

    void checkExplosions() {
        for (GameEntity a : entities) {
            if (!(a instanceof Explosion explosion) || !explosion.isAlive()) {
                continue;
            }
            for (GameEntity b : entities) {
                if (b instanceof Enemy enemy
                        && enemy.isAlive()
                        && enemy.getPosition().distanceTo(explosion.getPosition()) <= explosion.getRadius()) {
                    enemy.die();
                    addScore(enemy.getScorePoints());
                }
            }
        }
    }

    // ===== Drop cœur =====

    // Un seul cœur à la fois ; intervalle entre 0,5x et 1,5x heartInterval (tiré au hasard)
    private void updateHeartSpawn(double delta) {
        if (config.heartInterval <= 0 || hasHeart()) {
            return;
        }
        if (nextHeartInterval < 0) {
            nextHeartInterval = config.heartInterval * (0.5 + heartRandom.nextDouble());
        }
        heartTimer += delta;
        if (heartTimer >= nextHeartInterval) {
            spawnHeart(heartRandom.nextDouble() * 2 * Math.PI);
            heartTimer = 0.0;
            nextHeartInterval = -1;
        }
    }

    // Crée un cœur sur l'orbite à l'angle donné
    void spawnHeart(double angle) {
        entities.add(new Drop(angle));
    }

    private boolean hasHeart() {
        for (GameEntity e : entities) {
            if (e instanceof Drop d && d.isAlive()) {
                return true;
            }
        }
        return false;
    }

    // Ecart d'angle circulaire (toujours entre 0 et PI) : fonctionne de part et d'autre de 0 / 2PI
    static double angularDistance(double a, double b) {
        double diff = Math.abs(a - b) % (2 * Math.PI);
        return diff > Math.PI ? 2 * Math.PI - diff : diff;
    }

    // Si le joueur passe sur un cœur : +1 vie (plafonnée au maximum) et le cœur disparaît
    void checkPickup() {
        for (GameEntity e : entities) {
            if (e instanceof Drop drop
                    && drop.isAlive()
                    && angularDistance(player.getPosition().angle(), drop.getPosition().angle()) <= PICKUP_ANGLE) {
                player.heal();
                drop.collect();
            }
        }
    }

    public void setWaves(WavesConfig waves) {
        this.waves = waves;
    }

    private boolean wavesActive() {
        return waves != null && waveIndex < waves.waves.size();
    }

    private double currentInterval() {
        return wavesActive() ? waves.waves.get(waveIndex).interval : config.spawnInterval;
    }

    private void spawnNext() {
        double angle = random.nextDouble() * 2 * Math.PI;
        if (!wavesActive()) {
            spawnEnemy(angle);
            return;
        }
        WavesConfig.Wave w = waves.waves.get(waveIndex);
        entities.add(EnemyFactory.creerEnemy(EnemyType.valueOf(w.type), angle));
        spawnedInWave++;
        if (spawnedInWave >= w.count) {
            waveIndex++;
            spawnedInWave = 0;
        }
    }

    public GameState getState() {
        return state;
    }

    public void setState(GameState newState) {
        this.state = newState;
        this.state.onEnter(this);
    }

    public void handleInput(GameCommand cmd) {
        state.handleInput(cmd, this);
    }

    public int getBestScore() {
        return bestScore;
    }

    public void updateBestScore() {
        if (score > bestScore) {
            bestScore = score;
        }
    }

    public boolean isQuitRequested() {
        return quitRequested;
    }

    public void requestQuit() {
        this.quitRequested = true;
    }

    public void reset() {
        this.score = 0;
        this.superCharge = 0;
        this.spawnTimer = 0.0;
        this.heartTimer = 0.0;
        this.nextHeartInterval = -1;
        this.waveIndex = 0;
        this.spawnedInWave = 0;
        this.gameOver = false;
        this.weapon = WeaponType.SIMPLE;
        this.player.reset(0.0);
        this.entities.clear();
        this.entities.add(player);
    }

}