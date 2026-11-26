
package com.workflow.spaceshooter;

import javafx.geometry.Bounds;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

import java.util.concurrent.ThreadLocalRandom;

public class EnemyBullet {

    private final Circle bullet;

    private final double velocityX;
    private final double velocityY;

    private final int damage;

    public EnemyBullet(
            Pane root,
            double startX,
            double startY,
            double targetX,
            double targetY,
            double speed,
            double spreadDegrees,
            int damage
    ) {
        bullet = new Circle(6, Color.ORANGERED);
        bullet.setStroke(Color.YELLOW);

        bullet.setCenterX(startX);
        bullet.setCenterY(startY);

        root.getChildren().add(bullet);

        this.damage = damage;

        double angle = Math.atan2(
                targetY - startY,
                targetX - startX
        );

        double spread = Math.toRadians(
                ThreadLocalRandom.current().nextDouble(
                        -spreadDegrees,
                        spreadDegrees
                )
        );

        angle += spread;

        velocityX = Math.cos(angle) * speed;
        velocityY = Math.sin(angle) * speed;
    }

    public void move() {
        bullet.setCenterX(bullet.getCenterX() + velocityX);
        bullet.setCenterY(bullet.getCenterY() + velocityY);
    }

    public boolean isOutOfScreen() {
        return bullet.getCenterX() < -20
                || bullet.getCenterX() > 820
                || bullet.getCenterY() < -20
                || bullet.getCenterY() > 620;
    }

    public Bounds getBounds() {
        return bullet.getBoundsInParent();
    }

    public int getDamage() {
        return damage;
    }

    public void removeFromPane(Pane root) {
        root.getChildren().remove(bullet);
    }
}
