package org.example;

public final class MenuState implements GameState {

    @Override
    public void onEnter(GameEngine engine) {
        // Le jeu est en attente sur l'écran titre (pas de simulation active)
    }

    @Override
    public void handleInput(GameCommand cmd, GameEngine engine) {
        switch (cmd) {
            case START_GAME -> engine.setState(new PlayingState());
            case QUIT -> engine.requestQuit();
            default -> { }
        }
    }
}
