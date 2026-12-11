package com.MindSweeper;

public enum Difficulty {

    EASY(15, 15, 25, 240, 0.7, 20),
    MEDIUM(21, 21, 50, 300, 1, 10),
    HARD(25, 25, 100, 360, 2, 7);

    public final int rows;
    public final int cols;
    public final int mines;
    public final float playerSpeed;
    public final double bulletDensity;
    public final int bulletSpawnTime;

    Difficulty(int rows, int cols, int mines, float playerSpeed, double bulletDensity, int bulletSpawnTime) {
        this.rows = rows;
        this.cols = cols;
        this.mines = mines;
        this.playerSpeed = playerSpeed;
        this.bulletDensity = bulletDensity;
        this.bulletSpawnTime = bulletSpawnTime;
    }
}
