package com.MindSweeper;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Net;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.*;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.TextField;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;
import com.badlogic.gdx.utils.viewport.ScreenViewport;

public class loginScreen extends ApplicationAdapter implements Screen {
    private final Main game;

    private final String projectId = "bullet-hell-mindsweeper";
    private final String apiKey = "AIzaSyAArW5TOjaLAwIEY2Kh6Gt1MYlTds1q26o";
    private final String collection = "scores";
    private String documentId = "UsernamesAndPasswords";

    public String username;
    public String password;


    private Stage stage;
    private Skin skin;
    private TextField usernameInput;
    private TextField passwordInput;
    private TextButton createAccountButton;
    private TextButton logInButton;
    private Texture field_bg;


    private ShapeRenderer shapeRenderer;
    private SpriteBatch batch;
    private BitmapFont font;
    private OrthographicCamera camera;
    private final GlyphLayout layout = new GlyphLayout();

    private int screenWidth = Gdx.graphics.getWidth();
    private int screenHeight = Gdx.graphics.getHeight();

    public loginScreen(Main game){
        this.game = game;

        shapeRenderer = new ShapeRenderer();
        batch = new SpriteBatch();
        font = new BitmapFont();
        font.getData().setScale(1.5f);
        stage = new Stage(new ScreenViewport());

        Gdx.input.setInputProcessor(stage);
        Pixmap pm = new Pixmap(1,1,Pixmap.Format.RGBA8888);
        pm.setColor(0.1f,0.12f,0.16f,0.9f);
        pm.fill();
        field_bg=new Texture(pm);
        pm.dispose();

        skin = new Skin(Gdx.files.internal("uiskin.json"));
        com.badlogic.gdx.scenes.scene2d.ui.TextField.TextFieldStyle style = new com.badlogic.gdx.scenes.scene2d.ui.TextField.TextFieldStyle();
        style.font=new BitmapFont();
        style.fontColor=Color.WHITE;
        style.background=new TextureRegionDrawable(new TextureRegion(field_bg));

        usernameInput = new TextField("",style);
        usernameInput.setMessageText("Type enter...");
        usernameInput.setSize(360f,36f);
        usernameInput.setPosition(220, 330);
        usernameInput.setVisible(true);
        usernameInput.setTextFieldListener((field, c) ->
        {
            if(c=='\r' || c=='\n')
            {
                username = usernameInput.getText();
                System.out.println("Username:"+username);
            }
        });

        passwordInput = new TextField("",style);
        passwordInput.setMessageText("Type enter...");
        passwordInput.setSize(360f,36f);
        passwordInput.setPosition(220, 180);
        passwordInput.setVisible(false);
        passwordInput.setTextFieldListener((field, c) ->
        {
            if(c=='\r' || c=='\n')
            {
                password = passwordInput.getText();
                System.out.println("Password:"+password);
            }
        });

        createAccountButton = new TextButton("Create Account", skin);
        createAccountButton.setScale(2);
        createAccountButton.setPosition(100,100);
        createAccountButton.setVisible(true);
        createAccountButton.addListener(new ChangeListener() {
            @Override
            public void changed (ChangeEvent event, Actor actor) {
                System.out.println("Button Pressed");
                createAccount();
            }
        });

        logInButton = new TextButton("Log in", skin);
        logInButton.setScale(2);
        logInButton.setPosition(450,100);
        logInButton.setVisible(true);
        logInButton.addListener(new ChangeListener() {
            @Override
            public void changed (ChangeEvent event, Actor actor) {
                System.out.println("Button Pressed");
            }
        });


        stage.addActor(usernameInput);
        stage.addActor(passwordInput);
        stage.addActor(createAccountButton);
        stage.addActor(logInButton);

        camera = new OrthographicCamera();
        updateLayout(screenWidth, screenHeight);


    }




    private void drawText(){
        batch.begin();

        font.setColor(Color.WHITE);
        font.getData().setScale(2.0f);

        font.draw(batch, "Username:", 15, 365);
        font.draw(batch, "Password:", 15, 215);

        batch.end();
    }

    private void updateLayout(int width, int height) {
        if (!(width <= 0 || height <= 0)) {
            camera.setToOrtho(false, width, height);
            camera.update();
        }
    }

