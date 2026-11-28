package com.Aqeel.frontend.entities;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
/*import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;*/

public class Enemy {
    private float x;
    private float y;
    private float width;
    private float height;
    private float speed;
    private Color color;
    private float direction = 0f; //0 degrees = full right, 90 degree = full up
    private int part = 0;
    private boolean destroyed;


    public Enemy(float x, float y, float width, float height){
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.speed = 120;
        this.color = Color.RED;
        this.part = 0;
        this.destroyed = false;
    }

    public Enemy(float x, float y, float width, float height, Color color){
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.speed = 120;
        this.color = color;
        this.part = 0;
        this.destroyed = false;
    }

    public void Init(float x, float y, float width, float height, Color color){
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.speed = 120;
        this.color = color;
        this.part = 0;
        this.destroyed = false;
        this.direction = 0;
    }

    public void update(double dt) {
        if(!isDestroyed()){
            float rad = (float) Math.toRadians(getDirection());
            setX((float) (getX() + (Math.cos(rad)* getSpeed()*dt)));
            setY((float) (getY() + (Math.sin(rad)* getSpeed()*dt)));

            if(x > 960 || y > 540 || x < 0 || y < 0){
                destroyed = true;
            }
        }
    }

    public void render(ShapeRenderer shapeRenderer) {
        if(!isDestroyed()){
            shapeRenderer.setColor(color);
            shapeRenderer.rect(x - getWidth()/2, y - getHeight()/2, width, height);
        }
    }

    //GetSetters
    public float getX() {return x;}
    public void setX(float x) {this.x = x;}

    public float getSpeed() { return speed;}
    public void setSpeed(float speed) { this.speed = speed;}

    public float getY() {return y;}
    public void setY(float y) {this.y = y;}

    public float getDirection() {return direction;}
    public void setDirection(float direction) { this.direction = direction;}

    public float getWidth() {return width;}
    public float getHeight() {return height;}

    public int getPart() {return part;}
    public void setPart(int part) { this.part = part;}

    public boolean isDestroyed() {return destroyed;}
}
