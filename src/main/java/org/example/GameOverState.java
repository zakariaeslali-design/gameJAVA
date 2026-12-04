package org.example;

public final class GameOverState implements GameState {

    @Override
    public void onEnter(GameEngine engine) {
        engine.updateBestScore();
    }

    @Override
    public void handleInput(GameCommand cmd, GameEngine engine) {
        switch (cmd) {
            case REPLAY, START_GAME -> engine.setState(new PlayingState());
            case RETURN_MENU -> engine.setState(new MenuState());
            case QUIT -> engine.requestQuit();
            default -> { }
        }
    }
}
