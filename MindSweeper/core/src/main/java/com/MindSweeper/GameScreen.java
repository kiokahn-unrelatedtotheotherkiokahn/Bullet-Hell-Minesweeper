package com.MindSweeper;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Net;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;
import com.badlogic.gdx.audio.Sound;

public class GameScreen implements Screen {

    private Sound deathSound;

    private float deathAnimationTime = 0f;
    private boolean deathAnimationStarted = false;

    private final float DEATH_ANIMATION_DURATION = 0.8f;

    private final int TILE_SIZE = 50;
    private int ROWS;
    private int COLS;
    private int MINES;
    private float PLAYER_SPEED;
    private int BULLET_SPAWN_TIME;
    private float bulletSpawnTimer;
    private float timer = 0;

    private int screenHeight;
    private int screenWidth;
    private float WORLD_WIDTH;
    private float WORLD_HEIGHT;

    // Firebase leaderboard settings
    private final String projectId = "bullet-hell-mindsweeper";
    private final String apiKey = "AIzaSyAArW5TOjaLAwIEY2Kh6Gt1MYlTds1q26o";
    private final String collection = "scores";
    private String documentId;
    private boolean scoreRequested;

    private final float PLAYER_SIZE = 24;

    private final Main game;
    private final Difficulty difficulty;

    private ShapeRenderer shapeRenderer;
    private SpriteBatch batch;
    private BitmapFont font;
    private OrthographicCamera camera;

    private final Vector3 mousePosition = new Vector3();

    private boolean[][] mines;
    private boolean[][] revealed;
    private boolean[][] flagged;

    private Vector2 player;

    private boolean gameOver;
    private boolean won;
    private int revealedCount;

    private Array<Bullet> bulletArray;
    int previousRandomPattern = 0;
    int currentRandomPattern = 0;
    int NUMBEROFBULLETPATTERNS = 3;
    Rectangle playerHitbox = new Rectangle();
    Rectangle bulletHitbox = new Rectangle();

