package com.Aqeel.frontend.entities.towers;

import com.Aqeel.frontend.entities.GameObject;
import com.Aqeel.frontend.entities.Shootable;
import com.Aqeel.frontend.entities.enemy.Enemy;
import com.Aqeel.frontend.systems.ProjectileManager;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Circle;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;

import java.util.List;

public class BasicTower extends Tower implements Shootable {
    private float shootCooldown = 1f;
    private float shootTimer = shootCooldown;
    private float projSpeed = 300f;

    public BasicTower(float x, float y, float width, float height,  Color color, ProjectileManager projectileManager, float range) {
        super(x, y, width, height, projectileManager, range, color);
    }

    public BasicTower(float x, float y, float width, float height, float range, ProjectileManager projectileManager) {
        super(x, y, width, height, projectileManager, range, Color.BLUE);
    }

    public void Init(float x, float y, float width, float height,
                     float range, Color color) {
        super.Init(x, y, width, height, range, color);

        this.shootTimer = shootCooldown;
    }

    @Override
    public void update(float dt){
        circleRange.setRadius(range);
        boolean hasTarget = false;

        if(shootTimer > 0f) {
            shootTimer -= dt;
            if (shootTimer<= 0){ shootTimer = 0;}
        }

        circleRange.setPosition(x, y);

        for (GameObject e : enemies) {
            if (!e.isDestroyed() &&
                circleRange.contains(e.getX(), e.getY())) {
                hasTarget = true;
                break;
            }
        }
        if (hasTarget && shootTimer <= 0f) {shoot(projectileManager, x, y, 16, 16, 300, aim(enemies));}
    }

    public void render(ShapeRenderer shapeRenderer) {
        if(!isDestroyed()){
            shapeRenderer.end();
            shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
            shapeRenderer.setColor(Color.YELLOW);
            shapeRenderer.circle(x, y, range);
            shapeRenderer.end();

            shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
            shapeRenderer.setColor(color);
            shapeRenderer.rect(x - getWidth()/2, y - getHeight()/2, width, height);
        }
    }

    @Override
    public float aim(List<GameObject> enemies){
        Enemy closestEnemy = null;
        float closestDistance = Float.MAX_VALUE;

        if(!enemies.isEmpty())
        {
            for(GameObject e: enemies){
                if (e instanceof Enemy) {
                    Enemy enemy = (Enemy) e;

                    if (!e.isDestroyed() && circleRange.contains(e.getX(), e.getY())) {
                        if (enemy.getDistancefromEnd() <= closestDistance) {
                            closestDistance = enemy.getDistancefromEnd();
                            closestEnemy = enemy;
                        }
                    }
                }
            }

            if (closestEnemy == null) {return 0f;}

            float rad = (float) Math.toRadians(closestEnemy.getDirection());
            float distance = Vector2.dst(
                getX(), getY(),
                closestEnemy.getX(), closestEnemy.getY()
            );

            float travelTime = distance / projSpeed;

            float predictedX = closestEnemy.getX()
                + MathUtils.cos(rad) * closestEnemy.getSpeed() * travelTime;

            float predictedY = closestEnemy.getY()
                + MathUtils.sin(rad) * closestEnemy.getSpeed() * travelTime;

            float angleRadians = MathUtils.atan2(
                predictedY - getY(),
                predictedX - getX()
            );
            return angleRadians * MathUtils.radiansToDegrees;
        }
        else return 0;
    }

    @Override
    public void shoot(ProjectileManager projectileManager, float x, float y, float width, float height, float speed, float angle) {
        shootTimer = shootCooldown;
        projectileManager.spawnProjectile(
            x, y, 16, 16, 300, angle, 0.5f + (0.5f*level)/2, 10);
    }

    @Override
    public void onButtonPressed(boolean pressed) {super.onButtonPressed(pressed); this.range = range + range*(level-1)/2; this.shootCooldown = shootCooldown/level;}
}
