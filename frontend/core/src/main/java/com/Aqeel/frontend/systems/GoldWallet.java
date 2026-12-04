package com.Aqeel.frontend.systems;

/** Gold for one running game session. */
public final class GoldWallet {
    private int gold = 200;
    private String message = "Build your defenses.";

    public int balance() { return gold; }
    public String message() { return message; }

    public boolean spend(int cost) {
        if (cost < 0) throw new IllegalArgumentException("Cost must be nonnegative");
        if (gold < cost) {
            message = "Need " + cost + " gold. You have " + gold + ".";
            return false;
        }
        gold -= cost;
        message = "Spent " + cost + " gold.";
        return true;
    }

    public void reward(int amount) {
        if (amount < 0) throw new IllegalArgumentException("Reward must be nonnegative");
        gold = Math.addExact(gold, amount);
        message = "+" + amount + " gold for defeating an enemy.";
    }

    public void report(String text) { message = text; }
}
