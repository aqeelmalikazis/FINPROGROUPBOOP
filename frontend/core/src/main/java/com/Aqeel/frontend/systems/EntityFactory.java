package com.Aqeel.frontend.systems;

import com.Aqeel.frontend.entities.Button;
import com.Aqeel.frontend.entities.enemy.Enemy;
import com.Aqeel.frontend.entities.projectiles.Projectile;
import com.Aqeel.frontend.entities.towers.BasicTower;
import com.Aqeel.frontend.entities.towers.Tower;
import com.badlogic.gdx.graphics.Color;

import java.util.List;

public class EntityFactory {
    public static Enemy createEnemy(List<PathPoint> pathPoints,float x, float y, float width, float height, float health,  Color color){
        return new Enemy(pathPoints,x, y, width, height, health, color);
    }

    public static Enemy createEnemy(List<PathPoint> pathPoints, float x, float y, float width, float height, float health){
        return new Enemy(pathPoints, x, y, width, height, health, Color.RED);
    }

    public static Tower createTower(float x, float y, float width, float height, float range, ProjectileManager projectileManager) {
        return new Tower(x, y, width,  height, range, projectileManager);
    }

    public static Tower createBasicTower(float x, float y, float width, float height, float range, ProjectileManager projectileManager) {
        return new BasicTower(x, y, width,  height, range, projectileManager);
    }

    public static Projectile createProjectile(float x, float y, float width, float height, float speed, float angle, float time, float damage) {
        return new Projectile(x, y, width, height, speed, angle, time, damage);
    }

    public static Button createButton(float x, float y, float width, float height, Color color, String text){
        return new Button(x, y, width, height, color, text);
    }
}
