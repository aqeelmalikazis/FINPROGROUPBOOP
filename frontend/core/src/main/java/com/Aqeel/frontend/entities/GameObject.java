package com.Aqeel.frontend.entities;

import com.Aqeel.frontend.systems.AssetManager;
import com.Aqeel.frontend.systems.BattlefieldLayout;
import com.Aqeel.frontend.entities.enemy.Enemy;
import com.Aqeel.frontend.systems.PathPoint;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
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
    protected String text;
    protected TextureRegion sprite;

    public GameObject(float x, float y, float width, float height, Color color) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.color = color;
        setSprite(AssetManager.getInstance().getTextureRegion("tower_test"));
    }
    public GameObject(float x, float y, float width, float height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.color = Color.RED;
        setSprite(AssetManager.getInstance().getTextureRegion("tower_test"));
    }

    public void update(float dt){}

    public void render(ShapeRenderer shapeRenderer) {
        if(!isDestroyed()){
            shapeRenderer.setColor(color);
            shapeRenderer.rect(x - getWidth()/2, y - getHeight()/2, width, height);
        }
    }

    public void renderText(SpriteBatch batch, BitmapFont font) {
        if(text != null){
            font.setColor(Color.WHITE);
            font.draw(batch, text, getX() - 16, getY()-8);
        }
        if(sprite != null){
            batch.draw(sprite, getX() - getWidth()/2, getY() - getHeight()/2, getWidth(), getHeight());
        }
    }

    public void render(ShapeRenderer shapeRenderer, SpriteBatch batch) {}

    //Helpers/////////////////////////////
    public boolean isDestroyed() {return destroyed;}
    public void destroy() { this.destroyed = true; }

    public float getWidth() {return width;}
    public float getHeight() {return height;}

    public Rectangle getHitbox(){return new Rectangle(getX() - getWidth()/2, getY() - getHeight()/2, getWidth(), getHeight());}

    public boolean isOutofBounds() { return !BattlefieldLayout.contains(x, y);}

    public float getX() {return x;}
    public void setX(float x) {this.x = x;}

    public float getY() {return y;}
    public void setY(float y) {this.y = y;}

    public TextureRegion getSprite() {return sprite;}
    public void setSprite(TextureRegion sprite) {this.sprite = sprite;}
}
