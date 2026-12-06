package com.Aqeel.frontend;

import com.Aqeel.frontend.systems.AudioManager;
import com.Aqeel.frontend.systems.BattlefieldLayout;
import com.Aqeel.frontend.systems.GameFacade;
import com.Aqeel.frontend.view.GameHud;
import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.math.Vector2;

public class Main extends ApplicationAdapter {

    private SpriteBatch batch;
    private BitmapFont font;
    private ShapeRenderer shapeRenderer;

    private GameFacade gameFacade;

    private OrthographicCamera camera;
    private FitViewport viewport;

    private static FitViewport activeViewport;
    private static final Vector2 mouseWorld = new Vector2();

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

        // Lock virtual resolution to BattlefieldLayout and keep y-down orientation
        camera = new OrthographicCamera();
        camera.setToOrtho(
            true,
            BattlefieldLayout.WIDTH,
            BattlefieldLayout.HEIGHT
        );

        viewport = new FitViewport(
            BattlefieldLayout.WIDTH,
            BattlefieldLayout.HEIGHT,
            camera
        );
        activeViewport = viewport;
        viewport.update(Gdx.graphics.getWidth(), Gdx.graphics.getHeight(), true);

        shapeRenderer.setProjectionMatrix(camera.combined);
        batch.setProjectionMatrix(camera.combined);

        GameHud hud = new GameHud();
        gameFacade = new GameFacade(hud);
    }

    @Override
    public void resize(int width, int height) {
        if (width <= 0 || height <= 0) return;
        viewport.update(width, height, true);
    }

    @Override
    public void render() {

        // Press F11 to toggle between fullscreen and windowed mode
        if (Gdx.input.isKeyJustPressed(Input.Keys.F11)) {
            if (Gdx.graphics.isFullscreen()) {
                Gdx.graphics.setWindowedMode(
                    BattlefieldLayout.WIDTH,
                    BattlefieldLayout.HEIGHT
                );
            } else {
                Gdx.graphics.setFullscreenMode(Gdx.graphics.getDisplayMode());
            }
        }

        float delta = Gdx.graphics.getDeltaTime();

        gameFacade.update(delta);

        ScreenUtils.clear(Color.BLACK);

        viewport.apply();
        shapeRenderer.setProjectionMatrix(camera.combined);
        batch.setProjectionMatrix(camera.combined);

        gameFacade.render(
            batch,
            font,
            shapeRenderer
        );
    }

    public static int getMouseX() {
        if (activeViewport == null) return Gdx.input.getX();
        mouseWorld.set(Gdx.input.getX(), Gdx.input.getY());
        activeViewport.unproject(mouseWorld);
        return Math.round(mouseWorld.x);
    }

    public static int getMouseY() {
        if (activeViewport == null) return Gdx.input.getY();
        mouseWorld.set(Gdx.input.getX(), Gdx.input.getY());
        activeViewport.unproject(mouseWorld);
        return Math.round(mouseWorld.y);
    }

    @Override
    public void dispose() {

        batch.dispose();
        font.dispose();
        shapeRenderer.dispose();
        AudioManager.getInstance().dispose();
    }
}
