package com.Aqeel.frontend;

import com.Aqeel.frontend.systems.BattlefieldLayout;
import com.Aqeel.frontend.commands.Command;
import com.Aqeel.frontend.commands.InputHandler;
import com.Aqeel.frontend.entities.Button;
import com.Aqeel.frontend.entities.enemy.Enemy;
import com.Aqeel.frontend.entities.GameObject;
import com.Aqeel.frontend.entities.towers.Tower;
import com.Aqeel.frontend.entities.towers.TowerArtwork;
import com.Aqeel.frontend.systems.CollisionReferee;
import com.Aqeel.frontend.systems.Siege;
import com.badlogic.gdx.Input;
import com.Aqeel.frontend.systems.ProjectileManager;
import com.Aqeel.frontend.view.BattlefieldArt;
import com.Aqeel.frontend.view.CombatEffects;
import com.badlogic.gdx.graphics.GL20;
import com.Aqeel.frontend.view.GameHud;
import com.Aqeel.frontend.systems.GoldWallet;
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

    private LinkedList<GameObject> activeEntities;
    private LinkedList<Enemy> enemyPool;
    private LinkedList<Tower> towerPool;
    private LinkedList<Button> buttonPool;
    private List<Rectangle> path;

    private final BattlefieldArt battlefieldArt = new BattlefieldArt();
    private final GameHud hud = new GameHud();
    private CombatEffects combatEffects;
    private float sceneTime;
    private int enemiesDefeated;
    private GoldWallet wallet;
    private Siege siege;
    private boolean choosingDifficulty;


    @Override
    public void create() {
        shapeRenderer = new ShapeRenderer();
        collisionReferee = new CollisionReferee();
        batch = new SpriteBatch();
        font = new BitmapFont(Gdx.files.internal("awesome.fnt"), true);
        font.getData().setScale(0.5f);
        font.setColor(Color.WHITE);

        //This is to flip it upside down, cuz i'm too used to gamemaker's
        //"Origin is top left" and not bottom left :3333 - Paksi
        OrthographicCamera camera = new OrthographicCamera();
        camera.setToOrtho(true, BattlefieldLayout.WIDTH, BattlefieldLayout.HEIGHT);

        shapeRenderer.setProjectionMatrix(camera.combined);
        OrthographicCamera textCamera = new OrthographicCamera();
        textCamera.setToOrtho(true, BattlefieldLayout.WIDTH, BattlefieldLayout.HEIGHT);
        batch.setProjectionMatrix(textCamera.combined);

        resetBattle();
    }

    private void resetBattle() {
        activeEntities = new LinkedList<>();
        enemyPool = new LinkedList<>();
        towerPool = new LinkedList<>();
        buttonPool = new LinkedList<>();
        projectileManager = new ProjectileManager();
        siege = new Siege(Siege.Difficulty.MEDIUM);
        choosingDifficulty = true;
        wallet = new GoldWallet();
        combatEffects = new CombatEffects();
        enemiesDefeated = 0;
        sceneTime = 0;
        path = BattlefieldLayout.roadSections(BattlefieldLayout.ROAD_HALF_WIDTH);
        path.add(new Rectangle(BattlefieldLayout.RIVER_LEFT - 16, 0,
            BattlefieldLayout.RIVER_RIGHT - BattlefieldLayout.RIVER_LEFT + 32, BattlefieldLayout.HEIGHT));
        path.add(new Rectangle(0, 0, BattlefieldLayout.WIDTH, GameHud.HEADER_HEIGHT));
        path.add(new Rectangle(0, GameHud.FOOTER_Y, BattlefieldLayout.WIDTH,
            BattlefieldLayout.HEIGHT - GameHud.FOOTER_Y));

        for (BattlefieldLayout.House house : BattlefieldLayout.HOUSES) {
            path.add(new Rectangle(house.x() - 22, house.y() - 41, 44, 47));
        }
        path.add(new Rectangle(BattlefieldLayout.KEEP_X - 55, BattlefieldLayout.GATE_Y - 70, 110, 100));
        inputHandler = new InputHandler(collisionReferee, path, projectileManager, towerPool, buttonPool);
        inputHandler.setActiveEntities(activeEntities);
        inputHandler.setWallet(wallet);
        inputHandler.setEffects(combatEffects);
    }

    @Override
    public void render() {
        float delta = Gdx.graphics.getDeltaTime();
        sceneTime += delta;
        combatEffects.update(delta);
        update(delta);

        ScreenUtils.clear(Color.BLACK);
        Tower hoveredTower = towerUnderCursor();
        boolean canPlaceTower = !choosingDifficulty && !siege.isLost() && collisionReferee.isPlacementValid(path, activeEntities);

        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        battlefieldArt.draw(shapeRenderer, sceneTime, siege);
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
            entity.render(shapeRenderer);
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
            TowerArtwork.drawPlacementPreview(shapeRenderer, inputHandler.selectedTower(), input.getX(), input.getY());
        }
        hud.drawPanels(shapeRenderer, inputHandler.selectedTower(), siege);
        if (choosingDifficulty) hud.drawDifficultyPanels(shapeRenderer, input.getX(), input.getY());
        shapeRenderer.end();

        batch.begin();
        for (GameObject entity : activeEntities) entity.renderText(batch, font);
        combatEffects.drawText(batch, font);
        if (choosingDifficulty) hud.drawDifficultyText(batch, font);
        else hud.drawText(batch, font, inputHandler, enemiesDefeated, wallet, siege, !getEnemies(activeEntities).isEmpty());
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
        if (choosingDifficulty) {
            Siege.Difficulty selected = hud.readDifficultySelection(input);
            if (selected != null) {
                siege = new Siege(selected);
                choosingDifficulty = false;
            }
            return;
        }
        if (siege.isLost()) {
            if (input.isKeyJustPressed(Input.Keys.R)) resetBattle();
            return;
        }
        updateAndClean(activeEntities, delta);
        if (siege.isLost()) return;
        siege.update(delta, !getEnemies(activeEntities).isEmpty(), enemyPool, activeEntities);
        projectileManager.update(delta);
        collisionReferee.resolveCollisions(getEnemies(activeEntities), projectileManager, combatEffects);
        List<Command> commands = inputHandler.handleInput();
        for (Command command : commands) {command.execute(activeEntities);}
    }

    //Helper stuff///////////////////////////
    public <T extends GameObject> void updateAndClean(List<T> list, float delta) {
        Iterator<T> iterator = list.iterator();
        while (iterator.hasNext()) {
            T entity = iterator.next();
            if (!entity.isDestroyed()) {
                if (entity instanceof Enemy enemy && enemy.atKeep()) {
                    enemy.update(delta);
                    enemy.attackKeep(delta, siege);
                    if (siege.isLost()) return;
                } else if (entity instanceof Enemy enemy) {
                    Tower target = enemy.findTowerTarget(list);
                    if (target == null) enemy.update(delta);
                    else enemy.attackTower(delta, target);
                } else {
                    if (entity instanceof Tower tower) tower.setEnemies(getEnemies(activeEntities));
                    entity.update(delta);
                }
            }

            if (entity.isOutofBounds() || entity.isDestroyed()) {
                entity.destroy();
                iterator.remove();
                if (entity instanceof Tower tower) {
                    towerPool.add(tower);
                    wallet.report("A defense tower was destroyed.");
                }
                else if (entity instanceof Enemy enemy) {
                    if (enemy.getHealth() <= 0) {
                        enemiesDefeated++;
                        wallet.reward(enemy.goldReward());
                        combatEffects.enemyDefeated(enemy.getX(), enemy.getY(), enemy.goldReward());
                    }
                    enemyPool.add(enemy);
                }
                else if (entity instanceof Button){buttonPool.add((Button) entity);}
            }
        }
    }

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
