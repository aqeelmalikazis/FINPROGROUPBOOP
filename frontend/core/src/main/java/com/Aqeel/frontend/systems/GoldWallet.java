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
            switch(GameFacade.random.nextInt(10) + 1){
                case 1:
                case 2:
                case 3:
                case 4:
                case 5:
                case 6:
                case 7:
                case 8:
                case 9:
                    AudioManager.getInstance().playSound("BadPlacement2");
                    break;
                default:
                    AudioManager.getInstance().playSound("BadPlacement");
            }
            return false;
        }
        gold -= cost;
        message = "Spent " + cost + " gold.";
        AudioManager.getInstance().playSound("Money");
        return true;
    }

    public void reward(int amount) {
        switch(GameFacade.random.nextInt(10) + 1){
            case 1:
            case 2:
            case 3:
            case 4:
                AudioManager.getInstance().playSound("Money2");
                break;
            case 5:
            case 6:
            case 7:
            case 8:
                AudioManager.getInstance().playSound("Money");
                break;
            case 9:
            default:
                AudioManager.getInstance().playSound("Money3");
                break;
        }
        if (amount < 0) throw new IllegalArgumentException("Reward must be nonnegative");
        gold = Math.addExact(gold, amount);
        message = "+" + amount + " gold for defeating an enemy.";
    }

    public void report(String text) { message = text; }
}
