package com.Aqeel.frontend.entities;

import com.Aqeel.frontend.Main;
import com.Aqeel.frontend.observers.ButtonObserver;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

import static com.badlogic.gdx.Gdx.input;

public class Button extends GameObject implements Pressable{
    private SpriteBatch batch = new SpriteBatch();
    private BitmapFont font = new BitmapFont();
    protected LinkedList<ButtonObserver> observers = new LinkedList<>();

    public Button(float x, float y, float width, float height, Color color, String text) {
        super(x, y, width, height, color); this.text = text;
    }

    public Button(float x, float y, float width, float height, String text) {
        super(x, y, width, height); this.text = text;
    }

    public void setText(String text) { this.text = text; }

    public void registerObserver(ButtonObserver observer) {
        if (observer != null) {
            observers.add(observer);
        }
    }

    public void Init(float x, float y, float width, float height, Color color, String text) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.color = color;
        this.text = text;

        this.destroyed = false;
        this.observers.clear();
    }

    @Override
    public void update(float dt){
        if (input.isButtonJustPressed(Input.Buttons.LEFT) && getHitbox().contains(Main.getMouseX(), Main.getMouseY())){Pressed();}
    }

    @Override
    public void render(ShapeRenderer shapeRenderer, SpriteBatch batch){
        super.render(shapeRenderer);
        batch.begin();font.setColor(Color.WHITE);font.draw(batch, "Button", getX() - 30, getY());batch.end();
    }

    @Override
    public void destroy(){
        super.destroy();
        observers.clear();
    }
    private void notifyPressed() {for(ButtonObserver obs : observers) obs.onButtonPressed(true); }

    @Override
    public void Pressed() {
        notifyPressed();
    }
}
