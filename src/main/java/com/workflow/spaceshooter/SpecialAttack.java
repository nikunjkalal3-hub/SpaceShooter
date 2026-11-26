
package com.workflow.spaceshooter;

import javafx.animation.FadeTransition;
import javafx.geometry.Bounds;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

import java.util.List;

public class SpecialAttack {

    public String getWeaponName(int level) {
        return switch (level) {
            case 1 -> "Zanpakuto - Sealed";
            case 2 -> "Getsuga Tensho";
            case 3 -> "Senbonzakura";
            case 4 -> "Cero";
            default -> "BANKAI";
        };
    }

    public void activate(
            Pane root,
            Player player,
            List<Enemy> enemies,
            int level
    ) {
        if (level < 2) {
            return;
        }

        switch (level) {
            case 2 -> getsugaTensho(root, player, enemies);
            case 3 -> senbonzakura(root, player, enemies);
            case 4 -> cero(root, player, enemies);
            default -> bankai(root, player, enemies);
        }
    }

    private void getsugaTensho(
            Pane root,
            Player player,
            List<Enemy> enemies
    ) {
        double playerX = player.getCenterX();
        double playerY = player.getCenterY();

        Rectangle slash = new Rectangle(
                playerX - 75,
                playerY - 350,
                150,
                350
        );

        slash.setFill(Color.color(0.1, 0.7, 1.0, 0.65));
        slash.setStroke(Color.CYAN);
        slash.setStrokeWidth(4);

        showEffect(root, slash, 350);

        for (Enemy enemy : enemies) {
            double dx = Math.abs(enemy.getCenterX() - playerX);
            double dy = playerY - enemy.getCenterY();

            if (dx < 100 && dy > 0 && dy < 350) {
                enemy.takeDamage(3);
            }
        }
    }

    private void senbonzakura(
            Pane root,
            Player player,
            List<Enemy> enemies
    ) {
        double playerX = player.getCenterX();
        double playerY = player.getCenterY();

        for (int i = 0; i < 8; i++) {
            double angle = Math.toRadians(i * 45);

            Circle petal = new Circle(12);
            petal.setCenterX(
                    playerX + Math.cos(angle) * 100
            );
            petal.setCenterY(
                    playerY + Math.sin(angle) * 100
            );

            petal.setFill(Color.PINK);
            petal.setStroke(Color.HOTPINK);

            showEffect(root, petal, 500);
        }

        for (Enemy enemy : enemies) {
            double dx = enemy.getCenterX() - playerX;
            double dy = enemy.getCenterY() - playerY;

            double distance = Math.sqrt(dx * dx + dy * dy);

            if (distance < 350) {
                enemy.takeDamage(2);
            }
        }
    }

    private void cero(
            Pane root,
            Player player,
            List<Enemy> enemies
    ) {
        double playerX = player.getCenterX();
        double playerY = player.getCenterY();

        Rectangle beam = new Rectangle(
                playerX - 35,
                0,
                70,
                playerY
        );

        beam.setFill(Color.color(1.0, 0.1, 0.1, 0.75));
        beam.setStroke(Color.ORANGE);
        beam.setStrokeWidth(5);

        showEffect(root, beam, 600);

        for (Enemy enemy : enemies) {
            double dx = Math.abs(enemy.getCenterX() - playerX);
            double dy = playerY - enemy.getCenterY();

            if (dx < 75 && dy > 0) {
                enemy.takeDamage(5);
            }
        }
    }

    private void bankai(
            Pane root,
            Player player,
            List<Enemy> enemies
    ) {
        Rectangle ultimate = new Rectangle(0, 0, 800, 600);

        ultimate.setFill(Color.color(0.5, 0.0, 0.8, 0.35));
        ultimate.setStroke(Color.PURPLE);
        ultimate.setStrokeWidth(8);

        showEffect(root, ultimate, 900);

        for (Enemy enemy : enemies) {
            enemy.takeDamage(9999);
        }
    }

    private void showEffect(
            Pane root,
            javafx.scene.Node effect,
            int durationMillis
    ) {
        root.getChildren().add(effect);
        effect.toFront();

        FadeTransition fade = new FadeTransition(
                Duration.millis(durationMillis),
                effect
        );

        fade.setFromValue(1.0);
        fade.setToValue(0.0);

        fade.setOnFinished(event ->
                root.getChildren().remove(effect)
        );

        fade.play();
    }
}
