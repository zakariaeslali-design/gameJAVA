package org.example;


public sealed interface GameEntity permits Player, Enemy, Projectile, Explosion, Drop {

    PolarPosition getPosition();

    void update();

    boolean isAlive();
}