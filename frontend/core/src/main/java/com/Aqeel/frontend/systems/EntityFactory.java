package com.Aqeel.frontend.systems;

import com.Aqeel.frontend.entities.enemy.Enemy;
import com.Aqeel.frontend.entities.projectiles.Projectile;
import com.Aqeel.frontend.entities.towers.Tower;
import com.badlogic.gdx.graphics.Color;

import java.util.List;

public class EntityFactory {
    public static Enemy createEnemy(List<PathPoint> pathPoints,float x, float y, float width, float height, Color color){
        return new Enemy(pathPoints,x, y, width, height, color);
    }

    public static Enemy createEnemy(List<PathPoint> pathPoints, float x, float y, float width, float height){
        return new Enemy(pathPoints, x, y, width, height, Color.RED);
    }

    public static Tower createTower(float x, float y, float width, float height, ProjectileManager projectileManager) {
        return new Tower(x, y, width,  height, projectileManager);
    }

    public static Tower createTower(float x, float y, float width, float height, Color color) {
        return new Tower(x, y, width,  height, color);
    }

    public static Projectile createProjectile(float x, float y, float width, float height, float speed, float angle) {
        return new Projectile(x, y, width, height, speed, angle);
    }

}
