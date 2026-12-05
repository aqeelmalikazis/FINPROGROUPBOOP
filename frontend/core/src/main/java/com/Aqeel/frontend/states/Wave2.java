package com.Aqeel.frontend.states;

import com.Aqeel.frontend.entities.enemy.Enemy;
import com.Aqeel.frontend.systems.WaveManager;

import java.util.LinkedList;
import java.util.Queue;

public class Wave2 implements WaveState{
    private Queue<SpawnEvent> timelineQueue = new LinkedList<>();
    private float waveTimer = 0;

    @Override
    public void onStart() {
        buildWave2Timeline();
        System.out.println("Wave 2 stuff");
    }

    @Override
    public void update(WaveManager manager, float delta) {
        waveTimer += delta;
        while(!timelineQueue.isEmpty() && timelineQueue.peek().getTriggerTime() < waveTimer) {
            SpawnEvent event = timelineQueue.poll();
            event.execute(manager);
        }
        if((timelineQueue.isEmpty() && manager.areAllEnemiesDefeated())) {
            System.out.println("7 Billion people are dead. .");
            WaveManager.waveBeaten();
            manager.setState(new IntermissionState(new Wave2()));}
    }

    private void buildWave2Timeline() {
        for (int i = 0; i < 7; i++) {
            float time = i * 0.25f;
            timelineQueue.add(new SpawnEvent(time, Enemy.Type.GRUNT));
        }
        for (int i = 0; i < 3; i++) {
            float time = 2f + i * 0.1f;
            timelineQueue.add(new SpawnEvent(time, Enemy.Type.RUNNER));
        }
    }

    //Leftover practicum code, maybe i'll be needing it later?
    /*
        // --- Wave 2: Right Mirrored S-Curve Stream (Sub0, 8 Blue Popcorn Fairies, ticks 256 - 368) ---
        float[] w2X = {324f, 316f, 308f, 300f, 292f, 284f, 276f, 268f};
        for (int i = 0; i < w2X.length; i++) {
            float time = 4.27f + i * 0.267f;
            timelineQueue.add(new SpawnEvent(time, w2X[i], 480f, "Right S-Curve Fairy", 8,
                new SCurveMovement(130f, (float) Math.toRadians(270), true),
                null));
        }

        // --- Wave 3: Dual Peeling Streams (Sub1, 10 pairs of Blue Popcorn Fairies, ticks 432 - 576) ---
        for (int i = 0; i < 10; i++) {
            float time = 7.20f + i * 0.267f;
            float leftX = 32f + i * 16f;
            float rightX = 352f - i * 16f;

            timelineQueue.add(new SpawnEvent(time, leftX, 480f, "Wave 3 Left Fairy", 8,
                new DiveAndBankMovement(130f, (float) Math.toRadians(270), 1.67f, -1.1781f, 1.67f),
                null));

            timelineQueue.add(new SpawnEvent(time, rightX, 480f, "Wave 3 Right Fairy", 8,
                new DiveAndBankMovement(130f, (float) Math.toRadians(270), 1.67f, 1.1781f, 1.67f),
                null));
        }
        */
}
