package ru.samsung.gamestudio.components;

import static ru.samsung.gamestudio.MyGdxGame.SCR_HEIGHT;
import static ru.samsung.gamestudio.MyGdxGame.SCR_WIDTH;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.math.MathUtils;

public class ParticleManager {
    public static final int LAYER_BACKGROUND = 0;
    public static final int LAYER_FOREGROUND = 1;

    private static final int BG_COUNT = 70;
    private static final int FG_COUNT = 15;

    private static final float[] SIN_TABLE = new float[360];
    static {
        for (int i = 0; i < 360; i++) {
            SIN_TABLE[i] = MathUtils.sin(i * MathUtils.degreesToRadians);
        }
    }

    private static class Particle {
        float x, y;
        float vx, vy;
        float size;
        float alpha, baseAlpha;
        float phase;
        float swaySpeed;
        float swayAmp;
        int layer;
    }

    private final Particle[] particles;
    private Texture texture;
    private int season;

    public ParticleManager(int startSeason) {
        particles = new Particle[BG_COUNT + FG_COUNT];
        for (int i = 0; i < particles.length; i++) {
            particles[i] = new Particle();
            particles[i].layer = (i < BG_COUNT) ? LAYER_BACKGROUND : LAYER_FOREGROUND;
        }
        this.season = startSeason;
        texture = loadTexture(season);
        for (Particle p : particles) {
            randomize(p, true);
        }
    }

    public void setSeason(int newSeason) {
        if (newSeason == season) return;
        season = newSeason;
        texture.dispose();
        texture = loadTexture(season);
        for (Particle p : particles) {
            randomize(p, true);
        }
    }

    private Texture loadTexture(int season) {
        switch (season) {
            case 2:
                return loadOrMake("particles/petal.png", false, 22, 14, new Color(1f, 0.62f, 0.75f, 1f));
            case 3:
                return loadOrMake("particles/dust.png", true, 20, 20, new Color(0.87f, 0.78f, 0.58f, 1f));
            case 4:
                return loadOrMake("particles/leaf.png", false, 26, 16, new Color(0.91f, 0.52f, 0.13f, 1f));
            default:
                return loadOrMake("particles/snow.png", true, 24, 24, new Color(1f, 1f, 1f, 1f));
        }
    }

    private Texture loadOrMake(String path, boolean circle, int w, int h, Color color) {
        FileHandle f = Gdx.files.internal(path);
        if (f.exists()) return new Texture(f);
        return circle ? makeSoftCircle(w, color) : makeEllipse(w, h, color);
    }


    private Texture makeSoftCircle(int size, Color color) {
        Pixmap pm = new Pixmap(size, size, Pixmap.Format.RGBA8888);
        float c = size / 2f;
        for (int x = 0; x < size; x++) {
            for (int y = 0; y < size; y++) {
                float dx = x + 0.5f - c;
                float dy = y + 0.5f - c;
                float dist = (float) Math.sqrt(dx * dx + dy * dy) / c;
                float a = Math.max(0f, 1f - dist);
                a *= a;
                pm.setColor(color.r, color.g, color.b, a * color.a);
                pm.drawPixel(x, y);
            }
        }
        Texture t = new Texture(pm);
        pm.dispose();
        return t;
    }


    private Texture makeEllipse(int w, int h, Color color) {
        Pixmap pm = new Pixmap(w, h, Pixmap.Format.RGBA8888);
        float cx = w / 2f;
        float cy = h / 2f;
        for (int x = 0; x < w; x++) {
            for (int y = 0; y < h; y++) {
                float dx = (x + 0.5f - cx) / cx;
                float dy = (y + 0.5f - cy) / cy;
                float d = dx * dx + dy * dy;
                if (d <= 1f) {
                    float a = Math.min(1f, (1f - d) * 3f);
                    pm.setColor(color.r, color.g, color.b, a * color.a);
                    pm.drawPixel(x, y);
                }
            }
        }
        Texture t = new Texture(pm);
        pm.dispose();
        return t;
    }

