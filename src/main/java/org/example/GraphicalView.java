package org.example;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;

public class GraphicalView extends Pane implements GameView {
    private final Canvas canvas;
    private final AssetLoader assets;
    private final double width = 800;
    private final double height = 800;
    private final double centerX = width / 2;
    private final double centerY = height / 2;

    public GraphicalView() {
        this.canvas = new Canvas(width, height);
        this.assets = new AssetLoader();
        this.getChildren().add(canvas);

        drawBackground(canvas.getGraphicsContext2D());
    }

    @Override
    public void render(GameEngine engine) {
        GraphicsContext gc = canvas.getGraphicsContext2D();

        drawBackground(gc);

        if (engine.getState() instanceof MenuState) {
            drawTitleScreen(gc, engine);
            return;
        }

        gc.setStroke(Color.DARKGRAY);
        gc.setLineWidth(2);
        double orbitRadius = Player.ORBIT_RADIUS;
        gc.strokeOval(
                centerX - orbitRadius,
                centerY - orbitRadius,
                orbitRadius * 2,
                orbitRadius * 2
        );

        for (GameEntity entity : engine.getEntities()) {
            if (!entity.isAlive()) continue;

            PolarPosition pos = entity.getPosition();

            double x = centerX + pos.toCartesianX();
            double y = centerY - pos.toCartesianY();

            switch (entity) {
                case Player p -> drawPlayer(gc, x, y, pos.angle());
                case Enemy e -> drawEnemy(gc, x, y, e);
                case Projectile proj -> drawProjectile(gc, x, y);
                case Explosion e -> drawExplosion(gc, e);
                case Drop d -> drawDrop(gc, x, y, d);
            }
        }

        drawHud(gc, engine);
    }

    private void drawBackground(GraphicsContext gc) {
        Image background = assets.getImage(AssetLoader.BACKGROUND_IMAGE);
        if (background == null || background.getWidth() <= 0 || background.getHeight() <= 0) {
            gc.setFill(Color.BLACK);
            gc.fillRect(0, 0, width, height);
            return;
        }

        double tileWidth = background.getWidth();
        double tileHeight = background.getHeight();
        for (double x = 0; x < width; x += tileWidth) {
            for (double y = 0; y < height; y += tileHeight) {
                gc.drawImage(background, x, y);
            }
        }
    }

    private void drawHud(GraphicsContext gc, GameEngine engine) {
        gc.setFill(Color.WHITE);
        gc.setFont(Font.font("Monospaced", FontWeight.BOLD, 20));
        gc.fillText(
                formatHudText(engine.getScore(), engine.getPlayer().getHealth(), engine.isGameOver()),
                20,
                35
        );

        gc.setFill(Color.WHITE);
        gc.setFont(Font.font("Monospaced", FontWeight.NORMAL, 16));
        gc.fillText("Arme : " + engine.getWeapon() + " (W pour changer)", 20, 60);
        drawSuperBar(gc, engine);

        if (engine.getState() instanceof GameOverState) {
            drawGameOverScreen(gc, engine);
        }
    }

    // ===== Écran titre =====

    private void drawTitleScreen(GraphicsContext gc, GameEngine engine) {
        drawCenteredText(gc, "ORBIT INVASION", 250, Font.font("Monospaced", FontWeight.BOLD, 56), Color.WHITE);
        drawCenteredText(gc, "Défendez l'orbite contre l'invasion", 300,
                Font.font("Monospaced", FontWeight.NORMAL, 18), Color.LIGHTGRAY);

        for (ScreenButtons.Button b : ScreenButtons.forState(engine.getState())) {
            drawButton(gc, b);
        }

        Font small = Font.font("Monospaced", FontWeight.NORMAL, 15);
        drawCenteredText(gc, "← → : tourner    Espace : tirer    W : arme    S : super attaque", 620, small, Color.LIGHTGRAY);
        if (engine.getBestScore() > 0) {
            drawCenteredText(gc, "Meilleur score : " + engine.getBestScore(), 580,
                    Font.font("Monospaced", FontWeight.BOLD, 18), Color.GOLD);
        }
    }

