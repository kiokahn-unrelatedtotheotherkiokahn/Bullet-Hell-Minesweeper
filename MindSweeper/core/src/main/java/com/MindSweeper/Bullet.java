package com.MindSweeper;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;

public class Bullet {
    SpriteBatch batch = new SpriteBatch();
    private Texture spriteTexture;
    private Sprite sprite;
    private Vector2 position = new Vector2();
    private Vector2 target;
    private Vector2 velocity = new Vector2();
    private int endXpos;
    private int endYPos;
    private int speed;
    private float delta;
    private int bulletWidth;
    private int bulletHeight;



    public Bullet (String bulletType, int xPos, int yPos, int endXpos, int endYpos, int speed) {
        this.speed = speed;
        target = new Vector2(endXpos, endYpos);
        switch (bulletType){
            case "smallCircle":
                spriteTexture = new Texture("redSmallCircle.png");
                sprite = new Sprite(spriteTexture);
                sprite.setScale(1.5f);
                bulletWidth = 32;
                bulletHeight = 32;
                break;
            case "bigCircle":
                spriteTexture = new Texture("bigCircle.png");
                sprite = new Sprite(spriteTexture);
                sprite.setScale(2f);
                bulletWidth = 128;
                bulletHeight = 128;
                break;
        }
        sprite.setPosition(xPos, yPos);
    }

    public void move(){
        delta = Gdx.graphics.getDeltaTime();
        position.set(sprite.getX(), sprite.getY());
        velocity.set(target).sub(position).nor();
        position.x += velocity.x * speed * delta;
        position.y += velocity.y * speed * delta;
        sprite.setPosition(position.x, position.y);

        batch.begin();
        sprite.draw(batch);
        batch.end();
    }

    public float getY(){
        return sprite.getY();
    }

    public float getX(){
        return sprite.getX();
    }

    public int getBulletWidth(){
        return bulletWidth;
    }

    public int getBulletHeight(){
        return bulletHeight;
    }
}
