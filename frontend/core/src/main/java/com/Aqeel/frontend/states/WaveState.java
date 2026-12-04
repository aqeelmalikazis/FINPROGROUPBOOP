package com.Aqeel.frontend.states;

import com.Aqeel.frontend.systems.WaveManager;

public interface WaveState {
    void onStart();
    void update(WaveManager manager, float delta);
}