    // ===== Écran game over (affiché par-dessus la partie figée) =====

    private void drawGameOverScreen(GraphicsContext gc, GameEngine engine) {
        gc.setFill(Color.color(0, 0, 0, 0.65));
        gc.fillRect(0, 0, width, height);

        drawCenteredText(gc, "GAME OVER", 260, Font.font("Monospaced", FontWeight.BOLD, 60), Color.RED);
        Font info = Font.font("Monospaced", FontWeight.BOLD, 24);
        drawCenteredText(gc, "Score : " + engine.getScore(), 320, info, Color.WHITE);
        drawCenteredText(gc, "Meilleur score : " + engine.getBestScore(), 355, info, Color.GOLD);
        if (engine.getScore() > 0 && engine.getScore() >= engine.getBestScore()) {
            drawCenteredText(gc, "NOUVEAU RECORD !", 390, info, Color.LIMEGREEN);
        }

        for (ScreenButtons.Button b : ScreenButtons.forState(engine.getState())) {
            drawButton(gc, b);
        }
    }

    private void drawButton(GraphicsContext gc, ScreenButtons.Button b) {
        gc.setFill(Color.color(0.1, 0.2, 0.4, 0.85));
        gc.fillRoundRect(b.x(), b.y(), b.width(), b.height(), 12, 12);
        gc.setStroke(Color.DEEPSKYBLUE);
        gc.setLineWidth(2);
        gc.strokeRoundRect(b.x(), b.y(), b.width(), b.height(), 12, 12);
        drawCenteredText(gc, b.label(), b.y() + b.height() / 2 + 7,
                Font.font("Monospaced", FontWeight.BOLD, 20), Color.WHITE);
    }

    private void drawCenteredText(GraphicsContext gc, String text, double y, Font font, Color color) {
        gc.save();
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFont(font);
        gc.setFill(color);
        gc.fillText(text, centerX, y);
        gc.restore();
    }

    static String formatHudText(int score, int health, boolean gameOver) {
        String base = String.format("Score : %d | Vies : %d", score, health);
        return gameOver ? base + " [GAME OVER]" : base;
    }

    private void drawPlayer(GraphicsContext gc, double x, double y, double angleRad) {
        Image sprite = assets.getImage(AssetLoader.PLAYER_SPRITE);
        if (sprite == null) {
            // Forme de secours si l'image manque (ne plante jamais)
            gc.setFill(Color.CYAN);
            gc.fillOval(x - 10, y - 10, 20, 20);
            return;
        }

        double drawSize = 40.0;
        double rotationDeg = -Math.toDegrees(angleRad) - 90.0;

        gc.save();
        gc.translate(x, y);
        gc.rotate(rotationDeg);
        gc.drawImage(sprite, -drawSize / 2, -drawSize / 2, drawSize, drawSize);
        gc.restore();
    }

    private void drawEnemy(GraphicsContext gc, double x, double y, Enemy enemy) {
        // Le sprite suit le rayon de collision du type : le tank est plus gros
        double drawSize = 2 * enemy.getCollisionRadius();

        Image sprite = switch (enemy.getType()) {
            case BASIQUE -> assets.getImage(AssetLoader.ENEMY_BASIQUE_SPRITE);
            case RAPIDE -> assets.getImage(AssetLoader.ENEMY_RAPIDE_SPRITE);
            case TANK -> assets.getImage(AssetLoader.ENEMY_TANK_SPRITE);
        };

        if (sprite == null) {
            // Forme de secours si l'image manque (ne plante jamais)
            gc.setFill(Color.RED);
            gc.fillOval(x - drawSize / 2, y - drawSize / 2, drawSize, drawSize);
            return;
        }

        // Les sprites d'ennemis ont le nez vers le haut (comme le joueur) : on les tourne
        // pour que le nez pointe vers le centre du jeu, c'est-a-dire dans leur sens de deplacement
        double rotationDeg = -90.0 - Math.toDegrees(enemy.getPosition().angle());

        gc.save();
        gc.translate(x, y);
        gc.rotate(rotationDeg);
        gc.drawImage(sprite, -drawSize / 2, -drawSize / 2, drawSize, drawSize);
        gc.restore();
    }

