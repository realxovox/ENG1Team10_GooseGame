package io.mapjhak.goosepatrol.components;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;

/**
 * SfxMusic stores {@link com.badlogic.gdx.audio.Sound} objects for sound effects,
 * and a {@link com.badlogic.gdx.audio.Music} object for the music
 */
public class SfxMusic {
    public static final Sound honk = Gdx.audio.newSound(Gdx.files.internal("sfx/honk.wav"));
    public static final Sound itemLand = Gdx.audio.newSound(Gdx.files.internal("sfx/item-land.wav"));
    public static final Sound itemThrow = Gdx.audio.newSound(Gdx.files.internal("sfx/item-throw.wav"));
    public static final Sound studentFluster = Gdx.audio.newSound(Gdx.files.internal("sfx/student-fluster.wav"));
    public static final Sound studentHit = Gdx.audio.newSound(Gdx.files.internal("sfx/student-hit.wav"));
    public static final Sound studentConsume = Gdx.audio.newSound(Gdx.files.internal("sfx/student-consume.wav"));
    public static final Sound rubber = Gdx.audio.newSound(Gdx.files.internal("sfx/rubber.wav"));

    public static final Music gameMusic = Gdx.audio.newMusic(Gdx.files.internal("music/gleese.wav"));
}
