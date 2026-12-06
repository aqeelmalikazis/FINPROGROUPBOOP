package com.Aqeel.frontend.view;

import com.Aqeel.frontend.Main;
import com.Aqeel.frontend.systems.BattlefieldLayout;
import com.Aqeel.frontend.commands.InputHandler;
import com.Aqeel.frontend.systems.GoldWallet;
import com.Aqeel.frontend.systems.Siege;
import com.Aqeel.frontend.entities.towers.BasicTower;
import com.Aqeel.frontend.entities.towers.TowerArtwork;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

/** Draws the practice-mode controls and shows which variants are selected. */
public final class GameHud {
    public static final int HEADER_HEIGHT = 62;
    public static final int FOOTER_Y = BattlefieldLayout.HEIGHT - 77;
    private static final Color IRON = Color.valueOf("171313");
    private static final Color LEATHER = Color.valueOf("493024");
    private static final Color CRIMSON = Color.valueOf("812F2A");
    private static final Color PANEL = Color.valueOf("241B17");
    private static final Color CARD = Color.valueOf("3C2A22");
    private static final Color SELECTED_CARD = Color.valueOf("603529");
    private static final Color EDGE = Color.valueOf("8B6947");
    private static final Color INK = Color.valueOf("F0E4C8");
    private static final Color UNAFFORDABLE = Color.valueOf("E49A7B");
    private static final Color MUTED = Color.valueOf("C7B395");
    private static final Color GOLD = Color.valueOf("EACC82");

    public void drawPanels(ShapeRenderer s, BasicTower.Type selectedTower, Siege siege) {
        s.setColor(IRON);
        s.rect(0, 0, BattlefieldLayout.WIDTH, HEADER_HEIGHT);
        s.rect(0, FOOTER_Y - 2, BattlefieldLayout.WIDTH, 79);
        s.setColor(PANEL);
        s.rect(0, 0, BattlefieldLayout.WIDTH, HEADER_HEIGHT - 5);
        s.rect(0, FOOTER_Y + 4, BattlefieldLayout.WIDTH, 73);
        s.setColor(EDGE);
        s.rect(0, HEADER_HEIGHT - 4, BattlefieldLayout.WIDTH, 2);
        s.rect(0, FOOTER_Y, BattlefieldLayout.WIDTH, 2);
        s.setColor(LEATHER);
        s.rect(0, 0, BattlefieldLayout.WIDTH, 5);

        crest(s, 24, 12);
        framedPanel(s, 515, 9, 295, 42, false);
        framedPanel(s, 824, 9, 146, 42, false);
        framedPanel(s, 785, FOOTER_Y + 11, 395, 53, false);

        for (BasicTower.Type type : BasicTower.Type.values()) {
            float x = 18 + type.ordinal() * 137;
            boolean selected = type == selectedTower;
            framedPanel(s, x, FOOTER_Y + 11, 128, 53, selected);
            TowerArtwork.drawPreview(s, type, x + 22, FOOTER_Y + 39);
        }

        s.setColor(EDGE);
        s.rect(438, FOOTER_Y + 14, 1, 47);
        framedPanel(s, 453, FOOTER_Y + 11, 315, 53, false);
        framedPanel(s, 981, 9, 199, 42, false);
        s.setColor(IRON);
        s.rect(995, 31, 170, 9);
        s.setColor(siege.health() > 30 ? GOLD : UNAFFORDABLE);
        s.rect(995, 31, 170f * siege.health() / Siege.MAX_HEALTH, 9);

        if (siege.isLost()) framedPanel(s, 378, 113, 444, 96, true);
    }

    private static final int MENU_X = 398;
    private static final int MENU_Y = 200;
    private static final int OPTION_WIDTH = 356;
    private static final int OPTION_HEIGHT = 43;
    private static final int OPTION_SPACING = 51;

    public Siege.Difficulty readDifficultySelection(Input input) {
        if (input.isKeyJustPressed(Input.Keys.NUM_1)) return Siege.Difficulty.EASY;
        if (input.isKeyJustPressed(Input.Keys.NUM_2)) return Siege.Difficulty.MEDIUM;
        if (input.isKeyJustPressed(Input.Keys.NUM_3)) return Siege.Difficulty.HARD;
        if (input.isButtonJustPressed(Input.Buttons.LEFT)) {
            return hoveredDifficulty(Main.getMouseX(), Main.getMouseY());
        }
        return null;
    }

    public void drawDifficultyPanels(ShapeRenderer s, int mouseX, int mouseY) {
        framedPanel(s, MENU_X, MENU_Y, 404, 229, false);
        Siege.Difficulty hovered = hoveredDifficulty(mouseX, mouseY);
        for (Siege.Difficulty difficulty : Siege.Difficulty.values()) {
            framedPanel(s, MENU_X + 24, optionY(difficulty), OPTION_WIDTH, OPTION_HEIGHT, difficulty == hovered);
        }
    }

