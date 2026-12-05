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

    public void startGame() {
        engine.handleInput(GameCommand.START_GAME);
    }

    public void replay() {
        engine.handleInput(GameCommand.REPLAY);
    }

    public void returnToMenu() {
        engine.handleInput(GameCommand.RETURN_MENU);
    }

    public void quit() {
        engine.handleInput(GameCommand.QUIT);
    }

    /** Clic de souris en (x, y) : déclenche le bouton touché sur l'écran titre / game over. */
    public void click(double x, double y) {
        GameCommand cmd = ScreenButtons.commandAt(engine.getState(), x, y);
        if (cmd != null) {
            engine.handleInput(cmd);
        }
    }

    public static double getRotationStep() {
        return ROTATION_STEP;
    }
}
