package com.MindSweeper;

public enum Difficulty {

    EASY(15, 15, 25, 240,20),
    MEDIUM(21, 21, 50, 300,10),
    HARD(25, 25, 100, 360,5);

    public final int rows;
    public final int cols;
    public final int mines;
    public final float playerSpeed;
    public final int bulletSpawnTime;

    Difficulty(int rows, int cols, int mines, float playerSpeed, int bulletSpawnTime) {
        this.rows = rows;
        this.cols = cols;
        this.mines = mines;
        this.playerSpeed = playerSpeed;
        this.bulletSpawnTime = bulletSpawnTime;
    }
}
