package backend.listener;
public interface TimerListener {
    void onTick(long remainingSeconds);
    void OnSessionComplete();
    
}