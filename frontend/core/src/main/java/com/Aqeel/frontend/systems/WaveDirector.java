package com.Aqeel.frontend.systems;

import com.Aqeel.frontend.entities.Enemy.Type;

import java.util.List;
import java.util.function.Consumer;

import static com.Aqeel.frontend.entities.Enemy.Type.ARMORED;
import static com.Aqeel.frontend.entities.Enemy.Type.BASIC;
import static com.Aqeel.frontend.entities.Enemy.Type.FAST;

final class WaveDirector {
    private static final List<List<Type>> WAVES = List.of(
        List.of(BASIC, BASIC, BASIC, BASIC, BASIC, BASIC),
        List.of(BASIC, FAST, BASIC, FAST, BASIC, FAST, BASIC, FAST),
        List.of(BASIC, FAST, ARMORED, FAST, BASIC, ARMORED, BASIC, FAST, FAST),
        List.of(FAST, FAST, ARMORED, BASIC, FAST, ARMORED, BASIC, FAST, ARMORED, FAST),
        List.of(ARMORED, FAST, BASIC, FAST, ARMORED, ARMORED, FAST, FAST, BASIC, ARMORED, FAST, ARMORED)
    );
    private int waveIndex;
    private int nextSpawn;
    private float spawnDelay;

    void start(int waveIndex) {
        this.waveIndex = waveIndex;
        nextSpawn = 0;
        spawnDelay = 0;
    }

    void update(float delta, Consumer<Type> spawn) {
        spawnDelay -= delta;
        List<Type> wave = WAVES.get(waveIndex);
        while (spawnDelay <= 0 && nextSpawn < wave.size()) {
            spawn.accept(wave.get(nextSpawn++));
            spawnDelay += 0.95f - waveIndex * 0.10f;
        }
    }

    boolean exhausted() { return nextSpawn == WAVES.get(waveIndex).size(); }
    int count() { return WAVES.size(); }
}
