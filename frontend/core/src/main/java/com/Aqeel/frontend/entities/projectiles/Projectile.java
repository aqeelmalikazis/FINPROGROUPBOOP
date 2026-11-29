package com.Aqeel.frontend.entities.projectiles;

import com.Aqeel.frontend.entities.GameObject;
import com.Aqeel.frontend.entities.Mobile;

public class Projectile extends GameObject implements Mobile {
    private float speed;
    private float direction;

    public Projectile(float x, float y, float width, float height, float speed, float angle) {
        super(x, y, width, height);
        this.speed = speed;
        this.direction = angle;
    }

    public void Init(float x, float y, float width, float height, float speed, float angle){
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.speed = speed;
        this.direction = angle;
        this.destroyed = false;
    }

    @Override
    public void update(float dt) {
        float rad = (float) Math.toRadians(getDirection());
        setX((float) (getX() + (Math.cos(rad)* getSpeed()*dt)));
        setY((float) (getY() + (Math.sin(rad)* getSpeed()*dt)));
    }

    @Override
    public float getSpeed() {return speed;}
    @Override
    public void setSpeed(float speed) {this.speed = speed;}

    @Override
    public float getDirection() {return direction;}
    @Override
    public void setDirection(float direction) { this.direction = direction;}


}
