package com.Aqeel.frontend.view;

import com.Aqeel.frontend.entities.projectiles.Projectile;
import com.Aqeel.frontend.systems.AudioManager;
import com.Aqeel.frontend.systems.GameFacade;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.Color;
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
    private record Celebration(float x, float y, float start, boolean construction, int amount) {}
    private final ArrayDeque<Celebration> celebrations = new ArrayDeque<>();

    public void towerBuilt(float x, float y, int cost) { celebrate(x, y, true, cost); }
    public void enemyDefeated(float x, float y, int reward) {
        switch(GameFacade.random.nextInt(10) + 1){
            case 1:
            case 2:
            case 3:
            case 4:
            case 5:
            case 6:
            case 7:
            case 8:
            case 9:
                AudioManager.getInstance().playSound("Enemy_Die");
                break;
            default:
                AudioManager.getInstance().playSound("Enemy_Die_Rare");
        }
        celebrate(x, y, false, reward);
    }

    private void celebrate(float x, float y, boolean construction, int amount) {
        if (celebrations.size() == MAX_IMPACTS) celebrations.removeFirst();
        celebrations.addLast(new Celebration(x, y, elapsed, construction, amount));
    }

    public void hit(float x, float y, Projectile projectile) {
        ImpactType type = ImpactType.ARROW;
        if (projectile.getSplashRadius() > 0) type = ImpactType.CANNON;
        else if (projectile.getSlowDuration() > 0) type = ImpactType.FROST;
        if (impacts.size() == MAX_IMPACTS) impacts.removeFirst();
        impacts.addLast(new Impact(x, y, elapsed, type));
    }

    public void update(float delta) {
        if (impacts.isEmpty() && celebrations.isEmpty()) {
            elapsed = 0;
            return;
        }
        elapsed += delta;
        impacts.removeIf(impact -> elapsed - impact.start() >= impact.type().duration);
        celebrations.removeIf(effect -> elapsed - effect.start() >= 0.85f);
    }

    public void draw(ShapeRenderer s) {
        for (Celebration effect : celebrations) {
            float progress = (elapsed - effect.start()) / 0.85f;
            float fade = 1 - progress;
            float radius = 8 + 29 * progress;
            s.setColor(effect.construction() ? 0.65f : 1f, 0.85f, 0.43f, fade);
            for (int i = 0; i < 10; i++) {
                float angle = i * 36 + effect.x();
                float dx = MathUtils.cosDeg(angle);
                float dy = MathUtils.sinDeg(angle);
                float x = effect.x() + dx * radius;
                float y = effect.y() + dy * radius * 0.5f - progress * 19;
                if (effect.construction()) {
                    s.rect(x - 1.5f, y - 1.5f, 3, 3 + fade * 3);
                } else {
                    s.circle(x, y, 1 + fade * 2.5f, 8);
                }
            }
            if (effect.construction()) {
                s.setColor(0.65f, 0.85f, 0.43f, fade * 0.13f);
                s.ellipse(effect.x() - radius, effect.y() - radius * 0.4f, radius * 2, radius * 0.8f, 24);
            }
        }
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
    public void drawText(SpriteBatch batch, BitmapFont font) {
        font.getData().setScale(0.48f);
        for (Celebration effect : celebrations) {
            float progress = (elapsed - effect.start()) / 0.85f;
            font.setColor(effect.construction() ? 0.8f : 1f, 0.9f, 0.55f, 1 - progress);
            String text = (effect.construction() ? "-" : "+") + effect.amount() + "g";
            font.draw(batch, text, effect.x() - 12, effect.y() - 29 - progress * 25);
        }
        font.getData().setScale(0.5f);
        font.setColor(Color.WHITE);
    }

}
