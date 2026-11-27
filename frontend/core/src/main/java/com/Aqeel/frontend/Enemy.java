package com.Aqeel.frontend;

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

    public Enemy(float x, float y, float width, float height){
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.speed = 120;
    }

    public void update(double dt) {
        x += speed * dt;
        //y += speed * dt;
    }

    public void render(ShapeRenderer shapeRenderer) {
        shapeRenderer.setColor(Color.RED);
        shapeRenderer.rect(x, y, width, height);
    }
}
