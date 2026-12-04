package org.example;

public sealed interface GameState permits MenuState, PlayingState, GameOverState {

    void onEnter(GameEngine engine);

    void handleInput(GameCommand cmd, GameEngine engine);

    default boolean shouldTick() {
        return false;
    }
}
