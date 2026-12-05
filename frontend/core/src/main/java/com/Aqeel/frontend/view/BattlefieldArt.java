package com.Aqeel.frontend.view;

import com.Aqeel.frontend.entities.enemy.Enemy;
import com.Aqeel.frontend.systems.BattlefieldLayout;
import com.Aqeel.frontend.systems.Siege;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;

import java.util.List;

import java.util.Random;

/** Renders the fixed lane and its scenery in the same coordinates as the collision map. */
public final class BattlefieldArt {
    private static final Color GRASS = Color.valueOf("333D2B");
    private static final Color GRASS_LIGHT = Color.valueOf("4B5034");
    private static final Color GRASS_DARK = Color.valueOf("283427");
    private static final Color MOSS = Color.valueOf("60744D");
    private static final Color MEADOW = Color.valueOf("45472E");
    private static final Color MEADOW_DARK = Color.valueOf("292F23");
    private static final Color PEBBLE = Color.valueOf("707968");
    private static final Color FLOWER = Color.valueOf("D2AC68");
    private static final Color TREE_SHADE = Color.valueOf("203328");
    private static final Color TREE_GREEN = Color.valueOf("486547");
    private static final Color TREE_LIGHT = Color.valueOf("698253");
    private static final Color ROAD_BANK = Color.valueOf("302D24");
    private static final Color ROAD_EDGE = Color.valueOf("78684B");
    private static final Color ROAD = Color.valueOf("8C795D");
    private static final Color COBBLE = Color.valueOf("A99877");
    private static final Color COBBLE_DARK = Color.valueOf("76664D");
    private static final Color STONE_SHADE = Color.valueOf("4D565E");
    private static final Color STONE = Color.valueOf("858171");
    private static final Color STONE_LIGHT = Color.valueOf("CAC0A1");
    private static final Color GATE = Color.valueOf("292C29");
    private static final Color BANNER = Color.valueOf("A44834");
    private static final Color ROOF = Color.valueOf("70392D");
    private static final Color ROOF_EDGE = Color.valueOf("A85A3E");
    private static final Color TIMBER = Color.valueOf("4B3327");
    private static final Color PLASTER = Color.valueOf("BFA77C");
    private static final Color GOLD = Color.valueOf("EAC67D");
    private static final Color HEALTH_BG = Color.valueOf("222828");
    private static final Color HEALTH = Color.valueOf("B3D48A");

    private static final Color RIVER_BANK = Color.valueOf("586650");
    private static final Color SHALLOWS = Color.valueOf("487E76");
    private static final Color WATER = Color.valueOf("224553");
    private static final Color RIPPLE = Color.valueOf("709F9E");
    private static final Color BRIDGE_EDGE = Color.valueOf("4E3828");
    private static final Color PLANK = Color.valueOf("A2794E");
    private static final Color PLANK_LIGHT = Color.valueOf("BB9464");

    private final List<Rectangle> roadBank = BattlefieldLayout.roadSections(BattlefieldLayout.ROAD_HALF_WIDTH);
    private final List<Rectangle> roadEdge = BattlefieldLayout.roadSections(BattlefieldLayout.ROAD_HALF_WIDTH - 5);
    private final List<Rectangle> road = BattlefieldLayout.roadSections(BattlefieldLayout.ROAD_HALF_WIDTH - 10);

    private record GrassyPatch(int x, int y, int width, Color color) {}
    private final GrassyPatch[] detail = new GrassyPatch[620];

    public BattlefieldArt() {
        Random random = new Random(752);
        Color[] shades = {GRASS_LIGHT, GRASS_DARK, MOSS};
        for (int i = 0; i < detail.length; i++) {
            detail[i] = new GrassyPatch(random.nextInt(BattlefieldLayout.WIDTH), GameHud.HEADER_HEIGHT
                + random.nextInt(GameHud.FOOTER_Y - GameHud.HEADER_HEIGHT),
                2 + random.nextInt(10), shades[i % shades.length]);
        }
    }

