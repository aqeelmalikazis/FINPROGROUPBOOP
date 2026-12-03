package com.Aqeel.frontend;

import com.Aqeel.frontend.commands.Command;
import com.Aqeel.frontend.commands.InputHandler;
import com.Aqeel.frontend.entities.Button;
import com.Aqeel.frontend.entities.enemy.Enemy;
import com.Aqeel.frontend.entities.GameObject;
import com.Aqeel.frontend.entities.projectiles.Projectile;
import com.Aqeel.frontend.entities.towers.BasicTower;
import com.Aqeel.frontend.entities.towers.Tower;
import com.Aqeel.frontend.systems.CollisionReferee;
import com.Aqeel.frontend.systems.EntityFactory;
import com.Aqeel.frontend.systems.PathPoint;
import com.Aqeel.frontend.systems.ProjectileManager;
import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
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
    private GlyphLayout glyphLayout;

    private Texture image;
    private ShapeRenderer shapeRenderer;
    private ProjectileManager projectileManager;
    private CollisionReferee collisionReferee;
    private InputHandler inputHandler;

    private LinkedList<GameObject> activeEntities;
    private LinkedList<Enemy> enemyPool;
    private LinkedList<Tower> towerPool;
    private LinkedList<Button> buttonPool;
    private List<PathPoint> pathPoints;
    private List<Rectangle> path;

    private final float PATH_HEIGHT = 32;
    private final float PATH_WIDTH = 32;

    @Override
    public void create() {
        activeEntities = new LinkedList<>();
        enemyPool = new LinkedList<>();
        towerPool = new LinkedList<>();
        buttonPool = new LinkedList<>();
        shapeRenderer = new ShapeRenderer();
        collisionReferee = new CollisionReferee();
        projectileManager = new ProjectileManager();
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
        pathPoints.add(new PathPoint(976, 463, 0));

        path = new LinkedList<>();
        path.add(new Rectangle(-8, 246, 513, 48));
        path.add(new Rectangle(457, 111, 48, 151));
        path.add(new Rectangle(489, 111, 481, 48));

        inputHandler = new InputHandler(collisionReferee, path, pathPoints, projectileManager, enemyPool, towerPool, buttonPool);
    }

    @Override
    public void render() {
        float delta = Gdx.graphics.getDeltaTime();
        update(delta);

        ScreenUtils.clear(0.15f, 0.15f, 0.2f, 1f); //Path draw visualizer

        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(Color.RED);
        shapeRenderer.rect(-8, 246, 513, 48);
        shapeRenderer.rect(457, 111, 48, 151);
        shapeRenderer.rect(489, 111, 481, 48);

        shapeRenderer.setColor(Color.BLUE);
        shapeRenderer.rect(0, 254, 497, 32);
        shapeRenderer.rect(465, 119, 32, 135);
        shapeRenderer.rect(497, 119, 463, 32);

        //Turn points
        shapeRenderer.setColor(Color.YELLOW);
        shapeRenderer.rect(15, 269, 4, 4);
        shapeRenderer.rect(479, 269, 4, 4);
        shapeRenderer.rect(479, 135, 4, 4);
        shapeRenderer.rect(944, 135, 4, 4);

        for (GameObject entity : activeEntities) {entity.render(shapeRenderer);}
        projectileManager.render(shapeRenderer);

        //Draw the tower and it's range on the cursor
        shapeRenderer.end();
        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        shapeRenderer.setColor(255f, 255f, 0f, 0f);
        shapeRenderer.circle(input.getX(), input.getY(), 90f);
        shapeRenderer.end();

        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        Color tempColor = (!collisionReferee.isPlacementValid(path, activeEntities)) ? new Color(1f, 0f, 0f, 0f) : new Color(0f, 0f, 1f, 0f);
        shapeRenderer.setColor(tempColor);
        shapeRenderer.rect(input.getX() - 16, input.getY() - 16, 32, 32);
        shapeRenderer.end();

        //Debug thingy
        batch.begin();

        for (GameObject entity : activeEntities) {entity.renderText(batch, font);}
        font.draw(batch, "HELLO WORLD", 25, 25);
        font.draw(batch, "Active Entities = " + activeEntities.size(), 25, 50);
        font.draw(batch, "Enemy Pool = " + enemyPool.size(), 25, 75);
        font.draw(batch, "Tower Pool = " + towerPool.size(), 25, 100);
        font.draw(batch, "Active Projectiles = " + projectileManager.getActiveProj().size(), 25, 125);

        batch.end();

    }


    public void update(float delta){
        updateAndClean(activeEntities, delta);
        projectileManager.update(delta);
        collisionReferee.resolveCollisions(getEnemies(activeEntities), projectileManager);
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
                else if (entity instanceof Enemy){enemyPool.add((Enemy) entity);}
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
        image.dispose();
    }
}
