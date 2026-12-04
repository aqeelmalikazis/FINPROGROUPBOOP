package com.Aqeel.frontend.systems;

import com.badlogic.gdx.math.Rectangle;

import java.util.ArrayList;
import java.util.List;

public final class BattlefieldLayout {
    public static final int WIDTH = 1200;
    public static final int HEIGHT = 680;
    public static final int GATE_Y = 350;
    public static final int KEEP_X = WIDTH - 63;
    public static final int ATTACK_X = KEEP_X - 52;
    public static final int SPAWN_Y = GATE_Y;
    public static final int ROAD_HALF_WIDTH = 29;
    public static final int RIVER_LEFT = 600;
    public static final int RIVER_RIGHT = 708;
    public static final int BRIDGE_Y = GATE_Y;
    public record House(int x, int y) {}
    public static final List<House> HOUSES = List.of(
        new House(112, 230), new House(174, 250), new House(235, 220),
        new House(345, 490), new House(410, 515), new House(468, 475),
        new House(792, 231), new House(858, 253), new House(918, 218)
    );

    private static final List<PathPoint> ROUTE = List.of(new PathPoint(ATTACK_X, GATE_Y, 0));

    private BattlefieldLayout() {}

    public static List<PathPoint> route() {
        return ROUTE;
    }

    public static List<Rectangle> roadSections(int halfWidth) {
        List<Rectangle> sections = new ArrayList<>();
        float x = 0;
        float y = SPAWN_Y;
        for (PathPoint end : ROUTE) {
            sections.add(new Rectangle(Math.min(x, end.getX()) - halfWidth,
                Math.min(y, end.getY()) - halfWidth,
                Math.abs(end.getX() - x) + 2 * halfWidth,
                Math.abs(end.getY() - y) + 2 * halfWidth));
            x = end.getX();
            y = end.getY();
        }
        return sections;
    }

    public static boolean contains(float x, float y) {
        return x >= 0 && y >= 0 && x <= WIDTH && y <= HEIGHT;
    }
}
