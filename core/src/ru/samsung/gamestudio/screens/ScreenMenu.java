package ru.samsung.gamestudio.screens;

import static ru.samsung.gamestudio.MyGdxGame.SCR_HEIGHT;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.ScreenUtils;
import ru.samsung.gamestudio.components.MovingBackground;
import ru.samsung.gamestudio.MyGdxGame;
import ru.samsung.gamestudio.components.TextButton;
import ru.samsung.gamestudio.components.VolumeSlider;

public class ScreenMenu implements Screen {
    MyGdxGame myGdxGame;
    MovingBackground background;
    TextButton buttonStart;
    TextButton buttonExit;
    VolumeSlider sliderMusic;
    VolumeSlider sliderSfx;

    private int cheatTaps = 0;
    private long lastTapMs = 0;

    public ScreenMenu(MyGdxGame myGdxGame) {
        this.myGdxGame = myGdxGame;
        buttonStart = new TextButton(100, 400, "Start");
        buttonExit = new TextButton(100, 150, "Exit");
        buttonStart.alignRight(100);
        buttonExit.alignRight(100);
        sliderMusic = new VolumeSlider(100, 320, 400, 0.6f, "Music");
        sliderSfx = new VolumeSlider(100, 220, 400, 1.0f, "Effects");
        background = new MovingBackground("backgrounds/restart_bg.png");
    }

    @Override
    public void show() {
        myGdxGame.sound.stopRadio();
        myGdxGame.sound.playMenuMusic();
        sliderMusic.value = myGdxGame.sound.musicVolume;
        sliderSfx.value = myGdxGame.sound.sfxVolume;
    }

    @Override
    public void render(float delta) {
        if (Gdx.input.justTouched()) {
            Vector3 touch = myGdxGame.camera.unproject(
                    new Vector3(Gdx.input.getX(), Gdx.input.getY(), 0)
            );
            int tx = (int) touch.x;
            int ty = (int) touch.y;
            if (buttonStart.isHit(tx, ty)) {
                myGdxGame.sound.playSfx("click");
                myGdxGame.setScreen(myGdxGame.screenGame);
            }
            if (buttonExit.isHit(tx, ty)) {
                myGdxGame.sound.playSfx("click");
                Gdx.app.exit();
            }
            if (tx < 200 && ty > SCR_HEIGHT - 200) {
                long now = System.currentTimeMillis();
                cheatTaps = (now - lastTapMs < 600) ? cheatTaps + 1 : 1;
                lastTapMs = now;
                if (cheatTaps >= 3) {
                    cheatTaps = 0;
                    myGdxGame.showHitboxes = !myGdxGame.showHitboxes;
                }
            }
        }
        if (Gdx.input.isTouched()) {
            Vector3 touch = myGdxGame.camera.unproject(
                    new Vector3(Gdx.input.getX(), Gdx.input.getY(), 0)
            );
            if (sliderMusic.touch(touch.x, touch.y)) {
                myGdxGame.sound.setMusicVolume(sliderMusic.value);
            }
            if (sliderSfx.touch(touch.x, touch.y)) {
                myGdxGame.sound.setSfxVolume(sliderSfx.value);
            }
        }
        ScreenUtils.clear(1, 0, 0, 1);
        myGdxGame.camera.update();
        myGdxGame.batch.setProjectionMatrix(myGdxGame.camera.combined);
        myGdxGame.batch.begin();
        background.draw(myGdxGame.batch);
        sliderMusic.draw(myGdxGame.batch);
        sliderSfx.draw(myGdxGame.batch);
        buttonStart.draw(myGdxGame.batch);
        buttonExit.draw(myGdxGame.batch);
        myGdxGame.batch.end();
    }

    @Override public void resize(int width, int height) {}
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}

    @Override
    public void dispose() {
        background.dispose();
        buttonExit.dispose();
        buttonStart.dispose();
        sliderMusic.dispose();
        sliderSfx.dispose();
    }
}