package com.Aqeel.frontend.systems;

import com.Aqeel.frontend.entities.Button;
import com.Aqeel.frontend.entities.GameObject;
import com.Aqeel.frontend.entities.enemy.Enemy;
import com.Aqeel.frontend.entities.projectiles.Projectile;
import com.Aqeel.frontend.entities.towers.BasicTower;
import com.Aqeel.frontend.entities.towers.Tower;
import com.badlogic.gdx.graphics.Color;

import java.util.LinkedList;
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
    public static Enemy spawnEnemy(Enemy.Type type, List<PathPoint> pathPoints,
                                   LinkedList<Enemy> enemyPool, LinkedList<GameObject> entities) {
        return spawnEnemy(type, pathPoints, BattlefieldLayout.Lane.NORTH.spawnY(), enemyPool, entities);
    }

    public static Enemy spawnEnemy(Enemy.Type type, List<PathPoint> pathPoints, float spawnY,
                                   LinkedList<Enemy> enemyPool, LinkedList<GameObject> entities) {
        Enemy enemy = enemyPool.poll();
        if (enemy == null) {
            enemy = createEnemy(pathPoints, 0, spawnY, type.size, type.size, type.health, type.color);
            enemy.setSpeed(type.speed);
        } else {
            enemy.Init(pathPoints, 0, spawnY, type.size, type.size, type.speed, type.health, type.color);
        }
        enemy.setType(type);
        entities.add(enemy);
        return enemy;
    }

    public static BasicTower placeTower(BasicTower.Type type, float x, float y,
                                       ProjectileManager projectileManager, LinkedList<Tower> towerPool,
                                       LinkedList<GameObject> entities) {
        BasicTower tower;
        if (towerPool.isEmpty()) {
            tower = createBasicTower(x, y, 32, 32, type.range, projectileManager);
        } else {
            tower = (BasicTower) towerPool.poll();
            tower.Init(x, y, 32, 32, type.range, type.color);
        }
        tower.configure(type);
        entities.add(tower);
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
