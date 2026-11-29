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
        return (x <= 960 && y <= 540 && x >= 0 && y >= 0);
    }
    //GetSetters
    public float getX() {return x;}
    public float getY() {return y;}

    public float getDirection() {return direction;}
}
