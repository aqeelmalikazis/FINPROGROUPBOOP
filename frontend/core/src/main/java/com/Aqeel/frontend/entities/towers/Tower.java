package com.Aqeel.frontend.entities.towers;

import com.Aqeel.frontend.entities.Button;
import com.Aqeel.frontend.systems.AudioManager;
import com.Aqeel.frontend.systems.GoldWallet;
    import com.Aqeel.frontend.entities.GameObject;
    import com.Aqeel.frontend.entities.Pressable;
    import com.Aqeel.frontend.entities.Shootable;
    import com.Aqeel.frontend.entities.enemy.Enemy;
    import com.Aqeel.frontend.entities.projectiles.Projectile;
    import com.Aqeel.frontend.observers.ButtonObserver;
    import com.Aqeel.frontend.systems.EntityFactory;
    import com.Aqeel.frontend.systems.ProjectileManager;
    import com.badlogic.gdx.Game;
    import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
    import com.badlogic.gdx.math.Circle;
    import com.badlogic.gdx.math.MathUtils;
    import com.badlogic.gdx.math.Vector2;

import java.util.ArrayList;
import java.util.LinkedList;
    import java.util.List;
    import java.util.Queue;

    public class Tower extends GameObject implements ButtonObserver, Pressable {
        protected ProjectileManager projectileManager;
        protected List<GameObject> enemies = new ArrayList<>();
        protected LinkedList<GameObject> button = new LinkedList<>();
        private static final int MAX_HEALTH = 90;
        private int health = MAX_HEALTH;
        protected float level;
        private GoldWallet wallet;
        protected float range;
        protected boolean pressed;
        protected Circle circleRange;

        public Tower(float x, float y, float width, float height, ProjectileManager projectileManager, float range, Color color) {
            super(x, y, width, height, color); this.range = range; this.projectileManager = projectileManager; this.circleRange = new Circle(x, y, range); this.level = 1;
        }

        public Tower(float x, float y, float width, float height, float range, ProjectileManager projectileManager) {
            super(x, y, width, height, Color.BLUE); this.range = range; this.projectileManager = projectileManager; this.circleRange = new Circle(x, y, range); this.level = 1;
        }

        public void Init(float x, float y, float width, float height,
                         float range, Color color) {
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
            this.color = color;
            this.range = range;
            this.level = 1;
            this.health = MAX_HEALTH;

            this.circleRange.setPosition(x, y);
            this.circleRange.setRadius(range);

            this.destroyed = false;
            this.pressed = false;
            this.button.clear();
        }

        public float healthFraction() {
            return (float) health / MAX_HEALTH;
        }

        public void takeDamage(int amount) {
            if (isDestroyed()) return;
            health = Math.max(0, health - amount);
            if (health == 0) destroy();
        }

        @Override
        public void destroy() {
            super.destroy();
            for (GameObject item : button) item.destroy();
            button.clear();
            pressed = false;
        }

        @Override
        public void update(float dt){ this.text = String.valueOf(level);}
        @Override
        public void renderText(SpriteBatch batch, BitmapFont font){
            if(text != null){
                font.setColor(Color.WHITE);
                font.draw(batch, "Test", getX(), getY());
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
        public LinkedList<GameObject> getButton() {return button;}
        @Override
        public void setButton(Button button) {this.button.add(button);}
        @Override
        public Button removeButton() {
            if (!button.isEmpty()) {
                return (Button) button.removeFirst();
            }
            return null;
        }

        @Override
        public void onButtonPressed(boolean pressed) {
            if (level >= 3) {
                if (wallet != null) wallet.report("Tower is already at maximum level.");
                return;
            }
            if (wallet != null && !wallet.spend(upgradeCost())) return;
            level += 1;
            for (GameObject item : button) {
                if (item instanceof Button upgradeButton) {
                    upgradeButton.setText(canUpgrade() ? "Up " + upgradeCost() + "g" : "Max level");
                    AudioManager.getInstance().playSound("Money");
                }
            }
        }

        public void setWallet(GoldWallet wallet) { this.wallet = wallet; }
        public int upgradeCost() { return 50 * (int) level; }
        public boolean canUpgrade() { return level < 3; }
        @Override
        public void Pressed() {setPressed(!pressed);}
    }
