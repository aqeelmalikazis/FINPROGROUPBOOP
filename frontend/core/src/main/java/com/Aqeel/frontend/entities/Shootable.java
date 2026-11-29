package com.Aqeel.frontend.entities;

import com.Aqeel.frontend.systems.ProjectileManager;

public interface Shootable {
    void shoot(ProjectileManager projectileManager, float x, float y, float width, float height, float speed, float angle);
}
