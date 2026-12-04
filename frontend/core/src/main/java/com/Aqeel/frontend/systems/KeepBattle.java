package com.Aqeel.frontend.systems;

import com.Aqeel.frontend.PathPoint;
import com.Aqeel.frontend.entities.Enemy;
import com.Aqeel.frontend.entities.Tower;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.function.Consumer;

/** Game-session facade. Rendering and input use this API to interact with the simulation. */
public final class KeepBattle {
    public record Status(int gold, int health, int wave, int waveCount, String phase) {}

    @FunctionalInterface
    public interface Command {
        void execute(KeepBattle battle);
    }

    private enum Phase {
        BUILD("Build") {
            @Override void startWave(KeepBattle battle) {
                battle.director.start(battle.wave - 1);
                battle.setPhase(COMBAT);
            }
        },
        COMBAT("Combat") {
            @Override void update(KeepBattle battle, float delta) { battle.updateCombat(delta); }
        },
        WON("Victory"),
        LOST("Defeat");

        private final String label;

        Phase(String label) { this.label = label; }
        void update(KeepBattle battle, float delta) {}
        void startWave(KeepBattle battle) {}
    }

    public static final int STARTING_HEALTH = 15;
    private static final int STARTING_GOLD = 110;
    private static final int WAVE_BONUS = 25;
    private static final List<PathPoint> PATH = List.of(
        new PathPoint(28, 270), new PathPoint(481, 270),
        new PathPoint(481, 135), new PathPoint(905, 135)
    );
    private static final List<PathPoint> PADS = List.of(
        new PathPoint(151, 320), new PathPoint(290, 218), new PathPoint(415, 222),
        new PathPoint(535, 262), new PathPoint(578, 186), new PathPoint(685, 85),
        new PathPoint(798, 186)
    );

    private final List<Enemy> enemies = new ArrayList<>();
    private final List<Enemy> enemyView = Collections.unmodifiableList(enemies);
    private final Tower[] towers = new Tower[PADS.size()];
    private final WaveDirector director = new WaveDirector();
    private final Consumer<Status> observer;
    private final Consumer<Enemy.Type> spawn = type -> enemies.add(EntityFactory.createEnemy(type, PATH.getFirst()));
    private Phase phase;
    private int gold;
    private int health;
    private int wave;
    private String message;

    public KeepBattle(Consumer<Status> observer) {
        this.observer = observer;
        restart();
    }

    public void execute(Command command) { command.execute(this); }
    public void startWave() { phase.startWave(this); }
    public void update(float delta) { phase.update(this, delta); }

    public void restart() {
        enemies.clear();
        java.util.Arrays.fill(towers, null);
        gold = STARTING_GOLD;
        health = STARTING_HEALTH;
        wave = 1;
        message = "Choose a tower and click an empty build pad.";
        setPhase(Phase.BUILD);
    }

    public void build(int slot, Tower.Type type) {
        if (phase != Phase.BUILD || slot < 0 || slot >= towers.length || towers[slot] != null) return;
        if (gold < type.cost()) {
            message = "You need more gold for that tower.";
            return;
        }
        towers[slot] = EntityFactory.createTower(type, PADS.get(slot));
        gold -= type.cost();
        message = type.label() + " built.";
        publish();
    }

    public void upgrade(int slot) {
        if (phase != Phase.BUILD || slot < 0 || slot >= towers.length || towers[slot] == null) return;
        Tower tower = towers[slot];
        if (!tower.canUpgrade()) {
            message = "That tower is already at maximum level.";
            return;
        }
        int cost = tower.upgradeCost();
        if (gold < cost) {
            message = "You need " + cost + " gold to upgrade this tower.";
            return;
        }
        tower.upgrade();
        gold -= cost;
        message = tower.type().label() + " upgraded to level " + tower.level() + ".";
        publish();
    }

    private void updateCombat(float delta) {
        director.update(delta, spawn);
        for (Tower tower : towers) {
            if (tower != null) tower.update(delta, enemies);
        }
        boolean changed = false;
        for (Iterator<Enemy> iterator = enemies.iterator(); iterator.hasNext();) {
            Enemy enemy = iterator.next();
            if (enemy.isDefeated()) {
                gold += enemy.reward();
                iterator.remove();
                changed = true;
                continue;
            }
            enemy.update(delta, PATH);
            if (enemy.reachedKeep(PATH.size())) {
                health = Math.max(0, health - enemy.keepDamage());
                iterator.remove();
                changed = true;
                if (health == 0) break;
            }
        }
        if (health == 0) {
            message = "The Keep has fallen. Press R to try again.";
            setPhase(Phase.LOST);
        } else if (director.exhausted() && enemies.isEmpty()) {
            if (wave == director.count()) {
                message = "The Keep survived all five waves. Press R to play again.";
                setPhase(Phase.WON);
            } else {
                wave++;
                gold += WAVE_BONUS;
                message = "Wave clear. +" + WAVE_BONUS + " gold for your next defense.";
                setPhase(Phase.BUILD);
            }
        } else if (changed) {
            publish();
        }
    }

    private void setPhase(Phase next) {
        phase = next;
        if (next == Phase.COMBAT) message = "Wave in progress.";
        publish();
    }

    private void publish() { observer.accept(new Status(gold, health, wave, director.count(), phase.label)); }

    public boolean canBuild() { return phase == Phase.BUILD; }
    public boolean hasEnded() { return phase == Phase.WON || phase == Phase.LOST; }
    public String message() { return message; }
    public List<Enemy> enemies() { return enemyView; }
    public List<PathPoint> path() { return PATH; }
    public List<PathPoint> pads() { return PADS; }
    public Tower towerAt(int slot) { return towers[slot]; }
}
