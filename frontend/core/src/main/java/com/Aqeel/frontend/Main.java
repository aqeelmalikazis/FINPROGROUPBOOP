package com.Aqeel.frontend;

import com.Aqeel.frontend.entities.Tower;
import com.Aqeel.frontend.systems.KeepBattle;
import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Intersector;
import com.badlogic.gdx.math.Plane;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;

public class Main extends ApplicationAdapter {
    private static final int WIDTH = 960;
    private static final int HEIGHT = 540;
    private static final float SIMULATION_STEP = 1f / 60f;
    private static final Color BACKGROUND = Color.valueOf("101F1B");
    private static final Color PANEL = Color.valueOf("23382D");
    private static final Color TEXT = Color.valueOf("EDE7CF");
    private static final Color ACCENT = Color.valueOf("F6D891");
    private static final Color MUTED = Color.valueOf("AEC0A9");

    private final Plane ground = new Plane(Vector3.Y, 0);
    private final Vector3 pointer = new Vector3();
    private OrthographicCamera worldCamera;
    private FitViewport viewport;
    private KeepBattle battle;
    private KeepBattle.Status status;
    private BattlefieldView view;
    private SpriteBatch batch;
    private BitmapFont font;
    private ShapeRenderer shapes;
    private Tower.Type selected = Tower.Type.ARCHER;
    private float simulationTime;

    @Override
    public void create() {
        viewport = new FitViewport(WIDTH, HEIGHT);
        worldCamera = new OrthographicCamera(WIDTH, HEIGHT);
        worldCamera.position.set(WIDTH / 2f, 780, -HEIGHT / 2f + 335);
        worldCamera.lookAt(WIDTH / 2f, 0, -HEIGHT / 2f);
        worldCamera.up.set(0, 335, -780).nor();
        worldCamera.near = 1;
        worldCamera.far = 1800;
        worldCamera.update();

        batch = new SpriteBatch();
        font = new BitmapFont();
        shapes = new ShapeRenderer();
        view = new BattlefieldView();
        battle = new KeepBattle(value -> status = value);
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    @Override
    public void render() {
        int pad = hoveredPad();
        handleInput(pad);
        simulationTime += Math.min(Gdx.graphics.getDeltaTime(), 0.25f);
        while (simulationTime >= SIMULATION_STEP) {
            battle.update(SIMULATION_STEP);
            simulationTime -= SIMULATION_STEP;
        }

        ScreenUtils.clear(BACKGROUND, true);
        viewport.apply();
        view.render(worldCamera, battle, pad);
        drawInterface(pad);
    }

    private void handleInput(int pad) {
        if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_1)) selected = Tower.Type.ARCHER;
        if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_2)) selected = Tower.Type.CANNON;
        if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_3)) selected = Tower.Type.FROST;

        if (battle.hasEnded() && Gdx.input.isKeyJustPressed(Input.Keys.R)) {
            battle.execute(KeepBattle::restart);
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) battle.execute(KeepBattle::startWave);

        if (pad < 0 || !Gdx.input.isButtonJustPressed(Input.Buttons.LEFT) || !battle.canBuild()) return;
        if (battle.towerAt(pad) == null) {
            Tower.Type type = selected;
            battle.execute(game -> game.build(pad, type));
        } else {
            battle.execute(game -> game.upgrade(pad));
        }
    }

    private int hoveredPad() {
        float screenX = Gdx.input.getX();
        float screenY = Gdx.input.getY();
        if (!Intersector.intersectRayPlane(worldCamera.getPickRay(screenX, screenY,
                viewport.getScreenX(), viewport.getScreenY(), viewport.getScreenWidth(),
                viewport.getScreenHeight()), ground, pointer)) {
            return -1;
        }
        for (int i = 0; i < battle.pads().size(); i++) {
            if (battle.pads().get(i).distanceSquared(pointer.x, -pointer.z) <= 30 * 30) return i;
        }
        return -1;
    }

    private void drawInterface(int pad) {
        shapes.setProjectionMatrix(viewport.getCamera().combined);
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        shapes.setColor(PANEL);
        shapes.rect(0, 438, WIDTH, 102);
        shapes.rect(0, 0, WIDTH, 44);
        shapes.end();

        batch.setProjectionMatrix(viewport.getCamera().combined);
        batch.begin();
        drawText("Dragon's Keep", 23, 512, 1.8f, ACCENT);
        drawText("Gold  " + status.gold() + "      Keep  " + status.health() + "/" + KeepBattle.STARTING_HEALTH
                + "      Wave  " + status.wave() + "/" + status.waveCount() + "      " + status.phase(),
                342, 504, 1.25f, TEXT);
        drawTowerOption(Tower.Type.ARCHER, 1, 24);
        drawTowerOption(Tower.Type.CANNON, 2, 174);
        drawTowerOption(Tower.Type.FROST, 3, 324);
        drawText("Click to build / upgrade      Space to start wave", 510, 465, 1.05f, MUTED);

        Tower hoveredTower = pad < 0 ? null : battle.towerAt(pad);
        String detail = battle.message();
        if (hoveredTower != null && battle.canBuild()) {
            detail = hoveredTower.type().label() + " Lv. " + hoveredTower.level()
                    + (hoveredTower.canUpgrade() ? "  |  Upgrade: " + hoveredTower.upgradeCost() + " gold" : "  |  Max level")
                    + (hoveredTower.canUpgrade() && status.gold() < hoveredTower.upgradeCost() ? "  |  More gold needed" : "");
        }
        drawText(detail, 24, 27, 1.15f, TEXT);
        batch.end();
    }

    private void drawTowerOption(Tower.Type type, int key, int x) {
        drawText(key + "  " + type.label() + "  " + type.cost() + "g", x, 465, 1.1f,
                selected == type ? ACCENT : MUTED);
    }

    private void drawText(String text, float x, float y, float scale, Color color) {
        font.getData().setScale(scale);
        font.setColor(color);
        font.draw(batch, text, x, y);
    }

    @Override
    public void dispose() {
        shapes.dispose();
        font.dispose();
        batch.dispose();
        view.dispose();
    }
}
