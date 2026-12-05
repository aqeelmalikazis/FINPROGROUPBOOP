package com.Aqeel.frontend.systems;

public class PathPoint {
    float x;
    float y;
    float direction;

    public PathPoint(float x, float y, float direction) {
        this.x = x;
        this.y = y;
        this.direction = direction;
    }

    public boolean inBound()
    {
        return BattlefieldLayout.contains(x, y);
    }
    //GetSetters
    public float getX() {return x;}
    public float getY() {return y;}

    public float getDirection() {return direction;}
}
