package org.example;

/**
 * Position des boutons des écrans titre et game over, et commande associée à un clic.
 * Classe sans JavaFX : la vue dessine les boutons avec ces mêmes rectangles,
 * donc dessin et clic ne peuvent pas se désynchroniser.
 */
public final class ScreenButtons {

    /** Rectangle d'un bouton (coin haut-gauche + taille) avec la commande qu'il déclenche. */
    public record Button(String label, double x, double y, double width, double height, GameCommand command) {

        public boolean contains(double px, double py) {
            return px >= x && px <= x + width && py >= y && py <= y + height;
        }
    }

    public static final double WIDTH = 260;
    public static final double HEIGHT = 50;
    private static final double SCREEN_CENTER_X = 400;

    public static final Button PLAY = new Button("Jouer (Entrée)", SCREEN_CENTER_X - WIDTH / 2, 380, WIDTH, HEIGHT, GameCommand.START_GAME);
    public static final Button QUIT_FROM_MENU = new Button("Quitter (Q)", SCREEN_CENTER_X - WIDTH / 2, 450, WIDTH, HEIGHT, GameCommand.QUIT);

    public static final Button REPLAY = new Button("Rejouer (Entrée)", SCREEN_CENTER_X - WIDTH / 2, 430, WIDTH, HEIGHT, GameCommand.REPLAY);
    public static final Button MENU = new Button("Menu (M)", SCREEN_CENTER_X - WIDTH / 2, 500, WIDTH, HEIGHT, GameCommand.RETURN_MENU);

    private ScreenButtons() {
    }

    /** Boutons affichés pour l'état donné (vide pendant la partie). */
    public static java.util.List<Button> forState(GameState state) {
        return switch (state) {
            case MenuState m -> java.util.List.of(PLAY, QUIT_FROM_MENU);
            case GameOverState g -> java.util.List.of(REPLAY, MENU);
            case PlayingState p -> java.util.List.of();
        };
    }

    /** Commande du bouton situé en (x, y), ou null si le clic ne touche aucun bouton. */
    public static GameCommand commandAt(GameState state, double x, double y) {
        for (Button b : forState(state)) {
            if (b.contains(x, y)) {
                return b.command();
            }
        }
        return null;
    }
}
