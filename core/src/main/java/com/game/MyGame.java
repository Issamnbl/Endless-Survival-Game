package com.game;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

public class MyGame extends ApplicationAdapter {

    private ShapeRenderer shape;
    private SpriteBatch batch;
    private BitmapFont font;

    private float playerX = 400, playerY = 50;
    private float playerSize = 50;
    private float playerSpeed = 300;

    private class Block {
        float x, y, size, speed;
        Block(float x, float y, float size, float speed) {
            this.x = x; this.y = y; this.size = size; this.speed = speed;
        }
    }

    private class PowerUp {
        float x, y, size = 30;
        boolean active = true;
        PowerUp(float x, float y) { this.x = x; this.y = y; }
    }

    private List<Block> blocks;
    private List<PowerUp> powerUps;
    private float spawnTimer = 0;
    private float spawnInterval = 1.0f;
    private float blockBaseSpeed = 200;
    private float speedIncreaseTimer = 0;
    private Random random;

    private boolean gameOver = false;
    private float score = 0;
    private int level = 1;

    @Override
    public void create() {
        shape = new ShapeRenderer();
        batch = new SpriteBatch();
        font = new BitmapFont();
        font.setColor(1, 1, 1, 1); // Make font white so it’s visible
        blocks = new ArrayList<>();
        powerUps = new ArrayList<>();
        random = new Random();
    }

    @Override
    public void render() {
        float delta = Gdx.graphics.getDeltaTime();

        // Clear screen
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        if (!gameOver) {
            // Player movement
            if (Gdx.input.isKeyPressed(Input.Keys.LEFT)) playerX -= playerSpeed * delta;
            if (Gdx.input.isKeyPressed(Input.Keys.RIGHT)) playerX += playerSpeed * delta;
            if (Gdx.input.isKeyPressed(Input.Keys.UP)) playerY += playerSpeed * delta;
            if (Gdx.input.isKeyPressed(Input.Keys.DOWN)) playerY -= playerSpeed * delta;

            // Keep player on screen
            playerX = Math.max(0, Math.min(playerX, 800 - playerSize));
            playerY = Math.max(0, Math.min(playerY, 600 - playerSize));

            // Spawn blocks
            spawnTimer += delta;
            if (spawnTimer >= spawnInterval) {
                spawnTimer = 0;
                float size = 30 + random.nextFloat() * 70; // 30 to 100
                float x = random.nextFloat() * (800 - size);
                float speed = blockBaseSpeed + random.nextFloat() * 100;
                blocks.add(new Block(x, 600, size, speed));

                // 20% chance to spawn power-up
                if (random.nextFloat() < 0.2) {
                    float px = random.nextFloat() * (800 - 30);
                    powerUps.add(new PowerUp(px, 600));
                }
            }

            // Move blocks & check collision
            Iterator<Block> iter = blocks.iterator();
            while (iter.hasNext()) {
                Block b = iter.next();
                b.y -= b.speed * delta;

                // Collision with player
                if (b.x < playerX + playerSize && b.x + b.size > playerX &&
                    b.y < playerY + playerSize && b.y + b.size > playerY) {
                    gameOver = true;
                }

                // Remove off-screen blocks
                if (b.y + b.size < 0) iter.remove();
            }

            // Move power-ups & check pickup
            Iterator<PowerUp> puIter = powerUps.iterator();
            while (puIter.hasNext()) {
                PowerUp pu = puIter.next();
                pu.y -= 150 * delta;

                // Collision with player
                if (pu.active && pu.x < playerX + playerSize && pu.x + pu.size > playerX &&
                    pu.y < playerY + playerSize && pu.y + pu.size > playerY) {
                    score += 10; // bonus points
                    pu.active = false;
                    puIter.remove();
                }

                if (pu.y + pu.size < 0) puIter.remove();
            }

            // Increase score & level
            score += delta;
            if (score > level * 20) {
                level++;
                blockBaseSpeed += 30; // increase base speed each level
                spawnInterval = Math.max(0.4f, spawnInterval - 0.1f); // spawn faster
            }

        } else {
            // Game Over: restart
            if (Gdx.input.isKeyPressed(Input.Keys.SPACE)) restartGame();
        }

        // Draw player, blocks, power-ups
        shape.begin(ShapeRenderer.ShapeType.Filled);
        shape.setColor(0, 1, 0, 1);
        shape.rect(playerX, playerY, playerSize, playerSize);

        shape.setColor(1, 0, 0, 1);
        for (Block b : blocks) shape.rect(b.x, b.y, b.size, b.size);

        shape.setColor(0, 0, 1, 1);
        for (PowerUp pu : powerUps) shape.rect(pu.x, pu.y, pu.size, pu.size);
        shape.end(); // ✅ End ShapeRenderer BEFORE SpriteBatch

        // Draw score & level
        batch.begin();
        font.draw(batch, "Score: " + (int)score, 10, 590);
        font.draw(batch, "Level: " + level, 700, 590);
        if (gameOver) font.draw(batch, "GAME OVER! Press SPACE to restart", 250, 300);
        batch.end();
    }

    private void restartGame() {
        playerX = 400; playerY = 50;
        blocks.clear(); powerUps.clear();
        score = 0; level = 1;
        spawnInterval = 1.0f; blockBaseSpeed = 200;
        spawnTimer = 0; speedIncreaseTimer = 0;
        gameOver = false;
    }

    @Override
    public void dispose() {
        shape.dispose();
        batch.dispose();
        font.dispose();
    }
}
