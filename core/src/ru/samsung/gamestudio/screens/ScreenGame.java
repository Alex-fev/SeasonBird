package ru.samsung.gamestudio.screens;

import static ru.samsung.gamestudio.MyGdxGame.SCR_HEIGHT;
import static ru.samsung.gamestudio.MyGdxGame.SCR_WIDTH;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.utils.ScreenUtils;
import ru.samsung.gamestudio.characters.Bird;
import ru.samsung.gamestudio.characters.TunnelWall;
import ru.samsung.gamestudio.components.MovingBackground;
import ru.samsung.gamestudio.MyGdxGame;
import ru.samsung.gamestudio.components.ParticleManager;
import ru.samsung.gamestudio.components.PointCounter;
import ru.samsung.gamestudio.characters.Tube;
import ru.samsung.gamestudio.components.VisualEffects;

public class ScreenGame implements Screen {
    final int pointCounterMarginTop = 60;
    final int pointCounterMarginRight = 400;
    MyGdxGame myGdxGame;
    Bird bird;
    PointCounter pointCounter;
    MovingBackground background;
    ParticleManager particles;
    VisualEffects visualEffects;
    int tubeCount = 3;
    Tube[] tubes;
    int gamePoints;
    boolean isGameOver;
    int POINTS_FOR_NEXT_SEASON = 30;
    int nextSeasonTarget = POINTS_FOR_NEXT_SEASON;
    TunnelWall transitionWall;
    boolean birdHidden = false;

    private static final float FIXED_STEP = 1f / 60f;
    private static final int MAX_STEPS = 4;
    private float accumulator = 0f;

    public ScreenGame(MyGdxGame myGdxGame) {
        this.myGdxGame = myGdxGame;
        background = new MovingBackground("backgrounds/bg_winter_city.png");
        particles = new ParticleManager(myGdxGame.currentSeason);
        visualEffects = new VisualEffects();
        bird = new Bird(20, SCR_HEIGHT / 2, 10, 174, 130);
        pointCounter = new PointCounter(SCR_WIDTH - pointCounterMarginRight, SCR_HEIGHT - pointCounterMarginTop);
        transitionWall = null;
        initTubes();
        updateSeasonAssets();
    }

    @Override
    public void show() {
        gamePoints = 0;
        isGameOver = false;
        bird.setY(SCR_HEIGHT / 2);
        transitionWall = null;
        birdHidden = false;
        accumulator = 0f;
        initTubes();
        nextSeasonTarget = POINTS_FOR_NEXT_SEASON;
        updateSeasonAssets();
        myGdxGame.sound.playSfx("enter");
        myGdxGame.sound.stopMenuMusic();
        myGdxGame.sound.startRadio();
    }

    @Override
    public void render(float delta) {
        if (delta > 0.25f) delta = 0.25f;

        if (Gdx.input.justTouched() && !birdHidden) bird.onClick();

        accumulator += delta;
        int steps = 0;
        while (accumulator >= FIXED_STEP && steps < MAX_STEPS) {
            stepLogic();
            accumulator -= FIXED_STEP;
            steps++;
        }
        if (steps == MAX_STEPS) accumulator = 0f;

        particles.update(delta);
        myGdxGame.sound.updateRadio(delta);

        if (isGameOver) {
            myGdxGame.sound.playSfx("lose");
            myGdxGame.sound.stopRadio();
            myGdxGame.screenRestart.gamePoints = gamePoints;
            myGdxGame.setScreen(myGdxGame.screenRestart);
            return;
        }

        ScreenUtils.clear(1, 0, 0, 1);
        myGdxGame.camera.update();
        myGdxGame.batch.setProjectionMatrix(myGdxGame.camera.combined);
        myGdxGame.batch.begin();
        background.draw(myGdxGame.batch);
        particles.draw(myGdxGame.batch, ParticleManager.LAYER_BACKGROUND);
        for (Tube tube : tubes) tube.draw(myGdxGame.batch);
        if (transitionWall != null) {
            transitionWall.draw(myGdxGame.batch);
        }
        if (!birdHidden) {
            bird.draw(myGdxGame.batch);
        }
        particles.draw(myGdxGame.batch, ParticleManager.LAYER_FOREGROUND);
        visualEffects.draw(myGdxGame.batch);
        pointCounter.draw(myGdxGame.batch, gamePoints);
        myGdxGame.batch.end();
    }

    private void stepLogic() {
        if (transitionWall == null && gamePoints >= nextSeasonTarget) {
            transitionWall = new TunnelWall();
            for (Tube tube : tubes) tube.isTunnelActive = true;
        }

        background.move();

        if (transitionWall != null) {
            transitionWall.move();
            if (!birdHidden && transitionWall.x < bird.x + bird.width) {
                birdHidden = true;
            }
            if (!transitionWall.bgChanged && (transitionWall.x + transitionWall.entranceWidth <= 0)) {
                transitionWall.bgChanged = true;
                myGdxGame.nextSeason();
                nextSeasonTarget += POINTS_FOR_NEXT_SEASON;
                updateSeasonAssets();
            }
            if (birdHidden && transitionWall.x + transitionWall.totalWidth < bird.x) {
                birdHidden = false;
            }
            if (transitionWall.isHit(bird)) {
                isGameOver = true;
            }
            if (transitionWall.justPassed(bird)) {
                transitionWall.isPassed = true;
            }
            if (transitionWall.x < -transitionWall.totalWidth) {
                transitionWall.dispose();
                transitionWall = null;
                for (Tube tube : tubes) tube.isTunnelActive = false;
            }
        }

        for (Tube tube : tubes) {
            tube.move();
            if (!birdHidden && tube.isHit(bird)) isGameOver = true;
            else if (tube.needAddPoint(bird)) {
                gamePoints += 1;
                tube.setPointReceived();
            }
        }

        if (!birdHidden) {
            bird.fly();
            if (!bird.isInField()) isGameOver = true;
        }
    }

    private void updateSeasonAssets() {
        int season = myGdxGame.currentSeason;
        for (Tube tube : tubes) {
            tube.setSeason(season);
        }
        particles.setSeason(season);
        visualEffects.setSeason(season);
        switch (season) {
            case 1:
                background.setTexture("backgrounds/bg_winter_city.png");
                for (Tube tube : tubes) tube.setTexture("tubes/tube_winter.png");
                break;
            case 2:
                background.setTexture("backgrounds/bg_spring_april.png");
                for (Tube tube : tubes) tube.setTexture("tubes/flowers.png");
                break;
            case 3:
                background.setTexture("backgrounds/bg_summer_july.png");
                for (Tube tube : tubes) tube.setTexture("tubes/tube_summer.png");
                break;
            case 4:
                background.setTexture("backgrounds/bg_autumn_sept.png");
                for (Tube tube : tubes) tube.setTexture("tubes/tube_autumn.png");
                break;
        }
    }

    @Override
    public void resize(int width, int height) {}
    @Override
    public void pause() {}
    @Override
    public void resume() {}
    @Override
    public void hide() {}
    @Override
    public void dispose() {
        bird.dispose();
        background.dispose();
        particles.dispose();
        visualEffects.dispose();
        pointCounter.dispose();
        if (transitionWall != null) transitionWall.dispose();
        for (int i = 0; i < tubeCount; i++) tubes[i].dispose();
    }

    void initTubes() {
        tubes = new Tube[tubeCount];
        for (int i = 0; i < tubeCount; i++) {
            tubes[i] = new Tube(tubeCount, i);
        }
    }
}