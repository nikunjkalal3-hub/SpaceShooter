
package com.workflow.spaceshooter;

import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.geometry.Bounds;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class HelloApplication extends Application {

    @Override
    public void start(Stage stage) {

        Pane root = new Pane();
        root.setPrefSize(800, 600);
        root.setStyle("-fx-background-color: black;");

        Player player = new Player(root);

        List<Bullet> bullets = new ArrayList<>();
        List<Enemy> enemies = new ArrayList<>();
        List<EnemyBullet> enemyBullets = new ArrayList<>();

        SpecialAttack specialAttack = new SpecialAttack();

        Set<KeyCode> pressedKeys = new HashSet<>();

        int[] score = {0};
        int[] difficultyLevel = {0};

        boolean[] gameOver = {false};
        boolean[] specialRequested = {false};

        long[] lastPlayerShotTime = {0};
        long[] lastEnemySpawnTime = {System.nanoTime()};
        long[] lastSpecialTime = {0};

        Text scoreText = new Text(20, 30, "Score: 0");
        scoreText.setFill(Color.WHITE);
        scoreText.setFont(Font.font(20));

        Text levelText = new Text(20, 80, "Level: 1");
        levelText.setFill(Color.CYAN);
        levelText.setFont(Font.font(20));

        Text weaponText = new Text(20, 110, "Weapon: Zanpakuto - Sealed");
        weaponText.setFill(Color.LIGHTPINK);
        weaponText.setFont(Font.font(16));

        Text hpText = new Text(20, 145, "HP: 100");
        hpText.setFill(Color.WHITE);
        hpText.setFont(Font.font(16));

        Rectangle hpBackground = new Rectangle(20, 155, 200, 18);
        hpBackground.setFill(Color.DARKGRAY);

        Rectangle hpBar = new Rectangle(20, 155, 200, 18);
        hpBar.setFill(Color.LIMEGREEN);

        Text controlsText = new Text(
                20, 580,
                "Move: WASD / Arrows    Shoot: SPACE    Special: E"
        );
        controlsText.setFill(Color.GRAY);
        controlsText.setFont(Font.font(14));

        Text gameOverText = new Text(280, 250, "GAME OVER");
        gameOverText.setFill(Color.RED);
        gameOverText.setFont(Font.font(48));
        gameOverText.setVisible(false);

        Button restartButton = new Button("PLAY AGAIN");
        restartButton.setLayoutX(340);
        restartButton.setLayoutY(310);
        restartButton.setVisible(false);

        AnimationTimer[] loopReference = new AnimationTimer[1];

        restartButton.setOnAction(event -> {
            if (loopReference[0] != null) {
                loopReference[0].stop();
            }

            start(stage);
        });

        root.getChildren().addAll(
                scoreText,
                levelText,
                weaponText,
                hpText,
                hpBackground,
                hpBar,
                controlsText,
                gameOverText,
                restartButton
        );

        Scene scene = new Scene(root, 800, 600);

        scene.setOnKeyPressed(event -> {
            KeyCode key = event.getCode();

            if (key == KeyCode.E && !pressedKeys.contains(KeyCode.E)) {
                specialRequested[0] = true;
            }

            pressedKeys.add(key);
        });

        scene.setOnKeyReleased(event -> {
            pressedKeys.remove(event.getCode());
        });

        stage.setTitle("Bleach Space Shooter");
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();

        root.requestFocus();

        AnimationTimer gameLoop = new AnimationTimer() {

            @Override
            public void handle(long now) {

                if (gameOver[0]) {
                    return;
                }

                // -------------------------
                // LEVEL AND HUD
                // -------------------------

                difficultyLevel[0] = Math.min(score[0] / 100, 10);

                int displayedLevel = difficultyLevel[0] + 1;

                levelText.setText("Level: " + displayedLevel);

                weaponText.setText(
                        "Weapon: " +
                                specialAttack.getWeaponName(displayedLevel)
                );

                scoreText.setText("Score: " + score[0]);

                // -------------------------
                // PLAYER MOVEMENT
                // -------------------------

                if (pressedKeys.contains(KeyCode.LEFT)
                        || pressedKeys.contains(KeyCode.A)) {
                    player.moveLeft();
                }

                if (pressedKeys.contains(KeyCode.RIGHT)
                        || pressedKeys.contains(KeyCode.D)) {
                    player.moveRight();
                }

                if (pressedKeys.contains(KeyCode.UP)
                        || pressedKeys.contains(KeyCode.W)) {
                    player.moveUp();
                }

                if (pressedKeys.contains(KeyCode.DOWN)
                        || pressedKeys.contains(KeyCode.S)) {
                    player.moveDown();
                }

                // -------------------------
                // PLAYER NORMAL SHOOTING
                // -------------------------

                if (pressedKeys.contains(KeyCode.SPACE)) {

                    if (now - lastPlayerShotTime[0] >= 200_000_000L) {

                        bullets.add(player.shoot(root));

                        lastPlayerShotTime[0] = now;
                    }
                }

                // -------------------------
                // SPECIAL WEAPON
                // -------------------------

                if (specialRequested[0]) {

                    specialRequested[0] = false;

                    if (displayedLevel >= 2
                            && now - lastSpecialTime[0] >= 5_000_000_000L) {

                        specialAttack.activate(
                                root,
                                player,
                                enemies,
                                displayedLevel
                        );

                        lastSpecialTime[0] = now;
                    }
                }

                // -------------------------
                // ENEMY SPAWNING
                // -------------------------

                long spawnDelay = Math.max(
                        450_000_000L,
                        2_000_000_000L
                                - difficultyLevel[0] * 130_000_000L
                );

                if (now - lastEnemySpawnTime[0] >= spawnDelay
                        && enemies.size() < 20) {

                    enemies.add(
                            new Enemy(
                                    root,
                                    player,
                                    difficultyLevel[0]
                            )
                    );

                    lastEnemySpawnTime[0] = now;
                }

                // -------------------------
                // PLAYER BULLETS
                // -------------------------

                for (int i = bullets.size() - 1; i >= 0; i--) {

                    Bullet bullet = bullets.get(i);
                    bullet.move();

                    if (bullet.isOutOfScreen()) {
                        bullet.removeFromPane(root);
                        bullets.remove(i);
                        continue;
                    }

                    boolean bulletHit = false;

                    for (int j = enemies.size() - 1; j >= 0; j--) {

                        Enemy enemy = enemies.get(j);

                        if (bullet.getBounds().intersects(enemy.getBounds())) {

                            enemy.takeDamage(1);

                            bullet.removeFromPane(root);
                            bullets.remove(i);

                            bulletHit = true;

                            if (enemy.isDead()) {

                                enemy.removeFromPane(root);
                                enemies.remove(j);

                                score[0] += 10;
                            }

                            break;
                        }
                    }

                    if (bulletHit) {
                        continue;
                    }
                }

                // -------------------------
                // ENEMY MOVEMENT AND SHOOTING
                // -------------------------

                for (int i = enemies.size() - 1; i >= 0; i--) {

                    Enemy enemy = enemies.get(i);

                    enemy.move();

                    EnemyBullet enemyBullet = enemy.shoot(root, now);

                    if (enemyBullet != null) {
                        enemyBullets.add(enemyBullet);
                    }

                    // Enemy collides with player
                    if (enemy.getBounds().intersects(player.getBounds())) {

                        player.takeDamage(20);

                        enemy.removeFromPane(root);
                        enemies.remove(i);

                        continue;
                    }

                    if (enemy.isOutOfScreen()) {

                        enemy.removeFromPane(root);
                        enemies.remove(i);
                    }
                }

                // -------------------------
                // ENEMY BULLETS
                // -------------------------

                for (int i = enemyBullets.size() - 1; i >= 0; i--) {

                    EnemyBullet bullet = enemyBullets.get(i);

                    bullet.move();

                    if (bullet.isOutOfScreen()) {

                        bullet.removeFromPane(root);
                        enemyBullets.remove(i);

                        continue;
                    }

                    if (bullet.getBounds().intersects(player.getBounds())) {

                        player.takeDamage(bullet.getDamage());

                        bullet.removeFromPane(root);
                        enemyBullets.remove(i);
                    }
                }

                // -------------------------
                // PLAYER HEALTH HUD
                // -------------------------

                int currentHealth = player.getHealth();

                hpText.setText("HP: " + currentHealth);

                hpBar.setWidth(currentHealth * 2.0);

                if (currentHealth > 60) {
                    hpBar.setFill(Color.LIMEGREEN);
                } else if (currentHealth > 30) {
                    hpBar.setFill(Color.ORANGE);
                } else {
                    hpBar.setFill(Color.RED);
                }

                // -------------------------
                // GAME OVER
                // -------------------------

                if (player.isDead()) {

                    gameOver[0] = true;

                    pressedKeys.clear();

                    gameOverText.setVisible(true);
                    restartButton.setVisible(true);

                    gameLoopStop();
                }
            }

            private void gameLoopStop() {
                stop();
            }
        };

        loopReference[0] = gameLoop;
        gameLoop.start();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
