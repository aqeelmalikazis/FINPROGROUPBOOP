package com.Aqeel.frontend.systems;

import com.Aqeel.frontend.entities.Button;
import com.Aqeel.frontend.entities.GameObject;
import com.Aqeel.frontend.entities.enemy.Enemy;
import com.Aqeel.frontend.entities.projectiles.Projectile;
import com.Aqeel.frontend.entities.towers.BasicTower;
import com.Aqeel.frontend.entities.towers.Tower;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;

import java.util.LinkedList;
import java.util.List;

import static com.badlogic.gdx.Gdx.input;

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

    public static BasicTower createBasicTower(float x, float y, float width, float height, float range, ProjectileManager projectileManager) {
        return new BasicTower(x, y, width,  height, range, projectileManager);
    }

    public static Projectile createProjectile(float x, float y, float width, float height, float speed, float angle, float time, float damage) {
        return new Projectile(x, y, width, height, speed, angle, time, damage);
    }

    public static Button createButton(float x, float y, float width, float height, Color color, String text){
        return new Button(x, y, width, height, color, text);
    }

    //Better factories
    //Better Enemy Factory
    public static <T extends GameObject> Enemy safeCreateEntity(float x, float y, float width, float height, float health, float speed,
                                                                   List<PathPoint> pathPoints, LinkedList<T> entityPool, LinkedList<GameObject> entities) {
        Enemy enemy;
        if(entityPool.isEmpty()){
            enemy = EntityFactory.createEnemy(pathPoints, x, y, width, height, health);
            entities.add(enemy);
        }
        else{
            enemy = (Enemy) entityPool.poll();
            enemy.Init(pathPoints, x, y, width, height, speed, health, Color.RED);
            entities.add(enemy);
        }
        return enemy;
    }

    //Better Tower Factory
    public static <T extends Tower> BasicTower safeCreateEntity(float x, float y, float width, float height,
                                                                   float range, ProjectileManager projectileManager,
                                                                   LinkedList<T> entityPool, LinkedList<GameObject> entities) {
        BasicTower tower;
        if(entityPool.isEmpty()){
            tower = EntityFactory.createBasicTower(x, y, width, height, range, projectileManager);
            entities.add(tower);}
        else{
            tower = (BasicTower) entityPool.poll();
            tower.Init(x, y, width, height, range, Color.BLUE);
            entities.add(tower);
        }
        return tower;
    }

    //Better Tower Factory
    public static <T extends GameObject> Button safeCreateEntity(float x, float y, float width, float height,
                                                               Color color, String text,
                                                               LinkedList<T> entityPool, LinkedList<GameObject> entities) {

        Button button;
        if(entityPool.isEmpty()){
            button = EntityFactory.createButton(x, y, width, height, color, text);
            entities.add(button);
        }
        else{
            button = (Button) entityPool.poll();
            button.Init(x, y, width, height, color, text);
            entities.add(button);
        }
        return button;
    }
}
