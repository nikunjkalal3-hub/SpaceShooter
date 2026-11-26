
package com.workflow.spaceshooter;

import javafx.geometry.Bounds;
import javafx.scene.Group;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Ellipse;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;

import java.util.concurrent.ThreadLocalRandom;

public class Enemy {

    private final Group enemy = new Group();
    private final Player player;

    private final double speed;
    private final double bulletSpeed;
    private final long shootingDelay;
    private final double spreadDegrees;

    private int health;
    private final int bulletDamage;

    private long lastShotTime = -1;

    public Enemy(Pane root, Player player, int level) {
        this.player = player;

        speed = Math.min(1.5 + level * 0.35, 5.5);
        bulletSpeed = Math.min(4.0 + level * 0.35, 8.0);

        shootingDelay = Math.max(
                500_000_000L,
                1_500_000_000L - level * 90_000_000L
        );

        spreadDegrees = Math.max(2, 18 - level * 1.5);

        health = 1 + level * 2;
        bulletDamage = Math.min(10 + level * 2, 30);

        Polygon wings = new Polygon(
                0.0, 0.0,
                20.0, 15.0,
                40.0, 30.0,
                60.0, 15.0,
                80.0, 0.0,
                60.0, 35.0,
                40.0, 45.0,
                20.0, 35.0
        );

        wings.setFill(Color.DARKRED);
        wings.setStroke(Color.ORANGE);

        Polygon body = new Polygon(
                40.0, 0.0,
                55.0, 30.0,
                40.0, 45.0,
                25.0, 30.0
        );

        body.setFill(Color.RED);
        body.setStroke(Color.WHITE);

        Ellipse cockpit = new Ellipse(40, 25, 7, 9);
        cockpit.setFill(Color.ORANGE);

        Rectangle engine = new Rectangle(32, 35, 16, 10);
        engine.setFill(Color.DARKORANGE);

        enemy.getChildren().addAll(wings, body, cockpit, engine);

        double x = ThreadLocalRandom.current().nextDouble(30, 690);

        enemy.setLayoutX(x);
        enemy.setLayoutY(35);

        root.getChildren().add(enemy);
    }

    public void move() {
        double dx = player.getCenterX() - getCenterX();
        double dy = player.getCenterY() - getCenterY();

        double distance = Math.sqrt(dx * dx + dy * dy);

        if (distance > 0) {
            enemy.setLayoutX(
                    enemy.getLayoutX() + (dx / distance) * speed
            );

            enemy.setLayoutY(
                    enemy.getLayoutY() + (dy / distance) * speed
            );
        }
    }

    public EnemyBullet shoot(Pane root, long now) {
        if (lastShotTime == -1) {
            lastShotTime = now;
            return null;
        }

        if (now - lastShotTime < shootingDelay) {
            return null;
        }

        lastShotTime = now;

        return new EnemyBullet(
                root,
                getCenterX(),
                getCenterY(),
                player.getCenterX(),
                player.getCenterY(),
                bulletSpeed,
                spreadDegrees,
                bulletDamage
        );
    }

    public void takeDamage(int damage) {
        health = Math.max(0, health - damage);
    }

    public boolean isDead() {
        return health <= 0;
    }

    public int getHealth() {
        return health;
    }

    public double getCenterX() {
        return enemy.getBoundsInParent().getCenterX();
    }

    public double getCenterY() {
        return enemy.getBoundsInParent().getCenterY();
    }

    public Bounds getBounds() {
        return enemy.getBoundsInParent();
    }

    public Group getEnemy() {
        return enemy;
    }

    public boolean isOutOfScreen() {
        return enemy.getLayoutY() > 620
                || enemy.getLayoutX() < -100
                || enemy.getLayoutX() > 900;
    }

    public void removeFromPane(Pane root) {
        root.getChildren().remove(enemy);
    }
}
