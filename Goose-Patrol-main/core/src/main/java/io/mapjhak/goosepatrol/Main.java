package io.mapjhak.goosepatrol;

import com.badlogic.gdx.Game;

import io.mapjhak.goosepatrol.screens.TitleScreen;

/** {@link com.badlogic.gdx.ApplicationListener} implementation shared by all platforms. */
public class Main extends Game {
    @Override
    public void create() {
        setScreen(new TitleScreen(this));
    }

    @Override
    public void dispose() {
        super.dispose();
        getScreen().dispose();
    }
}
