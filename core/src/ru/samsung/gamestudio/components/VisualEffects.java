package ru.samsung.gamestudio.components;

import static ru.samsung.gamestudio.MyGdxGame.SCR_HEIGHT;
import static ru.samsung.gamestudio.MyGdxGame.SCR_WIDTH;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;

public class VisualEffects {
    private Texture vignetteTexture;
    private Texture pixel;
    private final Color tintColor = new Color(1f, 1f, 1f, 0f);
    private final Color vignetteColor = new Color(0f, 0f, 0f, 1f);
    private int currentSeason = 1;


    private static final float[][] SEASON_TINTS = {
            {0.7f, 0.8f, 1.0f, 0.15f},
            {1.0f, 0.85f, 0.9f, 0.12f},
            {1.0f, 1.0f, 0.7f, 0.10f},
            {1.0f, 0.8f, 0.5f, 0.13f}
    };


    private static final float[][] SEASON_VIGNETTES = {
            {0.35f, 0.45f, 0.75f},
            {0.80f, 0.55f, 0.65f},
            {0.85f, 0.75f, 0.40f},
            {0.70f, 0.35f, 0.30f}
    };


    private static final float VIGNETTE_MAX_ALPHA = 0.38f;

    public VisualEffects() {
        vignetteTexture = createVignetteTexture();
        Pixmap pm = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pm.setColor(1f, 1f, 1f, 1f);
        pm.fill();
        pixel = new Texture(pm);
        pm.dispose();
        applySeason(1);
    }

    private Texture createVignetteTexture() {
        int size = 512;
        Pixmap pm = new Pixmap(size, size, Pixmap.Format.RGBA8888);
        float center = size / 2f;
        for (int x = 0; x < size; x++) {
            for (int y = 0; y < size; y++) {
                float dx = x - center;
                float dy = y - center;
                float dist = (float) Math.sqrt(dx * dx + dy * dy) / center;
                if (dist > 1f) dist = 1f;
                float a = VIGNETTE_MAX_ALPHA * dist * dist;
                pm.setColor(1f, 1f, 1f, a);
                pm.drawPixel(x, y);
            }
        }
        Texture t = new Texture(pm);
        pm.dispose();
        return t;
    }

    public void setSeason(int season) {
        if (season == currentSeason) return;
        currentSeason = season;
        applySeason(season);
    }

    private void applySeason(int season) {
        int idx = season - 1;
        if (idx < 0 || idx >= SEASON_TINTS.length) idx = 0;
        tintColor.set(SEASON_TINTS[idx][0], SEASON_TINTS[idx][1], SEASON_TINTS[idx][2], SEASON_TINTS[idx][3]);
        vignetteColor.set(SEASON_VIGNETTES[idx][0], SEASON_VIGNETTES[idx][1], SEASON_VIGNETTES[idx][2], 1f);
    }

    public void draw(Batch batch) {

        batch.setColor(tintColor);
        batch.draw(pixel, 0, 0, SCR_WIDTH, SCR_HEIGHT);

        batch.setColor(vignetteColor);
        batch.draw(vignetteTexture, 0, 0, SCR_WIDTH, SCR_HEIGHT);
        batch.setColor(1f, 1f, 1f, 1f);
    }

    public void dispose() {
        vignetteTexture.dispose();
        pixel.dispose();
    }
}