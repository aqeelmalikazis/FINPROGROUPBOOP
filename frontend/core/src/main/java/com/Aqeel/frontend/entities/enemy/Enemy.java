package com.Aqeel.frontend.entities.enemy;

import com.Aqeel.frontend.entities.Mobile;
import com.Aqeel.frontend.systems.PathPoint;
import com.Aqeel.frontend.entities.GameObject;
import com.badlogic.gdx.graphics.Color;

import java.util.List;

public class Enemy extends GameObject implements Mobile {
    private float speed;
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

        this.speed = 120;
        this.part = 0;
        this.pathPoints = pathPoints;
        this.direction = 0;
    }

    @Override
    public void update(float dt) {
        if(!isDestroyed()){
            float rad = (float) Math.toRadians(getDirection());
            setX((float) (getX() + (Math.cos(rad)* getSpeed()*dt)));
            setY((float) (getY() + (Math.sin(rad)* getSpeed()*dt)));

            if(getDistance() <= 3 && pathPoints.get(getPart()).inBound()){
                setX(pathPoints.get(getPart()).getX());
                setY(pathPoints.get(getPart()).getY());
                setDirection(pathPoints.get(getPart()).getDirection());
                setPart(getPart() + 1);
            }
        }
        else{ destroy();}
    }

    //GetSetters
    public int getPart() {return part;}
    public void setPart(int part) { this.part = part;}

    public float getDistance() {
        float dx = pathPoints.get(getPart()).getX() - getX(); //distance from enemy to point
        float dy = pathPoints.get(getPart()).getY() - getY();
        return (float) Math.hypot(dx, dy);
    }
    public float getDistancefromEnd() {
        float dx = pathPoints.get(pathPoints.size() - 1).getX() - getX(); //distance from enemy to point
        float dy = pathPoints.get(pathPoints.size() - 1).getY() - getY();
        return (float) Math.hypot(dx, dy);
    }

    public float getHealth(){ return health; }
    public void setHealth(float health) {this.health = health; if(getHealth() < 0) { this.health = 0;}}

    public boolean takeDamage(float damage){ setHealth(getHealth() - damage); if(getHealth()<=0) { return true; }else return false;}
    @Override
    public float getSpeed() {return speed;}
    @Override
    public void setSpeed(float speed) {this.speed = speed;}

    @Override
    public float getDirection() {return direction;}
    @Override
    public void setDirection(float direction) { this.direction = direction;}
}
