package com.MindSweeper;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Net;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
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

import java.util.Locale;

public class loginScreen extends ApplicationAdapter implements Screen {
    private final Main game;

    private final String projectId = "bullet-hell-mindsweeper";
    private final String apiKey = "AIzaSyAArW5TOjaLAwIEY2Kh6Gt1MYlTds1q26o";
    private static final String ACCOUNT_DOMAIN = "@accounts.mindsweeper.invalid";

    private Stage stage;
    private Skin skin;
    private TextField usernameInput;
    private TextField passwordInput;
    private TextField.TextFieldStyle textFieldStyle;
    private Texture fieldBackground;

    private TextButton createAccountButton;
    private TextButton logInButton;

    private ShapeRenderer shapeRenderer;
    private SpriteBatch batch;
    private BitmapFont font;
    private OrthographicCamera camera;

    private String statusMessage = "";
    private Color statusColor = Color.WHITE;

    public loginScreen(Main game) {
        this.game = game;

        shapeRenderer = new ShapeRenderer();
        batch = new SpriteBatch();
        font = new BitmapFont();
        stage = new Stage(new ScreenViewport());

        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(0.1f, 0.12f, 0.16f, 0.9f);
        pixmap.fill();
        fieldBackground = new Texture(pixmap);
        pixmap.dispose();

        skin = new Skin(Gdx.files.internal("uiskin.json"));

        textFieldStyle = new TextField.TextFieldStyle();
        textFieldStyle.font = new BitmapFont();
        textFieldStyle.fontColor = Color.WHITE;
        textFieldStyle.background = new TextureRegionDrawable(new TextureRegion(fieldBackground));
        textFieldStyle.cursor = skin.getDrawable("cursor");
        textFieldStyle.selection = skin.getDrawable("selection");

        usernameInput = new TextField("", textFieldStyle);
        usernameInput.setMessageText("Enter username");
        usernameInput.setSize(360f, 42f);
        usernameInput.setPosition(220f, 330f);
        stage.addActor(usernameInput);

        passwordInput = new TextField("", textFieldStyle);
        passwordInput.setMessageText("Enter password");
        passwordInput.setPasswordMode(true);
        passwordInput.setPasswordCharacter('*');
        passwordInput.setSize(360f, 42f);
        passwordInput.setPosition(220f, 180f);
        stage.addActor(passwordInput);

        createAccountButton = new TextButton("Create Account", skin);
        createAccountButton.setSize(190f, 55f);
        createAccountButton.setPosition(100f, 85f);
        createAccountButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                createAccount();
            }
        });
        stage.addActor(createAccountButton);

        logInButton = new TextButton("Log In", skin);
        logInButton.setSize(190f, 55f);
        logInButton.setPosition(450f, 85f);
        logInButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                logIn();
            }
        });
        stage.addActor(logInButton);

        camera = new OrthographicCamera();
        updateLayout(Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        Gdx.input.setInputProcessor(stage);
    }

    private void updateLayout(int width, int height) {
        if (width > 0 && height > 0) {
            camera.setToOrtho(false, width, height);
            camera.update();
        }
    }

    private void drawText() {
        batch.begin();
        font.setColor(Color.WHITE);
        font.getData().setScale(2f);
        font.draw(batch, "Username:", 15f, 365f);
        font.draw(batch, "Password:", 15f, 215f);
        font.getData().setScale(1.1f);
        font.setColor(statusColor);
        font.draw(batch, statusMessage, 25f, 45f);
        batch.end();
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(stage);
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0.08f, 0.08f, 0.11f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        batch.setProjectionMatrix(camera.combined);
        stage.act(delta);
        stage.draw();
        drawText();
    }

    private String cleanUsername() {
        return usernameInput.getText().trim();
    }

    private String usernameToEmail(String username) {
        return username.toLowerCase(Locale.ROOT) + ACCOUNT_DOMAIN;
    }

    private boolean validateInput() {
        String username = cleanUsername();
        String password = passwordInput.getText();

        if (!username.matches("[A-Za-z0-9_]{3,20}")) {
            setStatus("Username: 3-20 letters, numbers, or underscores.", Color.RED);
            return false;
        }
        if (password.length() < 6) {
            setStatus("Password must be at least 6 characters.", Color.RED);
            return false;
        }
        if ("YOUR_FIREBASE_WEB_API_KEY".equals(apiKey)) {
            setStatus("Replace YOUR_FIREBASE_WEB_API_KEY in this file.", Color.RED);
            return false;
        }
        return true;
    }

    public void createAccount() {
        if (!validateInput()) return;

        String username = cleanUsername();
        String email = usernameToEmail(username);
        String password = passwordInput.getText();
        setStatus("Creating account...", Color.WHITE);

        String url = "https://identitytoolkit.googleapis.com/v1/accounts:signUp?key=" + apiKey;
        String body = "{"
                + "\"email\":\"" + jsonEscape(email) + "\","
                + "\"password\":\"" + jsonEscape(password) + "\","
                + "\"returnSecureToken\":true"
                + "}";

        sendAuthRequest(url, body, username, true);
    }

    public void logIn() {
        if (!validateInput()) return;

        String username = cleanUsername();
        String email = usernameToEmail(username);
        String password = passwordInput.getText();
        setStatus("Logging in...", Color.WHITE);

        String url = "https://identitytoolkit.googleapis.com/v1/accounts:signInWithPassword?key=" + apiKey;
        String body = "{"
                + "\"email\":\"" + jsonEscape(email) + "\","
                + "\"password\":\"" + jsonEscape(password) + "\","
                + "\"returnSecureToken\":true"
                + "}";

        sendAuthRequest(url, body, username, false);
    }

    private void sendAuthRequest(
            String url,
            String body,
            final String username,
            final boolean creatingAccount
    ) {
        Net.HttpRequest request = new Net.HttpRequest(Net.HttpMethods.POST);
        request.setUrl(url);
        request.setHeader("Content-Type", "application/json");
        request.setContent(body);

        Gdx.net.sendHttpRequest(request, new Net.HttpResponseListener() {
            @Override
            public void handleHttpResponse(Net.HttpResponse response) {
                int status = response.getStatus().getStatusCode();
                String responseText = response.getResultAsString();

                if (status >= 200 && status < 300) {
                    JsonValue result = new JsonReader().parse(responseText);
                    final String uid = result.getString("localId", "");
                    final String idToken = result.getString("idToken", "");

                    if (uid.isEmpty() || idToken.isEmpty()) {
                        Gdx.app.postRunnable(() ->
                                setStatus("Firebase returned an incomplete response.", Color.RED));
                        return;
                    }

                    // Keep the signed-in player's identity and Firebase token
                    // so other screens (such as the leaderboard) can make
                    // authenticated Firestore requests.
                    Main.currentUsername = username;
                    Main.currentUid = uid;
                    Main.idToken = idToken;

                    if (creatingAccount) {
                        createUserProfile(username, uid, idToken);
                    } else {
                        Gdx.app.postRunnable(() -> {
                            setStatus("Login successful!", Color.GREEN);
                            goToMainMenu();
                        });
                    }
                } else {
                    final String message = readableAuthError(responseText, creatingAccount);
                    Gdx.app.postRunnable(() -> setStatus(message, Color.RED));
                }
            }

            @Override
            public void failed(Throwable t) {
                Gdx.app.postRunnable(() ->
                        setStatus("Connection error. Check your internet connection.", Color.RED));
                Gdx.app.error("Firebase Auth", "Authentication request failed.", t);
            }

            @Override
            public void cancelled() {
                Gdx.app.postRunnable(() ->
                        setStatus("Authentication request was cancelled.", Color.RED));
            }
        });
    }

    private void createUserProfile(String username, String uid, String idToken) {
        // Firestore receives the username only. The password stays with Firebase Auth.
        String url = "https://firestore.googleapis.com/v1/projects/"
                + projectId
                + "/databases/(default)/documents/users"
                + "?documentId=" + uid
                + "&key=" + apiKey;

        String body = "{"
                + "\"fields\":{"
                + "\"username\":{\"stringValue\":\"" + jsonEscape(username) + "\"}"
                + "}"
                + "}";

        Net.HttpRequest request = new Net.HttpRequest(Net.HttpMethods.POST);
        request.setUrl(url);
        request.setHeader("Content-Type", "application/json");
        request.setHeader("Authorization", "Bearer " + idToken);
        request.setContent(body);

        Gdx.net.sendHttpRequest(request, new Net.HttpResponseListener() {
            @Override
            public void handleHttpResponse(Net.HttpResponse response) {
                int status = response.getStatus().getStatusCode();
                if (status >= 200 && status < 300) {
                    Gdx.app.postRunnable(() -> {
                        setStatus("Account created!", Color.GREEN);
                        goToMainMenu();
                    });
                } else {
                    Gdx.app.postRunnable(() ->
                            setStatus("Account made, but username profile save failed. Check Firestore rules.", Color.RED));
                    Gdx.app.error("Firestore", "Profile save failed: " + response.getResultAsString());
                }
            }

            @Override
            public void failed(Throwable t) {
                Gdx.app.postRunnable(() ->
                        setStatus("Account made, but saving the username failed.", Color.RED));
                Gdx.app.error("Firestore", "Profile request failed.", t);
            }

            @Override
            public void cancelled() {
                Gdx.app.postRunnable(() ->
                        setStatus("Profile request cancelled.", Color.RED));
            }
        });
    }

    private String readableAuthError(String responseText, boolean creatingAccount) {
        try {
            JsonValue root = new JsonReader().parse(responseText);
            String error = root.get("error").getString("message", "UNKNOWN_ERROR");

            if ("EMAIL_EXISTS".equals(error)) return "That username is already taken.";
            if ("EMAIL_NOT_FOUND".equals(error)
                    || "INVALID_PASSWORD".equals(error)
                    || "INVALID_LOGIN_CREDENTIALS".equals(error)
                    || "INVALID_EMAIL".equals(error)) {
                return "Incorrect username or password.";
            }
            if ("WEAK_PASSWORD".equals(error)) return "Password must be at least 6 characters.";
            if ("TOO_MANY_ATTEMPTS_TRY_LATER".equals(error)) return "Too many attempts. Try again later.";

            return (creatingAccount ? "Create account failed: " : "Login failed: ") + error;
        } catch (Exception ignored) {
            return "Authentication failed. Check Firebase settings.";
        }
    }

    private String jsonEscape(String value) {
        return value.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r");
    }

    private void setStatus(String message, Color color) {
        statusMessage = message;
        statusColor = color;
    }

    private void goToMainMenu() {
        game.setScreen(new MenuScreen(game));
    }

    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
        updateLayout(width, height);
    }

    @Override public void pause() { }
    @Override public void resume() { }
    @Override public void hide() { }

    @Override
    public void dispose() {
        stage.dispose();
        skin.dispose();
        shapeRenderer.dispose();
        batch.dispose();
        font.dispose();
        fieldBackground.dispose();
        textFieldStyle.font.dispose();
    }
}
