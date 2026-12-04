package com.Aqeel.frontend;

import com.Aqeel.frontend.commands.Command;
import com.Aqeel.frontend.commands.InputHandler;
import com.Aqeel.frontend.entities.Button;
import com.Aqeel.frontend.entities.enemy.Enemy;
import com.Aqeel.frontend.entities.GameObject;
import com.Aqeel.frontend.entities.towers.Tower;
import com.Aqeel.frontend.entities.towers.TowerArtwork;
import com.Aqeel.frontend.systems.*;
import com.Aqeel.frontend.view.BattlefieldArt;
import com.Aqeel.frontend.view.CombatEffects;
import com.badlogic.gdx.graphics.GL20;
import com.Aqeel.frontend.view.GameHud;
import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.ScreenUtils;

import java.util.*;

import static com.badlogic.gdx.Gdx.input;

/** {@link com.badlogic.gdx.ApplicationListener} implementation shared by all platforms. */
public class Main extends ApplicationAdapter {
    private SpriteBatch batch;
    private BitmapFont font;
    private ShapeRenderer shapeRenderer;
    private ProjectileManager projectileManager;
    private CollisionReferee collisionReferee;
    private InputHandler inputHandler;
    private ResourceManager resourceManager;
    private WaveManager waveManager;

    private LinkedList<GameObject> activeEntities;
    private LinkedList<Enemy> enemyPool;
    private LinkedList<Tower> towerPool;
    private LinkedList<Button> buttonPool;
    private List<PathPoint> pathPoints;
    private List<Rectangle> path;

    private final BattlefieldArt battlefieldArt = new BattlefieldArt();
    private final GameHud hud = new GameHud();
    private final CombatEffects combatEffects = new CombatEffects();
    private float sceneTime;
    private int enemiesDefeated;


    @Override
    public void create() {
        activeEntities = new LinkedList<>();
        enemyPool = new LinkedList<>();
        towerPool = new LinkedList<>();
        buttonPool = new LinkedList<>();

        shapeRenderer = new ShapeRenderer();
        collisionReferee = new CollisionReferee();
        projectileManager = new ProjectileManager();
        resourceManager = new ResourceManager(200);
        resourceManager.registerObserver(hud);
        resourceManager.notifyGoldChanged();
        AssetManager.getInstance().init();

        batch = new SpriteBatch();
        font = new BitmapFont(Gdx.files.internal("awesome.fnt"), true);
        font.getData().setScale(0.5f);
        font.setColor(Color.WHITE);

        //This is to flip it upside down, cuz i'm too used to gamemaker's
        //"Origin is top left" and not bottom left :3333 - Paksi
        OrthographicCamera camera = new OrthographicCamera();
        camera.setToOrtho(true, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());

        shapeRenderer.setProjectionMatrix(camera.combined);
        OrthographicCamera textCamera = new OrthographicCamera();
        textCamera.setToOrtho(true, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        batch.setProjectionMatrix(textCamera.combined);

        pathPoints = new ArrayList<>();
        pathPoints.add(new PathPoint(481, 270, 270));
        pathPoints.add(new PathPoint(481, 135, 0));
        pathPoints.add(new PathPoint(976, 135, 0));

        path = new LinkedList<>();
        path.add(new Rectangle(-8, 246, 513, 48));
        path.add(new Rectangle(457, 111, 48, 151));
        path.add(new Rectangle(489, 111, 481, 48));
        path.add(new Rectangle(0, 0, 960, GameHud.HEADER_HEIGHT));
        path.add(new Rectangle(0, GameHud.FOOTER_Y, 960, 540 - GameHud.FOOTER_Y));

        waveManager = new WaveManager(activeEntities, enemyPool, pathPoints);
        inputHandler = new InputHandler(collisionReferee, path, pathPoints, projectileManager, enemyPool, towerPool, buttonPool, resourceManager, waveManager);
    }

    @Override
    public void render() {
        float delta = Gdx.graphics.getDeltaTime();
        sceneTime += delta;
        combatEffects.update(delta);
        update(delta);

        ScreenUtils.clear(Color.BLACK);
        Tower hoveredTower = towerUnderCursor();
        boolean canPlaceTower = collisionReferee.isPlacementValid(path, activeEntities);

        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        battlefieldArt.draw(shapeRenderer, sceneTime);
        shapeRenderer.end();

        if (hoveredTower != null || canPlaceTower) {
            shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
            shapeRenderer.setColor(hoveredTower == null ? inputHandler.selectedTower().color : Color.GOLD);
            if (hoveredTower != null) {
                shapeRenderer.circle(hoveredTower.getX(), hoveredTower.getY(), hoveredTower.getRange(), 64);
            } else {
                shapeRenderer.circle(input.getX(), input.getY(), inputHandler.selectedTower().range, 64);
            }
            shapeRenderer.end();
        }

        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        for (GameObject entity : activeEntities) {
            if (entity.getSprite() == null) { entity.render(shapeRenderer);}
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
        if (canPlaceTower) {
            TowerArtwork.drawPreview(shapeRenderer, inputHandler.selectedTower(), input.getX(), input.getY());
        }
        hud.drawPanels(shapeRenderer, inputHandler.selectedTower(), inputHandler.selectedEnemy());
        shapeRenderer.end();

        batch.begin();
        for (GameObject entity : activeEntities) entity.renderText(batch, font);
        hud.drawText(batch, font, inputHandler, enemiesDefeated);
        batch.end();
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
        waveManager.update(delta);
        collisionReferee.resolveCollisions(getEnemies(activeEntities), projectileManager, combatEffects);
        inputHandler.superUpdate(activeEntities, towerPool, enemyPool, buttonPool);
        List<Command> commands = inputHandler.handleInput();
        for (Command command : commands) {command.execute(activeEntities);}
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

    public List<PathPoint> getPathPoints() {return pathPoints;}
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

    @Override
    public void dispose() {
        batch.dispose();
        font.dispose();
        shapeRenderer.dispose();
    }
}
