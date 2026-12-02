package com.MindSweeper;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Screen;

public class Main extends Game {

    @Override
    public void create() {
        setScreen(new MenuScreen(this));
    }

    // Dispose the previous screen when switching to a new one.
    @Override
    public void setScreen(Screen screen) {
        Screen previous = getScreen();
        super.setScreen(screen);

        if (previous != null && previous != screen) {
            previous.dispose();
        }
    }

    @Override
    public void dispose() {
        super.dispose();
    }
}
