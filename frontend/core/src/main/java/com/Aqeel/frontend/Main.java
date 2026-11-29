package com.Aqeel.frontend;

import com.Aqeel.frontend.entities.enemy.Enemy;
import com.Aqeel.frontend.entities.GameObject;
import com.Aqeel.frontend.entities.projectiles.Projectile;
import com.Aqeel.frontend.entities.towers.Tower;
import com.Aqeel.frontend.systems.EntityFactory;
import com.Aqeel.frontend.systems.PathPoint;
import com.Aqeel.frontend.systems.ProjectileManager;
import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.ScreenUtils;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;

import static com.badlogic.gdx.Gdx.input;

/** {@link com.badlogic.gdx.ApplicationListener} implementation shared by all platforms. */
public class Main extends ApplicationAdapter {
    private SpriteBatch batch;
    private Texture image;
    private ShapeRenderer shapeRenderer;
    private ProjectileManager projectileManager;

    private LinkedList<GameObject> activeEntities;
    private LinkedList<Projectile> activeProjectiles;
    private LinkedList<Projectile> projectilePool;
    private LinkedList<Enemy> enemyPool;
    private LinkedList<Tower> towerPool;
    private List<PathPoint> pathPoints;

    @Override
    public void create() {
        activeEntities = new LinkedList<>();
        enemyPool= new LinkedList<>();
        towerPool = new  LinkedList<>();
        shapeRenderer = new ShapeRenderer();
        projectileManager = new ProjectileManager();

        pathPoints = new ArrayList<>();
        pathPoints.add(new PathPoint(481, 270, 270));
        pathPoints.add(new PathPoint(481, 135, 0));
        pathPoints.add(new PathPoint( 976, 463, 0));
    }

    @Override
    public void render() {
        float delta = Gdx.graphics.getDeltaTime();

        update(delta);

        ScreenUtils.clear(0.15f, 0.15f, 0.2f, 1f);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        //Path draw visualizer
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

        //Entity Creation test/////////////////////////////////
        if (input.isKeyJustPressed(Input.Keys.Z)){
            if(enemyPool.isEmpty()){ activeEntities.add(EntityFactory.createEnemy(pathPoints, 0, 270, 32, 32, Color.RED));}
            else{
                Enemy enemy = enemyPool.poll();
                enemy.Init(pathPoints, 0, 270, 32, 32,120, Color.RED);
                activeEntities.add(enemy);
            }
        }
        else if (input.isKeyJustPressed(Input.Keys.X)){System.out.println(activeEntities.size() + " " + enemyPool.size());}

        if (input.isButtonJustPressed(Input.Buttons.LEFT)){
            if(towerPool.isEmpty()){ activeEntities.add(EntityFactory.createTower(input.getX(), Gdx.graphics.getHeight() - Gdx.input.getY(), 32, 32, projectileManager));}
            else{
                Tower tower = towerPool.poll();
                tower.Init(input.getX(), Gdx.graphics.getHeight() - Gdx.input.getY(), 32, 32, Color.BLUE);
                activeEntities.add(tower);
            }
        }
        shapeRenderer.end();

        for (GameObject entity : activeEntities) {
            entity.render(shapeRenderer);
        }
        projectileManager.render(shapeRenderer);
    }

    public void update(float delta){
        updateAndClean(activeEntities, delta);
        projectileManager.update(delta);
    }

    //Helper stuff///////////////////////////
    public <T extends GameObject> void updateAndClean(List<T> list, float delta) {
        Iterator<T> iterator = list.iterator();
        while (iterator.hasNext()) {
            T entity = iterator.next();
            if(entity instanceof Tower){
                ((Tower) entity).setEnemies(getEnemies());
            }
            entity.update(delta);

            if (entity.isOutofBounds() || entity.isDestroyed()) {
                entity.destroy();
                iterator.remove();
                if(entity instanceof Tower){towerPool.add((Tower) entity);}
                else {enemyPool.add((Enemy) entity);}
            }
        }
    }

    public List<GameObject> getEnemies() {
        List<GameObject> enemies = new ArrayList<>();
        for(GameObject entity : activeEntities){if(entity instanceof Enemy){enemies.add(entity);}}
        return enemies;
    }

    public LinkedList<Projectile> getProjectiles() {return activeProjectiles;}
    public Main getMain(){ return this;}

    @Override
    public void dispose() {
        batch.dispose();
        image.dispose();
    }
}
