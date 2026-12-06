package com.Aqeel.frontend.entities.enemy;

import com.Aqeel.frontend.entities.Mobile;
import com.Aqeel.frontend.entities.towers.Tower;
import com.Aqeel.frontend.systems.AudioManager;
import com.Aqeel.frontend.systems.PathPoint;
import com.Aqeel.frontend.systems.Siege;
import com.Aqeel.frontend.entities.GameObject;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;

import java.util.List;

public class Enemy extends GameObject implements Mobile {
    public enum Type {
        GRUNT("Grunt", 32, 18, 120, Color.RED),
        RUNNER("Runner", 23, 13, 190, Color.ORANGE),
        ARMORED("Armored", 40, 42, 68, Color.VIOLET);

        public final String label;
        public final float size;
        public final float health;
        public final float speed;
        public final Color color;

        Type(String label, float size, float health, float speed, Color color) {
            this.label = label;
            this.size = size;
            this.health = health;
            this.speed = speed;
            this.color = color;
        }
    }

    private Type type = Type.GRUNT;
    private float walkPhase;
    private float hitFlash;
    private float speed;
    private float slowRemaining;
    private float health;
    private float maxHealth;
    private float armor;
    private float attackTimer;
    private boolean attackingTower;
    private static final float TOWER_ATTACK_RANGE = 68f;
    private float direction = 0f; //0 degrees = full right, 90 degree = full up
    private int part = 0;
    private List<PathPoint> pathPoints;


    public Enemy(List<PathPoint> pathPoints, float x, float y, float width, float height, float health){
        super(x, y, width, height, Color.RED);
        this.pathPoints = pathPoints;
        this.health = health;
        this.maxHealth = health;
        this.speed = 120f;
        this.part = 0;
    }

    public Enemy(List<PathPoint> pathPoints, float x, float y, float width, float height, float health, Color color){
        super(x, y, width, height, color);
        this.health = health;
        this.maxHealth = health;
        this.pathPoints = pathPoints;
        this.speed = 120f;
        this.part = 0;
    }

    public void Init(List<PathPoint> pathPoints, float x, float y, float width, float height, float speed, float health, Color color){
        this.destroyed = false;
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.speed = speed;
        this.health = health;
        this.maxHealth = health;
        this.color = color;

        this.armor = 0;
        this.attackTimer = 0;
        this.attackingTower = false;
        this.slowRemaining = 0;
        this.walkPhase = 0;
        this.hitFlash = 0;
        this.type = Type.GRUNT;
        this.part = 0;
        this.pathPoints = pathPoints;
        this.direction = 0;
    }

    @Override
    public void update(float dt) {
        if (isDestroyed()) return;

        attackingTower = false;
        float slowedTime = Math.min(dt, slowRemaining);
        float remaining = speed * (dt - slowedTime * 0.45f);
        slowRemaining -= slowedTime;
        walkPhase = (walkPhase + remaining * 7f) % 360f;
        hitFlash = Math.max(0, hitFlash - dt);

        while (part < pathPoints.size() && remaining > 0) {
            PathPoint target = pathPoints.get(part);
            float dx = target.getX() - x;
            float dy = target.getY() - y;
            float distance = (float) Math.hypot(dx, dy);
            if (remaining < distance) {
                x += dx * remaining / distance;
                y += dy * remaining / distance;
                return;
            }
            x = target.getX();
            y = target.getY();
            direction = target.getDirection();
            remaining -= distance;
            part++;
        }
    }

    @Override
    public void render(ShapeRenderer shapes) {
        if (isDestroyed()) return;
        EnemyArtwork.draw(shapes, type, x, y, width, 2.5f * MathUtils.sinDeg(walkPhase),
            slowRemaining > 0, hitFlash > 0);
    }

    public int goldReward() {
        return switch (type) {
            case GRUNT -> 10;
            case RUNNER -> 12;
            case ARMORED -> 25;
        };
    }

    public void setType(Type type) { this.type = type; }

    public int getPart() {return part;}
    public void setPart(int part) { this.part = part;}

    public float getDistance() {
        if (part >= pathPoints.size()) return 0;
        PathPoint target = pathPoints.get(part);
        return (float) Math.hypot(target.getX() - x, target.getY() - y);
    }

    public float getDistancefromEnd() {
        PathPoint end = pathPoints.getLast();
        return (float) Math.hypot(end.getX() - x, end.getY() - y);
    }

    public void applyWaveProtection(int wave, float healthMultiplier, float bonusArmor) {
        int upgrades = wave - 1;
        maxHealth *= healthMultiplier * (1 + upgrades * 0.18f);
        health = maxHealth;
        armor = Math.min(0.55f, upgrades * 0.045f) + bonusArmor;
    }

    public boolean atKeep() { return part >= pathPoints.size(); }

    public Tower findTowerTarget(List<? extends GameObject> entities) {
        Tower target = null;
        float bestDistance = TOWER_ATTACK_RANGE * TOWER_ATTACK_RANGE;
        for (GameObject entity : entities) {
            if (!(entity instanceof Tower tower) || tower.isDestroyed()) continue;
            float dx = tower.getX() - x;
            float dy = tower.getY() - y;
            float distance = dx * dx + dy * dy;
            if (distance < bestDistance) {
                target = tower;
                bestDistance = distance;
            }
        }
        return target;
    }

    public void attackTower(float delta, Tower tower) {
        attackingTower = true;
        slowRemaining = Math.max(0, slowRemaining - delta);
        hitFlash = Math.max(0, hitFlash - delta);
        attackTimer -= delta;
        if (attackTimer > 0) return;
        tower.takeDamage(switch (type) {
            case GRUNT -> 16;
            case RUNNER -> 10;
            case ARMORED -> 26;
        });
        attackTimer = 1.2f;
    }

    public void attackKeep(float delta, Siege siege) {
        attackTimer -= delta;
        if (attackTimer > 0) return;
        siege.damage(type == Type.ARMORED ? 8 : 4);
        attackTimer = 1.2f;
    }

    public void slow(float seconds) {
        slowRemaining = Math.max(slowRemaining, seconds);
    }

    public float getHealth(){ return health; }
    public float getHealthFraction() {
        return maxHealth > 0 ? Math.min(1, health / maxHealth) : 0;
    }
    public void setHealth(float health) {this.health = health; if(getHealth() < 0) { this.health = 0;}}

    public boolean takeDamage(float damage) {
        switch (type){
            case GRUNT:
                AudioManager.getInstance().playSound("Enemy_Damaged");
                break;
            case RUNNER:
                AudioManager.getInstance().playSound("Enemy_Damaged");
                break;
            case ARMORED:
                AudioManager.getInstance().playSound("Enemy_Damaged_Armored");
                break;
        }

        setHealth(health - damage * (1 - armor));
        if (damage > 0) hitFlash = 0.12f;
        return health <= 0;
    }
    @Override
    public float getSpeed() {
        if (attackingTower || atKeep()) return 0;
        return slowRemaining > 0 ? speed * 0.55f : speed;}
    @Override
    public void setSpeed(float speed) {this.speed = speed;}

    @Override
    public float getDirection() {return direction;}
    @Override
    public void setDirection(float direction) { this.direction = direction;}
}
