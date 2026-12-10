package com.MindSweeper;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

public class MenuScreen implements Screen {

    private final Main game;

    private ShapeRenderer shapeRenderer;
    private SpriteBatch batch;
    private BitmapFont font;
    private OrthographicCamera camera;
    private final GlyphLayout layout = new GlyphLayout();

    private float buttonWidth = 280;
    private float buttonHeight = 65;
    private float buttonX;
    private float easyY;
    private float mediumY;
    private float hardY;
    private int screenWidth = Gdx.graphics.getWidth();
    private int screenHeight = Gdx.graphics.getHeight();

    public MenuScreen(Main game) {
        this.game = game;

        shapeRenderer = new ShapeRenderer();
        batch = new SpriteBatch();
        font = new BitmapFont();
        font.getData().setScale(1.5f);

        camera = new OrthographicCamera();
        updateLayout(screenWidth, screenHeight);
    }

    private void updateLayout(int width, int height) {
        if (!(width <= 0 || height <= 0)) {
            camera.setToOrtho(false, width, height);
            camera.update();

            buttonX = (width - buttonWidth) / 2f;
            easyY = height / 2f + 15;
            mediumY = easyY - buttonHeight - 18;
            hardY = mediumY - buttonHeight - 18;
        }
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0.08f, 0.08f, 0.11f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        shapeRenderer.setProjectionMatrix(camera.combined);
        batch.setProjectionMatrix(camera.combined);

        drawButtons();
        drawText();
        handleInput();
    }

    private void drawButtons() {
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        shapeRenderer.setColor(0.15f, 0.55f, 0.28f, 1);
        shapeRenderer.rect(buttonX, easyY, buttonWidth, buttonHeight);

        shapeRenderer.setColor(0.68f, 0.48f, 0.12f, 1);
        shapeRenderer.rect(buttonX, mediumY, buttonWidth, buttonHeight);

        shapeRenderer.setColor(0.65f, 0.18f, 0.18f, 1);
        shapeRenderer.rect(buttonX, hardY, buttonWidth, buttonHeight);

        shapeRenderer.end();
    }

    private void drawText() {
        batch.begin();

        font.setColor(Color.WHITE);
        font.getData().setScale(2.2f);
        drawCentered("MINDSWEEPER", Gdx.graphics.getHeight() * 0.82f);

        font.getData().setScale(1.0f);
        drawCentered("SELECT DIFFICULTY", Gdx.graphics.getHeight() * 0.72f);

        font.getData().setScale(1.5f);
        drawCenteredInButton("EASY", easyY);
        drawCenteredInButton("MEDIUM", mediumY);
        drawCenteredInButton("HARD", hardY);

        font.getData().setScale(0.85f);
        font.setColor(Color.LIGHT_GRAY);
        drawCentered("WASD / ARROW KEYS TO MOVE  |  LEFT CLICK TO REVEAL  |  RIGHT CLICK TO FLAG",
                Gdx.graphics.getHeight() * 0.12f);

        batch.end();
    }

    private void drawCentered(String text, float y) {
        layout.setText(font, text);
        font.draw(batch, text, (Gdx.graphics.getWidth() - layout.width) / 2f, y);
    }

    private void drawCenteredInButton(String text, float buttonY) {
        layout.setText(font, text);
        float x = buttonX + (buttonWidth - layout.width) / 2f;
        float y = buttonY + (buttonHeight + layout.height) / 2f;
        font.draw(batch, text, x, y);
    }

    private void handleInput() {
        if (!Gdx.input.justTouched()) {
            return;
        }

        float x = Gdx.input.getX();
        float y = Gdx.graphics.getHeight() - Gdx.input.getY();

        if (x < buttonX || x > buttonX + buttonWidth) {
            return;
        }

        if (insideButton(y, easyY)) {
            startGame(Difficulty.EASY);
        } else if (insideButton(y, mediumY)) {
            startGame(Difficulty.MEDIUM);
        } else if (insideButton(y, hardY)) {
            startGame(Difficulty.HARD);
        }
    }

    private boolean insideButton(float y, float buttonY) {
        return y >= buttonY && y <= buttonY + buttonHeight;
    }

    private void startGame(Difficulty difficulty) {
        game.setScreen(new GameScreen(game, difficulty));
    }

    @Override
    public void show() {
    }

    @Override
    public void hide() {
    }

    @Override
    public void resize(int width, int height) {
        updateLayout(width, height);
    }

    @Override
    public void pause() {
    }

    @Override
    public void resume() {
    }

    @Override
    public void dispose() {
        shapeRenderer.dispose();
        batch.dispose();
        font.dispose();
    }
}
