package com.Aqeel.frontend;

import com.Aqeel.frontend.entities.Enemy;
import com.Aqeel.frontend.systems.EntityFactory;
import com.badlogic.gdx.ApplicationAdapter;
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

/** {@link com.badlogic.gdx.ApplicationListener} implementation shared by all platforms. */
public class Main extends ApplicationAdapter {
    private SpriteBatch batch;
    private Texture image;
    private LinkedList<Enemy> activeEnemies;
    private LinkedList<Enemy> enemyPool;
    private List<PathPoint> pathPoints;
    private ShapeRenderer shapeRenderer;

    @Override
    public void create() {
        activeEnemies = new LinkedList<>();
        enemyPool = new LinkedList<>();

        shapeRenderer = new ShapeRenderer();

        pathPoints = new ArrayList<>();
        pathPoints.add(new PathPoint(481, 270, 270));
        pathPoints.add(new PathPoint(481, 135, 0));
        pathPoints.add(new PathPoint( 976, 463, 0));
    }

    @Override
    public void render() {
        float dx;
        float dy;
        Enemy enemy;

        float delta = Gdx.graphics.getDeltaTime();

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
        if (Gdx.input.isKeyJustPressed(Input.Keys.Z)){
            if(enemyPool.isEmpty()){ activeEnemies.add(EntityFactory.createEnemy(0, 270, 32, 32, Color.RED));}
            else{
                enemy = enemyPool.poll();
                enemy.Init(0, 270, 32, 32, Color.RED);
                activeEnemies.add(enemy);
            }
        }
        else if (Gdx.input.isKeyJustPressed(Input.Keys.X)){
            System.out.println(activeEnemies.size() + " " + enemyPool.size());

        }

        Iterator<Enemy> iterator = activeEnemies.iterator();
        while (iterator.hasNext()) {
            Enemy entity = iterator.next();
            if (entity.isDestroyed()) {
                iterator.remove();
                enemyPool.add(entity);
            }
        }

        for(Enemy e: activeEnemies){
            dx = pathPoints.get(e.getPart()).getX() - e.getX(); //distance from enemy to point
            dy = pathPoints.get(e.getPart()).getY() - e.getY();

            double distance = Math.hypot(dx, dy);

            if(distance <= 2 && pathPoints.get(e.getPart()).inBound()){
                e.setX(pathPoints.get(e.getPart()).getX());
                e.setY(pathPoints.get(e.getPart()).getY());
                e.setDirection(pathPoints.get(e.getPart()).getDirection());
                e.setPart(e.getPart() + 1);
            }
            e.render(shapeRenderer);
            e.update(delta);
        }
        shapeRenderer.end();
    }

    @Override
    public void dispose() {
        batch.dispose();
        image.dispose();
    }
}
