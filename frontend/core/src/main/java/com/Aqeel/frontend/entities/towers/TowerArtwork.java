package com.Aqeel.frontend.entities.towers;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;

/** Tower silhouettes for the game's overhead camera, drawn in its y-down world coordinates. */
public final class TowerArtwork {
    private static final Color SHADOW = Color.valueOf("151821");
    private static final Color FOUNDATION = Color.valueOf("39352D");
    private static final Color STONE_SHADE = Color.valueOf("595549");
    private static final Color STONE = Color.valueOf("948A74");
    private static final Color STONE_LIGHT = Color.valueOf("D0C5A6");
    private static final Color BANNER = Color.valueOf("9B4034");
    private static final Color GOLD = Color.valueOf("EBC879");
    private static final Color BRONZE = Color.valueOf("AF7445");
    private static final Color BRONZE_LIGHT = Color.valueOf("E5A94F");
    private static final Color ICE_SHADOW = Color.valueOf("2481A1");
    private static final Color ICE = Color.valueOf("69D9F1");
    private static final Color ICE_LIGHT = Color.valueOf("D2F7FF");
    private static final float EXTRA_HEIGHT = 7f;
    private static final float RESTING_ANGLE = -35f;

    private TowerArtwork() {}

    public static void drawPreview(ShapeRenderer shapes, BasicTower.Type type, float x, float y) {
        draw(shapes, type, x, y, RESTING_ANGLE, 0);
    }

    public static void drawPlacementPreview(ShapeRenderer shapes, BasicTower.Type type, float x, float y) {
        draw(shapes, type, x, y, RESTING_ANGLE);
    }

    static void draw(ShapeRenderer shapes, BasicTower.Type type, float x, float y, float angle) {
        draw(shapes, type, x, y, angle, EXTRA_HEIGHT);
    }

    private static void draw(ShapeRenderer shapes, BasicTower.Type type, float x, float y,
                             float angle, float extraHeight) {
        shapes.setColor(SHADOW);
        shapes.ellipse(x - 18, y + 7, 36, 11, 24);
        switch (type) {
            case ARCHER -> drawArcher(shapes, x, y, extraHeight);
            case CANNON -> drawCannon(shapes, x, y, angle, extraHeight);
            case FROST -> drawFrost(shapes, x, y, extraHeight);
        }
    }

    private static void drawArcher(ShapeRenderer s, float x, float y, float extraHeight) {
        s.setColor(FOUNDATION);
        s.rect(x - 15, y - 12 - extraHeight, 30, 28 + extraHeight);
        s.setColor(STONE);
        s.rect(x - 12, y - 12 - extraHeight, 24, 25 + extraHeight);
        s.setColor(STONE_SHADE);
        s.rect(x + 5, y - 10 - extraHeight, 7, 23 + extraHeight);
        s.rect(x - 12, y + 5, 24, 2);
        s.setColor(SHADOW);
        s.rect(x - 3, y + 5, 6, 8);
        s.setColor(BANNER);
        s.rect(x - 9, y - 7, 7, 10);
        s.triangle(x - 9, y + 3, x - 2, y + 3, x - 5.5f, y + 7);
        s.setColor(GOLD);
        s.rect(x - 9, y - 6, 7, 2);

        float top = y - extraHeight;
        s.setColor(STONE_SHADE);
        s.rect(x - 16, top - 19, 32, 11);
        s.setColor(STONE_LIGHT);
        s.rect(x - 16, top - 16, 32, 4);
        s.rect(x - 16, top - 22, 7, 8);
        s.rect(x - 3.5f, top - 22, 7, 8);
        s.rect(x + 9, top - 22, 7, 8);
    }

    private static void drawCannon(ShapeRenderer s, float x, float y, float angle, float extraHeight) {
        s.setColor(FOUNDATION);
        s.ellipse(x - 17, y - 9, 34, 25, 24);
        s.setColor(STONE_SHADE);
        s.rect(x - 17, y - 3 - extraHeight, 34, extraHeight);
        y -= extraHeight;
        s.ellipse(x - 17, y - 14, 34, 22, 24);
        s.setColor(BRONZE);
        s.ellipse(x - 13, y - 13, 26, 16, 24);
        s.setColor(BRONZE_LIGHT);
        s.ellipse(x - 10, y - 11, 20, 12, 24);

        float dy = MathUtils.sinDeg(angle);
        float dx = MathUtils.cosDeg(angle);
        float pivotY = y - 6;
        float muzzleX = x + 17 * dx;
        float muzzleY = pivotY + 17 * dy;
        s.setColor(SHADOW);
        s.rectLine(x - 4 * dx, pivotY - 4 * dy, muzzleX, muzzleY, 10);
        s.setColor(STONE_LIGHT);
        s.rectLine(x, pivotY, muzzleX, muzzleY, 6);
        s.setColor(BRONZE_LIGHT);
        s.circle(muzzleX, muzzleY, 4.5f, 12);
        s.setColor(SHADOW);
        s.circle(muzzleX, muzzleY, 2.5f, 12);
    }

    private static void drawFrost(ShapeRenderer s, float x, float y, float extraHeight) {
        s.setColor(FOUNDATION);
        s.ellipse(x - 16, y - 5, 32, 21, 24);
        s.setColor(STONE);
        s.rect(x - 15, y - extraHeight, 30, extraHeight);
        y -= extraHeight;
        s.ellipse(x - 15, y - 10, 30, 20, 24);
        s.setColor(ICE_SHADOW);
        s.ellipse(x - 11, y - 7, 22, 13, 20);
        s.triangle(x - 13, y, x - 7, y + 5, x - 9, y - 14);
        s.triangle(x + 6, y + 5, x + 13, y, x + 11, y - 12);

        s.setColor(ICE);
        s.triangle(x - 8, y - 3, x, y - 25, x + 8, y - 3);
        s.triangle(x - 8, y - 3, x + 8, y - 3, x, y + 5);
        s.setColor(ICE_SHADOW);
        s.triangle(x, y - 25, x + 8, y - 3, x, y + 5);
        s.setColor(ICE_LIGHT);
        s.triangle(x, y - 25, x - 6, y - 4, x, y - 1);
    }
}
