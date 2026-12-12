package com.smartstudyplanner.backend.timer;

import java.time.LocalDateTime;

/**
 * Callback interface for PomodoroEngine events.
 * Implementations are invoked on background threads unless wrapped by the UI.
 */
public interface TimerListener {

    /**
     * Called periodically while the timer is running or when reset/initialized.
     */
    void onTick(long remainingSeconds, long totalSeconds, SessionType sessionType, TimerState state);

    /**
     * Called when a timer session finishes naturally.
     */
    void onSessionCompleted(SessionType completedType, LocalDateTime startTime, LocalDateTime endTime, long durationSeconds);

    /**
     * Called when the timer transitions between IDLE, RUNNING, and PAUSED.
     */
    void onStateChanged(TimerState newState, SessionType sessionType);

    /**
     * Called when the timer advances to the next session type in the cycle.
     */
    void onCycleAdvanced(SessionType nextSessionType, int completedFocusInCycle);
}
