package com.Aqeel.frontend.entities;

import com.Aqeel.frontend.commands.Command;
import com.Aqeel.frontend.entities.enemy.Enemy;
import com.Aqeel.frontend.entities.towers.Tower;
import com.Aqeel.frontend.systems.EntityFactory;
import com.badlogic.gdx.graphics.Color;

import java.util.LinkedList;

public class TowerUpgrade implements Command {
    private LinkedList<Button> buttonPool;
    Tower pressableEntity;

    public TowerUpgrade(){}
    public void setPressableEntity(Tower pressablePress){ this.pressableEntity = pressablePress;}
    public void setButtonPool(LinkedList<Button> buttonPool) {this.buttonPool = buttonPool;}
    @Override
    public <T extends GameObject> void execute(LinkedList<GameObject> activeEntities) {
        if(!pressableEntity.getPressed()) {

            pressableEntity.setPressed(!pressableEntity.getPressed());
            Button button = EntityFactory.safeCreateEntity(pressableEntity.getX(), pressableEntity.getY() - 32, 92, 24, Color.RED, pressableEntity.canUpgrade() ? "Up " + pressableEntity.upgradeCost() + "g" : "Max level", buttonPool, activeEntities);
            button.registerObserver(pressableEntity);
            pressableEntity.setButton(button);
        }
        else {
            pressableEntity.setPressed(!pressableEntity.getPressed());
            Button button =  pressableEntity.removeButton();
            if (button != null) {button.destroy();}
        }
    }
}
