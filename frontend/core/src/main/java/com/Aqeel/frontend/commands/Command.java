package com.Aqeel.frontend.commands;

import com.Aqeel.frontend.entities.GameObject;
import com.badlogic.gdx.Game;

import java.util.LinkedList;
import java.util.List;

public interface Command {
    <T extends GameObject> void execute(LinkedList<GameObject> activeEntities);
}
