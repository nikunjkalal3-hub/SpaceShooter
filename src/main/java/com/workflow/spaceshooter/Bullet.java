
package com.workflow.spaceshooter;

import javafx.geometry.Bounds;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

public class Bullet {

    private final Rectangle bullet;
    private final double speed = 9;

    public Bullet(Pane root, double x, double y) {
        bullet = new Rectangle(5, 16);
        bullet.setFill(Color.YELLOW);
        bullet.setArcWidth(5);
        bullet.setArcHeight(5);

        bullet.setLayoutX(x - 2.5);
        bullet.setLayoutY(y);

        root.getChildren().add(bullet);
    }

    public void move() {
        bullet.setLayoutY(bullet.getLayoutY() - speed);
    }

    public boolean isOutOfScreen() {
        return bullet.getLayoutY() < -20;
    }

    public Bounds getBounds() {
        return bullet.getBoundsInParent();
    }

    public void removeFromPane(Pane root) {
        root.getChildren().remove(bullet);
    }
}
