package org.example;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class GameStateTest {

    private GameEngine newEngineOnMenu() {
        GameEngine engine = new GameEngine(new Player(0.0, 3));
        engine.setState(new MenuState());
        return engine;
    }

    private void killPlayer(GameEngine engine) {
        for (int i = 0; i < 3; i++) {
            engine.damagePlayer();
        }
    }

    @Test
    void menuDoesNotRunTheSimulation() {
        GameEngine engine = newEngineOnMenu();
        engine.tick(10.0);
        // Seul le joueur existe : aucun ennemi n'est apparu pendant l'écran titre
        assertEquals(1, engine.getEntities().size());
    }

    @Test
    void menuIgnoresGameplayCommands() {
        GameEngine engine = newEngineOnMenu();
        double angleBefore = engine.getPlayer().getPosition().getAngle();

        engine.handleInput(GameCommand.MOVE_LEFT);
        engine.handleInput(GameCommand.SHOOT);

        assertInstanceOf(MenuState.class, engine.getState());
        assertEquals(angleBefore, engine.getPlayer().getPosition().getAngle());
        assertEquals(1, engine.getEntities().size());
    }

    @Test
    void startGameLeavesMenuForPlaying() {
        GameEngine engine = newEngineOnMenu();

        engine.handleInput(GameCommand.START_GAME);

        assertInstanceOf(PlayingState.class, engine.getState());
        assertFalse(engine.isGameOver());
    }

    @Test
    void quitFromMenuRequestsQuit() {
        GameEngine engine = newEngineOnMenu();
        assertFalse(engine.isQuitRequested());

        engine.handleInput(GameCommand.QUIT);

        assertTrue(engine.isQuitRequested());
    }

    @Test
    void losingLastLifeShowsGameOverScreen() {
        GameEngine engine = newEngineOnMenu();
        engine.handleInput(GameCommand.START_GAME);

        killPlayer(engine);

        assertInstanceOf(GameOverState.class, engine.getState());
        assertTrue(engine.isGameOver());
    }

    @Test
    void gameOverRecordsBestScore() {
        GameEngine engine = newEngineOnMenu();
        engine.handleInput(GameCommand.START_GAME);
        engine.addScore(7);

        killPlayer(engine);

        assertEquals(7, engine.getBestScore());
    }

    @Test
    void bestScoreIsKeptWhenNextGameIsWorse() {
        GameEngine engine = newEngineOnMenu();
        engine.handleInput(GameCommand.START_GAME);
        engine.addScore(7);
        killPlayer(engine);

        engine.handleInput(GameCommand.REPLAY);
        engine.addScore(3);
        killPlayer(engine);

        assertEquals(7, engine.getBestScore());
        assertEquals(3, engine.getScore());
    }

    @Test
    void replayRestartsAFreshGame() {
        GameEngine engine = newEngineOnMenu();
        engine.handleInput(GameCommand.START_GAME);
        engine.addScore(5);
        killPlayer(engine);

        engine.handleInput(GameCommand.REPLAY);

        assertInstanceOf(PlayingState.class, engine.getState());
        assertFalse(engine.isGameOver());
        assertEquals(0, engine.getScore());
        assertEquals(3, engine.getPlayer().getHealth());
        assertEquals(5, engine.getBestScore()); // le record de la session survit au rejouer
    }

    @Test
    void gameOverReturnsToMenu() {
        GameEngine engine = newEngineOnMenu();
        engine.handleInput(GameCommand.START_GAME);
        killPlayer(engine);

        engine.handleInput(GameCommand.RETURN_MENU);

        assertInstanceOf(MenuState.class, engine.getState());
    }

    @Test
    void gameOverCanQuit() {
        GameEngine engine = newEngineOnMenu();
        engine.handleInput(GameCommand.START_GAME);
        killPlayer(engine);

        engine.handleInput(GameCommand.QUIT);

        assertTrue(engine.isQuitRequested());
    }

    @Test
    void gameOverIgnoresMovementAndShooting() {
        GameEngine engine = newEngineOnMenu();
        engine.handleInput(GameCommand.START_GAME);
        killPlayer(engine);
        int entitiesBefore = engine.getEntities().size();

        engine.handleInput(GameCommand.MOVE_RIGHT);
        engine.handleInput(GameCommand.SHOOT);

        assertInstanceOf(GameOverState.class, engine.getState());
        assertEquals(entitiesBefore, engine.getEntities().size());
    }

    @Test
    void controllerKeysDriveTheScreens() {
        GameEngine engine = newEngineOnMenu();
        GameController controller = new GameController(engine);

        controller.startGame();
        assertInstanceOf(PlayingState.class, engine.getState());

        controller.returnToMenu();
        assertInstanceOf(MenuState.class, engine.getState());

        controller.quit();
        assertTrue(engine.isQuitRequested());
    }

    @Test
    void clickOnPlayButtonStartsTheGame() {
        GameEngine engine = newEngineOnMenu();
        GameController controller = new GameController(engine);
        ScreenButtons.Button play = ScreenButtons.PLAY;

        controller.click(play.x() + 5, play.y() + 5);

        assertInstanceOf(PlayingState.class, engine.getState());
    }

    @Test
    void clickOnQuitButtonRequestsQuit() {
        GameEngine engine = newEngineOnMenu();
        GameController controller = new GameController(engine);
        ScreenButtons.Button quit = ScreenButtons.QUIT_FROM_MENU;

        controller.click(quit.x() + 5, quit.y() + 5);

        assertTrue(engine.isQuitRequested());
    }

    @Test
    void clickOutsideButtonsDoesNothing() {
        GameEngine engine = newEngineOnMenu();
        GameController controller = new GameController(engine);

        controller.click(5, 5);

        assertInstanceOf(MenuState.class, engine.getState());
        assertFalse(engine.isQuitRequested());
    }

    @Test
    void clickOnReplayButtonRestartsAfterGameOver() {
        GameEngine engine = newEngineOnMenu();
        engine.handleInput(GameCommand.START_GAME);
        killPlayer(engine);
        GameController controller = new GameController(engine);
        ScreenButtons.Button replay = ScreenButtons.REPLAY;

        controller.click(replay.x() + 5, replay.y() + 5);

        assertInstanceOf(PlayingState.class, engine.getState());
        assertEquals(3, engine.getPlayer().getHealth());
    }

    @Test
    void noButtonsAreClickableDuringPlay() {
        assertNull(ScreenButtons.commandAt(new PlayingState(),
                ScreenButtons.PLAY.x() + 5, ScreenButtons.PLAY.y() + 5));
    }
}
