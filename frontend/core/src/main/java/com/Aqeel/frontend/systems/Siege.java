package com.Aqeel.frontend.systems;

import com.Aqeel.frontend.entities.GameObject;
import com.Aqeel.frontend.entities.enemy.Enemy;

import java.util.LinkedList;

public final class Siege {
    public static final int MAX_HEALTH = 100;
    private static final float WAVE_BREAK = 7f;
    private static final float SPAWN_INTERVAL = 0.9f;

    public enum Difficulty {
        EASY("Easy", "Fewer, weaker enemies", -2, 0.8f, 0f),
        MEDIUM("Medium", "Standard enemy waves", 0, 1f, 0.05f),
        HARD("Hard", "More enemies with heavier armor", 3, 1.35f, 0.15f);

        public final String label;
        public final String description;
        private final int extraEnemies;
        private final float healthMultiplier;
        private final float bonusArmor;

        Difficulty(String label, String description, int extraEnemies, float healthMultiplier, float bonusArmor) {
            this.label = label;
            this.description = description;
            this.extraEnemies = extraEnemies;
            this.healthMultiplier = healthMultiplier;
            this.bonusArmor = bonusArmor;
        }
    }

    private final Difficulty difficulty;
    private int health = MAX_HEALTH;
    private int wave;
    private float waveAge;
    private int remaining;
    private BattlefieldLayout.Lane nextLane = BattlefieldLayout.Lane.NORTH;
    private float timer = WAVE_BREAK;

    public Siege(Difficulty difficulty) {
        this.difficulty = difficulty;
    }

    public Difficulty difficulty() { return difficulty; }

    public void update(float delta, boolean enemiesAlive, LinkedList<Enemy> pool,
                       LinkedList<GameObject> entities) {
        if (isLost()) return;
        waveAge += delta;
        if (remaining == 0 && enemiesAlive) return;

        timer -= delta;
        if (timer > 0) return;
        if (remaining == 0) {
            AudioManager.getInstance().playSound("EnemyIncoming");
            wave++;
            waveAge = 0;
            remaining = 4 + Math.min(wave, 16) + difficulty.extraEnemies;
        }

        Enemy.Type type = wave >= 3 && remaining % 4 == 0 ? Enemy.Type.ARMORED
            : remaining % 3 == 0 ? Enemy.Type.RUNNER : Enemy.Type.GRUNT;
        Enemy enemy = EntityFactory.spawnEnemy(type, nextLane.waypoints(), nextLane.spawnY(), pool, entities);
        nextLane = nextLane == BattlefieldLayout.Lane.NORTH
            ? BattlefieldLayout.Lane.SOUTH : BattlefieldLayout.Lane.NORTH;
        enemy.applyWaveProtection(wave, difficulty.healthMultiplier, difficulty.bonusArmor);
        remaining--;
        timer = remaining > 0 ? SPAWN_INTERVAL : WAVE_BREAK;
    }

    public void damage(int amount) {
        AudioManager.getInstance().playSound("Keep_Damaged");
        health = Math.max(0, health - amount); }
    public int health() { return health; }
    public int wave() { return wave; }
    public float waveAge() { return waveAge; }
    public boolean isLost() { return health == 0; }

    public String status(boolean enemiesAlive) {
        if (isLost()) return "The keep has fallen";
        if (remaining > 0 || enemiesAlive) return "Defend the keep";
        return "Next wave in " + (int) Math.ceil(Math.max(0, timer)) + "s";
    }
}
