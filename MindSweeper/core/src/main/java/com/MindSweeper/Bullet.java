package com.MindSweeper;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.math.Vector2;

public class Bullet {
    private Texture spriteTexture;
    private Sprite sprite;
    private Vector2 position = new Vector2();
    private Vector2 target;
    private Vector2 velocity = new Vector2();
    private float speed;
    private int bulletWidth;
    private int bulletHeight;

    public Bullet(String bulletType, float xPos, float yPos, float endXpos, float endYpos, float speed) {
        this.speed = speed;
        target = new Vector2(endXpos, endYpos);

        switch (bulletType) {
            case "smallCircle":
                spriteTexture = new Texture("redSmallCircle.png");
                sprite = new Sprite(spriteTexture);
                sprite.setScale(1.5f);
                break;

            case "bigCircle":
                spriteTexture = new Texture("bigCircle.png");
                sprite = new Sprite(spriteTexture);
                sprite.setScale(2f);
                break;
        }

        bulletWidth = (int)(sprite.getWidth() * sprite.getScaleX());
        bulletHeight = (int)(sprite.getHeight() * sprite.getScaleY());

        sprite.setSize(bulletWidth, bulletHeight);
        sprite.setPosition(xPos, yPos);
    }

    public void move(float delta) {
        position.set(sprite.getX(), sprite.getY());
        velocity.set(target).sub(position).nor();

        position.x += velocity.x * speed * delta;
        position.y += velocity.y * speed * delta;

        sprite.setPosition(position.x, position.y);
    }

    public void draw(com.badlogic.gdx.graphics.g2d.SpriteBatch batch) {
        sprite.draw(batch);
    }

    public float getY() {
        return sprite.getY();
    }

    public float getX() {
        return sprite.getX();
    }

    public int getBulletWidth() {
        return bulletWidth;
    }

    public int getBulletHeight() {
        return bulletHeight;
    }

    public boolean isOffScreen(float worldWidth, float worldHeight) {
        return sprite.getX() + bulletWidth < -200
                || sprite.getX() > worldWidth + 200
                || sprite.getY() + bulletHeight < -200
                || sprite.getY() > worldHeight + 200;
    }

    public void dispose() {
        spriteTexture.dispose();
    }
}