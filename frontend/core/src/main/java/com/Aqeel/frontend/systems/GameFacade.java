package com.Aqeel.frontend.systems;

import com.Aqeel.frontend.commands.Command;
import com.Aqeel.frontend.commands.InputHandler;
import com.Aqeel.frontend.entities.Button;
import com.Aqeel.frontend.entities.GameObject;
import com.Aqeel.frontend.entities.enemy.Enemy;
import com.Aqeel.frontend.entities.towers.Tower;
import com.Aqeel.frontend.entities.towers.TowerArtwork;
import com.Aqeel.frontend.view.BattlefieldArt;
import com.Aqeel.frontend.view.CombatEffects;
import com.Aqeel.frontend.view.GameHud;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;

import static com.badlogic.gdx.Gdx.input;

public class GameFacade {
    private final ProjectileManager projectileManager = new ProjectileManager();
    private final CollisionReferee collisionReferee = new CollisionReferee();
    private final ResourceManager resourceManager = new ResourceManager(200);
    private final CombatEffects combatEffects = new CombatEffects();
    private final InputHandler inputHandler;
    private final WaveManager waveManager;
    private final GameHud hud;

    private int enemiesDefeated;

    private final PathPoint[] pathPoints = {new PathPoint(481, 270, 270), new PathPoint(481, 135, 0),
        new PathPoint(976, 135, 0)};
    private final Rectangle[] path = {new Rectangle(-8, 246, 513, 48), new Rectangle(489, 111, 481, 48),
        new Rectangle(0, 0, 960, GameHud.HEADER_HEIGHT), new Rectangle(0, GameHud.FOOTER_Y, 960, 540 - GameHud.FOOTER_Y)};

    private LinkedList<GameObject> activeEntities = new LinkedList<>();
    private LinkedList<Tower> towerPool = new LinkedList<>();
    private LinkedList<Enemy> enemyPool = new LinkedList<>();;
    private LinkedList<Button> buttonPool = new LinkedList<>();;

    public GameFacade(GameHud hud) {
        this.hud = hud;
        resourceManager.registerObserver(hud);
        resourceManager.notifyGoldChanged();
        this.waveManager = new WaveManager(activeEntities, enemyPool, pathPoints);
        this.inputHandler = new InputHandler(collisionReferee, path, pathPoints, projectileManager,
            enemyPool,towerPool,  buttonPool, resourceManager, waveManager);
        hud.setInputHandler(inputHandler);
    }

    private Tower towerUnderCursor() {
        for (GameObject entity : activeEntities) {
            if (entity instanceof Tower tower && !tower.isDestroyed()
                && tower.getHitbox().contains(input.getX(), input.getY())) return tower;
        }
        return null;
    }

    public void update(float delta){
        updateAndClean(activeEntities, delta);
        projectileManager.update(delta);
        combatEffects.update(delta);
        waveManager.update(delta);

        collisionReferee.resolveCollisions(getEnemies(activeEntities), projectileManager, combatEffects);
        inputHandler.superUpdate(activeEntities, towerPool, enemyPool, buttonPool);
        List<Command> commands = inputHandler.handleInput();
        for (Command command : commands) {command.execute(activeEntities);}

        Tower hoveredTower = towerUnderCursor();
        boolean canPlaceTower = collisionReferee.isPlacementValid(path, activeEntities);
    }

    public void render(SpriteBatch batch) {
        for (GameObject entity : activeEntities) {
            if (!entity.isDestroyed()) {
                entity.render(batch);
            }
        }
    }
    public void render(ShapeRenderer shapeRenderer) {
        for (GameObject entity : activeEntities) {
            if (entity.getSprite() == null) {
                entity.render(shapeRenderer);
            }
            if (entity instanceof Enemy enemy) BattlefieldArt.drawEnemyHealth(shapeRenderer, enemy);
        }
        projectileManager.render(shapeRenderer);
        shapeRenderer.end();

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        combatEffects.draw(shapeRenderer);
        shapeRenderer.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);

        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        if (collisionReferee.isPlacementValid(path, activeEntities)) {
            TowerArtwork.drawPreview(shapeRenderer, inputHandler.selectedTower(), input.getX(), input.getY());
        }
        hud.drawPanels(shapeRenderer, inputHandler.selectedTower(), inputHandler.selectedEnemy());

        Tower hoveredTower = towerUnderCursor();

        if (hoveredTower != null || collisionReferee.isPlacementValid(path, activeEntities)) {
            shapeRenderer.end();
            shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
            shapeRenderer.setColor(hoveredTower == null ? inputHandler.selectedTower().color : Color.GOLD);
            if (hoveredTower != null) {
                shapeRenderer.circle(hoveredTower.getX(), hoveredTower.getY(), hoveredTower.getRange(), 64);
            } else {
                shapeRenderer.circle(input.getX(), input.getY(), inputHandler.selectedTower().range, 64);
            }
            shapeRenderer.end();
        }
    }

    //Helper stuff///////////////////////////
    public <T extends GameObject> void updateAndClean(List<T> list, float delta) {
        Iterator<T> iterator = list.iterator();
        while (iterator.hasNext()) {
            T entity = iterator.next();
            if(entity instanceof Tower){((Tower) entity).setEnemies(getEnemies(activeEntities));}
            entity.update(delta);

            if (entity.isOutofBounds() || entity.isDestroyed()) {
                entity.destroy();
                iterator.remove();
                if(entity instanceof Tower){towerPool.add((Tower) entity);}
                else if (entity instanceof Enemy enemy) {
                    if (enemy.getHealth() <= 0)
                        enemiesDefeated++;
                    resourceManager.addGold((int)enemy.getMaxHealth());
                    resourceManager.notifyGoldChanged();
                    enemyPool.add(enemy);
                }
                else if (entity instanceof Button){buttonPool.add((Button) entity);}
            }
        }
    }

    public PathPoint[] getPathPoints() {return pathPoints;}
    public LinkedList<GameObject> getActive() { return activeEntities;}
    public LinkedList<Enemy> getEnemyPool() { return enemyPool;}
    public List<GameObject> getEnemies(List<GameObject> entities) {
        List<GameObject> enemies = new ArrayList<>();
        for (GameObject entity : entities) {
            if (entity instanceof Enemy) {
                enemies.add(entity);
            }
        }
        return enemies;
    }

}
