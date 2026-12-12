package com.smartstudyplanner.backend.timer;

import com.smartstudyplanner.backend.model.UserSettings;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

/**
 * Thread-safe Pomodoro timer engine backed by ScheduledExecutorService and monotonic nanoTime tracking.
 * Never blocks the Swing EDT and prevents drift caused by UI refresh delays.
 */
public class PomodoroEngine {

    private final ScheduledExecutorService scheduler;
    private final List<TimerListener> listeners = new CopyOnWriteArrayList<>();

    private ScheduledFuture<?> tickTask;
    private TimerState state = TimerState.IDLE;
    private SessionType currentSessionType = SessionType.FOCUS;

    private long focusDurationSeconds = 25 * 60L;
    private long shortBreakDurationSeconds = 5 * 60L;
    private long longBreakDurationSeconds = 15 * 60L;
    private int sessionsBeforeLongBreak = 4;

    private int completedFocusInCycle = 0;
    private long totalSessionSeconds = focusDurationSeconds;
    private long remainingMillis = focusDurationSeconds * 1000L;
    private long targetEndNano = 0L;
    private LocalDateTime activeSessionStartTime;

    public PomodoroEngine(UserSettings settings) {
        this.scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "pomodoro-timer-engine");
            t.setDaemon(true);
            return t;
        });
        applySettings(settings);
    }

    public synchronized void applySettings(UserSettings settings) {
        if (settings == null) {
            return;
        }
        this.focusDurationSeconds = Math.max(1, settings.getFocusDurationMinutes()) * 60L;
        this.shortBreakDurationSeconds = Math.max(1, settings.getShortBreakDurationMinutes()) * 60L;
        this.longBreakDurationSeconds = Math.max(1, settings.getLongBreakDurationMinutes()) * 60L;
        this.sessionsBeforeLongBreak = Math.max(1, settings.getSessionsBeforeLongBreak());

        if (state == TimerState.IDLE) {
            this.totalSessionSeconds = getDurationForType(currentSessionType);
            this.remainingMillis = this.totalSessionSeconds * 1000L;
            notifyTick();
        }
    }

    /**
     * Allows exact second-level durations for testing short Pomodoro cycles.
     */
    public synchronized void setCustomDurationsSeconds(long focusSec, long shortBreakSec, long longBreakSec, int sessionsBeforeLong) {
        this.focusDurationSeconds = Math.max(1, focusSec);
        this.shortBreakDurationSeconds = Math.max(1, shortBreakSec);
        this.longBreakDurationSeconds = Math.max(1, longBreakSec);
        this.sessionsBeforeLongBreak = Math.max(1, sessionsBeforeLong);
        if (state == TimerState.IDLE) {
            this.totalSessionSeconds = getDurationForType(currentSessionType);
            this.remainingMillis = this.totalSessionSeconds * 1000L;
            notifyTick();
        }
    }

    public void addListener(TimerListener listener) {
        if (listener != null) {
            listeners.add(listener);
        }
    }

    public void removeListener(TimerListener listener) {
        listeners.remove(listener);
    }

    public synchronized void start() {
        if (state == TimerState.RUNNING) {
            return;
        }
        if (state == TimerState.IDLE) {
            this.totalSessionSeconds = getDurationForType(currentSessionType);
            this.remainingMillis = this.totalSessionSeconds * 1000L;
            this.activeSessionStartTime = LocalDateTime.now();
        }
        this.targetEndNano = System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(remainingMillis);
        this.state = TimerState.RUNNING;
        startTickLoop();
        notifyStateChanged();
        notifyTick();
    }

    public synchronized void pause() {
        if (state != TimerState.RUNNING) {
            return;
        }
        updateRemainingFromClock();
        stopTickLoop();
        this.state = TimerState.PAUSED;
        notifyStateChanged();
        notifyTick();
    }

    public synchronized void resume() {
        if (state != TimerState.PAUSED) {
            return;
        }
        start();
    }

    public synchronized void reset() {
        stopTickLoop();
        this.state = TimerState.IDLE;
        this.activeSessionStartTime = null;
        this.totalSessionSeconds = getDurationForType(currentSessionType);
        this.remainingMillis = this.totalSessionSeconds * 1000L;
        notifyStateChanged();
        notifyTick();
    }

    /**
     * Skips the current session without recording an incomplete focus session as completed.
     */
    public synchronized void skipSession() {
        stopTickLoop();
        this.state = TimerState.IDLE;
        this.activeSessionStartTime = null;
        advanceSessionType(false);
        notifyStateChanged();
        notifyTick();
    }

    public synchronized void selectSessionType(SessionType type) {
        if (type == null || state == TimerState.RUNNING) {
            return;
        }
        stopTickLoop();
        this.currentSessionType = type;
        this.state = TimerState.IDLE;
        this.activeSessionStartTime = null;
        this.totalSessionSeconds = getDurationForType(type);
        this.remainingMillis = this.totalSessionSeconds * 1000L;
        notifyStateChanged();
        notifyTick();
    }

    public synchronized TimerState getState() {
        return state;
    }

    public synchronized SessionType getCurrentSessionType() {
        return currentSessionType;
    }

    public synchronized long getRemainingSeconds() {
        return (long) Math.ceil(remainingMillis / 1000.0);
    }

    public synchronized long getTotalSessionSeconds() {
        return totalSessionSeconds;
    }

    public synchronized int getCompletedFocusInCycle() {
        return completedFocusInCycle;
    }

    public synchronized int getSessionsBeforeLongBreak() {
        return sessionsBeforeLongBreak;
    }

    public synchronized void shutdown() {
        stopTickLoop();
        scheduler.shutdownNow();
    }

    private void startTickLoop() {
        stopTickLoop();
        tickTask = scheduler.scheduleAtFixedRate(this::onSchedulerTick, 100, 200, TimeUnit.MILLISECONDS);
    }

    private void stopTickLoop() {
        if (tickTask != null) {
            tickTask.cancel(false);
            tickTask = null;
        }
    }

    private void onSchedulerTick() {
        SessionType completedType = null;
        LocalDateTime startCopy = null;
        LocalDateTime endCopy = null;
        long durationCopy = 0L;

        synchronized (this) {
            if (state != TimerState.RUNNING) {
                return;
            }
            updateRemainingFromClock();
            if (remainingMillis <= 0) {
                stopTickLoop();
                remainingMillis = 0;
                state = TimerState.IDLE;
                completedType = currentSessionType;
                startCopy = activeSessionStartTime != null
                        ? activeSessionStartTime
                        : LocalDateTime.now().minusSeconds(totalSessionSeconds);
                endCopy = LocalDateTime.now();
                durationCopy = totalSessionSeconds;
                activeSessionStartTime = null;
            } else {
                notifyTick();
                return;
            }
        }

        // Notify listeners outside the lock to avoid deadlocks with UI callbacks
        for (TimerListener listener : listeners) {
            listener.onSessionCompleted(completedType, startCopy, endCopy, durationCopy);
        }

        synchronized (this) {
            advanceSessionType(completedType == SessionType.FOCUS);
            notifyStateChanged();
            notifyTick();
        }
    }

    private void updateRemainingFromClock() {
        long nanosLeft = targetEndNano - System.nanoTime();
        this.remainingMillis = Math.max(0L, TimeUnit.NANOSECONDS.toMillis(nanosLeft));
    }

    private void advanceSessionType(boolean countCompletedFocus) {
        if (currentSessionType == SessionType.FOCUS) {
            if (countCompletedFocus) {
                completedFocusInCycle++;
            }
            if (completedFocusInCycle >= sessionsBeforeLongBreak) {
                currentSessionType = SessionType.LONG_BREAK;
            } else {
                currentSessionType = SessionType.SHORT_BREAK;
            }
        } else {
            if (currentSessionType == SessionType.LONG_BREAK) {
                completedFocusInCycle = 0;
            }
            currentSessionType = SessionType.FOCUS;
        }

        this.totalSessionSeconds = getDurationForType(currentSessionType);
        this.remainingMillis = this.totalSessionSeconds * 1000L;

        for (TimerListener listener : listeners) {
            listener.onCycleAdvanced(currentSessionType, completedFocusInCycle);
        }
    }

    private long getDurationForType(SessionType type) {
        return switch (type) {
            case FOCUS -> focusDurationSeconds;
            case SHORT_BREAK -> shortBreakDurationSeconds;
            case LONG_BREAK -> longBreakDurationSeconds;
        };
    }

    private void notifyTick() {
        long remSec = getRemainingSeconds();
        long totSec = totalSessionSeconds;
        SessionType type = currentSessionType;
        TimerState st = state;
        for (TimerListener listener : listeners) {
            listener.onTick(remSec, totSec, type, st);
        }
    }

    private void notifyStateChanged() {
        TimerState st = state;
        SessionType type = currentSessionType;
        for (TimerListener listener : listeners) {
            listener.onStateChanged(st, type);
        }
    }
}
