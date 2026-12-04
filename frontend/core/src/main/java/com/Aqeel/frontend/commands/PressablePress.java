package com.Aqeel.frontend.commands;

import com.Aqeel.frontend.entities.Button;
import com.Aqeel.frontend.entities.GameObject;
import com.Aqeel.frontend.entities.Pressable;
import com.Aqeel.frontend.systems.EntityFactory;
import com.badlogic.gdx.graphics.Color;

import java.util.LinkedList;

public class PressablePress implements Command{
    Pressable pressableEntity;

    public PressablePress(){}
    public void setPressableEntity(Pressable pressablePress){ this.pressableEntity = pressablePress;}
    @Override
    public <T extends GameObject> void execute(LinkedList<GameObject> activeEntities) {pressableEntity.Pressed();}
}
