package com.Aqeel.frontend.systems;

import com.badlogic.gdx.math.Rectangle;

import java.util.ArrayList;
import java.util.List;

public final class BattlefieldLayout {
    public static final int WIDTH = 1320;
    public static final int HEIGHT = 760;
    public static final int GATE_Y = 380;
    public static final int KEEP_X = WIDTH - 63;
    public static final int ATTACK_X = KEEP_X - 52;
    public static final int ROAD_HALF_WIDTH = 29;
    public static final int RIVER_LEFT = 624;
    public static final int RIVER_RIGHT = 732;
    private static final int JUNCTION_X = ATTACK_X - 125;
    public record House(int x, int y) {}
    public static final List<House> HOUSES = List.of(
        new House(112, 322), new House(174, 342), new House(235, 312),
        new House(345, 487), new House(410, 505), new House(468, 465),
        new House(792, 337), new House(858, 363), new House(918, 318),
        new House(172, 647), new House(246, 660), new House(1020, 646)
    );

    public enum Lane {
        NORTH(205, 90),
        SOUTH(563, 270);

        private final int spawnY;
        private final List<PathPoint> waypoints;

        Lane(int spawnY, int turn) {
            this.spawnY = spawnY;
            waypoints = List.of(new PathPoint(JUNCTION_X, spawnY, turn),
                new PathPoint(JUNCTION_X, GATE_Y, 0),
                new PathPoint(ATTACK_X, GATE_Y, 0));
        }

        public int spawnY() { return spawnY; }
        public List<PathPoint> waypoints() { return waypoints; }
    }

    private BattlefieldLayout() {}

    public static List<Rectangle> roadSections(int halfWidth) {
        List<Rectangle> sections = new ArrayList<>();
        for (Lane lane : Lane.values()) {
            float x = 0;
            float y = lane.spawnY();
            for (PathPoint end : lane.waypoints()) {
                Rectangle section = new Rectangle(Math.min(x, end.getX()) - halfWidth,
                    Math.min(y, end.getY()) - halfWidth,
                    Math.abs(end.getX() - x) + 2 * halfWidth,
                    Math.abs(end.getY() - y) + 2 * halfWidth);
                if (!sections.contains(section)) sections.add(section);
                x = end.getX();
                y = end.getY();
            }
        }
        return sections;
    }

    public static boolean contains(float x, float y) {
        return x >= 0 && y >= 0 && x <= WIDTH && y <= HEIGHT;
    }
}
