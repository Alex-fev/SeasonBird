package ru.samsung.gamestudio.components;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;

public class VolumeSlider {
    public float value; // 0..1
    private final float x, y, width;
    private final Texture pixel;
    private final BitmapFont font;
    private final String label;

    public VolumeSlider(float x, float y, float width, float value, String label) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.value = value;
        this.label = label;
        Pixmap pm = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pm.setColor(1f, 1f, 1f, 1f);
        pm.fill();
        pixel = new Texture(pm);
        pm.dispose();
        font = new BitmapFont();
        font.getData().setScale(2f);
        font.setColor(Color.WHITE);
    }


    public boolean touch(float tx, float ty) {
        if (tx >= x - 10 && tx <= x + width + 10 && ty >= y - 15 && ty <= y + 35) {
            value = (tx - x) / width;
            if (value < 0f) value = 0f;
            if (value > 1f) value = 1f;
            return true;
        }
        return false;
    }

    public void draw(Batch batch) {
        font.draw(batch, label, x, y + 45);
        batch.setColor(0.15f, 0.15f, 0.15f, 0.8f);
        batch.draw(pixel, x, y, width, 14);
        batch.setColor(0.35f, 0.75f, 1f, 1f);
        batch.draw(pixel, x, y, width * value, 14);
        batch.setColor(1f, 1f, 1f, 1f);
        batch.draw(pixel, x + width * value - 5, y - 7, 10, 28);
        batch.setColor(1f, 1f, 1f, 1f);
    }

    public void dispose() {
        pixel.dispose();
        font.dispose();
    }
}