package com.Aqeel.frontend.entities;

import com.Aqeel.frontend.entities.enemy.Enemy;
import com.Aqeel.frontend.systems.PathPoint;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;

import java.util.List;

public class GameObject {
    protected float x;
    protected float y;
    protected float width;
    protected float height;
    protected Color color;
    protected boolean destroyed = false;

    public GameObject(float x, float y, float width, float height, Color color) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.color = color;
    }
    public GameObject(float x, float y, float width, float height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.color = Color.RED;
    }

    public void update(float dt){

    }

    public void render(ShapeRenderer shapeRenderer) {
        if(!isDestroyed()){
            shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
            shapeRenderer.setColor(color);
            shapeRenderer.rect(x - getWidth()/2, y - getHeight()/2, width, height);
            shapeRenderer.end();
        }
    }

    //Helpers/////////////////////////////
    public boolean isDestroyed() {return destroyed;}
    public void destroy() { this.destroyed = true; }

    public float getWidth() {return width;}
    public float getHeight() {return height;}

    public Rectangle getHitbox(){return new Rectangle(getX() - getWidth()/2, getY() - getHeight()/2, getWidth(), getHeight());}

    public boolean isOutofBounds() { return (x > 960 || y > 540 || x < 0 || y < 0);}

    public float getX() {return x;}
    public void setX(float x) {this.x = x;}

    public float getY() {return y;}
    public void setY(float y) {this.y = y;}
}
