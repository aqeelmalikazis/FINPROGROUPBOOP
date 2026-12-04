package com.Aqeel.frontend.commands;

import com.Aqeel.frontend.entities.GameObject;
import com.Aqeel.frontend.entities.towers.Tower;
import com.Aqeel.frontend.entities.towers.BasicTower;
import com.Aqeel.frontend.systems.AssetManager;
import com.Aqeel.frontend.systems.EntityFactory;
import com.Aqeel.frontend.systems.ProjectileManager;

import java.util.LinkedList;

import static com.badlogic.gdx.Gdx.input;

public class SpawnTower implements Command {
    private ProjectileManager projectileManager;
    private BasicTower.Type type = BasicTower.Type.ARCHER;

    public void setType(BasicTower.Type type) { this.type = type; }
    public BasicTower.Type getType() { return type; }
    private LinkedList<Tower> towerPool = new LinkedList<>();

    public SpawnTower(ProjectileManager projectileManager){ this.projectileManager = projectileManager; }

    public void setTowerPool(LinkedList<Tower> towerPool) {
        this.towerPool = towerPool;
    }

    @Override
    public <T extends GameObject> void execute(LinkedList<GameObject> activeEntities) {
        EntityFactory.placeTower(type, input.getX(), input.getY(), projectileManager, towerPool, activeEntities, AssetManager.getInstance().getTextureRegion("tower_test"));
    }
}

