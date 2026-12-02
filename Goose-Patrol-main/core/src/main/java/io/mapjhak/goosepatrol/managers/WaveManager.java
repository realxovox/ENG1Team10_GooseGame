package io.mapjhak.goosepatrol.managers;

import io.mapjhak.goosepatrol.components.Wave;

/**
 * WaveManager controls the waves mechanic of the game, handling timings and
 * the placement of geese for each wave.
 */

public class WaveManager {

    /**
     * Length of each wave
     */
    private static final float WAVE_DURATION = 60f;
    
    private GooseManager gooseManager;
    private Wave[] waves = Wave.values();
    private int currentWave = -1;
    private float timePassed = 0f;
    private boolean gameFinished = false;

    /**
     * The length of the countdown
     */
    private static final float COMPLETED_COUNTDOWN = 10f;
    /**
     * How long the "Incoming!" text is visible for
     */
    private static final float INCOMING_DURATION = 3f;

    private boolean waveCleared = false;
    private String message = "";
    private float messageTimer = 0f;
    private boolean showCountdown = false;


    public WaveManager(GooseManager gooseManager) {
        this.gooseManager = gooseManager;
    }

    /**
     * Starts the current wave
     */
    public void start() {
        if (currentWave != -1) {
            return;
        }

        currentWave = 0;
        if (DebugManager.debugMode) System.out.println("Current wave: " + getWaveNumber());
        gooseManager.spawnWave(waves[currentWave]);
    }

    /**
     * Updates the wave managemer's state
     * @param dt time since last frame
     */
    public void update(float dt) {
        // if the game hasny started or is already finished do nothing
        if (currentWave == -1 || gameFinished) {
            return;
        }

        timePassed += dt;
        messageTimer -= dt;

        // all geese gone before the next wave is due
        if (!waveCleared && gooseManager.isClear()) {
            // cap @ 5
            if (currentWave == waves.length - 1) {
                gameFinished = true;
                return;
            }

            waveCleared = true;
            message = "Wave " + getWaveNumber() + " Completed!";
            messageTimer = Math.min(COMPLETED_COUNTDOWN, WAVE_DURATION - timePassed);
            showCountdown = true;
        }

        
        // next wave only ever starts on schedule, cleared or not
        boolean countdownOver = waveCleared && messageTimer <= 0f;
        if (timePassed < WAVE_DURATION && !countdownOver) {
            return;
        }

        // cap @ 5
        if (currentWave == waves.length - 1) {
            return;
        }

        // go to next wave
        currentWave++;
        timePassed = 0.f;
        waveCleared = false;
        message = "Wave " + getWaveNumber() + " Incoming!";
        messageTimer = INCOMING_DURATION;
        showCountdown = false;
        if (DebugManager.debugMode) System.out.println("Current wave: " + getWaveNumber()); // debug
        gooseManager.spawnWave(waves[currentWave]);
    }

    /**
     * @return the appropriate wave message (or empty string if there shouldn't be anything)
     */
    public String getMessage() {
        if (messageTimer <= 0f) {
            return "";
        }

        if (showCountdown) {
            return message + " " + (int) Math.ceil(messageTimer);
        }

        return message;
    }

    /**
     * @return the wave number (currentWave + 1)
     */
    public int getWaveNumber() {
        return currentWave + 1;
    }


    public float getRemainingTime() {
        // stop it going negative
        if (WAVE_DURATION - timePassed < 0) {
            return 0f;
        }

        return WAVE_DURATION - timePassed;
    }


    public boolean isFinished() {
        return gameFinished;
    }
}