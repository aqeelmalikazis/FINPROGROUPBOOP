package com.Aqeel.frontend.entities.towers;

import com.Aqeel.frontend.entities.GameObject;
import com.Aqeel.frontend.entities.Shootable;
import com.Aqeel.frontend.entities.enemy.Enemy;
import com.Aqeel.frontend.systems.AudioManager;
import com.Aqeel.frontend.systems.ProjectileManager;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Circle;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;

import java.util.List;

public class BasicTower extends Tower implements Shootable {
    public enum Type {
        ARCHER("Archer", 90, 10, 0.85f, 360, 0, 0, Color.SKY),
        CANNON("Cannon", 105, 14, 1.55f, 250, 62, 0, Color.ORANGE),
        FROST("Frost", 85, 4, 0.7f, 320, 0, 1.5f, Color.CYAN);

        public final String label;
        public final float range;
        public final Color color;
        private final float damage;
        private final float interval;
        private final float projectileSpeed;
        private final float splashRadius;
        private final float slowDuration;

        Type(String label, float range, float damage, float interval, float projectileSpeed,
             float splashRadius, float slowDuration, Color color) {
            this.label = label;
            this.range = range;
            this.damage = damage;
            this.interval = interval;
            this.projectileSpeed = projectileSpeed;
            this.splashRadius = splashRadius;
            this.slowDuration = slowDuration;
            this.color = color;
        }
    }

    private static final Color HEALTH_BORDER = Color.valueOf("211B18");
    private static final Color HEALTH_FILL = Color.valueOf("B7C783");

    private Type type = Type.ARCHER;
    private float shootTimer = type.interval;
    private float baseRange;
    private float artworkAngle = -35f;

    public BasicTower(float x, float y, float width, float height,  Color color, ProjectileManager projectileManager, float range) {
        super(x, y, width, height, projectileManager, range, color);
        this.baseRange = range;
    }

    public BasicTower(float x, float y, float width, float height, float range, ProjectileManager projectileManager) {
        this(x, y, width, height, Color.BLUE, projectileManager, range);
    }

    public void Init(float x, float y, float width, float height,
                     float range, Color color) {
        super.Init(x, y, width, height, range, color);

        baseRange = range;
        shootTimer = type.interval;
        artworkAngle = -35f;
    }

    public void configure(Type type) {
        this.type = type;
        baseRange = range = type.range;
        color = type.color;
        shootTimer = type.interval;
        artworkAngle = -35f;
    }

    public Type getType() { return type; }

    public static int buildCost(Type type) {
        return switch (type) {
            case ARCHER -> 50;
            case CANNON -> 80;
            case FROST -> 65;
        };
    }

    @Override
    public int upgradeCost() { return buildCost(type) * (int) level; }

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
        if (hasTarget && shootTimer <= 0f) {
            shoot(projectileManager, x, y, 16, 16, type.projectileSpeed, aim(enemies));}
    }

    @Override
    public void render(ShapeRenderer shapeRenderer) {
        if (isDestroyed()) return;
        if(sprite == null) TowerArtwork.draw(shapeRenderer, type, x, y, artworkAngle);
        float health = healthFraction();
        if (health < 1) {
            shapeRenderer.setColor(HEALTH_BORDER);
            shapeRenderer.rect(x - 15, y - 38, 30, 5);
            shapeRenderer.setColor(HEALTH_FILL);
            shapeRenderer.rect(x - 14, y - 37, 28 * health, 3);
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

            float travelTime = distance / type.projectileSpeed;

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
        switch(type) {
            case ARCHER: AudioManager.getInstance().playSound("Shoot_Archer");break;
            case CANNON: AudioManager.getInstance().playSound("Shoot_Cannon");break;
            case FROST: AudioManager.getInstance().playSound("Shoot_Frost");break;
        }

        artworkAngle = angle;
        shootTimer = type.interval / (1 + 0.2f * (level - 1));
        float damage = type.damage * (1 + 0.35f * (level - 1));
        projectileManager.spawnProjectile(x, y, width, height, speed, angle, range / speed + 0.3f, damage)
            .configureImpact(type.color, type.splashRadius, type.slowDuration);
    }

    @Override
    public void takeDamage(int amount){
        super.takeDamage(amount);
        switch (type){
            case ARCHER: AudioManager.getInstance().playSound("Keep_Damaged");break;
            case CANNON: AudioManager.getInstance().playSound("Enemy_Damaged_Armored");break;
            case FROST: AudioManager.getInstance().playSound("Frost_Crash");break;
        }
    }

    @Override
    public void onButtonPressed(boolean pressed) {
        float previousLevel = level;
        super.onButtonPressed(pressed);
        if (level == previousLevel) return;
        range = baseRange + 12 * (level - 1);
    }
}
