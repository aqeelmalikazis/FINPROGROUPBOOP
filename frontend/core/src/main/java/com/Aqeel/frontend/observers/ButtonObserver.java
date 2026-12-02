package com.Aqeel.frontend.observers;

import com.Aqeel.frontend.entities.Button;
import com.Aqeel.frontend.entities.GameObject;

import java.util.LinkedList;
import java.util.List;

public interface ButtonObserver {

    LinkedList<GameObject> getButton();
    void setButton(Button button);
    void onButtonPressed(boolean pressed);
    Button removeButton();
}
