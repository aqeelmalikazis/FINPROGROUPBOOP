package com.Aqeel.frontend;

import com.Aqeel.frontend.systems.AssetManager;
import com.Aqeel.frontend.systems.BattleFacade;
import com.Aqeel.frontend.systems.BattlefieldLayout;
import com.Aqeel.frontend.entities.towers.Tower;
import com.Aqeel.frontend.entities.towers.TowerArtwork;
import com.Aqeel.frontend.view.BattlefieldArt;
import com.badlogic.gdx.graphics.GL20;
import com.Aqeel.frontend.view.GameHud;
import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.ScreenUtils;


import static com.badlogic.gdx.Gdx.input;

/** {@link com.badlogic.gdx.ApplicationListener} implementation shared by all platforms. */
public class Main extends ApplicationAdapter {
    private SpriteBatch batch;
    private BitmapFont font;
    private ShapeRenderer shapeRenderer;
    private final BattlefieldArt battlefieldArt = new BattlefieldArt();
    private final GameHud hud = new GameHud();
    private BattleFacade battle;
    private AssetManager assets;

    @Override
    public void create() {
        shapeRenderer = new ShapeRenderer();
        batch = new SpriteBatch();
        assets = AssetManager.getInstance();
        font = assets.getUiFont();
        font.getData().setScale(0.5f);
        font.setColor(Color.WHITE);

        //This is to flip it upside down, cuz i'm too used to gamemaker's
        //"Origin is top left" and not bottom left :3333 - Paksi
        OrthographicCamera camera = new OrthographicCamera();
        camera.setToOrtho(true, BattlefieldLayout.WIDTH, BattlefieldLayout.HEIGHT);

        shapeRenderer.setProjectionMatrix(camera.combined);
        OrthographicCamera textCamera = new OrthographicCamera();
        textCamera.setToOrtho(true, BattlefieldLayout.WIDTH, BattlefieldLayout.HEIGHT);
        batch.setProjectionMatrix(textCamera.combined);

        battle = new BattleFacade(hud);
    }

    @Override
    public void render() {
        float delta = Gdx.graphics.getDeltaTime();
        battle.update(delta);

        ScreenUtils.clear(Color.BLACK);
        Tower hoveredTower = battle.towerUnderCursor();
        boolean canPlaceTower = battle.canPlaceTower();

        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        battlefieldArt.draw(shapeRenderer, battle.sceneTime(), battle.siege());
        shapeRenderer.end();

        if (hoveredTower != null || canPlaceTower) {
            shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
            shapeRenderer.setColor(hoveredTower == null ? battle.selectedTower().color : Color.GOLD);
            if (hoveredTower != null) {
                shapeRenderer.circle(hoveredTower.getX(), hoveredTower.getY(), hoveredTower.getRange(), 64);
            } else {
                shapeRenderer.circle(input.getX(), input.getY(), battle.selectedTower().range, 64);
            }
            shapeRenderer.end();
        }

        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        battle.drawEntities(shapeRenderer);
        shapeRenderer.end();

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        battle.drawEffects(shapeRenderer);
        shapeRenderer.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);

        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        if (canPlaceTower) {
            TowerArtwork.drawPlacementPreview(shapeRenderer, battle.selectedTower(), input.getX(), input.getY());
        }
        hud.drawPanels(shapeRenderer, battle.selectedTower(), battle.siege());
        if (battle.choosingDifficulty()) hud.drawDifficultyPanels(shapeRenderer, input.getX(), input.getY());
        shapeRenderer.end();

        batch.begin();
        battle.drawText(batch, font);
        batch.end();
    }

    @Override
    public void dispose() {
        batch.dispose();
        assets.dispose();
        shapeRenderer.dispose();
    }
}