    private void goToMainMenu() { game.setScreen(new MenuScreen(game)); }

    @Override
    public void show() {
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0.08f, 0.08f, 0.11f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        shapeRenderer.setProjectionMatrix(camera.combined);
        batch.setProjectionMatrix(camera.combined);
        if(usernameInput !=null)    usernameInput.setVisible(true);
        if(passwordInput !=null)    passwordInput.setVisible(true);
        if(stage!=null) {
            stage.act(Gdx.graphics.getDeltaTime());
            stage.draw();
        }

        drawText();
        handleInput();
    }

    private void handleInput(){
        batch.begin();




        batch.end();
    }
    public void createAccount(){
        String url = "https://firestore.googleapis.com/v1/projects/"
                + projectId
                + "/databases/(default)/documents/"
                + collection
                + "/"
                + documentId
                + "?key="
                + apiKey;

        Net.HttpRequest request =
                new Net.HttpRequest(Net.HttpMethods.GET);

        request.setUrl(url);

        Gdx.net.sendHttpRequest(request, new Net.HttpResponseListener() {

            @Override
            public void handleHttpResponse(Net.HttpResponse httpResponse) {

                int status = httpResponse.getStatus().getStatusCode();

                if (status == 200) {

                    JsonValue base = new JsonReader().parse(
                            httpResponse.getResultAsString()
                    );

                    JsonValue fields = base.get("fields");
                    System.out.println(fields);

                    for (int i = 1; i <= 10; i++){
                        if (readStrings(fields, "username"+i).equals("")) {
                            updateUsernamePassword(i);
                        }
                        /*else {
                            batch.begin();

                            font.setColor(Color.RED);
                            font.draw(batch, "Username already taken", 140, 450);


                            batch.end();
                        }*/

                    }


                }
                else {
                    Gdx.app.log("Firebase",
                            "GET Error: " + status
                                    + " - " + httpResponse.getResultAsString());
                }
            }

            @Override
            public void failed(Throwable t) {

            }

            @Override
            public void cancelled() {

            }
        });

    }
    private String readStrings(JsonValue fields, String fieldName) {

        if (fields == null || fields.get(fieldName) == null) {
            return "";
        }

        return (fields.get(fieldName).getString("stringValue", "")
        );
    }

    void updateUsernamePassword(int i){
            String url = "https://firestore.googleapis.com/v1/projects/"
                    + projectId
                    + "/databases/(default)/documents/"
                    + collection
                    + "/"
                    + documentId
                    + "?key="
                    + apiKey
                    + "&updateMask.fieldPaths=username"+i
                    + "&updateMask.fieldPaths=password"+i;

            Net.HttpRequest request =
                    new Net.HttpRequest(Net.HttpMethods.POST);

            request.setUrl(url);
            request.setHeader("Content-Type", "application/json");
            request.setHeader("X-HTTP-Method-Override", "PATCH");



            String jsonBody =
                    "{"
                            + "\"fields\": {"
                            + "\"time"+i+"\": { \"integerValue\": \"" + username + "\" },"
                            + "\"time"+i+"\": { \"integerValue\": \"" + password + "\" },"
                            + "}"
                            + "}";

            request.setContent(jsonBody);

            Gdx.net.sendHttpRequest(request, new Net.HttpResponseListener() {

                @Override
                public void handleHttpResponse(Net.HttpResponse httpResponse) {

                    int status = httpResponse.getStatus().getStatusCode();

                    if (status == 200) {

                        /*Gdx.app.log("Firebase",
                                "Leaderboard updated!"
                                        + "\n1st time: " + first
                                        + "\n2nd time: " + second
                                        + "\n3rd time: " + third);*/

                    } else {

                        Gdx.app.log("Firebase",
                                "Update Error: " + status
                                        + " - " + httpResponse.getResultAsString());
                    }
                }


                public void failed(Throwable t) {
                    Gdx.app.log("Firebase", "Connection Error", t);
                }


                public void cancelled() {
                    Gdx.app.log("Firebase", "Request Cancelled");
                }
            });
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
        shapeRenderer.dispose();
        batch.dispose();
        font.dispose();
    }
}