    public void drawDifficultyText(SpriteBatch batch, BitmapFont font) {
        label(batch, font, "Choose difficulty", MENU_X + 24, MENU_Y + 21, 0.85f, GOLD);
        for (Siege.Difficulty difficulty : Siege.Difficulty.values()) {
            int y = optionY(difficulty);
            label(batch, font, (difficulty.ordinal() + 1) + "  " + difficulty.label,
                MENU_X + 37, y + 7, 0.51f, GOLD);
            label(batch, font, difficulty.description, MENU_X + 37, y + 25, 0.38f, INK);
        }
        font.getData().setScale(0.5f);
        font.setColor(Color.WHITE);
    }

    private Siege.Difficulty hoveredDifficulty(int x, int y) {
        if (x < MENU_X + 24 || x >= MENU_X + 24 + OPTION_WIDTH) return null;
        for (Siege.Difficulty difficulty : Siege.Difficulty.values()) {
            int top = optionY(difficulty);
            if (y >= top && y < top + OPTION_HEIGHT) return difficulty;
        }
        return null;
    }

    private int optionY(Siege.Difficulty difficulty) {
        return MENU_Y + 61 + difficulty.ordinal() * OPTION_SPACING;
    }

    private void framedPanel(ShapeRenderer s, float x, float y, float w, float h, boolean selected) {
        s.setColor(selected ? GOLD : EDGE);
        s.rect(x, y, w, h);
        s.setColor(IRON);
        s.rect(x + 1, y + 1, w - 2, h - 2);
        s.setColor(selected ? SELECTED_CARD : CARD);
        s.rect(x + 3, y + 3, w - 6, h - 6);
        s.setColor(selected ? GOLD : EDGE);
        s.rect(x + 2, y + 2, 3, 3);
        s.rect(x + w - 5, y + h - 5, 3, 3);
    }

    private void crest(ShapeRenderer s, float x, float y) {
        s.setColor(GOLD);
        s.rect(x - 2, y - 2, 32, 24);
        s.triangle(x - 2, y + 20, x + 30, y + 20, x + 14, y + 38);
        s.setColor(CRIMSON);
        s.rect(x, y, 28, 22);
        s.triangle(x, y + 20, x + 28, y + 20, x + 14, y + 35);
        s.setColor(GOLD);
        s.rect(x + 8, y + 12, 12, 11);
        for (int tooth = 0; tooth < 3; tooth++) s.rect(x + 7 + tooth * 6, y + 8, 3, 5);
        s.setColor(CRIMSON);
        s.rect(x + 12, y + 17, 4, 6);
    }

    public void drawText(SpriteBatch batch, BitmapFont font, InputHandler controls, int defeated, GoldWallet wallet, Siege siege, boolean enemiesAlive) {
        label(batch, font, "DRAGON'S KEEP", 67, 12, 0.95f, GOLD);
        label(batch, font, "Riverside garrison", 69, 40, 0.43f, MUTED);
        label(batch, font, "Gold: " + wallet.balance(), 530, 16, 0.67f, GOLD);
        label(batch, font, "Defeated: " + defeated, 837, 25, 0.50f, INK);
        label(batch, font, wallet.message(), 530, 36, 0.35f, MUTED);

        for (BasicTower.Type type : BasicTower.Type.values()) {
            float x = 63 + type.ordinal() * 137;
            label(batch, font, (type.ordinal() + 1) + "  " + type.label, x, FOOTER_Y + 23, 0.45f,
                type == controls.selectedTower() ? GOLD : INK);
            int cost = BasicTower.buildCost(type);
            label(batch, font, cost + " GOLD", x, FOOTER_Y + 42, 0.48f,
                wallet.balance() >= cost ? GOLD : UNAFFORDABLE);
        }
        label(batch, font, siege.difficulty().label + (siege.wave() == 0 ? "  |  Prepare" : "  |  Wave " + siege.wave()), 467, FOOTER_Y + 20, 0.55f, GOLD);
        label(batch, font, siege.status(enemiesAlive), 467, FOOTER_Y + 41, 0.43f, INK);
        label(batch, font, "Keep HP " + siege.health() + "/" + Siege.MAX_HEALTH, 995, 17, 0.43f, INK);
        label(batch, font, "FIELD ORDERS", 802, FOOTER_Y + 19, 0.41f, GOLD);
        label(batch, font, "Right click: Place   Left click: Upgrade", 802, FOOTER_Y + 38, 0.41f, INK);
        if (siege.isLost()) {
            label(batch, font, "THE KEEP HAS FALLEN", 403, 139, 0.83f, GOLD);
            label(batch, font, "Press R to choose difficulty again", 404, 177, 0.5f, INK);
        }
        font.getData().setScale(0.5f);
        font.setColor(Color.WHITE);
    }

    private void label(SpriteBatch batch, BitmapFont font, String text, float x, float y, float scale, Color color) {
        font.getData().setScale(scale);
        font.setColor(color);
        font.draw(batch, text, x, y);
    }
}
