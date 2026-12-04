package com.Aqeel.frontend.entities.projectiles;

import com.Aqeel.frontend.entities.GameObject;
import com.Aqeel.frontend.entities.Mobile;
import com.badlogic.gdx.graphics.Color;

public class Projectile extends GameObject implements Mobile {
    private float speed;
    private float direction;
    private float lifeTime;
    private float damage;
    private float splashRadius;
    private float slowDuration;

    public Projectile(float x, float y, float width, float height, float speed, float angle, float time, float damage) {
        super(x, y, width, height);
        this.speed = speed;
        this.direction = angle;
        this.lifeTime = time;
        this.destroyed = false;
        this.damage = damage;
    }

    public void Init(float x, float y, float width, float height, float speed, float angle, float time, float damage) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.speed = speed;
        this.direction = angle;
        this.lifeTime = time;
        this.destroyed = false;
        this.damage = damage;
        configureImpact(Color.RED, 0, 0);
    }

    public void configureImpact(Color color, float splashRadius, float slowDuration) {
        this.color = color;
        this.splashRadius = splashRadius;
        this.slowDuration = slowDuration;
    }

    public float getSplashRadius() { return splashRadius; }
    public float getSlowDuration() { return slowDuration; }

    @Override
    public void update(float dt) {
        this.lifeTime -= dt;
        if(lifeTime <= 0) {this.destroy(); lifeTime = 0;}

        float rad = (float) Math.toRadians(getDirection());
        setX((float) (getX() + (Math.cos(rad)* getSpeed()*dt)));
        setY((float) (getY() + (Math.sin(rad)* getSpeed()*dt)));
    }

    public float getDamage() { return damage; }

    @Override
    public float getSpeed() {return speed;}
    @Override
    public void setSpeed(float speed) {this.speed = speed;}

    @Override
    public float getDirection() {return direction;}
    @Override
    public void setDirection(float direction) { this.direction = direction;}


}
