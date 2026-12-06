package com.Aqeel.frontend.commands;

import com.Aqeel.frontend.Main;
import com.Aqeel.frontend.entities.GameObject;
import com.Aqeel.frontend.entities.towers.Tower;
import com.Aqeel.frontend.entities.towers.BasicTower;
import com.Aqeel.frontend.systems.*;
import com.Aqeel.frontend.view.CombatEffects;

import java.util.LinkedList;

import static com.badlogic.gdx.Gdx.input;

public class SpawnTower implements Command {
    private ProjectileManager projectileManager;
    private GoldWallet wallet;
    private CombatEffects effects;
    public void setEffects(CombatEffects effects) { this.effects = effects; }
    public void setWallet(GoldWallet wallet) { this.wallet = wallet; }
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
        int cost = BasicTower.buildCost(type);
        if (wallet != null && wallet.balance() < cost) {
            wallet.spend(cost);
            return;
        }

        switch(GameFacade.random.nextInt(10) + 1){
            case 1:
            case 2:
            case 3:
            case 4:
            case 5:
            case 6:
            case 7:
            case 8:
                AudioManager.getInstance().playSound("TowerBuild");
                break;
            case 9:
            default:
                AudioManager.getInstance().playSound("TowerBuild2");
        }

        BasicTower tower = EntityFactory.placeTower(type, Main.getMouseX(), Main.getMouseY(), projectileManager, towerPool, activeEntities);
        tower.setWallet(wallet);
        if (wallet != null) wallet.spend(cost);
        if (effects != null) effects.towerBuilt(tower.getX(), tower.getY(), cost);
    }
}

