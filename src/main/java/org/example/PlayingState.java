package org.example;

public final class PlayingState implements GameState {

    @Override
    public void onEnter(GameEngine engine) {
        engine.reset();
    }

    @Override
    public void handleInput(GameCommand cmd, GameEngine engine) {
        switch (cmd) {
            case MOVE_LEFT -> engine.getPlayer().move(-GameController.getRotationStep());
            case MOVE_RIGHT -> engine.getPlayer().move(GameController.getRotationStep());
            case SHOOT -> engine.playerShoot();
            case SWITCH_WEAPON -> engine.switchWeapon();
            case ACTIVATE_SUPER -> engine.activateSuper();
            case RETURN_MENU -> engine.setState(new MenuState());
            case QUIT -> engine.requestQuit();
            default -> { }
        }
    }

    @Override
    public boolean shouldTick() {
        return true;
    }
}
