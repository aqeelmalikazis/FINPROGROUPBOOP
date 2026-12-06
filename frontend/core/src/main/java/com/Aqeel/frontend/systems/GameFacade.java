
package com.Aqeel.frontend.systems;

import com.Aqeel.frontend.Main;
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
import com.badlogic.gdx.Audio;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;

import java.util.*;

public class GameFacade {

    private final CollisionReferee collisionReferee = new CollisionReferee();
    private final BattlefieldArt battlefieldArt = new BattlefieldArt();
    private final GameHud hud;

    private ProjectileManager projectileManager;
    private InputHandler inputHandler;
    private CombatEffects combatEffects;
    private GoldWallet wallet;
    private Siege siege;

    private LinkedList<GameObject> activeEntities;
    private LinkedList<Enemy> enemyPool;
    private LinkedList<Tower> towerPool;
    private LinkedList<Button> buttonPool;

    private List<Rectangle> path;

    private float sceneTime;
    private int enemiesDefeated;
    private boolean choosingDifficulty;

    public static final Random random = new Random();

    public GameFacade(GameHud hud) {
        this.hud = hud;
        AudioManager.getInstance().init();
        resetBattle();
    }

    // =========================================
    // Initialization / Reset
    // =========================================

    private void resetBattle() {
        AudioManager.getInstance().playMusic("BG_Music_Start", true);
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

        path = BattlefieldLayout.roadSections(
            BattlefieldLayout.ROAD_HALF_WIDTH
        );

        path.add(new Rectangle(
            BattlefieldLayout.RIVER_LEFT - 16,
            0,
            BattlefieldLayout.RIVER_RIGHT - BattlefieldLayout.RIVER_LEFT + 32,
            BattlefieldLayout.HEIGHT
        ));

        path.add(new Rectangle(
            0, 0,
            BattlefieldLayout.WIDTH,
            GameHud.HEADER_HEIGHT
        ));

        path.add(new Rectangle(
            0,
            GameHud.FOOTER_Y,
            BattlefieldLayout.WIDTH,
            BattlefieldLayout.HEIGHT - GameHud.FOOTER_Y
        ));

        for (BattlefieldLayout.House house : BattlefieldLayout.HOUSES) {
            path.add(new Rectangle(
                house.x() - 22,
                house.y() - 41,
                44,
                47
            ));
        }

        path.add(new Rectangle(
            BattlefieldLayout.KEEP_X - 55,
            BattlefieldLayout.GATE_Y - 70,
            110,
            100
        ));

        inputHandler = new InputHandler(
            collisionReferee,
            path,
            projectileManager,
            towerPool,
            buttonPool
        );

        inputHandler.setActiveEntities(activeEntities);
        inputHandler.setWallet(wallet);
        inputHandler.setEffects(combatEffects);
    }

    // =========================================
    // Update
    // =========================================

    public void update(float delta) {

        sceneTime += delta;
        combatEffects.update(delta);

        // Difficulty selection
        if (choosingDifficulty) {

            Siege.Difficulty selected =
                hud.readDifficultySelection(Gdx.input);

            if (selected != null) {
                siege = new Siege(selected);
                choosingDifficulty = false;
                switch(selected) {
                    case EASY:
                        AudioManager.getInstance().playSound("DifficultyEasy");
                        break;
                    case MEDIUM:
                        AudioManager.getInstance().playSound("DifficultyMedium");
                        break;
                    default:
                        AudioManager.getInstance().playSound("DifficultyHard");
                }

                //Play random  music
                switch(random.nextInt(3) + 1) {
                    case 1:
                        AudioManager.getInstance().playMusic("BG_Music", true);
                        break;
                    case 2:
                        AudioManager.getInstance().playMusic("BG_Music2", true);
                        break;
                    default:
                        AudioManager.getInstance().playMusic("BG_Music3", true);
                }
            }
            return;
        }

        // Restart after losing
        if (siege.isLost()) {
            if(AudioManager.getInstance().getCurrentMusicKey() != "BG_Music_Lose"){
                for(int i = 0; i<=5; i++) {AudioManager.getInstance().playSound("Explode_Rare");}
                AudioManager.getInstance().playMusic("BG_Music_Lose", true);
            }
            if (Gdx.input.isKeyJustPressed(Input.Keys.R)) {
                resetBattle();
            }

            return;
        }

        updateAndClean(activeEntities, delta);

        if (siege.isLost()) return;

        siege.update(
            delta,
            !getEnemies(activeEntities).isEmpty(),
            enemyPool,
            activeEntities
        );

        projectileManager.update(delta);

        collisionReferee.resolveCollisions(
            getEnemies(activeEntities),
            projectileManager,
            combatEffects
        );

        List<Command> commands = inputHandler.handleInput();

        for (Command command : commands) {
            command.execute(activeEntities);
        }
    }

