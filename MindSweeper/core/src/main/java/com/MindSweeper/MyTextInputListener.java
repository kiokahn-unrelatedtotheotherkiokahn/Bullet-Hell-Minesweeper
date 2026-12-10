package com.MindSweeper;

import com.badlogic.gdx.Input;

public class MyTextInputListener implements Input.TextInputListener {
    private String userInputtedText;
    @Override
    public void input(String text) {
        userInputtedText = text;
        System.out.println(userInputtedText);
    }

    @Override
    public void canceled() {

    }

    public String getUserInputtedText(){
        return userInputtedText;
    }
}
