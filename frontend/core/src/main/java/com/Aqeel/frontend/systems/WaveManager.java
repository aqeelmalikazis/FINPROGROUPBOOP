package com.Aqeel.frontend.systems;

import com.Aqeel.frontend.Main;
import com.Aqeel.frontend.entities.Button;
import com.Aqeel.frontend.entities.GameObject;
import com.Aqeel.frontend.entities.enemy.Enemy;
import com.Aqeel.frontend.entities.towers.Tower;
import com.Aqeel.frontend.states.IntermissionState;
import com.Aqeel.frontend.states.Wave1;
import com.Aqeel.frontend.states.Wave2;
import com.Aqeel.frontend.states.WaveState;
import com.badlogic.gdx.math.Rectangle;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

public class WaveManager {
    private WaveState currentState;
    private WaveState intermissionWave;
    private List<PathPoint> pathPoints;
    private LinkedList<GameObject> activeEntities;
    private LinkedList<Enemy> enemyPool;

    private LinkedList<Enemy> enemies = new LinkedList<>();
    private static WaveState[] waves = {new Wave1(), new Wave2()};
    private static int waveCount = 0;

    public WaveManager(LinkedList<GameObject> activeEntities, LinkedList<Enemy> enemyPool,
                       List<PathPoint> pathPoints)
    {
        this.activeEntities = activeEntities;
        this.enemyPool = enemyPool;
        this.pathPoints = pathPoints;
        this.setState(null);

        intermissionWave = new IntermissionState(getWaveOrder());
        setState(intermissionWave);
    }

    public void setState(WaveState newState) {
        if(newState != null) {
            System.out.println(waveCount);
            this.currentState = newState;
            this.currentState.onStart();
        }
    }

    public void update(float delta) {if(currentState != null) {currentState.update(this,  delta);}}

    // ====================================================
    // Helper
    // ====================================================
    public Enemy spawnEnemy(Enemy.Type type) {
        Enemy e = EntityFactory.spawnEnemy(type, pathPoints, enemyPool, activeEntities);
        if (!enemies.contains(e)) {enemies.add(e);}
        return e;
    }

    public LinkedList<Enemy> getEnemies() {return enemies;}
    public WaveState getCurrentState() { return currentState;}
    public static WaveState getWaveOrder(){
        int waveCount1 = waveCount;
        return (waves[waveCount1]);}
    public static void waveBeaten(){waveCount++;}

    public boolean areAllEnemiesDefeated() {
        if (enemies == null || enemies.isEmpty()) return true;
        for (Enemy e : enemies) {if (e != null && !e.isDestroyed()) {return false;}}
        return true;
    }
}
