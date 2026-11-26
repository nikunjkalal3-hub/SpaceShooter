
package com.workflow.spaceshooter;

import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Ellipse;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;

public class Player {

    private final Group spaceship = new Group();
    private double speed = 8;
    private int health = 100;

    public Player(Pane root) {
        Polygon wings = new Polygon(
                0.0, 35.0,
                20.0, 10.0,
                40.0, 0.0,
                60.0, 10.0,
                80.0, 35.0,
                60.0, 30.0,
                40.0, 45.0,
                20.0, 30.0
        );
        wings.setFill(Color.DARKSLATEBLUE);
        wings.setStroke(Color.CYAN);

        Polygon body = new Polygon(
                40.0, 0.0,
                55.0, 35.0,
                40.0, 55.0,
                25.0, 35.0
        );
        body.setFill(Color.LIGHTGRAY);
        body.setStroke(Color.WHITE);

        Ellipse cockpit = new Ellipse(40, 23, 7, 12);
        cockpit.setFill(Color.DEEPSKYBLUE);
        cockpit.setStroke(Color.WHITE);

        Rectangle leftEngine = new Rectangle(24, 35, 8, 14);
        leftEngine.setFill(Color.ORANGE);

        Rectangle rightEngine = new Rectangle(48, 35, 8, 14);
        rightEngine.setFill(Color.ORANGE);

        spaceship.getChildren().addAll(
                wings, body, cockpit, leftEngine, rightEngine
        );

        spaceship.setLayoutX(370);
        spaceship.setLayoutY(500);

        root.getChildren().add(spaceship);
    }

    public void moveLeft() {
        if (spaceship.getLayoutX() > 0) {
            spaceship.setLayoutX(spaceship.getLayoutX() - speed);
        }
    }

    public void moveRight() {
        if (spaceship.getLayoutX() < 720) {
            spaceship.setLayoutX(spaceship.getLayoutX() + speed);
        }
    }

    public void moveUp() {
        if (spaceship.getLayoutY() > 0) {
            spaceship.setLayoutY(spaceship.getLayoutY() - speed);
        }
    }

    public void moveDown() {
        if (spaceship.getLayoutY() < 530) {
            spaceship.setLayoutY(spaceship.getLayoutY() + speed);
        }
    }

    public Bullet shoot(Pane root) {
        double x = getCenterX();
        double y = getCenterY() - 25;

        return new Bullet(root, x, y);
    }

    public void takeDamage(int damage) {
        health = Math.max(0, health - damage);
    }

    public int getHealth() {
        return health;
    }

    public boolean isDead() {
        return health <= 0;
    }

    public double getCenterX() {
        return spaceship.getBoundsInParent().getCenterX();
    }

    public double getCenterY() {
        return spaceship.getBoundsInParent().getCenterY();
    }

    public Node getNode() {
        return spaceship;
    }

    public javafx.geometry.Bounds getBounds() {
        return spaceship.getBoundsInParent();
    }
}
