package ru.samsung.gamestudio.characters;

import static ru.samsung.gamestudio.MyGdxGame.SCR_HEIGHT;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;

public class Bird {
    public int x, y;
    public int width, height;
    int speed;
    int frameCounter;
    Texture[] framesArray;

    private float posY;
    private float velocity = 0;
    private final float GRAVITY = -0.6f;
    private final float LIFT = 1.44f;
    private final float MAX_RISE = 9f;
    private final float MAX_FALL = -13f;

    public Bird(int x, int y, int speed, int width, int height) {
        this.x = x;
        this.y = y;
        this.posY = y;
        this.speed = speed;
        this.width = width;
        this.height = height;
        frameCounter = 0;
        framesArray = new Texture[]{
                new Texture("birdTiles/bird0.png"),
                new Texture("birdTiles/bird1.png"),
                new Texture("birdTiles/bird2.png"),
                new Texture("birdTiles/bird1.png"),
        };
    }

    public void setY(int y) {
        this.y = y;
        this.posY = y;
        this.velocity = 0;
    }

    public void onClick() {
    }

    public void fly() {
        updatePhysics();
    }

    public void updatePhysics() {
        velocity += GRAVITY;
        if (Gdx.input.isTouched()) {
            velocity += LIFT;
        }
        if (velocity > MAX_RISE) velocity = MAX_RISE;
        if (velocity < MAX_FALL) velocity = MAX_FALL;

        posY += velocity;
        y = Math.round(posY);
    }

    public boolean isInField() {
        if (y + height < 0) return false;
        if (y > SCR_HEIGHT) return false;
        return true;
    }

    public void draw(Batch batch) {
        int frameMultiplier = 10;
        batch.draw(framesArray[frameCounter / frameMultiplier], x, y, width, height);
        if (frameCounter++ == framesArray.length * frameMultiplier - 1) frameCounter = 0;
    }

    public void dispose() {
        for (Texture texture : framesArray) {
            texture.dispose();
        }
    }
}