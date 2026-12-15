package ru.samsung.gamestudio;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import ru.samsung.gamestudio.components.SoundManager;
import ru.samsung.gamestudio.screens.ScreenGame;
import ru.samsung.gamestudio.screens.ScreenMenu;
import ru.samsung.gamestudio.screens.ScreenRestart;

public class MyGdxGame extends Game {
    public SpriteBatch batch;
    public OrthographicCamera camera;
    public static final int SCR_WIDTH = 1280;
    public static final int SCR_HEIGHT = 720;
    public ScreenGame screenGame;
    public ScreenMenu screenMenu;
    public ScreenRestart screenRestart;
    public boolean showHitboxes = false;
    public int currentSeason = 1;
    public SoundManager sound;

    public void nextSeason() {
        currentSeason = currentSeason % 4 + 1;
    }

    @Override
    public void create() {
        batch = new SpriteBatch();
        camera = new OrthographicCamera();
        camera.setToOrtho(false, SCR_WIDTH, SCR_HEIGHT);
        sound = new SoundManager();
        screenGame = new ScreenGame(this);
        screenMenu = new ScreenMenu(this);
        screenRestart = new ScreenRestart(this);
        setScreen(screenMenu);
    }

    @Override
    public void pause() {
        sound.pauseMusic();
    }

    @Override
    public void resume() {
        sound.resumeMusic();
    }

    @Override
    public void dispose() {
        batch.dispose();
        sound.dispose();
        screenGame.dispose();
        screenMenu.dispose();
        screenRestart.dispose();
    }
}