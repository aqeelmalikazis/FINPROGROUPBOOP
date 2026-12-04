package com.Aqeel.frontend.view;

import com.Aqeel.frontend.entities.enemy.Enemy;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;

import java.util.Random;

/** Renders the fixed lane and its scenery in the same coordinates as the collision map. */
public final class BattlefieldArt {
    private static final Color GRASS = Color.valueOf("354B37");
    private static final Color GRASS_LIGHT = Color.valueOf("3B523B");
    private static final Color GRASS_DARK = Color.valueOf("304532");
    private static final Color MOSS = Color.valueOf("60744D");
    private static final Color MEADOW = Color.valueOf("394F3A");
    private static final Color MEADOW_DARK = Color.valueOf("2E4433");
    private static final Color PEBBLE = Color.valueOf("707968");
    private static final Color FLOWER = Color.valueOf("D2AC68");
    private static final Color TREE_SHADE = Color.valueOf("203328");
    private static final Color TREE_GREEN = Color.valueOf("486547");
    private static final Color TREE_LIGHT = Color.valueOf("698253");
    private static final Color ROAD_BANK = Color.valueOf("302D24");
    private static final Color ROAD_EDGE = Color.valueOf("78684B");
    private static final Color ROAD = Color.valueOf("A68C64");
    private static final Color COBBLE = Color.valueOf("BEA27A");
    private static final Color COBBLE_DARK = Color.valueOf("927A56");
    private static final Color STONE_SHADE = Color.valueOf("4D565E");
    private static final Color STONE = Color.valueOf("879293");
    private static final Color STONE_LIGHT = Color.valueOf("C2C7B8");
    private static final Color GATE = Color.valueOf("292C29");
    private static final Color BANNER = Color.valueOf("9E513F");
    private static final Color GOLD = Color.valueOf("EAC67D");
    private static final Color HEALTH_BG = Color.valueOf("222828");
    private static final Color HEALTH = Color.valueOf("B3D48A");

    private record GrassyPatch(int x, int y, int width, Color color) {}
    private final GrassyPatch[] detail = new GrassyPatch[280];

    public BattlefieldArt() {
        Random random = new Random(752);
        Color[] shades = {GRASS_LIGHT, GRASS_DARK, MOSS};
        for (int i = 0; i < detail.length; i++) {
            detail[i] = new GrassyPatch(random.nextInt(960), 65 + random.nextInt(400),
                2 + random.nextInt(10), shades[i % shades.length]);
        }
    }

    public void draw(ShapeRenderer s, float time) {
        s.setColor(GRASS);
        s.rect(0, 0, 960, 540);
        s.setColor(MEADOW_DARK);
        s.ellipse(-55, 98, 205, 153, 24);
        s.ellipse(486, 350, 193, 119, 24);
        s.ellipse(815, 346, 192, 125, 24);
        s.setColor(MEADOW);
        s.ellipse(128, 158, 245, 93, 24);
        s.ellipse(179, 314, 298, 104, 24);
        s.ellipse(565, 202, 289, 117, 24);
        for (GrassyPatch patch : detail) {
            s.setColor(patch.color());
            s.rect(patch.x(), patch.y(), patch.width(), 2);
            if (patch.width() > 7) s.rect(patch.x() + 3, patch.y() + 3, 3, 2);
            if (patch.width() == 10) s.rectLine(patch.x() + 5, patch.y() + 1, patch.x() + 3, patch.y() - 4, 1);
            if (patch.width() == 11) {
                s.setColor(FLOWER);
                s.rect(patch.x() + 3, patch.y() - 2, 2, 2);
            }
        }

        tree(s, 59, 127, 13);
        tree(s, 73, 142, 15);
        tree(s, 38, 151, 11);
        tree(s, 401, 124, 15);
        tree(s, 425, 139, 12);
        tree(s, 385, 146, 12);
        tree(s, 66, 423, 16);
        tree(s, 91, 438, 13);
        tree(s, 43, 449, 12);
        tree(s, 553, 420, 14);
        tree(s, 579, 437, 16);
        tree(s, 611, 449, 11);
        tree(s, 880, 401, 16);
        tree(s, 911, 419, 14);
        tree(s, 926, 394, 12);
        rock(s, 122, 135, 8);
        rock(s, 437, 156, 8);
        rock(s, 132, 444, 10);
        rock(s, 638, 430, 9);
        rock(s, 848, 426, 10);

        lane(s, ROAD_BANK, 24);
        lane(s, ROAD_EDGE, 20);
        lane(s, ROAD, 16);
        cobbles(s, 0, 255, 466, 29);
        cobbles(s, 466, 151, 30, 103);
        cobbles(s, 496, 120, 464, 30);

        torch(s, 28, 244, time);
        torch(s, 28, 296, time);
        torch(s, 453, 293, time);
        torch(s, 510, 159, time);
        torch(s, 896, 111, time);
        torch(s, 896, 161, time);
        drawKeep(s, 927, 126);
    }

