package com.Aqeel.frontend;

/** A point on the battlefield's ground plane. */
public record PathPoint(float x, float y) {
    public float distanceSquared(float otherX, float otherY) {
        float dx = x - otherX;
        float dy = y - otherY;
        return dx * dx + dy * dy;
    }
}
