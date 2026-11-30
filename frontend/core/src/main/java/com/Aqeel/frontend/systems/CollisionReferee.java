package com.Aqeel.frontend.systems;

import com.Aqeel.frontend.entities.GameObject;
import com.Aqeel.frontend.entities.enemy.Enemy;
import com.Aqeel.frontend.entities.projectiles.Projectile;
import com.badlogic.gdx.math.Rectangle;

import java.util.List;

import static com.badlogic.gdx.Gdx.input;

public class CollisionReferee {
    private final Rectangle towerHitbox = new Rectangle(0, 0, 32, 32);

    public void resolveCollisions(List<GameObject> entities, ProjectileManager projectileManager) {
        if (entities == null || projectileManager == null) return;

        for (Projectile proj : projectileManager.getActiveProj()) {
            if (proj.isDestroyed()) continue;

            for (GameObject entity : entities) {
                if (entity instanceof Enemy enemy && !enemy.isDestroyed()) {
                    Rectangle projectileHitbox = new Rectangle(proj.getX(), proj.getY(), proj.getWidth(), proj.getHeight());
                    Rectangle enemyHitbox = new Rectangle(enemy.getX(), enemy.getY(), enemy.getWidth(), enemy.getHeight());
                    if (projectileHitbox.overlaps(enemyHitbox)) {
                        boolean defeated = enemy.takeDamage(proj.getDamage());
                        if (defeated) { enemy.destroy();}
                        proj.destroy(); // Kills the bullet
                        break;
                    }
                }
            }
        }
    }

    public boolean isPlacementValid(List<Rectangle> path, List<GameObject> entities){
        return !isPathCollision(path) && !isTowerCollision(entities);
    }
    public boolean isPathCollision(List<Rectangle> path){
        //Placement validity thingy
        towerHitbox.setPosition(input.getX() - 16, input.getY() - 16);
        boolean collided = false;
        for(Rectangle rect : path) {if (rect.overlaps(towerHitbox)) {{collided = true;break;}}}
        return collided;
    }

    public boolean isTowerCollision(List<GameObject> entities){
        //Placement validity thingy 2
        towerHitbox.setPosition(input.getX() - 16, input.getY() - 16);
        boolean collided = false;
        for(GameObject entity : entities) {if (entity.getHitbox().overlaps(towerHitbox)) {{collided = true;break;}}}
        return collided;
    }
}
