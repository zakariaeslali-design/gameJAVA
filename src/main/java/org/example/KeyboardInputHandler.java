package org.example;

import javafx.event.EventHandler;
import javafx.scene.input.KeyEvent;


/* Flèche gauche / droite : tourner. Espace : tirer. W : changer d'arme. S : super attaque.
 * Entrée : jouer / rejouer. M ou Échap : retour au menu. Q : quitter. */

public class KeyboardInputHandler implements EventHandler<KeyEvent> {

    private final GameController controller;

    public KeyboardInputHandler(GameController controller) {
        this.controller = controller;
    }

    @Override
    public void handle(KeyEvent event) {
        switch (event.getCode()) {
            case LEFT -> controller.moveLeft();
            case RIGHT -> controller.moveRight();
            case SPACE -> controller.shoot();
            case W -> controller.switchWeapon();
            case S -> controller.activateSuper();
            case ENTER -> controller.startGame();
            case R -> controller.replay();
            case M, ESCAPE -> controller.returnToMenu();
            case Q -> controller.quit();
            default -> { }
        }
    }
}
