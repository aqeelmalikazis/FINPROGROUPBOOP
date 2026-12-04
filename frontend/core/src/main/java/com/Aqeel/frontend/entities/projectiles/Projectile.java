package com.Aqeel.frontend.entities.projectiles;

import com.Aqeel.frontend.entities.GameObject;
import com.Aqeel.frontend.entities.Mobile;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;

public class Projectile extends GameObject implements Mobile {
    private static final Color STEEL = Color.valueOf("30303C");
    private static final Color EMBER = Color.valueOf("F7AC60");
    private static final Color ICE = Color.valueOf("8BE7FC");
    private static final Color PALE_ICE = Color.valueOf("E7FFFF");
    private static final Color ARROW = Color.valueOf("F3D294");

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

    @Override
    public void render(ShapeRenderer s) {
        if (isDestroyed()) return;
        float dx = MathUtils.cosDeg(direction);
        float dy = MathUtils.sinDeg(direction);
        if (splashRadius > 0) {
            s.setColor(EMBER);
            s.circle(x - 8 * dx, y - 8 * dy, 3, 10);
            s.circle(x - 14 * dx, y - 14 * dy, 1.6f, 8);
            s.setColor(STEEL);
            s.circle(x, y, 5, 12);
            s.setColor(EMBER);
            s.circle(x - 1, y - 2, 2, 8);
        } else if (slowDuration > 0) {
            s.setColor(ICE);
            s.rectLine(x - dx * 13, y - dy * 13, x, y, 3);
            s.circle(x, y, 4, 10);
            s.setColor(PALE_ICE);
            s.circle(x, y, 2, 8);
        } else {
            s.setColor(ARROW);
            s.rectLine(x - dx * 10, y - dy * 10, x + dx * 4, y + dy * 4, 2);
            s.setColor(Color.WHITE);
            s.triangle(x + 7 * dx, y + 7 * dy, x + 3 * dx - 2 * dy, y + 3 * dy + 2 * dx,
                x + 3 * dx + 2 * dy, y + 3 * dy - 2 * dx);
        }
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
