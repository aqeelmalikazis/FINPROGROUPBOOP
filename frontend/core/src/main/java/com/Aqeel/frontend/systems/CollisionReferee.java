package com.Aqeel.frontend.systems;

import com.Aqeel.frontend.Main;
import com.Aqeel.frontend.entities.GameObject;
import com.Aqeel.frontend.entities.enemy.Enemy;
import com.Aqeel.frontend.entities.projectiles.Projectile;
import com.Aqeel.frontend.view.CombatEffects;
import com.badlogic.gdx.math.Rectangle;

import java.util.List;

import static com.badlogic.gdx.Gdx.input;

public class CollisionReferee {
    private final Rectangle towerHitbox = new Rectangle(0, 0, 32, 32);

    public void resolveCollisions(List<GameObject> entities, ProjectileManager projectileManager) {
        resolveCollisions(entities, projectileManager, null);
    }

    public void resolveCollisions(List<GameObject> entities, ProjectileManager projectileManager, CombatEffects effects) {
        if (entities == null || projectileManager == null) return;

        for (Projectile proj : projectileManager.getActiveProj()) {
            if (proj.isDestroyed()) continue;

            for (GameObject entity : entities) {
                if (entity instanceof Enemy enemy && !enemy.isDestroyed()) {
                    Rectangle projectileHitbox = proj.getHitbox();
                    Rectangle enemyHitbox = enemy.getHitbox();
                    if (projectileHitbox.overlaps(enemyHitbox)) {
                        if (effects != null) effects.hit(enemy.getX(), enemy.getY(), proj);
                        applyHit(enemy, proj);

                        if (proj.getSplashRadius() > 0) {
                            applySplash(enemy, proj, entities);
                            switch(GameFacade.random.nextInt(10) + 1){
                                case 1:
                                case 2:
                                case 3:
                                case 4:
                                case 5:
                                case 6:
                                case 7:
                                case 8:
                                case 9:
                                    AudioManager.getInstance().playSound("Explode");
                                    break;
                                default:
                                    AudioManager.getInstance().playSound("Explode_Rare");
                            }
                        }
                        if(proj.getSlowDuration() > 0) {
                            AudioManager.getInstance().playSound("Frost_Crash");
                        }
                        proj.destroy(); // Kills the bullet
                        break;
                    }
                }
            }
        }
    }

    private void applyHit(Enemy enemy, Projectile projectile) {
        if (enemy.takeDamage(projectile.getDamage())) enemy.destroy();
        else if (projectile.getSlowDuration() > 0) enemy.slow(projectile.getSlowDuration());
    }

    private void applySplash(Enemy target, Projectile projectile, List<GameObject> entities) {
        float radius = projectile.getSplashRadius();
        for (GameObject entity : entities) {
            if (!(entity instanceof Enemy nearby) || nearby == target || nearby.isDestroyed()) continue;
            float dx = nearby.getX() - target.getX();
            float dy = nearby.getY() - target.getY();
            if (dx * dx + dy * dy <= radius * radius) applyHit(nearby, projectile);
        }
    }

    public boolean isPlacementValid(List<Rectangle> path, List<GameObject> entities){
        return !isPathCollision(path) && !isTowerCollision(entities);
    }
    public boolean isPathCollision(List<Rectangle> path){
        //Placement validity thingy
        towerHitbox.setPosition(Main.getMouseX() - 16, Main.getMouseY() - 16);
        boolean collided = false;
        for(Rectangle rect : path) {if (rect.overlaps(towerHitbox)) {{collided = true;break;}}}
        return collided;
    }

    public boolean isTowerCollision(List<GameObject> entities){
        //Placement validity thingy 2
        towerHitbox.setPosition(Main.getMouseX() - 16, Main.getMouseY() - 16);
        boolean collided = false;
        for(GameObject entity : entities) {if (entity.getHitbox().overlaps(towerHitbox)) {{collided = true;break;}}}
        return collided;
    }
}