    private void drawProjectile(GraphicsContext gc, double x, double y) {
        double drawSize = 14.0;
        Image sprite = assets.getImage(AssetLoader.PROJECTILE_SPRITE);

        if (sprite == null) {
            // Forme de secours si l'image manque (ne plante jamais)
            gc.setFill(Color.YELLOW);
            gc.fillOval(x - drawSize / 2, y - drawSize / 2, drawSize, drawSize);
            return;
        }

        gc.drawImage(sprite, x - drawSize / 2, y - drawSize / 2, drawSize, drawSize);
    }

    private void drawExplosion(GraphicsContext gc, Explosion explosion) {
        double radius = explosion.getRadius();
        if (radius <= 0) {
            return;
        }

        double progress = Math.min(1.0, radius / Explosion.MAX_RADIUS);
        double alpha = Math.max(0.0, 1.0 - progress);

        gc.save();
        // Onde de choc semi-transparente qui s'estompe en grandissant
        gc.setFill(Color.color(1.0, 0.65, 0.0, alpha * 0.35));
        gc.fillOval(centerX - radius, centerY - radius, radius * 2, radius * 2);

        // Contour lumineux
        gc.setStroke(Color.color(1.0, 0.9, 0.2, alpha));
        gc.setLineWidth(4.0);
        gc.strokeOval(centerX - radius, centerY - radius, radius * 2, radius * 2);
        gc.restore();
    }

    // Cœur ramassable : sprite du cœur, avec la forme simple en secours ; il clignote avant de disparaître
    private void drawDrop(GraphicsContext gc, double x, double y, Drop drop) {
        if (drop.isBlinking() && (drop.getRemainingTicks() / 8) % 2 == 0) {
            return;
        }

        double drawSize = 30.0;
        Image sprite = assets.getImage(AssetLoader.HEART_SPRITE);
        if (sprite != null) {
            gc.drawImage(sprite, x - drawSize / 2, y - drawSize / 2, drawSize, drawSize);
            return;
        }

        double r = 9.0;
        gc.save();
        gc.setFill(Color.CRIMSON);
        gc.fillOval(x - r, y - r, r, r);
        gc.fillOval(x, y - r, r, r);
        gc.fillPolygon(new double[] {x - r, x + r, x}, new double[] {y - r / 4, y - r / 4, y + r + 3}, 3);
        gc.setStroke(Color.WHITE);
        gc.setLineWidth(1.5);
        gc.strokeOval(x - r - 3, y - r - 3, 2 * r + 6, 2 * r + 6);
        gc.restore();
    }

    private void drawSuperBar(GraphicsContext gc, GameEngine engine) {
        double barX = 20;
        double barY = 75;
        double barWidth = 200;
        double barHeight = 16;

        double ratio = Math.min(1.0, (double) engine.getSuperCharge() / GameEngine.SUPER_MAX);
        boolean ready = engine.isSuperReady();

        gc.setFill(Color.color(0.2, 0.2, 0.2, 0.85));
        gc.fillRect(barX, barY, barWidth, barHeight);

        gc.setFill(ready ? Color.GOLD : Color.DEEPSKYBLUE);
        gc.fillRect(barX, barY, barWidth * ratio, barHeight);

        gc.setStroke(ready ? Color.YELLOW : Color.WHITE);
        gc.setLineWidth(ready ? 2.5 : 1.5);
        gc.strokeRect(barX, barY, barWidth, barHeight);

        gc.setFill(ready ? Color.GOLD : Color.LIGHTGRAY);
        gc.setFont(Font.font("Monospaced", ready ? FontWeight.BOLD : FontWeight.NORMAL, 14));
        String label = ready
                ? "SUPER PRETE ! (Appuyez sur S)"
                : String.format("Super : %d%%", engine.getSuperCharge());
        gc.fillText(label, barX, barY + barHeight + 18);
    }


}