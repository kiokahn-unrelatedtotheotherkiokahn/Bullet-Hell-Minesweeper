package com.MindSweeper;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.utils.Array;

import java.awt.*;

public class Bullet {
    private int selectedPattern = 0;
    private int previousPattern = 0;
    final int SMALLCIRCLEWIDTH = 32;
    final int SMALLCIRCLEHEIGHT = 32;
    final int KNIFEWIDTH = 46;
    final int KNIFEHEIGHT = 82;
    final int BIGCIRCLEWIDTH = 124;
    final int BIGCIRCLEHEIGHT = 124;
    Array<Sprite> bulletSprites = new Array<>();

    // JUST IGNORE EVERYTHING IN THIS CLASS FOR NOW UNTIL I FIX IT



    public void bullet(int endXpos, int endYpos, int speed){

    }

    private void spawnSmallBullet(float xPos, int yPos, int endXpos, int endYpos, int speed)
    {
        Texture smallCircleTexture = new Texture("redSmallCircle.png");
        Sprite smallCircleSprite = new Sprite(smallCircleTexture);
        Rectangle smallCircleHitbox = new Rectangle();
        smallCircleSprite.setX(xPos);
        smallCircleSprite.setY(yPos);


        bulletSprites.add(smallCircleSprite);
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
