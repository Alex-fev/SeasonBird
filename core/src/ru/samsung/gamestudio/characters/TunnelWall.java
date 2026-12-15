package ru.samsung.gamestudio.characters;

import static ru.samsung.gamestudio.MyGdxGame.SCR_HEIGHT;
import static ru.samsung.gamestudio.MyGdxGame.SCR_WIDTH;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;

public class TunnelWall {
    Texture entranceTexture;
    Texture wallTexture;
    public int x;
    public final int entranceWidth = 400;
    public final int wallWidth = SCR_WIDTH;
    public final int totalWidth = entranceWidth * 2 + wallWidth;
    public final int speed = 10;
    public final int gapHeight = 600;
    public int gapBottom;
    public int gapTop;
    public boolean isPassed;
    public boolean bgChanged = false;

    private final float GRADIENT_WIDTH = 80f;
    private final int SLICES = 4;
    private final float SLICE_WIDTH = GRADIENT_WIDTH / SLICES; // 20f

    public TunnelWall() {
        gapBottom = (SCR_HEIGHT - gapHeight) / 2;
        gapTop = gapBottom + gapHeight;
        x = SCR_WIDTH;
        entranceTexture = new Texture("backgrounds/tunnel_entrance.png");
        wallTexture = new Texture("backgrounds/tunnel_wall.png");
        isPassed = false;
        bgChanged = false;
    }

    public void move() {
        x -= speed;
    }

    public boolean isHit(Bird bird) {
        if (bird.x + bird.width >= x && bird.x <= x + totalWidth) {
            float birdTop = bird.y + bird.height;
            float birdBottom = bird.y;
            if (birdTop >= gapTop || birdBottom <= gapBottom) {
                return true;
            }
        }
        return false;
    }

    public boolean justPassed(Bird bird) {
        return !isPassed && bird.x > x + totalWidth;
    }

    public void draw(Batch batch) {
        int texWidth = entranceTexture.getWidth();
        int texHeight = entranceTexture.getHeight();

        // Считаем ширину куска текстуры в ЦЕЛЫХ пикселях (int)
        int texSliceWidth = (int)((texWidth / (float)entranceWidth) * SLICE_WIDTH);
        int remainTexWidth = texWidth - (SLICES * texSliceWidth);
        float remainWidth = entranceWidth - GRADIENT_WIDTH;


        for (int i = 0; i < SLICES; i++) {
            float alpha = i / (float)(SLICES - 1); // 0.0, 0.33, 0.66, 1.0
            batch.setColor(1, 1, 1, alpha);
            int srcX = i * texSliceWidth;
            batch.draw(entranceTexture,
                    x + (i * SLICE_WIDTH), 0, SLICE_WIDTH, SCR_HEIGHT,
                    srcX, 0, texSliceWidth, texHeight,
                    false, false);
        }

        batch.setColor(1, 1, 1, 1);
        int remainSrcX = SLICES * texSliceWidth;
        batch.draw(entranceTexture,
                x + GRADIENT_WIDTH, 0, remainWidth, SCR_HEIGHT,
                remainSrcX, 0, remainTexWidth, texHeight,
                false, false);


        batch.draw(wallTexture, x + entranceWidth, 0, wallWidth, SCR_HEIGHT);


        float rightEntranceX = x + entranceWidth + wallWidth;

        batch.draw(entranceTexture,
                rightEntranceX, 0, remainWidth, SCR_HEIGHT,
                remainSrcX, 0, remainTexWidth, texHeight,
                true, false);

        for (int i = 0; i < SLICES; i++) {
            float alpha = 1f - (i / (float)(SLICES - 1));
            batch.setColor(1, 1, 1, alpha);
            float screenX = rightEntranceX + remainWidth + (i * SLICE_WIDTH);
            int srcX = i * texSliceWidth;
            batch.draw(entranceTexture,
                    screenX, 0, SLICE_WIDTH, SCR_HEIGHT,
                    srcX, 0, texSliceWidth, texHeight,
                    true, false);
        }

        batch.setColor(1, 1, 1, 1);
    }

    public void dispose() {
        entranceTexture.dispose();
        wallTexture.dispose();
    }
}