package com.MindSweeper;

public enum Difficulty {

    EASY(15, 15, 25, 240),
    MEDIUM(21, 21, 50, 300),
    HARD(25, 25, 100, 360);

    public final int rows;
    public final int cols;
    public final int mines;
    public final float playerSpeed;

    Difficulty(int rows, int cols, int mines, float playerSpeed) {
        this.rows = rows;
        this.cols = cols;
        this.mines = mines;
        this.playerSpeed = playerSpeed;
    }
}