    private void lane(ShapeRenderer s, Color color, int half) {
        s.setColor(color);
        s.rect(0, 270 - half, 481 + half, 2 * half);
        s.rect(481 - half, 135 - half, 2 * half, 135);
        s.rect(481, 135 - half, 479, 2 * half);
    }

    private void cobbles(ShapeRenderer s, int x, int y, int width, int height) {
        for (int row = 0; row + 5 < height; row += 9) {
            int offset = 3 + row % 2 * 6;
            for (int col = offset; col + 8 < width; col += 16) {
                s.setColor((row * 3 + col) % 7 < 2 ? COBBLE_DARK : COBBLE);
                s.rect(x + col, y + row + 2, 8 + (row + col) % 4, 4);
            }
        }
    }

    private void tree(ShapeRenderer s, float x, float y, float size) {
        s.setColor(TREE_SHADE);
        s.ellipse(x - size, y + size / 3, 2 * size, size, 12);
        s.setColor(ROAD_EDGE);
        s.rect(x - 2, y - 2, 4, size);
        s.setColor(GRASS_DARK);
        s.circle(x, y - 3, size, 9);
        s.setColor(TREE_GREEN);
        s.circle(x - 2, y - size / 4, size * 0.78f, 9);
        s.setColor(TREE_LIGHT);
        s.circle(x - 4, y - size / 2, size * 0.40f, 8);
    }

    private void rock(ShapeRenderer s, int x, int y, int size) {
        s.setColor(TREE_SHADE);
        s.ellipse(x - size, y - 2, size * 2, size, 12);
        s.setColor(STONE_SHADE);
        s.triangle(x - size, y, x + size, y + 2, x + 4, y - size);
        s.setColor(PEBBLE);
        s.triangle(x - size, y, x + 4, y - size, x - 2, y - 1);
    }

    private void torch(ShapeRenderer s, int x, int y, float time) {
        s.setColor(STONE_SHADE);
        s.rect(x - 3, y + 1, 6, 7);
        s.setColor(BANNER);
        s.circle(x, y, 5, 10);
        s.setColor(GOLD);
        float flicker = MathUtils.sin(time * 8 + x) * 1.5f;
        s.triangle(x - 3, y + 1, x + 3, y + 1, x + 1 + flicker, y - 6);
        s.rect(x + flicker, y - 10 - (time * 7 + x) % 6, 1.4f, 1.4f);
    }

    private void drawKeep(ShapeRenderer s, float x, float y) {
        s.setColor(GATE);
        s.rect(x - 26, y - 13, 53, 44);
        s.setColor(STONE_SHADE);
        s.rect(x - 25, y - 19, 50, 46);
        s.setColor(STONE);
        s.rect(x - 21, y - 22, 42, 45);
        s.setColor(STONE_SHADE);
        for (int row = 0; row < 4; row++) {
            s.rect(x - 21, y - 16 + row * 9, 42, 1);
            s.rect(x - 16 + row % 2 * 5, y - 15 + row * 9, 1, 8);
            s.rect(x + 13 - row % 2 * 5, y - 15 + row * 9, 1, 8);
        }
        s.setColor(STONE_LIGHT);
        s.rect(x - 23, y - 26, 46, 8);
        for (int i = -2; i <= 2; i++) s.rect(x + 9 * i - 3, y - 30, 6, 8);
        s.setColor(GATE);
        s.rect(x - 10, y + 1, 20, 23);
        s.circle(x, y + 1, 10, 16);
        s.setColor(BANNER);
        s.rect(x - 18, y - 10, 6, 15);
        s.rect(x + 12, y - 10, 6, 15);
        s.setColor(GOLD);
        s.rect(x - 18, y - 10, 6, 2);
        s.rect(x + 12, y - 10, 6, 2);
    }

    public static void drawEnemyHealth(ShapeRenderer s, Enemy enemy) {
        if (enemy.isDestroyed()) return;
        float fraction = enemy.getHealthFraction();
        float barX = enemy.getX() - 13;
        float barY = enemy.getY() - enemy.getHeight() / 2 - 8;
        s.setColor(HEALTH_BG);
        s.rect(barX - 1, barY - 1, 28, 5);
        s.setColor(HEALTH);
        s.rect(barX, barY, 26 * fraction, 3);
    }
}
