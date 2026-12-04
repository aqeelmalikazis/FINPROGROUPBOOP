package com.Aqeel.frontend.view;

import com.Aqeel.frontend.entities.projectiles.Projectile;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;

import java.util.ArrayDeque;

/** Short-lived world-space particles driven by resolved projectile hits. */
public final class CombatEffects {
    private enum ImpactType {
        ARROW(0.24f, 16),
        CANNON(0.48f, 62),
        FROST(0.39f, 26);

        final float duration;
        final float radius;

        ImpactType(float duration, float radius) {
            this.duration = duration;
            this.radius = radius;
        }
    }

    private record Impact(float x, float y, float start, ImpactType type) {}

    private static final int MAX_IMPACTS = 96;
    private final ArrayDeque<Impact> impacts = new ArrayDeque<>();
    private float elapsed;

    public void hit(float x, float y, Projectile projectile) {
        ImpactType type = ImpactType.ARROW;
        if (projectile.getSplashRadius() > 0) type = ImpactType.CANNON;
        else if (projectile.getSlowDuration() > 0) type = ImpactType.FROST;
        if (impacts.size() == MAX_IMPACTS) impacts.removeFirst();
        impacts.addLast(new Impact(x, y, elapsed, type));
    }

    public void update(float delta) {
        if (impacts.isEmpty()) {
            elapsed = 0;
            return;
        }
        elapsed += delta;
        impacts.removeIf(impact -> elapsed - impact.start() >= impact.type().duration);
    }

    public void draw(ShapeRenderer s) {
        for (Impact impact : impacts) {
            float progress = (elapsed - impact.start()) / impact.type().duration;
            float radius = 3 + impact.type().radius * (1 - (1 - progress) * (1 - progress));
            float alpha = 1 - progress;
            float red = 1, green = 0.82f, blue = 0.41f;
            if (impact.type() == ImpactType.FROST) {
                red = 0.48f;
                green = 0.87f;
                blue = 1;
            } else if (impact.type() == ImpactType.CANNON) {
                green = 0.51f;
                blue = 0.23f;
            }
            if (impact.type() != ImpactType.ARROW) {
                s.setColor(red, green, blue, alpha * 0.16f);
                s.circle(impact.x(), impact.y(), radius, 28);
                s.setColor(red, green, blue, alpha * 0.75f);
                float inner = Math.max(1, radius - 2.2f);
                for (int segment = 0; segment < 12; segment++) {
                    float a = segment * 30f + progress * 15;
                    float b = a + 17;
                    float x1 = MathUtils.cosDeg(a), y1 = MathUtils.sinDeg(a);
                    float x2 = MathUtils.cosDeg(b), y2 = MathUtils.sinDeg(b);
                    s.triangle(impact.x() + x1 * inner, impact.y() + y1 * inner,
                        impact.x() + x1 * radius, impact.y() + y1 * radius,
                        impact.x() + x2 * radius, impact.y() + y2 * radius);
                }
            }
            s.setColor(red, green, blue, alpha);
            int count = impact.type() == ImpactType.CANNON ? 11 : 6;
            for (int i = 0; i < count; i++) {
                float angle = i * (360f / count) + impact.x();
                float distance = radius * (0.55f + (i % 3) * 0.18f);
                float dx = MathUtils.cosDeg(angle), dy = MathUtils.sinDeg(angle);
                float x = impact.x() + dx * distance;
                float y = impact.y() + dy * distance;
                s.rectLine(x, y, x + dx * (2 + alpha * 4), y + dy * (2 + alpha * 4), 1 + alpha * 2);
            }
            if (progress < 0.30f) {
                s.setColor(1, 0.95f, 0.8f, 0.75f * (1 - progress / 0.30f));
                s.circle(impact.x(), impact.y(), 3 + 5 * alpha, 12);
            }
        }
    }
}
