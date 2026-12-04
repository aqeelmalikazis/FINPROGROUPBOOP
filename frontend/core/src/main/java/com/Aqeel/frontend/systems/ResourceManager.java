package com.Aqeel.frontend.systems;

import com.Aqeel.frontend.observers.GoldObserver;
import java.util.ArrayList;
import java.util.List;

public class ResourceManager {
    private final List<GoldObserver> observers = new ArrayList<>();
    private int gold;

    public ResourceManager(int startingGold) {
        this.gold = Math.max(0, startingGold);
    }

    public void registerObserver(GoldObserver observer) {
        if (observer != null && !observers.contains(observer)) {
            observers.add(observer);
            observer.onGoldChanged(gold);
        }
    }

    public void removeObserver(GoldObserver observer) {
        observers.remove(observer);
    }

    public boolean canAfford(int cost) {
        return cost >= 0 && gold >= cost;
    }

    public boolean spendGold(int cost) {
        if (!canAfford(cost)) return false;
        gold -= cost;
        notifyGoldChanged();
        return true;
    }

    public void addGold(int amount) {
        if (amount <= 0) return;
        gold += amount;
        notifyGoldChanged();
    }

    public int calculateSellRefund(int totalInvestedGold, float refundRate) {
        return Math.round(totalInvestedGold * refundRate);
    }

    public int getGold() {
        return gold;
    }

    public void reset(int startingGold) {
        this.gold = Math.max(0, startingGold);
        notifyGoldChanged();
    }

    private void notifyGoldChanged() {
        for (GoldObserver observer : observers) {
            observer.onGoldChanged(gold);
        }
    }
}
