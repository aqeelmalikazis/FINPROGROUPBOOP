package com.Aqeel.frontend.entities;

import com.Aqeel.frontend.observers.ButtonObserver;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

import java.util.ArrayList;
import java.util.List;

import static com.badlogic.gdx.Gdx.input;

public class Button extends GameObject{
    protected List<ButtonObserver> observers = new ArrayList<>();
    protected String text;

    public Button(float x, float y, float width, float height, Color color, String text) {
        super(x, y, width, height, color); this.text = text;
    }

    public Button(float x, float y, float width, float height, String text) {
        super(x, y, width, height); this.text = text;
    }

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

    }

    @Override
    public void update(float dt){
        if (input.isButtonJustPressed(Input.Buttons.LEFT) && getHitbox().contains(input.getX(), input.getY())){
            notifyPressed();
        }
    }

    @Override
    public void render(ShapeRenderer shapeRenderer){
        super.render(shapeRenderer);

    }

    @Override
    public void destroy(){  this.destroyed = true; observers.clear();}
    private void notifyPressed() { for(ButtonObserver obs : observers) obs.onButtonPressed(true); }
}