    public GameScreen(Main game, Difficulty difficulty) {
        this.game = game;
        this.difficulty = difficulty;

        this.documentId = difficulty.name();
        ROWS = difficulty.rows;
        COLS = difficulty.cols;
        MINES = difficulty.mines;
        PLAYER_SPEED = difficulty.playerSpeed;
        BULLET_SPAWN_TIME = difficulty.bulletSpawnTime;
        bulletSpawnTimer = BULLET_SPAWN_TIME;

        WORLD_WIDTH = COLS * TILE_SIZE;
        WORLD_HEIGHT = ROWS * TILE_SIZE;

        bulletArray = new Array<>();

        shapeRenderer = new ShapeRenderer();
        batch = new SpriteBatch();
        font = new BitmapFont();
        font.getData().setScale(1.2f);

        camera = new OrthographicCamera();
        player = new Vector2();
        deathSound = Gdx.audio.newSound(
                Gdx.files.internal("freesound_community-dramatic-synth-echo-43970.mp3")
        );

        updateCamera(Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        newGame();
    }

    private void updateCamera(int width, int height) {

        if (width <= 0 || height <= 0) {
            return;
        }

        screenHeight = Gdx.graphics.getHeight();
        screenWidth = Gdx.graphics.getWidth();

        float aspect = (float) width / height;

        float viewWidth;
        float viewHeight;

        if (aspect >= 1) {
            viewHeight = WORLD_HEIGHT;
            viewWidth = WORLD_HEIGHT * aspect;
        } else {
            viewWidth = WORLD_WIDTH;
            viewHeight = WORLD_WIDTH / aspect;
        }

        camera.setToOrtho(false, viewWidth, viewHeight);

        camera.position.set(
                WORLD_WIDTH / 2f,
                WORLD_HEIGHT / 2f,
                0
        );

        camera.update();
    }

    // --------------------------------
    // NEW GAME
    // --------------------------------

    private void newGame() {

        mines = new boolean[ROWS][COLS];
        revealed = new boolean[ROWS][COLS];
        flagged = new boolean[ROWS][COLS];
        scoreRequested=false;

        deathAnimationStarted = false;
        deathAnimationTime = 0f;
        // Start in the exact center of the center tile.
        int centerRow = ROWS / 2;
        int centerCol = COLS / 2;

        player.set(
                (centerCol + 0.5f) * TILE_SIZE,
                (centerRow + 0.5f) * TILE_SIZE
        );
        timer = 0;
        gameOver = false;
        won = false;
        revealedCount = 0;

        // Place mines outside the diamond-shaped safe zone.
        int placedMines = 0;

        while (placedMines < MINES) {

            int row = MathUtils.random(0, ROWS - 1);
            int col = MathUtils.random(0, COLS - 1);

            if (isInSafeStar(row, col, centerRow, centerCol)) {
                continue;
            }

            if (!mines[row][col]) {
                mines[row][col] = true;
                placedMines++;
            }
        }
    }

    // --------------------------------
    // DIAMOND-SHAPED SAFE ZONE
    // --------------------------------

    private boolean isInSafeStar(
            int row,
            int col,
            int centerRow,
            int centerCol
    ) {

        int rowDistance = Math.abs(row - centerRow);
        int colDistance = Math.abs(col - centerCol);

        return rowDistance + colDistance <= 2;
    }

    // --------------------------------
    // RENDER
    // --------------------------------

    @Override
    public void render(float delta) {
        delta = Math.min(delta, 0.05f);

        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            game.setScreen(new MenuScreen(game));
            return;
        }

        Gdx.gl.glClearColor(
                0.08f, 0.08f, 0.11f, 1
        );

        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        if (!gameOver && !won) {
            timer += delta;
            bulletSpawnTimer -= delta;

            if (bulletSpawnTimer <= 0) {
                bulletSpawnTimer = BULLET_SPAWN_TIME;
                spawnBullets();
            }

            drawBoard();
            drawBullets();
            drawPlayer();
            drawUI();

            handleMovement(delta);
            handleMouseInput();
            checkPlayerTile();
            handleBulletMovement(delta);;
            checkBulletCollisions();
        }
        if (deathAnimationStarted
                && deathAnimationTime < DEATH_ANIMATION_DURATION) {
            deathAnimationTime = Math.min(
                    deathAnimationTime + delta,
                    DEATH_ANIMATION_DURATION
            );
        }
        camera.update();

        shapeRenderer.setProjectionMatrix(camera.combined);
        batch.setProjectionMatrix(camera.combined);



        //checkIfHit();
        // Restart after winning or losing.
        if (gameOver || won) {
            bulletArray.clear();
            if (Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) {
                newGame();
            }
        }
    }

    // --------------------------------
    // PLAYER MOVEMENT
    // --------------------------------

    private void handleMovement(float delta) {

        float moveX = 0;
        float moveY = 0;

        if (Gdx.input.isKeyPressed(Input.Keys.W)
                || Gdx.input.isKeyPressed(Input.Keys.UP)) {
            moveY++;
        }

        if (Gdx.input.isKeyPressed(Input.Keys.S)
                || Gdx.input.isKeyPressed(Input.Keys.DOWN)) {
            moveY--;
        }

        if (Gdx.input.isKeyPressed(Input.Keys.A)
                || Gdx.input.isKeyPressed(Input.Keys.LEFT)) {
            moveX--;
        }

        if (Gdx.input.isKeyPressed(Input.Keys.D)
                || Gdx.input.isKeyPressed(Input.Keys.RIGHT)) {
            moveX++;
        }

        Vector2 movement = new Vector2(moveX, moveY);

        // Prevent diagonal movement from being faster.
        if (movement.len() > 0) {
            movement.nor().scl(PLAYER_SPEED * delta);
            player.add(movement);
        }

        // Keep player inside the board.
        player.x = MathUtils.clamp(
                player.x,
                PLAYER_SIZE / 2,
                WORLD_WIDTH - PLAYER_SIZE / 2
        );

        player.y = MathUtils.clamp(
                player.y,
                PLAYER_SIZE / 2,
                WORLD_HEIGHT - PLAYER_SIZE / 2
        );
    }

