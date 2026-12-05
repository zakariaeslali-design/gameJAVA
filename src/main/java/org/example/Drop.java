package org.example;

/**
 * Cœur qui apparaît sur l'orbite : le joueur le ramasse en passant dessus et gagne une vie.
 * Il reste quelques secondes, clignote pendant la dernière partie de sa durée de vie,
 * puis disparaît. Durées exprimées en ticks (60 ticks = 1 seconde).
 */
public final class Drop implements GameEntity {

    static final int LIFETIME_TICKS = 5 * 60;       // reste 5 secondes
    static final int BLINK_TICKS = 2 * 60;          // clignote pendant les 2 dernières secondes

    private final PolarPosition position;
    private int remainingTicks = LIFETIME_TICKS;
    private boolean alive = true;

    public Drop(double angle) {
        this.position = new PolarPosition(Player.ORBIT_RADIUS, angle);
    }

    @Override
    public PolarPosition getPosition() {
        return position;
    }

    @Override
    public void update() {
        if (!alive) {
            return;
        }
        remainingTicks--;
        if (remainingTicks <= 0) {
            alive = false;
        }
    }

    @Override
    public boolean isAlive() {
        return alive;
    }

    /** Retire le cœur (ramassé par le joueur). */
    public void collect() {
        alive = false;
    }

    public int getRemainingTicks() {
        return remainingTicks;
    }

    /** Vrai pendant la dernière partie de sa vie (la vue le fait clignoter). */
    public boolean isBlinking() {
        return remainingTicks <= BLINK_TICKS;
    }
}
