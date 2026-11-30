    package com.Aqeel.frontend.entities.towers;

    import com.Aqeel.frontend.entities.GameObject;
    import com.Aqeel.frontend.entities.Shootable;
    import com.Aqeel.frontend.entities.enemy.Enemy;
    import com.Aqeel.frontend.entities.projectiles.Projectile;
    import com.Aqeel.frontend.systems.ProjectileManager;
    import com.badlogic.gdx.Game;
    import com.badlogic.gdx.graphics.Color;
    import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
    import com.badlogic.gdx.math.Circle;
    import com.badlogic.gdx.math.MathUtils;
    import com.badlogic.gdx.math.Vector2;

    import java.util.List;

    public class Tower extends GameObject {
        protected ProjectileManager projectileManager;
        protected List<GameObject> enemies;
        protected float range;
        protected Circle circleRange;

        public Tower(float x, float y, float width, float height, ProjectileManager projectileManager, float range, Color color) {
            super(x, y, width, height, color); this.range = range; this.projectileManager = projectileManager; this.circleRange = new Circle(x, y, range);
        }

        public Tower(float x, float y, float width, float height, float range, ProjectileManager projectileManager) {
            super(x, y, width, height, Color.BLUE); this.range = range; this.projectileManager = projectileManager; this.circleRange = new Circle(x, y, range);
        }

        public void Init(float x, float y, float width, float height,
                         float range, Color color) {
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
            this.color = color;
            this.range = range;

            this.circleRange.setPosition(x, y);
            this.circleRange.setRadius(range);

            this.destroyed = false;
        }

        //Helperrrr/////////////////
        public float getRange(){ return range;}
        public void setRange(float range){ this.range = range;}

        public void setEnemies(List<GameObject> enemies) {
            this.enemies = enemies;
        }
    }
