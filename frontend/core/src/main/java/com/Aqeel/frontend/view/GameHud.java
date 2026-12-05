package com.Aqeel.frontend.view;

import com.Aqeel.frontend.commands.InputHandler;
import com.Aqeel.frontend.entities.enemy.Enemy;
import com.Aqeel.frontend.entities.towers.BasicTower;
import com.Aqeel.frontend.entities.towers.TowerArtwork;
import com.Aqeel.frontend.observers.StatsObserver;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

/** Draws the practice-mode controls and shows which variants are selected. */
public final class GameHud implements StatsObserver {
    public static final int HEADER_HEIGHT = 62;
    public static final int FOOTER_Y = 463;
    private static final Color PANEL = Color.valueOf("202923");
    private static final Color CARD = Color.valueOf("303C32");
    private static final Color SELECTED_CARD = Color.valueOf("404B3C");
    private static final Color EDGE = Color.valueOf("64734D");
    private static final Color INK = Color.valueOf("F0E4C8");
    private static final Color MUTED = Color.valueOf("BDC5AB");
    private static final Color GOLD = Color.valueOf("EACC82");

    private InputHandler inputHandler;
    private int gold;
    private int defeated;

    public void drawPanels(ShapeRenderer s, BasicTower.Type selectedTower, Enemy.Type selectedEnemy) {
        s.setColor(EDGE);
        s.rect(0, 0, 960, HEADER_HEIGHT);
        s.rect(0, FOOTER_Y - 1, 960, 78);
        s.setColor(PANEL);
        s.rect(0, 0, 960, HEADER_HEIGHT - 2);
        s.rect(0, FOOTER_Y + 1, 960, 77);

        for (BasicTower.Type type : BasicTower.Type.values()) {
            float x = 18 + type.ordinal() * 137;
            boolean selected = type == selectedTower;
            s.setColor(selected ? GOLD : EDGE);
            s.rect(x, 474, 128, 53);
            s.setColor(selected ? SELECTED_CARD : CARD);
            s.rect(x + 1, 475, 126, 51);
            TowerArtwork.drawPreview(s, type, x + 22, 502);
        }

        s.setColor(EDGE);
        s.rect(438, 477, 1, 47);
        s.rect(767, 477, 1, 47);
        for (Enemy.Type type : Enemy.Type.values()) {
            float x = 453 + type.ordinal() * 104;
            s.setColor(type == selectedEnemy ? GOLD : EDGE);
            s.rect(x, 489, 99, 31);
            s.setColor(type == selectedEnemy ? SELECTED_CARD : CARD);
            s.rect(x + 1, 490, 97, 29);
        }
    }

    public void drawText(SpriteBatch batch, BitmapFont font) {
        label(batch, font, "DRAGON'S KEEP", 22, 13, 0.95f, GOLD);
        label(batch, font, "Practice battlefield", 23, 42, 0.43f, MUTED);
        label(batch, font, "Defeated: " + defeated, 765, 22, 0.54f, INK);
        label(batch, font, "Gold: " + gold, 565, 22, 0.54f, INK);

        for (BasicTower.Type type : BasicTower.Type.values()) {
            float x = 63 + type.ordinal() * 137;
            label(batch, font, (type.ordinal() + 1) + "  " + type.label, x, 486, 0.45f,
                type == inputHandler.selectedTower() ? GOLD : INK);
            String role = switch (type) {
                case ARCHER -> "Single hit";
                case CANNON -> "Splash";
                case FROST -> "Slows";
            };
            label(batch, font, role, x, 505, 0.40f, MUTED);
        }
        label(batch, font, "ENEMY SPAWN", 454, 472, 0.39f, MUTED);
        String keys = "QWE";
        for (Enemy.Type type : Enemy.Type.values()) {
            label(batch, font, keys.charAt(type.ordinal()) + " " + type.label,
                459 + type.ordinal() * 104, 499, 0.43f,
                type == inputHandler.selectedEnemy() ? GOLD : INK);
        }
        label(batch, font, "Right click: Place", 781, 480, 0.41f, INK);
        label(batch, font, "Left click: Upgrade", 781, 495, 0.41f, MUTED);
        label(batch, font, "Z: Spawn enemy", 781, 511, 0.41f, GOLD);
        font.getData().setScale(0.5f);
        font.setColor(Color.WHITE);
    }

    private void label(SpriteBatch batch, BitmapFont font, String text, float x, float y, float scale, Color color) {
        font.getData().setScale(scale);
        font.setColor(color);
        font.draw(batch, text, x, y);
    }

    public void setInputHandler(InputHandler inputHandler){ this.inputHandler = inputHandler;}

    @Override
    public void onGoldChanged(int currentGold) { gold = currentGold; }
    public void onDefeatedChanged(int defeated) { defeated = defeated; }
}
