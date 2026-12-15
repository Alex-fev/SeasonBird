package ru.samsung.gamestudio.components;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.files.FileHandle;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.TreeMap;

public class SoundManager {
    public float musicVolume = 0.6f;
    public float sfxVolume = 1.0f;


    private static final float GAP_TIME = 2.0f;
    private static final float FADE_IN_TIME = 1.0f;

    private static final int STATE_OFF = 0;
    private static final int STATE_FADE_IN = 1;
    private static final int STATE_PLAYING = 2;
    private static final int STATE_GAP = 3;

    private Music menuMusic;
    private Music radioMusic;
    private final ArrayList<FileHandle> playlist = new ArrayList<FileHandle>();
    private FileHandle menuTrack;
    private final HashMap<String, FileHandle> sfxFiles = new HashMap<String, FileHandle>();
    private final HashMap<String, Sound> sfxCache = new HashMap<String, Sound>();
    private int radioIndex = -1;
    private int radioState = STATE_OFF;
    private float stateTimer = 0f;

    public SoundManager() {
        scanAll();
    }


    public void scanAll() {
        playlist.clear();
        menuTrack = null;
        sfxFiles.clear();
        TreeMap<Integer, FileHandle> byNum = new TreeMap<Integer, FileHandle>();
        FileHandle musicDir = Gdx.files.internal("music/");
        if (musicDir.exists()) {
            for (FileHandle f : musicDir.list()) {
                String n = f.name().toLowerCase();
                if (!isAudio(n)) continue;
                if (n.startsWith("gt")) {
                    int num = parseNumber(n.substring(2));
                    if (num > 0) byNum.put(num, f);
                } else if (n.startsWith("menu") && menuTrack == null) {
                    menuTrack = f;
                }
            }
        }
        for (Integer key : byNum.keySet()) {
            playlist.add(byNum.get(key));
        }
        FileHandle sfxDir = Gdx.files.internal("sfx/");
        if (sfxDir.exists()) {
            for (FileHandle f : sfxDir.list()) {
                String n = f.name().toLowerCase();
                if (!isAudio(n)) continue;
                int dot = n.lastIndexOf('.');
                sfxFiles.put(dot > 0 ? n.substring(0, dot) : n, f);
            }
        }

        Gdx.app.log("SEASONBIRD", "Radio tracks found: " + playlist.size());
        for (FileHandle f : playlist) {
            Gdx.app.log("SEASONBIRD", "   track: " + f.path());
        }
        Gdx.app.log("SEASONBIRD", "Menu track: " + (menuTrack != null ? menuTrack.path() : "НЕ НАЙДЕН"));
        Gdx.app.log("SEASONBIRD", "SFX found: " + sfxFiles.keySet().toString());
    }

    private boolean isAudio(String n) {
        return n.endsWith(".ogg") || n.endsWith(".mp3") || n.endsWith(".wav")
                || n.endsWith(".m4a") || n.endsWith(".aac") || n.endsWith(".flac");
    }

    private int parseNumber(String s) {
        int num = 0;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c >= '0' && c <= '9') num = num * 10 + (c - '0');
            else if (num > 0) break;
        }
        return num;
    }


    public void setMusicVolume(float v) {
        musicVolume = clamp01(v);
        if (menuMusic != null) menuMusic.setVolume(musicVolume);
        if (radioMusic != null && radioState == STATE_PLAYING) radioMusic.setVolume(musicVolume);
    }

    public void setSfxVolume(float v) {
        sfxVolume = clamp01(v);
    }

    private float clamp01(float v) {
        if (v < 0f) return 0f;
        if (v > 1f) return 1f;
        return v;
    }


    public void playMenuMusic() {
        if (menuMusic != null) return;
        if (menuTrack == null) return;
        menuMusic = Gdx.audio.newMusic(menuTrack);
        menuMusic.setLooping(true);
        menuMusic.setVolume(musicVolume);
        menuMusic.play();
    }

    public void stopMenuMusic() {
        if (menuMusic != null) {
            menuMusic.stop();
            menuMusic.dispose();
            menuMusic = null;
        }
    }



    public void startRadio() {
        if (radioState != STATE_OFF) return;
        if (playlist.isEmpty()) return;
        radioIndex = (radioIndex + 1) % playlist.size();
        playRadioTrack();
    }

    private void playRadioTrack() {
        radioMusic = Gdx.audio.newMusic(playlist.get(radioIndex));
        radioMusic.setLooping(false);
        radioMusic.setVolume(0f);
        radioMusic.play();
        radioState = STATE_FADE_IN;
        stateTimer = 0f;
        Gdx.app.log("SEASONBIRD", "Radio playing: " + playlist.get(radioIndex).path());
    }

    public void stopRadio() {
        if (radioMusic != null) {
            radioMusic.stop();
            radioMusic.dispose();
            radioMusic = null;
        }
        radioState = STATE_OFF;
    }

    public void updateRadio(float delta) {
        if (radioState == STATE_OFF || radioMusic == null) return;
        switch (radioState) {
            case STATE_FADE_IN:
                stateTimer += delta;
                float fi = Math.min(1f, stateTimer / FADE_IN_TIME);
                radioMusic.setVolume(musicVolume * fi);
                if (fi >= 1f) radioState = STATE_PLAYING;
                break;
            case STATE_PLAYING:
                if (!radioMusic.isPlaying()) {
                    radioMusic.dispose();
                    radioMusic = null;
                    radioState = STATE_GAP;
                    stateTimer = GAP_TIME;
                }
                break;
            case STATE_GAP:
                stateTimer -= delta;
                if (stateTimer <= 0f) {
                    radioIndex = (radioIndex + 1) % playlist.size();
                    playRadioTrack();
                }
                break;
        }
    }

    public void playSfx(String name) {
        String key = name.toLowerCase();
        FileHandle f = sfxFiles.get(key);
        if (f == null) {
            for (String k : sfxFiles.keySet()) {
                if (k.startsWith(key)) {
                    f = sfxFiles.get(k);
                    break;
                }
            }
        }
        if (f == null) {
            Gdx.app.log("SEASONBIRD", "SFX NOT FOUND: " + name);
            return;
        }
        Sound s = sfxCache.get(f.path());
        if (s == null) {
            s = Gdx.audio.newSound(f);
            sfxCache.put(f.path(), s);
        }
        s.play(sfxVolume);
    }


    public void pauseMusic() {
        if (menuMusic != null) menuMusic.pause();
        if (radioMusic != null) radioMusic.pause();
    }

    public void resumeMusic() {
        if (menuMusic != null) menuMusic.play();
        if (radioMusic != null && radioState != STATE_GAP) radioMusic.play();
    }

    public void dispose() {
        stopMenuMusic();
        stopRadio();
        for (Sound s : sfxCache.values()) {
            s.dispose();
        }
        sfxCache.clear();
    }
}