    // --------------------------------
    // MOUSE CONTROLS
    // --------------------------------

    private void handleMouseInput() {

        mousePosition.set(
                Gdx.input.getX(),
                Gdx.input.getY(),
                0
        );

        camera.unproject(mousePosition);

        int col = (int)(mousePosition.x / TILE_SIZE);
        int row = (int)(mousePosition.y / TILE_SIZE);

        if (row < 0 || row >= ROWS
                || col < 0 || col >= COLS) {
            return;
        }

        // RIGHT CLICK = FLAG
        if (Gdx.input.isButtonJustPressed(Input.Buttons.RIGHT)) {

            if (!revealed[row][col]) {
                flagged[row][col] = !flagged[row][col];
            }
        }

        // LEFT CLICK = REVEAL
        if (Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) {

            if (!flagged[row][col]) {
                revealArea(row, col);
            }
        }
    }

    // --------------------------------
    // AUTOMATIC REVEAL
    // --------------------------------

    private void checkPlayerTile() {

        int col = (int)(player.x / TILE_SIZE);
        int row = (int)(player.y / TILE_SIZE);

        if (row < 0 || row >= ROWS
                || col < 0 || col >= COLS) {
            return;
        }

        // Don't reveal flagged tiles.
        if (flagged[row][col]) {
            return;
        }

        if (!revealed[row][col]) {
            revealArea(row, col);
        }
    }

    // --------------------------------
    // MINESWEEPER REVEALING
    // --------------------------------

    private void revealArea(int row, int col) {

        // Check boundaries.
        if (row < 0 || row >= ROWS
                || col < 0 || col >= COLS) {
            return;
        }

        // Don't reveal already revealed or flagged tiles.
        if (revealed[row][col] || flagged[row][col]) {
            return;
        }

        // Check for mine.
        if (mines[row][col]) {
            death();
            return;
        }

        // Reveal safe tile.
        revealed[row][col] = true;
        revealedCount++;

        int nearby = countNearbyMines(row, col);

        // Automatically reveal surrounding tiles
        // when there are no nearby mines.
        if (nearby == 0) {

            for (int r = -1; r <= 1; r++) {
                for (int c = -1; c <= 1; c++) {

                    if (r == 0 && c == 0) {
                        continue;
                    }

                    revealArea(row + r, col + c);
                }
            }
        }

        // Check win condition.
        if (revealedCount == ROWS * COLS - MINES) {
            won = true;
        }
    }

