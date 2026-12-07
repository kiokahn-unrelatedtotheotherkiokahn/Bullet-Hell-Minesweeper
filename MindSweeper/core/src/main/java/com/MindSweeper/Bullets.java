package com.MindSweeper;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;

import java.awt.*;

public class Bullets {
    private int selectedPattern = 0;
    private int previousPattern = 0;
    final int SMALLCIRCLEWIDTH = 32;
    final int SMALLCIRCLEHEIGHT = 32;
    Array<Sprite> bulletSprites = new Array<>();

    private void spawnSmallBullet(int xPos, int yPos, Vector2 direction, int speed)
    {
        Texture smallCircleTexture = new Texture("redSmallCircle.png");
        Sprite smallCircleSprite = new Sprite(smallCircleTexture);
        Rectangle smallCircleHitbox = new Rectangle();

    }

    public void randomBulletPattern(Difficulty difficulty)
    {
        double BULLETDENSITY = difficulty.bulletDensity;
        final int NUMBEROFPATTERNS = 2;
        while (selectedPattern == previousPattern) { // Stops same bullet pattern happening twice in a row
            selectedPattern = (int) (Math.random() * NUMBEROFPATTERNS);
        }



        previousPattern = selectedPattern;
    }



}
