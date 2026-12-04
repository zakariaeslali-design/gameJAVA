package org.example;

/**
 * Reçoit les commandes du joueur (bouger, tirer) et les transmet au moteur.
 */
public class GameController {

    private static final double ROTATION_STEP = Math.PI / 36;

    private final GameEngine engine;

    public GameController(GameEngine engine) {
        this.engine = engine;
    }

    public void moveLeft() {
        engine.handleInput(GameCommand.MOVE_LEFT);
    }

    public void moveRight() {
        engine.handleInput(GameCommand.MOVE_RIGHT);
    }

    public void shoot() {
        engine.handleInput(GameCommand.SHOOT);
    }

    public void switchWeapon() {
        engine.handleInput(GameCommand.SWITCH_WEAPON);
    }

    public void activateSuper() {
        engine.handleInput(GameCommand.ACTIVATE_SUPER);
    }

    public static double getRotationStep() {
        return ROTATION_STEP;
    }
}
