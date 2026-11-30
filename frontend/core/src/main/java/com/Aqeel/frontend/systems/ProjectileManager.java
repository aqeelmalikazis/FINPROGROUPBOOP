package com.Aqeel.frontend.systems;

import com.Aqeel.frontend.entities.GameObject;
import com.Aqeel.frontend.entities.projectiles.Projectile;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

import java.util.*;

public class ProjectileManager {
    private List<Projectile> activeProjectiles;

    private Queue<Projectile> projectilePool;

    public ProjectileManager() {
        activeProjectiles = new ArrayList<>();
        projectilePool = new LinkedList<>();
    }

    public Projectile spawnProjectile(float x, float y, float width, float height, float speed, float angle, float time, float damage) {
        Projectile proj;
        if (!projectilePool.isEmpty()) {
            proj = projectilePool.poll();
            proj.Init(x, y, width, height, speed, angle, time, damage);
        } else {
            proj = EntityFactory.createProjectile(x, y, width, height, speed, angle, time, damage);
        }
        activeProjectiles.add(proj);
        return proj;
    }

    public void update(float delta) {
        Iterator<Projectile> pIter = activeProjectiles.iterator();
        while (pIter.hasNext()) {
            Projectile proj = pIter.next();
            proj.update(delta);

            if (proj.isOutofBounds() || proj.isDestroyed()) {
                proj.destroy();
                pIter.remove();
                projectilePool.offer(proj); // Return to pool!}
            }
        }
    }

    public void render(ShapeRenderer shapeRenderer) {
        for(Projectile proj : activeProjectiles){
            proj.render(shapeRenderer);
        }
    }

    //Helperrrrrrrr
    public List<Projectile> getActiveProj() {return activeProjectiles;}
    public List<Projectile> getProjectilePool() {return (List<Projectile>) projectilePool;}
}