    public void draw(ShapeRenderer s, float time, Siege siege) {
        s.setColor(GRASS);
        s.rect(0, 0, BattlefieldLayout.WIDTH, BattlefieldLayout.HEIGHT);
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

        drawRiver(s, time);
        pine(s, 164, 121, 27);
        pine(s, 189, 107, 33);
        pine(s, 207, 128, 22);
        pine(s, 315, 552, 31);
        pine(s, 337, 573, 25);
        pine(s, 293, 575, 22);
        pine(s, 781, 130, 31);
        pine(s, 804, 151, 21);
        pine(s, 761, 155, 22);
        banner(s, 49, 352, time);
        banner(s, 908, 264, time);
        tree(s, 59, 127, 13);
        tree(s, 73, 142, 15);
        tree(s, 38, 151, 11);
        tree(s, 425, 118, 15);
        tree(s, 447, 130, 12);
        tree(s, 406, 137, 12);
        tree(s, 66, 502, 16);
        tree(s, 91, 520, 13);
        tree(s, 43, 531, 12);
        tree(s, 534, 513, 14);
        tree(s, 557, 534, 16);
        tree(s, 521, 548, 11);
        tree(s, 1007, 453, 16);
        tree(s, 1035, 475, 14);
        tree(s, 1056, 445, 12);
        tree(s, 1095, 527, 17);
        tree(s, 1124, 545, 13);
        tree(s, 1146, 520, 16);
        rock(s, 122, 135, 8);
        rock(s, 132, 510, 10);
        rock(s, 555, 479, 9);
        rock(s, 976, 477, 10);

        lane(s, ROAD_BANK, roadBank);
        lane(s, ROAD_EDGE, roadEdge);
        lane(s, ROAD, road);
        for (Rectangle segment : road) {
            cobbles(s, (int) segment.x, (int) segment.y, (int) segment.width, (int) segment.height);
        }
        for (BattlefieldLayout.Lane lane : BattlefieldLayout.Lane.values()) {
            int crossingY = lane.spawnY();
            drawBridge(s, crossingY);
            torch(s, 28, crossingY - 35, time);
            torch(s, 28, crossingY + 35, time);
            torch(s, BattlefieldLayout.RIVER_LEFT - 26, crossingY - 37, time);
            torch(s, BattlefieldLayout.RIVER_RIGHT + 26, crossingY + 37, time);
        }
        for (BattlefieldLayout.House house : BattlefieldLayout.HOUSES) cottage(s, house.x(), house.y());
        if (siege.wave() > 0) drawFleeingVillagers(s, siege.waveAge());

        torch(s, BattlefieldLayout.WIDTH - 64, BattlefieldLayout.GATE_Y - 34, time);
        torch(s, BattlefieldLayout.WIDTH - 64, BattlefieldLayout.GATE_Y + 34, time);
        drawKeep(s, BattlefieldLayout.KEEP_X, BattlefieldLayout.GATE_Y, time);
        float barX = BattlefieldLayout.KEEP_X - 40;
        float barY = BattlefieldLayout.GATE_Y - 107;
        s.setColor(HEALTH_BG);
        s.rect(barX - 2, barY - 2, 84, 10);
        s.setColor(siege.health() > 30 ? HEALTH : ROOF_EDGE);
        s.rect(barX, barY, 80f * siege.health() / Siege.MAX_HEALTH, 6);
    }

    private void lane(ShapeRenderer s, Color color, List<Rectangle> sections) {
        s.setColor(color);
        for (Rectangle segment : sections) {
            s.rect(segment.x, segment.y, segment.width, segment.height);
        }
    }

