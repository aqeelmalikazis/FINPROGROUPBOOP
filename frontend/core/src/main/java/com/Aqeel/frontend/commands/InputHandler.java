package com.Aqeel.frontend.commands;

import com.Aqeel.frontend.Main;
import com.Aqeel.frontend.entities.Button;
import com.Aqeel.frontend.entities.GameObject;
import com.Aqeel.frontend.entities.TowerUpgrade;
import com.Aqeel.frontend.entities.towers.BasicTower;
import com.Aqeel.frontend.entities.towers.Tower;
import com.Aqeel.frontend.systems.AudioManager;
import com.Aqeel.frontend.systems.CollisionReferee;
import com.Aqeel.frontend.systems.GameFacade;
import com.Aqeel.frontend.systems.ProjectileManager;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.math.Rectangle;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

import static com.badlogic.gdx.Gdx.input;

public class InputHandler {
    private CollisionReferee collisionReferee;
    private List<Rectangle> path;

    private LinkedList<GameObject> activeEntities;

    private SpawnTower spawnTower;
    private TowerUpgrade towerUpgrade;

    final private ArrayList<Command> activeCommands = new ArrayList<>();

    public InputHandler(CollisionReferee collisionReferee, List<Rectangle> path, ProjectileManager projectileManager,
                        LinkedList<Tower> towerPool, LinkedList<Button> buttonPool){
        this.collisionReferee = collisionReferee;
        this.path = path;

        spawnTower = new SpawnTower(projectileManager);
        towerUpgrade = new TowerUpgrade();


        spawnTower.setTowerPool(towerPool);

        towerUpgrade.setButtonPool(buttonPool);
    }

    public void setActiveEntities(LinkedList<GameObject> entities) {
        activeEntities = entities;
    }

    public void setEffects(com.Aqeel.frontend.view.CombatEffects effects) { spawnTower.setEffects(effects); }

    public void setWallet(com.Aqeel.frontend.systems.GoldWallet wallet) { spawnTower.setWallet(wallet); }

    public BasicTower.Type selectedTower() { return spawnTower.getType(); }

    public ArrayList<Command> handleInput() {
        activeCommands.clear();
        if (Gdx.input == null) return activeCommands;

        if (input.isKeyJustPressed(Input.Keys.NUM_1)) spawnTower.setType(BasicTower.Type.ARCHER);
        if (input.isKeyJustPressed(Input.Keys.NUM_2)) spawnTower.setType(BasicTower.Type.CANNON);
        if (input.isKeyJustPressed(Input.Keys.NUM_3)) spawnTower.setType(BasicTower.Type.FROST);


        if (input.isButtonJustPressed(Input.Buttons.RIGHT))
        {
            if(collisionReferee.isPlacementValid(path, activeEntities)) {activeCommands.add(spawnTower); }
            else {
                switch(GameFacade.random.nextInt(10) + 1){
                    case 1:
                    case 2:
                    case 3:
                    case 4:
                    case 5:
                    case 6:
                    case 7:
                    case 8:
                    case 9:
                        AudioManager.getInstance().playSound("BadPlacement2");
                        break;
                    default:
                        AudioManager.getInstance().playSound("BadPlacement");
                }
            }
        }

        if (input.isButtonJustPressed(Input.Buttons.LEFT)) {
            Tower pressedEntity = null;

            for (GameObject pressable : activeEntities) {
                if (pressable instanceof Tower && !pressable.isDestroyed() && pressable.getHitbox().contains(Main.getMouseX(), Main.getMouseY())) {
                    pressedEntity = (Tower)pressable;
                    towerUpgrade.setPressableEntity(pressedEntity);
                    break;
                }
            }
            if (pressedEntity != null) {
                activeCommands.add(towerUpgrade);
            }
        }
        return activeCommands;
    }
}
