package com.Aqeel.frontend.entities.towers;

import com.Aqeel.frontend.entities.GameObject;
import com.Aqeel.frontend.entities.Shootable;
import com.Aqeel.frontend.entities.enemy.Enemy;
import com.Aqeel.frontend.entities.projectiles.Projectile;
import com.Aqeel.frontend.systems.ProjectileManager;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Circle;
import com.badlogic.gdx.math.MathUtils;

import java.util.List;

public class Tower extends GameObject {
    private ProjectileManager projectileManager;
    private float range = 90f;
    private float shootTimer = 0f;
    private Circle circleRange = new Circle(x, y, range);
    private List<GameObject> enemies;

    public Tower(float x, float y, float width, float height, Color color) {
        super(x, y, width, height, color); projectileManager = new ProjectileManager();
    }

    public Tower(float x, float y, float width, float height, ProjectileManager projectileManager) {
        super(x, y, width, height, Color.BLUE); this.projectileManager = projectileManager;
    }

    public void Init(float x, float y, float width, float height, Color color){
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.color = color;
    }

    public void render(ShapeRenderer shapeRenderer) {
        if(!isDestroyed()){
            shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
            shapeRenderer.setColor(Color.YELLOW);
            shapeRenderer.circle(x, y, range);
            shapeRenderer.end();

            shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
            shapeRenderer.setColor(color);
            shapeRenderer.rect(x - getWidth()/2, y - getHeight()/2, width, height);
            shapeRenderer.end();
        }
    }

    @Override
    public void update(float dt){
        if(shootTimer > 0f)
        {
            shootTimer -= dt;
        }
        circleRange.setPosition(x, y);
        if(enemies != null){
            for(GameObject e: enemies){
                if(!e.isDestroyed() && circleRange.contains(e.getX(), e.getY())){
                    if(shootTimer <= 0)
                    {
                        shootTimer = 1f;
                        projectileManager.spawnProjectile(x, y, 16, 16, 100, aimTarget(enemies));
                    }
                }
            }
        }
    }

    //Helperrrr/////////////////
    public float getRange(){ return range;}
    public void setRange(float range){ this.range = range;}

    public void setEnemies(List<GameObject> enemies) {
        this.enemies = enemies;
    }

    public float aimTarget(List<GameObject> enemies){
        Enemy closestEnemy = null;
        float closestDistance = 999f;
        for(GameObject e: enemies){
            if (e instanceof Enemy) {
                Enemy enemy = (Enemy) e;
                System.out.println(enemy.getDistance());

                if (!e.isDestroyed() && circleRange.contains(e.getX(), e.getY())) {
                    if (enemy.getDistance() <= closestDistance) {
                        closestDistance = enemy.getDistance();
                        closestEnemy = enemy;
                    }
                }
            }
        }
        float angleRadians = MathUtils.atan2(closestEnemy.getY() - getY(), closestEnemy.getX() - getX());
        return angleRadians * MathUtils.radiansToDegrees;
    }
}
