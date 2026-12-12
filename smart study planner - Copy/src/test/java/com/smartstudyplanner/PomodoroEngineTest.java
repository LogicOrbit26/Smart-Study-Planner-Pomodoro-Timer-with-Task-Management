package com.smartstudyplanner;

import com.smartstudyplanner.backend.model.UserSettings;
import com.smartstudyplanner.backend.timer.PomodoroEngine;
import com.smartstudyplanner.backend.timer.SessionType;
import com.smartstudyplanner.backend.timer.TimerListener;
import com.smartstudyplanner.backend.timer.TimerState;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class PomodoroEngineTest {

    @Test
    void testStartPauseResumeResetAndCompletionCycle() throws InterruptedException {
        PomodoroEngine engine = new PomodoroEngine(UserSettings.defaults());
        engine.setCustomDurationsSeconds(1, 1, 1, 2);

        AtomicInteger completedFocusCount = new AtomicInteger(0);
        CountDownLatch firstCompletion = new CountDownLatch(1);
        CountDownLatch secondCompletion = new CountDownLatch(2);

        engine.addListener(new TimerListener() {
            @Override
            public void onTick(long remainingSeconds, long totalSeconds, SessionType sessionType, TimerState state) {
            }

            @Override
            public void onSessionCompleted(SessionType completedType, LocalDateTime startTime,
                                           LocalDateTime endTime, long durationSeconds) {
                if (completedType == SessionType.FOCUS) {
                    completedFocusCount.incrementAndGet();
                    firstCompletion.countDown();
                    secondCompletion.countDown();
                }
            }

            @Override
            public void onStateChanged(TimerState newState, SessionType sessionType) {
            }

            @Override
            public void onCycleAdvanced(SessionType nextSessionType, int completedFocusInCycle) {
            }
        });

        // 5, 6, 7, 8. Start -> Pause -> Resume -> Reset (no completion recorded)
        engine.start();
        assertEquals(TimerState.RUNNING, engine.getState());
        engine.pause();
        assertEquals(TimerState.PAUSED, engine.getState());
        engine.resume();
        assertEquals(TimerState.RUNNING, engine.getState());
        engine.reset();
        assertEquals(TimerState.IDLE, engine.getState());
        assertEquals(0, completedFocusCount.get());

        // 9 & 18. Complete 1st focus session (1s) -> advances to SHORT_BREAK
        engine.start();
        assertTrue(firstCompletion.await(3, TimeUnit.SECONDS));
        Thread.sleep(150);
        assertEquals(1, completedFocusCount.get());
        assertEquals(SessionType.SHORT_BREAK, engine.getCurrentSessionType());

        // Skip short break -> back to FOCUS, complete 2nd focus -> advances to LONG_BREAK (sessionsBeforeLong=2)
        engine.skipSession();
        assertEquals(SessionType.FOCUS, engine.getCurrentSessionType());
        engine.start();
        assertTrue(secondCompletion.await(3, TimeUnit.SECONDS));
        Thread.sleep(150);
        assertEquals(2, completedFocusCount.get());
        assertEquals(SessionType.LONG_BREAK, engine.getCurrentSessionType());

        engine.shutdown();
    }
}
