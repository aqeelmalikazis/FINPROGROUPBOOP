package com.Aqeel.frontend.commands;

import com.Aqeel.frontend.entities.GameObject;
import com.Aqeel.frontend.entities.enemy.Enemy;
import com.Aqeel.frontend.systems.EntityFactory;
import com.Aqeel.frontend.systems.PathPoint;

import java.util.LinkedList;
import java.util.List;


public class SpawnEnemy implements Command {
    private LinkedList<Enemy> entityPool = new LinkedList<>();
    private List<PathPoint> pathPoints;
    private Enemy.Type type = Enemy.Type.GRUNT;

    public void setType(Enemy.Type type) { this.type = type; }
    public Enemy.Type getType() { return type; }

    public void setPathPoints(List<PathPoint> pathPoints){this.pathPoints = pathPoints;}
    public void setEnemyPool(LinkedList<Enemy> enemyPool) {
        this.entityPool = enemyPool;
    }

    public SpawnEnemy(List<PathPoint> pathPoints){ this.pathPoints = pathPoints; }

    @Override
    public <T extends GameObject> void execute(LinkedList<GameObject> activeEntities) {
        EntityFactory.spawnEnemy(type, pathPoints, entityPool, activeEntities);
    }
}