    private float rand(float min, float max) {
        return MathUtils.random(min, max);
    }


    private float fastSin(float phaseDeg) {
        int idx = ((int) phaseDeg) % 360;
        if (idx < 0) idx += 360;
        return SIN_TABLE[idx];
    }

    private void randomize(Particle p, boolean anywhere) {
        boolean fg = (p.layer == LAYER_FOREGROUND);
        p.phase = MathUtils.random(0f, 360f);

        switch (season) {
            case 2:
                p.vx = -rand(30, 70) * (fg ? 2.2f : 1f);
                p.vy = -rand(25, 60) * (fg ? 1.7f : 1f);
                p.swayAmp = rand(25, 55);
                p.swaySpeed = rand(70f, 150f);
                p.size = fg ? rand(14, 22) : rand(7, 12);
                p.baseAlpha = fg ? rand(0.55f, 0.8f) : rand(0.3f, 0.55f);
                break;
            case 3:
                p.vx = -rand(50, 120) * (fg ? 2.5f : 1f);
                p.vy = rand(-18, 18);
                p.swayAmp = rand(8, 20);
                p.swaySpeed = rand(50f, 120f);
                p.size = fg ? rand(10, 18) : rand(3, 8);
                p.baseAlpha = fg ? rand(0.35f, 0.55f) : rand(0.18f, 0.35f);
                break;
            case 4:
                p.vx = -rand(35, 80) * (fg ? 2.2f : 1f);
                p.vy = -rand(35, 80) * (fg ? 1.6f : 1f);
                p.swayAmp = rand(30, 65);
                p.swaySpeed = rand(60f, 130f);
                p.size = fg ? rand(16, 26) : rand(8, 14);
                p.baseAlpha = fg ? rand(0.6f, 0.85f) : rand(0.35f, 0.6f);
                break;
            default:
                p.vx = -rand(20, 60) * (fg ? 2.5f : 1f);
                p.vy = -rand(35, 90) * (fg ? 1.8f : 1f);
                p.swayAmp = rand(10, 30);
                p.swaySpeed = rand(60f, 150f);
                p.size = fg ? rand(10, 18) : rand(4, 9);
                p.baseAlpha = fg ? rand(0.5f, 0.8f) : rand(0.3f, 0.6f);
                break;
        }

        p.alpha = p.baseAlpha;

        if (anywhere) {
            p.x = MathUtils.random(0, SCR_WIDTH);
            p.y = MathUtils.random(0, SCR_HEIGHT);
        } else {
            if (season == 3) {

                p.x = SCR_WIDTH + p.size;
                p.y = MathUtils.random(0, SCR_HEIGHT);
            } else {

                p.x = MathUtils.random(0, SCR_WIDTH + 100);
                p.y = SCR_HEIGHT + p.size;
            }
        }
    }

    public void update(float delta) {
        if (delta > 0.1f) delta = 0.1f;
        for (Particle p : particles) {
            p.phase += p.swaySpeed * delta;
            if (p.phase >= 360f) p.phase -= 360f;
            p.x += (p.vx + fastSin(p.phase) * p.swayAmp) * delta;
            p.y += p.vy * delta;

            p.alpha = p.baseAlpha * (0.85f + 0.15f * fastSin(p.phase * 2f));

            if (p.x < -60 || p.y < -60 || p.y > SCR_HEIGHT + 60) {
                randomize(p, false);
            }
        }
    }

    public void draw(Batch batch, int layer) {
        for (Particle p : particles) {
            if (p.layer != layer) continue;
            float half = p.size / 2f;
            batch.setColor(1f, 1f, 1f, p.alpha);

            batch.draw(texture, p.x - half, p.y - half, p.size, p.size);
        }
        batch.setColor(1f, 1f, 1f, 1f);
    }

    public void dispose() {
        texture.dispose();
    }
}