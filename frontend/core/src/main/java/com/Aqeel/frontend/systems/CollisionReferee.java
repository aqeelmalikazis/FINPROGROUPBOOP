package com.Aqeel.frontend.systems;

import com.Aqeel.frontend.entities.GameObject;
import com.Aqeel.frontend.entities.enemy.Enemy;
import com.Aqeel.frontend.entities.projectiles.Projectile;
import com.badlogic.gdx.math.Rectangle;

import java.util.List;

public class CollisionReferee {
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
                    }
                }
            }
        }
    }
}
