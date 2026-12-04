package com.Aqeel.frontend.entities.enemy;

import com.Aqeel.frontend.entities.Mobile;
import com.Aqeel.frontend.systems.PathPoint;
import com.Aqeel.frontend.entities.GameObject;
import com.badlogic.gdx.graphics.Color;

import java.util.List;

public class Enemy extends GameObject implements Mobile {
    public enum Type {
        GRUNT("Grunt", 32, 5, 120, Color.RED),
        RUNNER("Runner", 23, 4, 190, Color.ORANGE),
        ARMORED("Armored", 40, 24, 68, Color.VIOLET);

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

    private float speed;
    private float slowRemaining;
    private float health;
    private float direction = 0f; //0 degrees = full right, 90 degree = full up
    private int part = 0;
    private List<PathPoint> pathPoints;


    public Enemy(List<PathPoint> pathPoints, float x, float y, float width, float height, float health){
        super(x, y, width, height, Color.RED);
        this.pathPoints = pathPoints;
        this.health = health;
        this.speed = 120f;
        this.part = 0;
    }

    public Enemy(List<PathPoint> pathPoints, float x, float y, float width, float height, float health, Color color){
        super(x, y, width, height, color);
        this.health = health;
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
        this.color = color;

        this.slowRemaining = 0;
        this.part = 0;
        this.pathPoints = pathPoints;
        this.direction = 0;
    }

    @Override
    public void update(float dt) {
        if (isDestroyed()) return;

        float slowedTime = Math.min(dt, slowRemaining);
        float remaining = speed * (dt - slowedTime * 0.45f);
        slowRemaining -= slowedTime;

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

    public void slow(float seconds) {
        slowRemaining = Math.max(slowRemaining, seconds);
    }

    public float getHealth(){ return health; }
    public void setHealth(float health) {this.health = health; if(getHealth() < 0) { this.health = 0;}}

    public boolean takeDamage(float damage){ setHealth(getHealth() - damage); if(getHealth()<=0) { return true; }else return false;}
    @Override
    public float getSpeed() {return slowRemaining > 0 ? speed * 0.55f : speed;}
    @Override
    public void setSpeed(float speed) {this.speed = speed;}

    @Override
    public float getDirection() {return direction;}
    @Override
    public void setDirection(float direction) { this.direction = direction;}
}
