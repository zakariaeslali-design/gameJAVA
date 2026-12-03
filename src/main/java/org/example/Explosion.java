package org.example;

public final class Explosion implements GameEntity {

    static final double GROWTH_PER_TICK = 12.5;
    static final double MAX_RADIUS = Player.ORBIT_RADIUS;

    private final PolarPosition position = new PolarPosition(0.0, 0.0);
    private double radius = 0.0;
    private boolean alive = true;

    public double getRadius() {
        return radius;
    }

    @Override
    public PolarPosition getPosition() {
        return position;
    }

    @Override
    public void update() {
        radius += GROWTH_PER_TICK;
        if (radius >= MAX_RADIUS) {
            radius = MAX_RADIUS;
            alive = false;
        }
    }

    @Override
    public boolean isAlive() {
        return alive;
    }
}