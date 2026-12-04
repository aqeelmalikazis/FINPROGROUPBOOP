package com.Aqeel.frontend.commands;

import com.Aqeel.frontend.entities.GameObject;
import com.Aqeel.frontend.entities.enemy.Enemy;
import com.Aqeel.frontend.entities.towers.Tower;
import com.Aqeel.frontend.systems.EntityFactory;
import com.Aqeel.frontend.systems.PathPoint;
import com.badlogic.gdx.Input;

import java.util.LinkedList;
import java.util.List;

import static com.badlogic.gdx.Gdx.input;

public class SpawnEnemy implements Command {
    private LinkedList<Enemy> entityPool = new LinkedList<>();
    private List<PathPoint> pathPoints;

    public void setPathPoints(List<PathPoint> pathPoints){this.pathPoints = pathPoints;}
    public void setEnemyPool(LinkedList<Enemy> enemyPool) {
        this.entityPool = enemyPool;
    }

    public SpawnEnemy(List<PathPoint> pathPoints){ this.pathPoints = pathPoints; }

    @Override
    public <T extends GameObject> void execute(LinkedList<GameObject> activeEntities) {
        EntityFactory.safeCreateEntity(0, 270, 32, 32, 5, 120, pathPoints, entityPool, activeEntities); }
}

