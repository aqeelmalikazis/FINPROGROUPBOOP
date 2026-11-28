package com.Aqeel.frontend.systems;

import com.Aqeel.frontend.entities.Enemy;
import com.badlogic.gdx.graphics.Color;

public class EntityFactory {
    public static Enemy createEnemy(float x, float y, float width, float height, Color color){
        return new Enemy(x, y, width, height, color);
    }

    public static Enemy createEnemy(float x, float y, float width, float height){
        return new Enemy(x, y, width, height);
    }


}
