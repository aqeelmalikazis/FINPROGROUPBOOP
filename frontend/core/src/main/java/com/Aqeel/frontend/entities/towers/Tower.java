    package com.Aqeel.frontend.entities.towers;

    import com.Aqeel.frontend.entities.Button;
    import com.Aqeel.frontend.entities.GameObject;
    import com.Aqeel.frontend.entities.Shootable;
    import com.Aqeel.frontend.entities.enemy.Enemy;
    import com.Aqeel.frontend.entities.projectiles.Projectile;
    import com.Aqeel.frontend.observers.ButtonObserver;
    import com.Aqeel.frontend.systems.ProjectileManager;
    import com.badlogic.gdx.Game;
    import com.badlogic.gdx.graphics.Color;
    import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
    import com.badlogic.gdx.math.Circle;
    import com.badlogic.gdx.math.MathUtils;
    import com.badlogic.gdx.math.Vector2;

    import java.util.LinkedList;
    import java.util.List;
    import java.util.Queue;

    public class Tower extends GameObject implements ButtonObserver {
        protected ProjectileManager projectileManager;
        protected List<GameObject> enemies;
        protected float range;
        protected boolean pressed;
        protected Circle circleRange;
        protected Button button;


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

        public void Pressed(Queue<Button> buttonPool, LinkedList<GameObject> activeEntities){
            Button button;
            if(!pressed) {
                pressed = true;
                if(buttonPool == null || buttonPool.isEmpty()){
                    button = new Button(getX(), getY() - 48, 64, 32, "Test");
                    activeEntities.add(button);
                    button.registerObserver(this);
                }
                else  {
                    button = buttonPool.poll();
                    button.Init(getX(), getY() - 48, 64, 32, Color.RED,"Test");
                    activeEntities.add(button);
                    button.registerObserver(this);
                }
            }
        }


        //Helperrrr/////////////////
        public float getRange(){ return range;}
        public void setRange(float range){ this.range = range;}

        public void setEnemies(List<GameObject> enemies) {
            this.enemies = enemies;
        }

        public boolean getPressed(){ return pressed;}
        public void setPressed(boolean pressed) { this.pressed = pressed;}

        @Override
        public void onButtonPressed(boolean pressed) {
            color = Color.PINK;
        }
        public Button getButton() {return button;}
    }
