package com.Aqeel.frontend.entities;

import com.Aqeel.frontend.PathPoint;

import java.util.List;

public final class Tower {
    private interface Attack {
        void hit(Enemy target, List<Enemy> enemies, int damage);
    }

    public enum Type {
        ARCHER("Archer", 40, 140, 13, 0.52f, (target, enemies, damage) -> target.damage(damage)),
        CANNON("Cannon", 65, 155, 26, 1.18f, Tower::splash),
        FROST("Frost", 50, 125, 7, 0.70f, (target, enemies, damage) -> {
            target.damage(damage);
            target.slow(1.5f);
        });

        private final String label;
        private final int cost;
        private final float range;
        private final int damage;
        private final float interval;
        private final Attack attack;

        Type(String label, int cost, float range, int damage, float interval, Attack attack) {
            this.label = label;
            this.cost = cost;
            this.range = range;
            this.damage = damage;
            this.interval = interval;
            this.attack = attack;
        }

        public String label() { return label; }
        public int cost() { return cost; }
    }

    private static final int MAX_LEVEL = 3;
    private final Type type;
    private final PathPoint position;
    private int level = 1;
    private float cooldown;
    private float flashRemaining;
    private float impactX;
    private float impactY;

    public Tower(Type type, PathPoint position) {
        this.type = type;
        this.position = position;
    }

    public void update(float delta, List<Enemy> enemies) {
        cooldown = Math.max(0, cooldown - delta);
        flashRemaining = Math.max(0, flashRemaining - delta);
        if (cooldown > 0) return;

        Enemy closest = null;
        float nearestDistance = range() * range();
        for (Enemy enemy : enemies) {
            if (enemy.isDefeated()) continue;
            float distance = position.distanceSquared(enemy.x(), enemy.y());
            if (distance <= nearestDistance) {
                closest = enemy;
                nearestDistance = distance;
            }
        }
        if (closest == null) return;

        type.attack.hit(closest, enemies, type.damage * (level + 1) / 2);
        cooldown = type.interval;
        flashRemaining = 0.12f;
        impactX = closest.x();
        impactY = closest.y();
    }

    private static void splash(Enemy target, List<Enemy> enemies, int damage) {
        for (Enemy enemy : enemies) {
            float dx = target.x() - enemy.x();
            float dy = target.y() - enemy.y();
            if (!enemy.isDefeated() && dx * dx + dy * dy <= 55 * 55) {
                enemy.damage(damage);
            }
        }
    }

    public boolean canUpgrade() { return level < MAX_LEVEL; }
    public int upgradeCost() { return type.cost * level; }
    public void upgrade() {
        if (canUpgrade()) level++;
    }

    public float range() { return type.range + (level - 1) * 12; }
    public boolean isFiring() { return flashRemaining > 0; }
    public float impactX() { return impactX; }
    public float impactY() { return impactY; }
    public PathPoint position() { return position; }
    public Type type() { return type; }
    public int level() { return level; }
}
