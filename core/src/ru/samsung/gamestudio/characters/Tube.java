package ru.samsung.gamestudio.characters;

import static ru.samsung.gamestudio.MyGdxGame.SCR_HEIGHT;
import static ru.samsung.gamestudio.MyGdxGame.SCR_WIDTH;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.math.MathUtils;
import java.util.Random;

public class Tube {
    Texture textureTube;
    Texture giantBottomTexture;
    Texture giantTopTexture;
    Random random;

    public int x, gapY;
    int distanceBetweenTubes;
    boolean isPointReceived;
    int speed = 10;

    public static final int TUBE_WIDTH = 180;
    public static final int TUBE_HEIGHT = 1200;
    public static final int GAP_HEIGHT = 450;

    public static final int EDGE_SINK = 100;

    public static final int GIANT_BASE_WIDTH = 300;
    public static final int GIANT_BASE_HEIGHT = 450;
    public static final int GIANT_MAX_WIDTH = 600;
    public static final int GIANT_MAX_WIDTH_HAY = 800;
    public static final int MIN_PASSAGE = 200;
    public static final float GIANT_MIN_SCALE = 0.85f;
    public static final float GIANT_MAX_SCALE = 2.0f;

    public float scale = 1.0f;
    public int currentGapHeight;
    int currentSeason = 1;
    int padding = 100;
    public boolean isTunnelActive = false;

    public boolean isEmpty = false;

    public boolean isGiant = false;
    public boolean giantTop = false;
    public int giantWidth, giantHeight;
    private float giantScale = 1f;
    private boolean giantFlipY = false;


    private static boolean lastWasGiant = false;

    public Tube(int tubeCount, int tubeIdx) {
        random = new Random();
        distanceBetweenTubes = (SCR_WIDTH + TUBE_WIDTH) / (tubeCount - 1);
        x = distanceBetweenTubes * tubeIdx + SCR_WIDTH;
        textureTube = loadSafe("tubes/tube_winter.png", "tubes/tube_winter.png");
        loadGiantTextures(1);
        isPointReceived = false;
        randomize();
    }

    private Texture loadSafe(String path, String fallback) {
        FileHandle f = Gdx.files.internal(path);
        if (f.exists()) return new Texture(f);
        return new Texture(Gdx.files.internal(fallback));
    }

    private void loadGiantTextures(int season) {
        switch (season) {
            case 2:
                giantBottomTexture = loadSafe("tubes/sakura.png", "tubes/tube_spring.png");
                giantTopTexture = loadSafe("tubes/liana.png", "tubes/tube_spring.png");
                break;
            case 3:
                giantBottomTexture = loadSafe("tubes/palm.png", "tubes/tube_summer.png");
                giantTopTexture = loadSafe("tubes/balloon.png", "tubes/tube_summer.png");
                break;
            case 4:
                giantBottomTexture = loadSafe("tubes/haystack.png", "tubes/tube_autumn.png");
                giantTopTexture = loadSafe("tubes/mushroom.png", "tubes/tube_autumn.png");
                break;
            default:
                giantBottomTexture = loadSafe("tubes/tree_winter.png", "tubes/tube_winter.png");
                giantTopTexture = loadSafe("tubes/garland.png", "tubes/tube_winter.png");
                break;
        }
    }

    public void setSeason(int season) {
        if (this.currentSeason == season) return;
        this.currentSeason = season;
        giantBottomTexture.dispose();
        giantTopTexture.dispose();
        loadGiantTextures(season);
        if (isGiant) {
            recalcGiantSize();
        }
    }


    private void recalcGiantSize() {
        Texture tex = giantTop ? giantTopTexture : giantBottomTexture;
        float aspect = tex.getWidth() / (float) tex.getHeight();
        int widthCap = (!giantTop && currentSeason == 4) ? GIANT_MAX_WIDTH_HAY : GIANT_MAX_WIDTH;
        int baseH = (int)(GIANT_BASE_HEIGHT * giantScale);
        int w = (int)(baseH * aspect);
        int h = baseH;
        if (w > widthCap) {
            w = widthCap;
            h = (int)(w / aspect);
        }
        giantWidth = w;
        giantHeight = h;
        giantFlipY = (giantTop && currentSeason == 4);
    }

