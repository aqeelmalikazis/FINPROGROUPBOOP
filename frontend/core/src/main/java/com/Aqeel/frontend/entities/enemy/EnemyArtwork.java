package com.Aqeel.frontend.entities.enemy;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

/** Pixel-style silhouettes for each enemy, sharing the same animation and ground anchor. */

/**Paksi here, ok first of all "Pixel-style"??? we said PIXEL ART not PIXEL-LIKE ART
 * THERE'S A CLEAR DIFFERENCE and once i'm done with the assets it's gonna look clear
 * why there we specified that it was pixel art and not fuckin "Pixel-style"
 */
final class EnemyArtwork {
    private static final Color INK = Color.valueOf("27252F");
    private static final Color SHADOW = Color.valueOf("514236");
    private static final Color STEEL = Color.valueOf("A9AAB2");
    private static final Color STEEL_LIGHT = Color.valueOf("DADCD5");
    private static final Color RUST = Color.valueOf("AB5543");
    private static final Color RUST_LIGHT = Color.valueOf("E18B60");
    private static final Color AMBER = Color.valueOf("D5A24D");
    private static final Color PLUM = Color.valueOf("6A5F86");
    private static final Color SKIN = Color.valueOf("D5AA7D");
    private static final Color FROST = Color.valueOf("96DEF8");

    private EnemyArtwork() {}

    static void draw(ShapeRenderer s, Enemy.Type type, float x, float y, float size,
                     float step, boolean frosted, boolean hit) {
        float u = size / 32f;
        float bob = Math.abs(step) * 0.5f;
        s.setColor(frosted ? FROST : SHADOW);
        s.ellipse(x - 11 * u, y + 8 * u, 22 * u, 8 * u, 14);
        s.setColor(INK);
        s.rect(x - 7 * u, y + (7 + step) * u, 5 * u, 6 * u);
        s.rect(x + 2 * u, y + (7 - step) * u, 5 * u, 6 * u);
        float bodyY = y - bob * u;

        switch (type) {
            case GRUNT -> grunt(s, x, bodyY, u, hit);
            case RUNNER -> runner(s, x, bodyY, u, hit);
            case ARMORED -> armored(s, x, bodyY, u, hit);
        }
    }

    private static void grunt(ShapeRenderer s, float x, float y, float u, boolean hit) {
        s.setColor(INK);
        s.rect(x - 9 * u, y - 3 * u, 18 * u, 13 * u);
        s.setColor(hit ? Color.WHITE : RUST);
        s.rect(x - 7 * u, y - 3 * u, 14 * u, 10 * u);
        s.setColor(RUST_LIGHT);
        s.rect(x - 7 * u, y - 2 * u, 12 * u, 2 * u);
        s.setColor(STEEL_LIGHT);
        s.rect(x + 8 * u, y - 7 * u, 2 * u, 13 * u);
        s.rect(x + 6 * u, y + 3 * u, 6 * u, 2 * u);
        helmet(s, x, y, u, 5);
    }

    private static void runner(ShapeRenderer s, float x, float y, float u, boolean hit) {
        s.setColor(INK);
        s.rect(x - 7 * u, y - 4 * u, 14 * u, 13 * u);
        s.setColor(hit ? Color.WHITE : AMBER);
        s.triangle(x - 5 * u, y - 4 * u, x + 4 * u, y + 8 * u, x - 14 * u, y + 4 * u);
        s.rect(x - 5 * u, y - 4 * u, 10 * u, 7 * u);
        s.triangle(x - 7 * u, y - 6 * u, x, y - 16 * u, x + 7 * u, y - 6 * u);
        s.setColor(INK);
        s.rect(x - 5 * u, y - 8 * u, 10 * u, 4 * u);
        s.setColor(SKIN);
        s.rect(x + 1 * u, y - 7 * u, 4 * u, 2 * u);
        s.setColor(STEEL_LIGHT);
        s.rect(x + 6 * u, y + 1 * u, 6 * u, 2 * u);
    }

    private static void armored(ShapeRenderer s, float x, float y, float u, boolean hit) {
        s.setColor(INK);
        s.rect(x - 11 * u, y - 5 * u, 22 * u, 15 * u);
        s.setColor(hit ? Color.WHITE : STEEL);
        s.rect(x - 9 * u, y - 5 * u, 18 * u, 9 * u);
        s.rect(x - 11 * u, y - 5 * u, 5 * u, 5 * u);
        s.setColor(PLUM);
        s.rect(x - 7 * u, y + 4 * u, 14 * u, 5 * u);
        helmet(s, x, y, u, 6);
        s.setColor(STEEL_LIGHT);
        s.triangle(x + 5 * u, y - 3 * u, x + 13 * u, y - 3 * u, x + 9 * u, y + 11 * u);
        s.setColor(PLUM);
        s.triangle(x + 7 * u, y - 1 * u, x + 11 * u, y - 1 * u, x + 9 * u, y + 7 * u);
    }

    private static void helmet(ShapeRenderer s, float x, float y, float u, int half) {
        s.setColor(STEEL);
        s.rect(x - half * u, y - 12 * u, 2 * half * u, 8 * u);
        s.setColor(STEEL_LIGHT);
        s.rect(x - (half - 1) * u, y - 12 * u, 2 * (half - 1) * u, 2 * u);
        s.setColor(INK);
        s.rect(x - (half - 1) * u, y - 8 * u, 2 * (half - 1) * u, 2 * u);
    }
}
