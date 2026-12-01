package com.Aqeel.frontend;

import com.Aqeel.frontend.entities.Button;
import com.Aqeel.frontend.entities.enemy.Enemy;
import com.Aqeel.frontend.entities.GameObject;
import com.Aqeel.frontend.entities.projectiles.Projectile;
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

    private LinkedList<GameObject> activeEntities;
    private LinkedList<Enemy> enemyPool;
    private LinkedList<Tower> towerPool;
    private Queue<Button> buttonPool;
    private List<PathPoint> pathPoints;
    private List<Rectangle> path;

    private Tower selectedTower;
    private Button activeButton;

    private final float PATH_HEIGHT = 32;
    private final float PATH_WIDTH = 32;
    private final Rectangle tempRectangle = new Rectangle(0, 0, 32, 32);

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
        font = new BitmapFont();
        font.setColor(Color.WHITE);
        //This is to flip it upside down, cuz i'm too used to gamemaker's
        //"Origin is top left" and not bottom left :3333 - Paksi
        OrthographicCamera camera = new OrthographicCamera();
        camera.setToOrtho(
            true,
            Gdx.graphics.getWidth(),
            Gdx.graphics.getHeight()
        );

        shapeRenderer.setProjectionMatrix(camera.combined);
        OrthographicCamera textCamera = new OrthographicCamera();
        textCamera.setToOrtho(false, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        batch.setProjectionMatrix(textCamera.combined);

        pathPoints = new ArrayList<>();
        pathPoints.add(new PathPoint(481, 270, 270));
        pathPoints.add(new PathPoint(481, 135, 0));
        pathPoints.add(new PathPoint(976, 463, 0));

        path = new LinkedList<>();
        path.add(new Rectangle(-8, 246, 513, 48));
        path.add(new Rectangle(457, 111, 48, 151));
        path.add(new Rectangle(489, 111, 481, 48));
    }

    @Override
    public void render() {
        float delta = Gdx.graphics.getDeltaTime();
        update(delta);

        ScreenUtils.clear(0.15f, 0.15f, 0.2f, 1f);
        //Debug thingy
        batch.begin();

        font.draw(batch, "HELLO WORLD", 25, 25);
        font.draw(batch, "Active Entities = " + activeEntities.size(), 25, 50);
        font.draw(batch, "Enemy Pool = " + enemyPool.size(), 25, 75);
        font.draw(batch, "Tower Pool = " + towerPool.size(), 25, 100);
        font.draw(batch, "Active Projectiles = " + projectileManager.getActiveProj().size(), 25, 125);

        batch.end();

        //Path draw visualizer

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

        //Draw the tower and it's range on the cursor
        shapeRenderer.end();
        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        shapeRenderer.setColor(255f, 255f, 0f, 0f);
        shapeRenderer.circle(input.getX(), input.getY(), 90f);
        shapeRenderer.end();

        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        Color tempColor = (isPathCollision() || isTowerCollision()) ? new Color(1f, 0f, 0f, 0f) : new Color(0f, 0f, 1f, 0f);
        shapeRenderer.setColor(tempColor);
        shapeRenderer.rect(input.getX() - 16, input.getY() - 16, 32, 32);
        shapeRenderer.end();

        for (GameObject entity : activeEntities) {
            entity.render(shapeRenderer);
        }
        projectileManager.render(shapeRenderer);
    }

    private void handleInput() {
        //Entity Creation test/////////////////////////////////
        if (input.isKeyJustPressed(Input.Keys.Z)){
            Tower clickedTower = null;
            if(enemyPool.isEmpty()){ activeEntities.add(EntityFactory.createEnemy(pathPoints, 0, 270, 32, 32, 5, Color.RED));}
            else{
                Enemy enemy = enemyPool.poll();
                enemy.Init(pathPoints, 0, 270, 32, 32,120, 5, Color.RED);
                activeEntities.add(enemy);
            }
        }
        else if (input.isKeyJustPressed(Input.Keys.X)){System.out.println(getEnemies(activeEntities).size());}

        if (input.isButtonJustPressed(Input.Buttons.RIGHT)) {
            if(!isPathCollision() && !isTowerCollision())
            {
                for(GameObject button : activeEntities){
                    if(button instanceof Button) button.destroy();
                    if(button instanceof Tower) ((Tower) button).setPressed(false);
                }

                if(towerPool.isEmpty()){ activeEntities.add(EntityFactory.createBasicTower(input.getX(), input.getY(), 32, 32, 90f, projectileManager));}
                else{
                    Tower tower = towerPool.poll();
                    tower.Init(input.getX(), Gdx.graphics.getHeight() - Gdx.input.getY(), 32, 32, 90f, Color.BLUE);
                    activeEntities.add(tower);
                }
            }
        }
        /*
        if (input.isButtonJustPressed(Input.Buttons.LEFT)) {

            Tower clickedTower = null;

            // Check whether we clicked a tower
            for (GameObject entity : activeEntities) {
                if (entity instanceof Tower &&
                    entity.getHitbox().contains(input.getX(), input.getY())) {

                    clickedTower = (Tower) entity;
                    break;
                }
            }

            // Clear previous button
            if (activeButton != null) {
                activeEntities.remove(activeButton);
                activeButton.destroy();
                buttonPool.add(activeButton);
                activeButton = null;
            }

            // Deselect previous tower
            if (selectedTower != null) {
                selectedTower.setPressed(false);
                selectedTower = null;
            }

            // Select the new tower, if we clicked one
            if (clickedTower != null) {
                selectedTower = clickedTower;
                selectedTower.Pressed(buttonPool, activeEntities);
                activeButton = selectedTower.getButton();
            }
        }
        */
    }

    public void update(float delta){
        updateAndClean(activeEntities, delta);
        projectileManager.update(delta);
        collisionReferee.resolveCollisions(getEnemies(activeEntities), projectileManager);
        handleInput();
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
                else buttonPool.add((Button) entity);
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

    public boolean isPathCollision(){
        //Placement validity thingy
        tempRectangle.setPosition(input.getX() - 16, input.getY() - 16);
        boolean collided = false;
        for(Rectangle rect : path) {if (rect.overlaps(tempRectangle)) {{collided = true;break;}}}
        return collided;
    }

    public boolean isTowerCollision(){
        //Placement validity thingy 2
        tempRectangle.setPosition(input.getX() - 16, input.getY() - 16);
        boolean collided = false;
        for(GameObject entity : activeEntities) {if (entity.getHitbox().overlaps(tempRectangle)) {{collided = true;break;}}}
        return collided;
    }

    @Override
    public void dispose() {
        batch.dispose();
        image.dispose();
    }
}
