package com.Aqeel.frontend.entities;

import com.Aqeel.frontend.PathPoint;

import java.util.List;

public final class Enemy {
    public enum Type {
        BASIC(38, 90, 12, 1),
        FAST(26, 145, 13, 1),
        ARMORED(100, 65, 22, 2);

        private final int health;
        private final float speed;
        private final int reward;
        private final int keepDamage;

        Type(int health, float speed, int reward, int keepDamage) {
            this.health = health;
            this.speed = speed;
            this.reward = reward;
            this.keepDamage = keepDamage;
        }
    }

    private final Type type;
    private float x;
    private float y;
    private int health;
    private int nextPoint = 1;
    private float slowRemaining;

    public Enemy(Type type, PathPoint spawn) {
        this.type = type;
        x = spawn.x();
        y = spawn.y();
        health = type.health;
    }

    public void update(float delta, List<PathPoint> path) {
        float slowedTime = Math.min(delta, slowRemaining);
        float travel = type.speed * (delta - slowedTime * 0.45f);
        slowRemaining -= slowedTime;

        while (travel > 0 && nextPoint < path.size()) {
            PathPoint target = path.get(nextPoint);
            float dx = target.x() - x;
            float dy = target.y() - y;
            float distance = (float) Math.hypot(dx, dy);
            if (travel >= distance) {
                x = target.x();
                y = target.y();
                travel -= distance;
                nextPoint++;
            } else {
                x += travel * dx / distance;
                y += travel * dy / distance;
                break;
            }
        }
    }

    public void damage(int amount) { health = Math.max(0, health - amount); }
    public void slow(float seconds) { slowRemaining = Math.max(slowRemaining, seconds); }
    public boolean isDefeated() { return health == 0; }
    public boolean reachedKeep(int pathSize) { return nextPoint >= pathSize; }
    public float healthFraction() { return (float) health / type.health; }
    public int reward() { return type.reward; }
    public int keepDamage() { return type.keepDamage; }
    public Type type() { return type; }
    public float x() { return x; }
    public float y() { return y; }
}
