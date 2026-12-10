package com.MindSweeper;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.viewport.ScreenViewport;

import java.awt.*;

public class loginScreen extends ApplicationAdapter implements Screen {

    private final Main game;
    public String username;
    public String password;


    private Stage stage;
    private Skin skin;
    private TextField textField;
    TextButton usernameButton;
    Table table;


    private ShapeRenderer shapeRenderer;
    private SpriteBatch batch;
    private BitmapFont font;
    private OrthographicCamera camera;
    private final GlyphLayout layout = new GlyphLayout();
    MyTextInputListener textInput = new MyTextInputListener();

    private int screenWidth = Gdx.graphics.getWidth();
    private int screenHeight = Gdx.graphics.getHeight();
    private float usernameButtonY;
    private float passwordButtonY;
    private float createAccountButtonY;
    private float buttonX;
    private float buttonWidth = 420;
    private float buttonHeight = 40;

    // i have done everything i could and nothing is working just to get a text input from the user
    // i cant add the username and password thing in firebase until i actually get this part done
    // so i dont really know what to do here please dont give me an instant 0 this was not for a lack
    // of trying i really just cant get this part to work and im gonna hope i can fix this in
    // thursdays class

    public loginScreen(Main game){
        this.game = game;

        shapeRenderer = new ShapeRenderer();
        batch = new SpriteBatch();
        font = new BitmapFont();
        font.getData().setScale(1.5f);
        stage = new Stage(new ScreenViewport());
        Gdx.input.setInputProcessor(stage);
        skin = new Skin(Gdx.files.internal("uiskin.json"));
        textField = new TextField();
        textField.setText("enter");
        usernameButton = new TextButton("Enter Username", skin);
        usernameButton.addListener(new ClickListener(){
            @Override
            public void clicked(InputEvent event, float x, float y) {
                String enteredName = textField.getText();
                Gdx.app.log("TextField", "Submitted: " + enteredName);
            }
        });


        Table rootTable = new Table();
        rootTable.setFillParent(true);
        //rootTable.add((CharSequence) textField).width(250).padBottom(15).row();
        rootTable.add(usernameButton).width(150);

        stage.addActor(rootTable);



        camera = new OrthographicCamera();
        updateLayout(screenWidth, screenHeight);


    }



    private void drawButtons(){
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        shapeRenderer.setColor(0.8f, 0.8f, 0.8f, 1);
        shapeRenderer.rect(buttonX, usernameButtonY, buttonWidth, buttonHeight);
        shapeRenderer.rect(buttonX, passwordButtonY, buttonWidth, buttonHeight);

        shapeRenderer.rect(50, createAccountButtonY, buttonWidth/2, buttonHeight*1.5f);
        shapeRenderer.rect(370, createAccountButtonY, buttonWidth/2, buttonHeight*1.5f);


        shapeRenderer.end();
    }

    private void drawText(){
        batch.begin();

        font.setColor(Color.WHITE);
        font.getData().setScale(2.0f);

        font.draw(batch, "Username:", 15, usernameButtonY + 30);
        font.draw(batch, "Password:", 15, passwordButtonY + 30);

        batch.end();
    }

    private void updateLayout(int width, int height) {
        if (!(width <= 0 || height <= 0)) {
            camera.setToOrtho(false, width, height);
            camera.update();

            buttonX = (width - buttonWidth) / 2f + 60;
            usernameButtonY = height - 150;
            passwordButtonY = usernameButtonY - 150;
            createAccountButtonY = passwordButtonY - 150;
        }
    }

    private void goToMainMenu() { game.setScreen(new MenuScreen(game)); }

    @Override
    public void show() {
    }

    @Override
    public void render(float delta) {
        stage.act(Gdx.graphics.getDeltaTime());
        stage.draw();
        Gdx.gl.glClearColor(0.08f, 0.08f, 0.11f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        shapeRenderer.setProjectionMatrix(camera.combined);
        batch.setProjectionMatrix(camera.combined);

        drawButtons();
        drawText();
        handleInput();
    }

    private void handleInput(){
        if (!Gdx.input.justTouched()) {
            return;
        }

        float x = Gdx.input.getX();
        float y = Gdx.graphics.getHeight() - Gdx.input.getY();

        if (x < buttonX || x > buttonX + buttonWidth) {
            return;
        }

        batch.begin();
        // Username button pressed
        if (x >= 50 && x <= ((buttonWidth/2)+50) && y <= usernameButtonY && y >= usernameButtonY-buttonHeight){
            //System.out.println("click");
            Gdx.input.getTextInput(textInput, "Enter username", "text1", "hint");
        }
        if (x <= 100 || x >= 0){
            System.out.println("click");
            Gdx.input.getTextInput(textInput, "Enter username", "text1", "hint");
        }


        batch.end();
    }

    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    @Override
    public void pause() {
    }

    @Override
    public void resume() {
    }

    @Override
    public void hide() {
    }

    @Override
    public void dispose() {
        stage.dispose();
        skin.dispose();
    }
}
