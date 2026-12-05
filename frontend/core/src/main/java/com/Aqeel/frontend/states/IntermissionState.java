package com.Aqeel.frontend.states;

import com.Aqeel.frontend.systems.WaveManager;

public class IntermissionState implements WaveState{
    private float waveTimer = 0;
    private WaveState nextWave;

    public IntermissionState(WaveState nextWave) {this.nextWave = nextWave;}
    @Override
    public void onStart() {
        System.out.println("Intermission. .");
    }

    @Override
    public void update(WaveManager manager, float delta) {
        waveTimer += delta;
        //10 seconds, supposedly
        // 16f ~= 16 seconds, so 1:1?
        if(waveTimer >= 10f) {
            manager.setState(nextWave);
            System.out.println("Starting Wave. .");
        }
    }

    public void startWave(){ if(waveTimer <= 16){ waveTimer = 16f;}}
}