    public void randomize() {
        scale = MathUtils.random(0.9f, 1.1f);
        currentGapHeight = (int)(GAP_HEIGHT / scale);


        isGiant = !isTunnelActive && !lastWasGiant && (MathUtils.random(0, 100) < 30);
        lastWasGiant = isGiant;

        if (isGiant) {

            giantTop = MathUtils.random(0, 100) < 50;

            float gScale = MathUtils.random(GIANT_MIN_SCALE, GIANT_MAX_SCALE);

            float maxScale = (SCR_HEIGHT - MIN_PASSAGE) / (float) GIANT_BASE_HEIGHT;
            if (gScale > maxScale) gScale = maxScale;
            giantScale = gScale;
            recalcGiantSize();
        }

        int minY = padding + currentGapHeight / 2;
        int maxY = SCR_HEIGHT - padding - currentGapHeight / 2;
        int range = maxY - minY;
        if (range > 0) {
            gapY = minY + random.nextInt(range);
        } else {
            gapY = SCR_HEIGHT / 2;
        }
    }

    public void setTexture(String path) {
        textureTube.dispose();
        textureTube = loadSafe(path, "tubes/tube.png");
    }

    public void draw(Batch batch) {
        if (isEmpty) return;

        if (isGiant) {
            if (giantTop) {
                // Гигант СВЕРХУ: утоплен за потолок на EDGE_SINK, игровой край на месте
                batch.draw(giantTopTexture, x, SCR_HEIGHT - giantHeight, giantWidth, giantHeight + EDGE_SINK,
                        0, 0, giantTopTexture.getWidth(), giantTopTexture.getHeight(), false, giantFlipY);
            } else {
                // Гигант СНИЗУ: утоплен в пол на EDGE_SINK, верхний край на месте
                batch.draw(giantBottomTexture, x, -EDGE_SINK, giantWidth, giantHeight + EDGE_SINK,
                        0, 0, giantBottomTexture.getWidth(), giantBottomTexture.getHeight(), false, false);
            }
            return;
        }
        int currentWidth = (int)(TUBE_WIDTH * scale);
        int texW = textureTube.getWidth();
        int texH = textureTube.getHeight();
        boolean flipTop = (currentSeason != 1);
        boolean flipBottom = (currentSeason == 1);

        int bottomTop = gapY - currentGapHeight / 2;
        int topBottom = gapY + currentGapHeight / 2;

        if (bottomTop > 0) {
            batch.draw(textureTube, x, -EDGE_SINK, currentWidth, bottomTop + EDGE_SINK,
                    0, 0, texW, texH, false, flipBottom);
        }
        if (topBottom < SCR_HEIGHT) {
            batch.draw(textureTube, x, topBottom, currentWidth, (SCR_HEIGHT - topBottom) + EDGE_SINK,
                    0, 0, texW, texH, false, flipTop);
        }
    }

    public void move() {
        x -= speed;
        if (x < -TUBE_WIDTH * 1.5) {
            isPointReceived = false;
            x = SCR_WIDTH + distanceBetweenTubes;
            if (isTunnelActive) {
                isEmpty = true;
            } else {
                isEmpty = false;
                randomize();
            }
        }
    }

    public boolean isHit(Bird bird) {
        if (isEmpty) return false;

        if (isGiant) {
            int insetX = giantWidth / 3;
            int insetY = 30;
            int left = x + insetX;
            int right = x + giantWidth - insetX;
            boolean horizontal = bird.x + bird.width >= left && bird.x <= right;
            if (!horizontal) return false;
            if (giantTop) {
                return bird.y + bird.height >= SCR_HEIGHT - giantHeight + insetY;
            } else {
                return bird.y <= giantHeight - insetY;
            }
        }

        int currentWidth = (int)(TUBE_WIDTH * scale);
        int hitboxPaddingX = 60;
        int hitboxPaddingY = 50;
        int tubeLeft = x + hitboxPaddingX;
        int tubeRight = x + currentWidth - hitboxPaddingX;
        if (bird.x + bird.width >= tubeLeft && bird.x <= tubeRight) {
            int lowerTubeTop = gapY - currentGapHeight / 2 - hitboxPaddingY;
            if (bird.y <= lowerTubeTop) return true;
            int upperTubeBottom = gapY + currentGapHeight / 2 + hitboxPaddingY;
            if (bird.y + bird.height >= upperTubeBottom) return true;
        }
        return false;
    }

    public boolean needAddPoint(Bird bird) {
        if (isEmpty || isTunnelActive) return false;
        int currentWidth = isGiant ? giantWidth : (int)(TUBE_WIDTH * scale);
        return !isPointReceived && bird.x > x + currentWidth;
    }

    public void setPointReceived() { isPointReceived = true; }

    public void dispose() {
        textureTube.dispose();
        giantBottomTexture.dispose();
        giantTopTexture.dispose();
    }
}