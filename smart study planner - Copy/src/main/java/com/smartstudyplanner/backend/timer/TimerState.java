package com.smartstudyplanner.backend.timer;

/**
 * Represents the lifecycle state of the Pomodoro timer.
 */
public enum TimerState {
    IDLE("Ready"),
    RUNNING("Running"),
    PAUSED("Paused");

    private final String displayName;

    TimerState(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