    private void drawRiver(ShapeRenderer s, float time) {
        int left = BattlefieldLayout.RIVER_LEFT;
        int right = BattlefieldLayout.RIVER_RIGHT;
        int width = right - left;
        int top = GameHud.HEADER_HEIGHT;
        int height = GameHud.FOOTER_Y - top;
        s.setColor(RIVER_BANK);
        s.rect(left - 14, top, width + 28, height);
        s.setColor(SHALLOWS);
        s.rect(left, top, width, height);
        s.setColor(WATER);
        s.rect(left + 7, top, width - 14, height);

        s.setColor(RIPPLE);
        for (int i = 0; i < 34; i++) {
            float y = top + (i * 43 + time * (9 + i % 5)) % height;
            float x = left + 10 + (i * 17) % (width - 34) + 4 * MathUtils.sin(time + i);
            s.rect(x, y, 6 + i % 9, 1);
            s.rect(x + 4, y + 2, 3, 1);
        }
        for (int y = top + 19; y < GameHud.FOOTER_Y; y += 37) {
            int bank = y % 2 == 0 ? left - 6 : right + 6;
            if (y % 3 == 0) rock(s, bank, y, 4);
            s.setColor(MOSS);
            s.rectLine(bank - 4, y + 2, bank - 6, y - 5, 2);
            s.rectLine(bank, y + 2, bank + 2, y - 7, 2);
        }
    }

