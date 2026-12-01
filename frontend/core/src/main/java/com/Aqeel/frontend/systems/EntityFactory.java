package com.Aqeel.frontend.systems;

import com.Aqeel.frontend.PathPoint;
import com.Aqeel.frontend.entities.Enemy;
import com.Aqeel.frontend.entities.Tower;

public final class EntityFactory {
    private EntityFactory() {}

    public static Enemy createEnemy(Enemy.Type type, PathPoint spawn) {
        return new Enemy(type, spawn);
    }

    public static Tower createTower(Tower.Type type, PathPoint position) {
        return new Tower(type, position);
    }
}
