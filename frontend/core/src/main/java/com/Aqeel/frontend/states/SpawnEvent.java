package com.Aqeel.frontend.states;

import com.Aqeel.frontend.entities.enemy.Enemy;
import com.Aqeel.frontend.systems.AssetManager;
import com.Aqeel.frontend.systems.WaveManager;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

public class SpawnEvent {
    private final float triggerTime;
    private final Enemy.Type type;

    public SpawnEvent(float triggerTime, Enemy.Type type) {
        this.triggerTime = triggerTime;
        this.type = type;
    }

    public Enemy execute(WaveManager manager)
    {
        Enemy e = manager.spawnEnemy(type);
        return e;
    }

    public float getTriggerTime(){ return triggerTime;}
}