    public void death(){
        gameOver = true;
        if (!deathAnimationStarted) {
            deathAnimationStarted = true;
            deathAnimationTime = 0f;
            deathSound.play(0.8f);
        }
        // Reveal all mines.
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                if (mines[r][c]) {
                    revealed[r][c] = true;
                }
            }
        }
    }
    // --------------------------------
    // COUNT NEARBY MINES
    // --------------------------------

    private int countNearbyMines(int row, int col) {

        int count = 0;

        for (int r = -1; r <= 1; r++) {
            for (int c = -1; c <= 1; c++) {

                int checkRow = row + r;
                int checkCol = col + c;

                if (checkRow >= 0 && checkRow < ROWS
                        && checkCol >= 0 && checkCol < COLS) {

                    if (mines[checkRow][checkCol]) {
                        count++;
                    }
                }
            }
        }

        return count;
    }

    // --------------------------------
    // NUMBER COLORS
    // --------------------------------

    private Color getNumberColor(int number) {

        switch (number) {

            case 1:
                return Color.BLUE;

            case 2:
                return Color.GREEN;

            case 3:
                return Color.RED;

            case 4:
                return Color.PURPLE;

            case 5:
                return Color.ORANGE;

            default:
                return Color.BLACK;
        }
    }

    // --------------------------------
    // DRAW BOARD
    // --------------------------------

    private void drawBoard() {

        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {

                float x = col * TILE_SIZE;
                float y = row * TILE_SIZE;

                if (revealed[row][col]) {

                    if (mines[row][col]) {
                        shapeRenderer.setColor(Color.RED);
                    } else {
                        shapeRenderer.setColor(
                                0.55f, 0.55f, 0.58f, 1
                        );
                    }

                } else if (flagged[row][col]) {

                    shapeRenderer.setColor(
                            0.1f, 0.6f, 0.2f, 1
                    );

                } else {

                    shapeRenderer.setColor(
                            0.22f, 0.28f, 0.36f, 1
                    );
                }

                shapeRenderer.rect(
                        x + 1,
                        y + 1,
                        TILE_SIZE - 2,
                        TILE_SIZE - 2
                );
            }
        }

        shapeRenderer.end();

        // Draw numbers, flags, and mines.
        batch.begin();

        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {

                float x = col * TILE_SIZE + 20;
                float y = row * TILE_SIZE + 32;

                if (revealed[row][col]) {

                    if (mines[row][col]) {

                        font.setColor(Color.WHITE);
                        font.draw(batch, "M", x, y);

                    } else {

                        int nearby = countNearbyMines(row, col);

                        if (nearby > 0) {

                            font.setColor(getNumberColor(nearby));

                            font.draw(
                                    batch,
                                    String.valueOf(nearby),
                                    x,
                                    y
                            );
                        }
                    }

                } else if (flagged[row][col]) {

                    font.setColor(Color.WHITE);
                    font.draw(batch, "F", x, y);
                }
            }
        }

        batch.end();
    }

    // --------------------------------
    // DRAW PLAYER
    // --------------------------------

    private void drawPlayer() {

        // Draw the normal yellow player while alive.
        if (!deathAnimationStarted) {
            shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
            shapeRenderer.setColor(Color.GOLD);
            shapeRenderer.circle(
                    player.x,
                    player.y,
                    PLAYER_SIZE / 2
            );
            shapeRenderer.end();
            return;
        }

        // Animate the player disappearing and particles flying outward.
        float progress = Math.min(
                deathAnimationTime / DEATH_ANIMATION_DURATION,
                1f
        );
        float alpha = 1f - progress;

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        // Shrinking yellow center.
        float playerRadius = (PLAYER_SIZE / 2f) * (1f - progress);
        if (playerRadius > 0f) {
            shapeRenderer.setColor(1f, 0.8f, 0.05f, alpha);
            shapeRenderer.circle(player.x, player.y, playerRadius);
        }

        // Twelve particles spread out from the player's position.
        for (int i = 0; i < 12; i++) {
            float angle = i * 30f;
            float distance = 10f + progress * 48f;

            float particleX = player.x
                    + MathUtils.cosDeg(angle) * distance;
            float particleY = player.y
                    + MathUtils.sinDeg(angle) * distance;

            float particleSize = 2f + (1f - progress) * 3f;

            if (i % 2 == 0) {
                shapeRenderer.setColor(1f, 0.78f, 0.05f, alpha);
            } else {
                shapeRenderer.setColor(1f, 0.38f, 0.04f, alpha);
            }

            shapeRenderer.circle(particleX, particleY, particleSize);
        }

        shapeRenderer.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);
    }

    // --------------------------------
    // DRAW UI
    // --------------------------------

    private void drawUI() {

        batch.begin();

        font.setColor(Color.WHITE);

        font.draw(
                batch,
                "MINDSWEEPER - " + difficulty.name(),
                10,
                WORLD_HEIGHT - 20
        );

        font.draw(
                batch,
                "Revealed: " + revealedCount,
                10,
                WORLD_HEIGHT - 45
        );

        font.draw(
                batch,
                "Flags: " + countFlags(),
                10,
                WORLD_HEIGHT - 70
        );

        font.draw(
                batch,
                "WASD: Move | Right Click: Flag",
                10,
                WORLD_HEIGHT - 95
        );
        font.draw(batch, "Time: " + (int) timer, 5, WORLD_HEIGHT - 115);
        if (gameOver) {

            font.setColor(Color.RED);

            font.draw(
                    batch,
                    "GAME OVER! Press SPACE to restart | ESC: Menu",
                    350,
                    WORLD_HEIGHT / 2
            );

        } else if (won) {


            font.setColor(Color.GREEN);

            font.draw(
                    batch,
                    "YOU WIN! Press SPACE to restart | ESC: Menu",
                    350,
                    WORLD_HEIGHT / 2
            );
            font.draw(batch, "Final Time: " + (int) timer, WORLD_WIDTH/2 - 70, WORLD_HEIGHT/2 - 30);
            if (!scoreRequested) {
                scoreRequested = true;
                getScoreFromFirebase((int) timer);
            }

        }

        batch.end();
    }

    // --------------------------------
    // COUNT FLAGS
    // --------------------------------

    private int countFlags() {

        int count = 0;

        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {

                if (flagged[row][col]) {
                    count++;
                }
            }
        }

        return count;
    }

    // --------------------------------
    // SPAWN BULLET PATTERNS
    // --------------------------------


    public void spawnBullets() {
        while (previousRandomPattern == currentRandomPattern) {
            currentRandomPattern = (int)(Math.random() * NUMBEROFBULLETPATTERNS) + 1;
        }

        switch (currentRandomPattern) {
            case 1:
                for (int i = 1; i <= 10; i++) {
                    bulletArray.add(new Bullet(
                            "smallCircle",
                            WORLD_WIDTH + 50,
                            (WORLD_HEIGHT / 10f) * i,
                            -100,
                            (WORLD_HEIGHT / 10f) * i,
                            600
                    ));
                }
                break;

            case 2:
                bulletArray.add(new Bullet(
                        "smallCircle",
                        -50,
                        WORLD_HEIGHT / 2f,
                        WORLD_WIDTH + 100,
                        WORLD_HEIGHT / 2f,
                        300
                ));
                break;

            case 3:
                bulletArray.add(new Bullet(
                        "bigCircle",
                        -100,
                        -100,
                        WORLD_WIDTH + 100,
                        WORLD_HEIGHT + 100,
                        400
                ));
                bulletArray.add(new Bullet(
                        "bigCircle",
                        WORLD_WIDTH + 100,
                        -100,
                        -100,
                        WORLD_HEIGHT + 100,
                        400
                ));
                bulletArray.add(new Bullet(
                        "bigCircle",
                        WORLD_WIDTH + 100,
                        WORLD_HEIGHT + 100,
                        -100,
                        -100,
                        400
                ));
                bulletArray.add(new Bullet(
                        "bigCircle",
                        -100,
                        WORLD_HEIGHT + 100,
                        WORLD_WIDTH + 100,
                        -100,
                        400
                ));
                break;
        }

        previousRandomPattern = currentRandomPattern;
    }

    private void checkBulletCollisions() {
        playerHitbox.set(
                player.x - PLAYER_SIZE / 2f,
                player.y - PLAYER_SIZE / 2f,
                PLAYER_SIZE,
                PLAYER_SIZE
        );

        for (Bullet bullet : bulletArray) {
            bulletHitbox.set(
                    bullet.getX(),
                    bullet.getY(),
                    bullet.getBulletWidth(),
                    bullet.getBulletHeight()
            );

            if (playerHitbox.overlaps(bulletHitbox)) {
                death();
                return;
            }
        }
    }

    public void handleBulletMovement(float delta) {
        for (int i = bulletArray.size - 1; i >= 0; i--) {
            Bullet bullet = bulletArray.get(i);
            bullet.move(delta);

            if (bullet.isOffScreen(WORLD_WIDTH, WORLD_HEIGHT)) {
                bullet.dispose();
                bulletArray.removeIndex(i);
            }
        }
    }

    private void drawBullets() {
        batch.begin();
        for (Bullet bullet : bulletArray) {
            bullet.draw(batch);
        }
        batch.end();
    }

    // --------------------------------
    // FIREBASE GET SCORE
    // --------------------------------

    public void getScoreFromFirebase(int finalScore) {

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

                    // Read existing leaderboard scores.
                    // A value of 0 means an empty position.

                    int first = readScore(fields, "time1");
                    int second = readScore(fields, "time2");
                    int third = readScore(fields, "time3");


                    // Lower times are better.

                    if (first == 0 || finalScore < first) {

                        third = second;
                        second = first;
                        first = finalScore;

                    } else if (second == 0 || finalScore < second) {

                        third = second;
                        second = finalScore;

                    } else if (third == 0 || finalScore < third) {

                        third = finalScore;
                    }

                    // Upload the updated leaderboard.
                    updateScoreInFirebase(first, second, third);

                } else {

                    Gdx.app.log("Firebase",
                            "GET Error: " + status
                                    + " - " + httpResponse.getResultAsString());
                }
            }

            @Override
            public void failed(Throwable t) {
                Gdx.app.log("Firebase", "Connection Error", t);
            }

            @Override
            public void cancelled() {
                Gdx.app.log("Firebase", "Request Cancelled");
            }
        });
    }


    // --------------------------------
    // READ FIREBASE SCORE
    // --------------------------------

    private int readScore(JsonValue fields, String fieldName) {

        if (fields == null || fields.get(fieldName) == null) {
            return 0;
        }

        return Integer.parseInt(
                fields.get(fieldName).getString("integerValue")
        );
    }


    // --------------------------------
    // FIREBASE UPDATE SCORE
    // --------------------------------

    public void updateScoreInFirebase(int first, int second, int third) {

        String url = "https://firestore.googleapis.com/v1/projects/"
                + projectId
                + "/databases/(default)/documents/"
                + collection
                + "/"
                + documentId
                + "?key="
                + apiKey
                + "&updateMask.fieldPaths=time1"
                + "&updateMask.fieldPaths=time2"
                + "&updateMask.fieldPaths=time3";

        Net.HttpRequest request =
                new Net.HttpRequest(Net.HttpMethods.POST);

        request.setUrl(url);
        request.setHeader("Content-Type", "application/json");
        request.setHeader("X-HTTP-Method-Override", "PATCH");



        String jsonBody =
                "{"
                        + "\"fields\": {"
                        + "\"time1\": { \"integerValue\": \"" + first + "\" },"
                        + "\"time2\": { \"integerValue\": \"" + second + "\" },"
                        + "\"time3\": { \"integerValue\": \"" + third + "\" }"
                        + "}"
                        + "}";

        request.setContent(jsonBody);

        Gdx.net.sendHttpRequest(request, new Net.HttpResponseListener() {

            @Override
            public void handleHttpResponse(Net.HttpResponse httpResponse) {

                int status = httpResponse.getStatus().getStatusCode();

                if (status == 200) {

                    Gdx.app.log("Firebase",
                            "Leaderboard updated!"
                                    + "\n1st time: " + first
                                    + "\n2nd time: " + second
                                    + "\n3rd time: " + third);

                } else {

                    Gdx.app.log("Firebase",
                            "Update Error: " + status
                                    + " - " + httpResponse.getResultAsString());
                }
            }

            @Override
            public void failed(Throwable t) {
                Gdx.app.log("Firebase", "Connection Error", t);
            }

            @Override
            public void cancelled() {
                Gdx.app.log("Firebase", "Request Cancelled");
            }
        });
    }



    // --------------------------------
    // LIBGDX METHODS
    // --------------------------------

    @Override
    public void show() {
    }

    @Override
    public void hide() {
    }

    @Override
    public void resize(int width, int height) {
        if (width > 0 && height > 0) {
            updateCamera(width, height);
        }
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
