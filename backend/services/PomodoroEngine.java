package backend.services;

import backend.enumspack.SessionType;
import backend.enumspack.TimerState;
import backend.listener.TimerListener;

import java.util.Timer;
import java.util.TimerTask;

public class PomodoroEngine {

    private SessionType currentSessionType;
    private TimerState currentTimerState;
    private long remainingSeconds;

    private Timer timer;
    private final TimerListener listener;

    public PomodoroEngine(TimerListener listener) {

        this.listener = listener;
        this.currentTimerState = TimerState.IDLE;
        this.remainingSeconds = 0;
    }

    public void startFocusSession() {

        currentSessionType = SessionType.FOCUS;
        remainingSeconds = 25 * 60;
        currentTimerState = TimerState.IDLE;
    }

    public void startShortBreak() {

        currentSessionType = SessionType.SHORT_BREAK;
        remainingSeconds = 5 * 60;
        currentTimerState = TimerState.IDLE;
    }

    public void startLongBreak() {

        currentSessionType = SessionType.LONG_BREAK;
        remainingSeconds = 15 * 60;
        currentTimerState = TimerState.IDLE;
    }

    public void start() {

        if (remainingSeconds <= 0) {
            return;
        }

        currentTimerState = TimerState.RUNNING;

        timer = new Timer();

        timer.scheduleAtFixedRate(
                new TimerTask() {

                    @Override
                    public void run() {

                        if (remainingSeconds > 0) {

                            remainingSeconds--;

                            listener.onTick(
                                    remainingSeconds);

                        } else {

                            currentTimerState = TimerState.COMPLETED;

                            listener.OnSessionComplete();

                            timer.cancel();
                        }
                    }

                },
                0,
                1000);
    }

    public void pause() {

        if (timer != null) {

            timer.cancel();

            currentTimerState = TimerState.PAUSED;
        }
    }

    public void resume() {

        if (currentTimerState == TimerState.PAUSED) {

            start();
        }
    }

    public void reset() {

        if (timer != null) {
            timer.cancel();
        }

        remainingSeconds = 0;

        currentTimerState = TimerState.IDLE;
    }

    public long getRemainingSeconds() {
        return remainingSeconds;
    }

    public SessionType getCurrentSessionType() {
        return currentSessionType;
    }

    public TimerState getCurrentTimerState() {
        return currentTimerState;
    }
}