    // =========================================
    // Rendering
    // =========================================

    public void render(
        SpriteBatch batch,
        BitmapFont font,
        ShapeRenderer shapeRenderer
    ) {

        Tower hoveredTower = towerUnderCursor();

        boolean canPlaceTower =
            !choosingDifficulty
                && !siege.isLost()
                && collisionReferee.isPlacementValid(path, activeEntities);

        // Battlefield
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        battlefieldArt.draw(shapeRenderer, sceneTime, siege);
        shapeRenderer.end();

        // Tower range preview
        if (hoveredTower != null || canPlaceTower) {

            shapeRenderer.begin(ShapeRenderer.ShapeType.Line);

            shapeRenderer.setColor(
                hoveredTower == null
                    ? inputHandler.selectedTower().color
                    : Color.GOLD
            );

            if (hoveredTower != null) {

                shapeRenderer.circle(
                    hoveredTower.getX(),
                    hoveredTower.getY(),
                    hoveredTower.getRange(),
                    64
                );

            } else {

                shapeRenderer.circle(
                    Main.getMouseX(),
                    Main.getMouseY(),
                    inputHandler.selectedTower().range,
                    64
                );
            }

            shapeRenderer.end();
        }

        // Entities and projectiles
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        for (GameObject entity : activeEntities) {

            entity.render(shapeRenderer);

            if (entity instanceof Enemy enemy) {
                BattlefieldArt.drawEnemyHealth(shapeRenderer, enemy);
            }
        }

        projectileManager.render(shapeRenderer);
        shapeRenderer.end();

        // Combat effects
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(
            GL20.GL_SRC_ALPHA,
            GL20.GL_ONE_MINUS_SRC_ALPHA
        );

        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        combatEffects.draw(shapeRenderer);
        shapeRenderer.end();

        Gdx.gl.glDisable(GL20.GL_BLEND);

        // UI panels and placement preview
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        if (canPlaceTower) {
            TowerArtwork.drawPlacementPreview(
                shapeRenderer,
                inputHandler.selectedTower(),
                Main.getMouseX(),
                Main.getMouseY()
            );
        }

        hud.drawPanels(
            shapeRenderer,
            inputHandler.selectedTower(),
            siege
        );

        if (choosingDifficulty) {
            hud.drawDifficultyPanels(
                shapeRenderer,
                Main.getMouseX(),
                Main.getMouseY()
            );
        }

        shapeRenderer.end();

        // Text and HUD
        batch.begin();

        for (GameObject entity : activeEntities) {
            entity.renderText(batch, font);
        }

        combatEffects.drawText(batch, font);

        if (choosingDifficulty) {

            hud.drawDifficultyText(batch, font);

        } else {

            hud.drawText(
                batch,
                font,
                inputHandler,
                enemiesDefeated,
                wallet,
                siege,
                !getEnemies(activeEntities).isEmpty()
            );
        }

        batch.end();
    }

    // =========================================
    // Entity Management
    // =========================================

    private void updateAndClean(List<GameObject> list, float delta) {

        Iterator<GameObject> iterator = list.iterator();

        while (iterator.hasNext()) {

            GameObject entity = iterator.next();

            if (!entity.isDestroyed()) {

                if (entity instanceof Enemy enemy && enemy.atKeep()) {

                    enemy.update(delta);
                    enemy.attackKeep(delta, siege);

                    if (siege.isLost()) return;

                } else if (entity instanceof Enemy enemy) {

                    Tower target = enemy.findTowerTarget(list);

                    if (target == null) {
                        enemy.update(delta);
                    } else {
                        enemy.attackTower(delta, target);
                    }

                } else {

                    if (entity instanceof Tower tower) {
                        tower.setEnemies(getEnemies(activeEntities));
                    }

                    entity.update(delta);
                }
            }

            if (entity.isOutofBounds() || entity.isDestroyed()) {

                entity.destroy();
                iterator.remove();

                if (entity instanceof Tower tower) {

                    towerPool.add(tower);
                    wallet.report("A defense tower was destroyed.");

                } else if (entity instanceof Enemy enemy) {

                    if (enemy.getHealth() <= 0) {
                        enemiesDefeated++;

                        wallet.reward(enemy.goldReward());

                        combatEffects.enemyDefeated(
                            enemy.getX(),
                            enemy.getY(),
                            enemy.goldReward()
                        );
                    }

                    enemyPool.add(enemy);

                } else if (entity instanceof Button button) {

                    buttonPool.add(button);
                }
            }
        }
    }

    // =========================================
    // Helpers
    // =========================================

    private Tower towerUnderCursor() {

        for (GameObject entity : activeEntities) {

            if (entity instanceof Tower tower
                && !tower.isDestroyed()
                && tower.getHitbox().contains(
                Main.getMouseX(),
                Main.getMouseY()
            )) {

                return tower;
            }
        }

        return null;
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
}
