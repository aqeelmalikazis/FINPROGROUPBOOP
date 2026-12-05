package com.Aqeel.frontend;

import com.Aqeel.frontend.commands.Command;
import com.Aqeel.frontend.commands.InputHandler;
import com.Aqeel.frontend.entities.Button;
import com.Aqeel.frontend.entities.enemy.Enemy;
import com.Aqeel.frontend.entities.GameObject;
import com.Aqeel.frontend.entities.towers.Tower;
import com.Aqeel.frontend.entities.towers.TowerArtwork;
import com.Aqeel.frontend.systems.*;
import com.Aqeel.frontend.view.BattlefieldArt;
import com.Aqeel.frontend.view.CombatEffects;
import com.badlogic.gdx.graphics.GL20;
import com.Aqeel.frontend.view.GameHud;
import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.ScreenUtils;

import java.util.*;

import static com.badlogic.gdx.Gdx.input;

/** {@link com.badlogic.gdx.ApplicationListener} implementation shared by all platforms. */
public class Main extends ApplicationAdapter {
    private final BattlefieldArt battlefieldArt = new BattlefieldArt();
    private final GameHud hud = new GameHud();
    private GameFacade game;
    private SpriteBatch batch;
    private BitmapFont font;
    private ShapeRenderer shapeRenderer;

    private float sceneTime;

    @Override
    public void create() {
        game = new GameFacade(hud);
        AssetManager.getInstance().init();

        batch = new SpriteBatch();
        shapeRenderer = new ShapeRenderer();
        font = new BitmapFont(Gdx.files.internal("awesome.fnt"), true);
        font.getData().setScale(0.5f);
        font.setColor(Color.WHITE);

        //This is to flip it upside down, cuz i'm too used to gamemaker's
        //"Origin is top left" and not bottom left :3333 - Paksi
        OrthographicCamera camera = new OrthographicCamera();
        camera.setToOrtho(true, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());

        shapeRenderer.setProjectionMatrix(camera.combined);
        OrthographicCamera textCamera = new OrthographicCamera();
        textCamera.setToOrtho(true, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        batch.setProjectionMatrix(textCamera.combined);
    }

    @Override
    public void render() {
        float delta = Gdx.graphics.getDeltaTime();
        sceneTime += delta;

        game.update(delta);

        ScreenUtils.clear(Color.BLACK);

        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        battlefieldArt.draw(shapeRenderer, sceneTime);
        game.render(shapeRenderer);
        shapeRenderer.end();


        batch.begin();
        hud.drawText(batch, font);
        game.render(batch);
        batch.end();
    }
    @Override
    public void dispose() {
        batch.dispose();
        font.dispose();
        shapeRenderer.dispose();
    }
}
