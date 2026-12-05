
package com.Aqeel.frontend;

import com.Aqeel.frontend.systems.AudioManager;
import com.Aqeel.frontend.systems.GameFacade;
import com.Aqeel.frontend.view.GameHud;
import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.ScreenUtils;

public class Main extends ApplicationAdapter {

    private SpriteBatch batch;
    private BitmapFont font;
    private ShapeRenderer shapeRenderer;

    private GameFacade gameFacade;

    @Override
    public void create() {

        batch = new SpriteBatch();
        shapeRenderer = new ShapeRenderer();

        font = new BitmapFont(
            Gdx.files.internal("awesome.fnt"),
            true
        );

        font.getData().setScale(0.5f);
        font.setColor(Color.WHITE);

        // Keep the original coordinate orientation.
        OrthographicCamera camera = new OrthographicCamera();
        camera.setToOrtho(
            true,
            Gdx.graphics.getWidth(),
            Gdx.graphics.getHeight()
        );

        shapeRenderer.setProjectionMatrix(camera.combined);

        OrthographicCamera textCamera = new OrthographicCamera();
        textCamera.setToOrtho(
            true,
            Gdx.graphics.getWidth(),
            Gdx.graphics.getHeight()
        );

        batch.setProjectionMatrix(textCamera.combined);

        GameHud hud = new GameHud();
        gameFacade = new GameFacade(hud);
    }

    @Override
    public void render() {

        float delta = Gdx.graphics.getDeltaTime();

        gameFacade.update(delta);

        ScreenUtils.clear(Color.BLACK);

        gameFacade.render(
            batch,
            font,
            shapeRenderer
        );
    }

    @Override
    public void dispose() {

        batch.dispose();
        font.dispose();
        shapeRenderer.dispose();
        AudioManager.getInstance().dispose();
    }
}
