package com.MindSweeper;

public enum Difficulty {

    EASY(15, 15, 25, 240, 0.7),
    MEDIUM(21, 21, 50, 300, 1),
    HARD(25, 25, 100, 360, 2);

    public final int rows;
    public final int cols;
    public final int mines;
    public final float playerSpeed;
    public final double bulletDensity;

    Difficulty(int rows, int cols, int mines, float playerSpeed, double bulletDensity) {
        this.rows = rows;
        this.cols = cols;
        this.mines = mines;
        this.playerSpeed = playerSpeed;
        this.bulletDensity = bulletDensity;
    }
}