    private void drawBridge(ShapeRenderer s, int crossingY) {
        int left = BattlefieldLayout.RIVER_LEFT - 14;
        int right = BattlefieldLayout.RIVER_RIGHT + 14;
        int y = crossingY - BattlefieldLayout.ROAD_HALF_WIDTH;
        int height = 2 * BattlefieldLayout.ROAD_HALF_WIDTH;
        s.setColor(BRIDGE_EDGE);
        s.rect(left, y, right - left, height);
        for (int x = left + 2; x < right - 8; x += 9) {
            s.setColor(PLANK);
            s.rect(x, y + 5, 8, height - 10);
            s.setColor(PLANK_LIGHT);
            s.rect(x, y + 5, 1, height - 10);
        }
        s.setColor(PLANK_LIGHT);
        s.rect(left, y + 2, right - left, 3);
        s.rect(left, y + height - 5, right - left, 3);
        for (int x = left + 3; x < right - 4; x += 21) {
            s.setColor(BRIDGE_EDGE);
            s.rect(x, y - 3, 5, 10);
            s.rect(x, y + height - 7, 5, 10);
        }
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

    private void pine(ShapeRenderer s, float x, float y, float size) {
        s.setColor(TREE_SHADE);
        s.ellipse(x - size * 0.5f, y - 1, size * 1.3f, size * 0.34f, 16);
        s.setColor(TIMBER);
        s.rect(x - 2, y - 11, 4, 13);
        for (int tier = 0; tier < 3; tier++) {
            float width = size * (0.56f - tier * 0.11f);
            float base = y - 4 - tier * size * 0.24f;
            s.setColor(TREE_SHADE);
            s.triangle(x - width, base, x + width, base, x, base - size * 0.78f);
            s.setColor(TREE_GREEN);
            s.triangle(x - width, base, x + width * 0.18f, base - 3, x, base - size * 0.78f);
        }
    }

    private void drawFleeingVillagers(ShapeRenderer s, float time) {
        int houseIndex = 0;
        for (BattlefieldLayout.House house : BattlefieldLayout.HOUSES) {
            for (int resident = 0; resident < 2; resident++) {
                float seconds = time - houseIndex * 0.32f - resident * 0.5f;
                float safeY = house.y() > BattlefieldLayout.Lane.SOUTH.spawnY()
                    ? GameHud.FOOTER_Y : BattlefieldLayout.GATE_Y;
                float progress = seconds * 85 / Math.max(40, Math.abs(safeY - house.y()));
                if (progress < 0 || progress >= 1) continue;
                float x = house.x() + resident * 9 + 38 * MathUtils.sin(progress * MathUtils.PI);
                float y = MathUtils.lerp(house.y() + 4, safeY, progress);
                float step = MathUtils.sin(seconds * 22) * 3;
                float bob = Math.abs(step) * 0.55f;
                s.setColor(TREE_SHADE);
                s.ellipse(x - 7, y + 3, 14, 6, 10);
                s.setColor(TIMBER);
                s.rect(x - 4, y + step, 3, 7);
                s.rect(x + 1, y - step, 3, 7);
                s.setColor(resident == 0 ? ROOF_EDGE : TREE_LIGHT);
                s.triangle(x - 6, y + 2 - bob, x + 6, y + 2 - bob, x, y - 10 - bob);
                s.setColor(PLASTER);
                s.circle(x, y - 10 - bob, 3.5f, 10);
            }
            houseIndex++;
        }
    }

    private void cottage(ShapeRenderer s, float x, float y) {
        s.setColor(TREE_SHADE);
        s.ellipse(x - 20, y - 3, 49, 13, 18);
        s.setColor(TIMBER);
        s.rect(x - 17, y - 24, 34, 27);
        s.setColor(PLASTER);
        s.rect(x - 14, y - 21, 28, 21);
        s.setColor(TIMBER);
        s.rect(x - 4, y - 12, 9, 12);
        s.rectLine(x - 14, y, x - 6, y - 20, 2);
        s.rectLine(x + 14, y, x + 6, y - 20, 2);
        s.setColor(ROOF);
        s.triangle(x - 22, y - 19, x + 22, y - 19, x, y - 41);
        s.setColor(ROOF_EDGE);
        s.triangle(x - 22, y - 19, x + 3, y - 22, x, y - 41);
        s.setColor(STONE_SHADE);
        s.rect(x + 9, y - 38, 6, 13);
        s.setColor(GOLD);
        s.rect(x - 12, y - 14, 4, 5);
        s.rect(x + 8, y - 14, 4, 5);
    }

    private void banner(ShapeRenderer s, float x, float y, float time) {
        float sway = MathUtils.sin(time * 2 + x) * 3;
        s.setColor(TIMBER);
        s.rect(x - 1, y - 30, 3, 32);
        s.setColor(BANNER);
        s.triangle(x, y - 29, x + 26 + sway, y - 25, x, y - 16);
        s.setColor(GOLD);
        s.rectLine(x, y - 29, x + 23 + sway, y - 25, 1);
        s.circle(x, y - 31, 2, 8);
    }

    private void drawKeep(ShapeRenderer s, float x, float y, float time) {
        s.setColor(TREE_SHADE);
        s.ellipse(x - 59, y - 7, 119, 48, 24);
        battlements(s, x - 36, y - 64, 72, 80);
        s.setColor(GATE);
        s.circle(x, y - 6, 16, 20);
        s.rect(x - 16, y - 6, 32, 24);
        s.setColor(TIMBER);
        for (int slat = -12; slat <= 12; slat += 6) s.rect(x + slat, y - 12, 2, 14);
        s.rect(x - 15, y - 9, 30, 2);
        battlements(s, x - 49, y - 45, 28, 72);
        battlements(s, x + 21, y - 45, 28, 72);
        for (int side = -1; side <= 1; side += 2) {
            float flag = x + side * 35;
            s.setColor(BANNER);
            s.rect(flag - 5, y - 20, 10, 24);
            s.triangle(flag - 5, y + 4, flag + 5, y + 4, flag, y + 10);
            s.setColor(GOLD);
            s.rect(flag - 5, y - 20, 10, 2);
            s.circle(flag, y - 10, 2, 8);
        }
        banner(s, x - 18, y - 62, time);
    }

    private void battlements(ShapeRenderer s, float x, float y, int width, int height) {
        s.setColor(STONE_SHADE);
        s.rect(x, y, width, height);
        s.setColor(STONE);
        s.rect(x + 2, y + 3, width - 8, height - 6);
        s.setColor(STONE_SHADE);
        for (int row = 0; row < height - 10; row += 9) {
            s.rect(x + 2, y + 8 + row, width - 5, 1);
            for (int joint = 5 + row % 2 * 6; joint < width - 7; joint += 13) {
                s.rect(x + joint, y + 8 + row, 1, 8);
            }
        }
        s.setColor(STONE_LIGHT);
        s.rect(x - 2, y, width + 4, 5);
        for (int tooth = 0; tooth < width; tooth += 10) s.rect(x + tooth, y - 6, 7, 8);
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
