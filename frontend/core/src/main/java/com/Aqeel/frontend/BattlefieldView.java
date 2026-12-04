package com.Aqeel.frontend;

import com.Aqeel.frontend.entities.Enemy;
import com.Aqeel.frontend.entities.Tower;
import com.Aqeel.frontend.systems.KeepBattle;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.VertexAttributes.Usage;
import com.badlogic.gdx.graphics.g3d.Environment;
import com.badlogic.gdx.graphics.g3d.Material;
import com.badlogic.gdx.graphics.g3d.Model;
import com.badlogic.gdx.graphics.g3d.ModelBatch;
import com.badlogic.gdx.graphics.g3d.ModelInstance;
import com.badlogic.gdx.graphics.g3d.attributes.ColorAttribute;
import com.badlogic.gdx.graphics.g3d.environment.DirectionalLight;
import com.badlogic.gdx.graphics.g3d.utils.ModelBuilder;

import java.util.IdentityHashMap;
import java.util.Map;

/** Renders the existing lane layout as a raised, top-down 3D battlefield. */
final class BattlefieldView {
    private final ModelBatch batch = new ModelBatch();
    private final Environment light = new Environment();
    private final Model cube = new ModelBuilder().createBox(1, 1, 1,
            new Material(ColorAttribute.createDiffuse(Color.WHITE)), Usage.Position | Usage.Normal);
    private final Map<Color, ModelInstance> pieces = new IdentityHashMap<>();

    private static final Color SOIL = Color.valueOf("182D26");
    private static final Color GRASS = Color.valueOf("375646");
    private static final Color ROAD_EDGE = Color.valueOf("73644D");
    private static final Color ROAD = Color.valueOf("BAA579");
    private static final Color STONE = Color.valueOf("869E99");
    private static final Color STONE_DARK = Color.valueOf("536D69");
    private static final Color TORCH = Color.valueOf("F6DB91");
    private static final Color WOOD = Color.valueOf("795141");
    private static final Color PAD = Color.valueOf("526F5C");
    private static final Color VALID_PAD = Color.valueOf("82A67A");
    private static final Color ARCHER = Color.valueOf("E1B865");
    private static final Color CANNON = Color.valueOf("E39569");
    private static final Color FROST = Color.valueOf("91CCD4");
    private static final Color BASIC = Color.valueOf("D2685D");
    private static final Color FAST = Color.valueOf("E1A16B");
    private static final Color ARMORED = Color.valueOf("A999C1");
    private static final Color HEALTH = Color.valueOf("A7CB78");
    private static final Color HEALTH_BG = Color.valueOf("442939");

    BattlefieldView() {
        light.set(new ColorAttribute(ColorAttribute.AmbientLight, 0.72f, 0.72f, 0.76f, 1));
        light.add(new DirectionalLight().set(0.65f, 0.62f, 0.54f, -0.65f, -1f, -0.5f));
    }

    void render(OrthographicCamera camera, KeepBattle battle, int hoveredPad) {
        batch.begin(camera);
        box(480, 190, -19, 960, 24, 334, SOIL);
        box(480, 190, -5, 960, 8, 334, GRASS);
        for (int i = 1; i < battle.path().size(); i++) {
            PathPoint a = battle.path().get(i - 1);
            PathPoint b = battle.path().get(i);
            routeSegment(a, b, 44, 1, ROAD_EDGE);
            routeSegment(a, b, 34, 2, ROAD);
        }
        drawKeep(battle.path().getLast());

        for (int i = 0; i < battle.pads().size(); i++) {
            PathPoint pad = battle.pads().get(i);
            Tower tower = battle.towerAt(i);
            Color rim = i == hoveredPad && battle.canBuild() ? TORCH : STONE_DARK;
            box(pad.x(), pad.y(), 2, 45, 7, 45, rim);
            box(pad.x(), pad.y(), 7, 34, 3, 34, battle.canBuild() ? VALID_PAD : PAD);
            if (tower != null) drawTower(tower);
        }

        for (Enemy enemy : battle.enemies()) {
            drawEnemy(enemy);
        }
        batch.end();
    }

    private void routeSegment(PathPoint a, PathPoint b, float width, float lift, Color color) {
        box((a.x() + b.x()) / 2, (a.y() + b.y()) / 2, lift,
                Math.abs(a.x() - b.x()) + width, 2, Math.abs(a.y() - b.y()) + width, color);
    }

    private void drawKeep(PathPoint point) {
        float x = point.x();
        float y = point.y();
        box(x, y, 18, 58, 38, 60, STONE);
        box(x, y, 41, 33, 14, 39, STONE_DARK);
        for (int side : new int[] {-1, 1}) {
            float cornerX = x + side * 23;
            box(cornerX, y - 25, 27, 17, 54, 17, STONE);
            box(cornerX, y + 25, 27, 17, 54, 17, STONE);
            box(cornerX, y - 25, 56, 15, 5, 15, TORCH);
            box(cornerX, y + 25, 56, 15, 5, 15, TORCH);
        }
        box(x - 30, y, 11, 3, 22, 19, WOOD);
    }

    private void drawTower(Tower tower) {
        PathPoint point = tower.position();
        float x = point.x();
        float y = point.y();
        float top = 29 + 6 * (tower.level() - 1);
        Color accent = switch (tower.type()) {
            case ARCHER -> ARCHER;
            case CANNON -> CANNON;
            case FROST -> FROST;
        };
        box(x, y, (top + 8) / 2, 23, top - 8, 23, STONE);
        box(x, y, top, 32, 8, 32, accent);
        box(x, y, top + 6, 12, 7, 12, tower.isFiring() ? TORCH : STONE_DARK);
        if (tower.isFiring()) {
            box(tower.impactX(), tower.impactY(), 24, 10, 10, 10, accent);
        }
    }

    private void drawEnemy(Enemy enemy) {
        Color color = switch (enemy.type()) {
            case BASIC -> BASIC;
            case FAST -> FAST;
            case ARMORED -> ARMORED;
        };
        float size = switch (enemy.type()) {
            case BASIC -> 17;
            case FAST -> 13;
            case ARMORED -> 22;
        };
        float x = enemy.x();
        float y = enemy.y();
        box(x, y, size / 2 + 3, size, size, size, color);
        box(x, y, size + 7, size * 0.55f, 8, size * 0.55f, color);
        if (enemy.healthFraction() < 1) {
            float barWidth = 21 * enemy.healthFraction();
            box(x, y, size + 16, 21, 3, 4, HEALTH_BG);
            box(x + (barWidth - 21) / 2, y, size + 18, barWidth, 2, 4, HEALTH);
        }
    }

    private void box(float x, float y, float lift, float width, float height, float depth, Color color) {
        ModelInstance piece = pieces.computeIfAbsent(color, tint -> {
            ModelInstance modelInstance = new ModelInstance(cube);
            ColorAttribute diffuse = (ColorAttribute) modelInstance.materials.first().get(ColorAttribute.Diffuse);
            diffuse.color.set(tint);
            return modelInstance;
        });
        piece.transform.setToTranslation(x, lift, -y).scale(width, height, depth);
        batch.render(piece, light);
    }

    void dispose() {
        batch.dispose();
        cube.dispose();
    }
}
