package com.Aqeel.frontend.commands;

import com.Aqeel.frontend.entities.GameObject;
import com.Aqeel.frontend.entities.projectiles.Projectile;
import com.Aqeel.frontend.entities.towers.Tower;
import com.Aqeel.frontend.systems.CollisionReferee;
import com.Aqeel.frontend.systems.EntityFactory;
import com.Aqeel.frontend.systems.PathPoint;
import com.Aqeel.frontend.systems.ProjectileManager;

import java.util.LinkedList;
import java.util.List;

import static com.badlogic.gdx.Gdx.input;

public class SpawnTower implements Command {
    private ProjectileManager projectileManager;
    private LinkedList<Tower> towerPool = new LinkedList<>();

    public SpawnTower(ProjectileManager projectileManager){ this.projectileManager = projectileManager; }

    public void setTowerPool(LinkedList<Tower> towerPool) {
        this.towerPool = towerPool;
    }

    @Override
    public <T extends GameObject> void execute(LinkedList<GameObject> activeEntities) {
        EntityFactory.safeCreateEntity((float)input.getX(), (float)input.getY(), 32f, 32f, 90f,
            projectileManager, towerPool, activeEntities);}
}

