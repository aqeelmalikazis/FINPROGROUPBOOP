package com.Aqeel.frontend.commands;

import com.Aqeel.frontend.entities.Button;
import com.Aqeel.frontend.entities.GameObject;
import com.Aqeel.frontend.entities.Pressable;
import com.Aqeel.frontend.entities.TowerUpgrade;
import com.Aqeel.frontend.entities.enemy.Enemy;
import com.Aqeel.frontend.entities.towers.BasicTower;
import com.Aqeel.frontend.entities.towers.Tower;
import com.Aqeel.frontend.observers.GoldObserver;
import com.Aqeel.frontend.states.IntermissionState;
import com.Aqeel.frontend.states.Wave1;
import com.Aqeel.frontend.systems.*;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Rectangle;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

import static com.badlogic.gdx.Gdx.input;

public class InputHandler{
    private CollisionReferee collisionReferee;
    private ResourceManager resourceManager;
    private WaveManager waveManager;
    private List<Rectangle> path;

    private LinkedList<GameObject> activeEntities;
    private LinkedList<Tower> towerPool;
    private LinkedList<Enemy> enemyPool;
    private LinkedList<Button> buttonPool;

    private SpawnEnemy spawnEnemy;
    private SpawnTower spawnTower;
    private TowerUpgrade towerUpgrade;

    final private ArrayList<Command> activeCommands = new ArrayList<>();

    public InputHandler(CollisionReferee collisionReferee, List<Rectangle> path, List<PathPoint> pathPoints, ProjectileManager projectileManager, LinkedList<Enemy> enemyPool,
                        LinkedList<Tower> towerPool, LinkedList<Button> buttonPool, ResourceManager resourceManager, WaveManager waveManager) {
        this.collisionReferee = collisionReferee;
        this.path = path;
        this.resourceManager = resourceManager;
        this.waveManager = waveManager;

        spawnEnemy = new SpawnEnemy(pathPoints);
        spawnTower = new SpawnTower(projectileManager);
        towerUpgrade = new TowerUpgrade();

        spawnEnemy.setPathPoints(pathPoints);
        spawnEnemy.setEnemyPool(enemyPool);

        spawnTower.setTowerPool(towerPool);

        towerUpgrade.setButtonPool(buttonPool);
    }

    public void superUpdate(LinkedList<GameObject> activeEntities, LinkedList<Tower> towerPool,
                            LinkedList<Enemy> enemyPool, LinkedList<Button> buttonPool){
        setActiveEntities(activeEntities);
        setEnemyPool(enemyPool);
        setTowerPool(towerPool);
        setButtonPool(buttonPool);
    }
    public void setActiveEntities(LinkedList<GameObject> activeEntities){this.activeEntities = activeEntities;}
    public void setEnemyPool(LinkedList<Enemy> activeEntities){this.enemyPool = activeEntities;}
    public void setTowerPool(LinkedList<Tower> activeEntities){this.towerPool = activeEntities;}
    public void setButtonPool(LinkedList<Button> activeEntities){this.buttonPool = activeEntities;}

    public BasicTower.Type selectedTower() { return spawnTower.getType(); }
    public Enemy.Type selectedEnemy() { return spawnEnemy.getType(); }

    public ArrayList<Command> handleInput() {
        activeCommands.clear();
        if (Gdx.input == null) return activeCommands;

        if (input.isKeyJustPressed(Input.Keys.NUM_1)) spawnTower.setType(BasicTower.Type.ARCHER);
        if (input.isKeyJustPressed(Input.Keys.NUM_2)) spawnTower.setType(BasicTower.Type.CANNON);
        if (input.isKeyJustPressed(Input.Keys.NUM_3)) spawnTower.setType(BasicTower.Type.FROST);
        if (input.isKeyJustPressed(Input.Keys.Q)) spawnEnemy.setType(Enemy.Type.GRUNT);
        if (input.isKeyJustPressed(Input.Keys.W)) spawnEnemy.setType(Enemy.Type.RUNNER);
        if (input.isKeyJustPressed(Input.Keys.E)) spawnEnemy.setType(Enemy.Type.ARMORED);
        if (input.isKeyJustPressed(Input.Keys.C)) { if(waveManager.getCurrentState() instanceof IntermissionState) ((IntermissionState) waveManager.getCurrentState()).startWave();}
        if (input.isKeyJustPressed(Input.Keys.M)) System.out.println(waveManager.getCurrentState());

        //Entity Creation Command
        if (input.isKeyJustPressed(Input.Keys.Z)) { activeCommands.add(spawnEnemy);}

        if (input.isButtonJustPressed(Input.Buttons.RIGHT) && collisionReferee.isPlacementValid(path, activeEntities)) {
            if(resourceManager.spendGold(spawnTower.getType().cost)) {activeCommands.add(spawnTower);}}

        if (input.isButtonJustPressed(Input.Buttons.LEFT)) {
            Tower pressedEntity = null;

            for (GameObject pressable : activeEntities) {
                if (pressable instanceof Tower && pressable.getHitbox().contains(input.getX(), input.getY())) {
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
