package com.Aqeel.frontend.systems;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;

import java.util.HashMap;
import java.util.Map;

public class AudioManager {
    private static final float MUSIC_VOLUME = 1f;
    private static final float SOUND_VOLUME = 1f;

    private static AudioManager instance;

    private final Map<String, Sound> soundMap;
    private final Map<String, Music> musicMap;
    private Music currentMusic;
    private String currentMusicKey;

    public AudioManager() {
        soundMap = new HashMap<>();
        musicMap = new HashMap<>();
    }

    public static AudioManager getInstance() {
        if (instance == null) {
            instance = new AudioManager();
        }
        return instance;
    }

    public void registerSound(String key, String filename) {
        if (soundMap.containsKey(key)) {
            return;
        }
        if (Gdx.audio != null && Gdx.files != null && Gdx.files.internal(filename).exists()) {
            soundMap.put(key, Gdx.audio.newSound(Gdx.files.internal(filename)));
        } else {
            System.out.println("No SFX: " + filename);
        }
    }

    public void registerMusic(String key, String filename) {
        if (musicMap.containsKey(key)) {
            return;
        }
        if (Gdx.audio != null && Gdx.files != null && Gdx.files.internal(filename).exists()) {
            musicMap.put(key, Gdx.audio.newMusic(Gdx.files.internal(filename)));
        } else {
            System.out.println("No BGM: " + filename);
        }
    }

    public Sound getSound(String key) {
        return soundMap.get(key);
    }

    public Music getMusic(String key) {
        return musicMap.get(key);
    }
    public String getCurrentMusicKey() {
        return currentMusicKey;
    }

    public void playSound(String key) {
        Sound sound = getSound(key);
        if (sound != null) {
            sound.play(SOUND_VOLUME);
        }
    }

    public void playMusic(String key, boolean loop) {
        Music next = getMusic(key);
        stopMusic();
        if (next == null) {
            System.out.println("Music not registered: " + key);
            return;
        }
        currentMusic = next;
        currentMusicKey = key;
        next.setLooping(loop);
        next.setVolume(MUSIC_VOLUME);
        next.play();
    }

    public void pauseMusic() {
        if (currentMusic != null) {
            currentMusic.pause();
        }
    }

    public void resumeMusic() {
        if (currentMusic != null) {
            currentMusic.play();
        }
    }

    public void stopMusic() {
        if (currentMusic != null) {
            currentMusic.stop();
            currentMusic = null;
        }
    }

    public void init() {
        registerMusic("BG_Music", "BG_Music.ogg");
        registerMusic("BG_Music2", "BG_Music2.ogg");
        registerMusic("BG_Music3", "BG_Music3.ogg");
        registerMusic("BG_Music_Start", "BG_Music_Start.ogg");
        registerMusic("BG_Music_Lose", "BG_Music_Lose.ogg");

        // SOUND
        registerSound("Shoot_Archer", "Shoot_Archer.ogg");
        registerSound("Shoot_Cannon", "Shoot_Cannon.ogg");
        registerSound("Shoot_Frost", "Shoot_Frost.ogg");
        registerSound("Explode", "Explosion.ogg");
        registerSound("Explode_Rare", "Explosion_Rare.ogg");
        registerSound("Frost_Crash", "Frost_Crash.ogg");

        registerSound("Keep_Damaged", "Keep_Damaged.ogg");
        registerSound("Money", "Money.ogg");
        registerSound("Money2", "Money2.ogg");
        registerSound("Money3", "Money3.ogg");
        registerSound("BadPlacement", "BadPlacement.ogg");
        registerSound("BadPlacement2", "BadPlacement2.ogg");
        registerSound("TowerBuild", "TowerBuild.ogg");
        registerSound("TowerBuild2", "TowerBuild2.ogg");
        registerSound("EnemyIncoming", "EnemyIncoming.ogg");
        registerSound("DifficultyEasy", "DifficultyEasy.ogg");
        registerSound("DifficultyMedium", "DifficultyMedium.ogg");
        registerSound("DifficultyHard", "DifficultyHard.ogg");

        registerSound("Enemy_Damaged", "Enemy_Damaged.ogg");
        registerSound("Enemy_Damaged_Armored", "Enemy_Damaged_Armored.ogg");
        registerSound("Enemy_Die", "Enemy_Die.ogg");
        registerSound("Enemy_Die_Rare", "Enemy_Die_Rare.ogg");

        //TerrariaBossRoar.wav
        registerSound("Roar", "Roar_0.wav");
    }

    public void dispose() {
        for (Sound sound : soundMap.values()) {
            sound.dispose();
        }
        for (Music music : musicMap.values()) {
            music.dispose();
        }
        soundMap.clear();
        musicMap.clear();
        currentMusic = null;
    }
}
