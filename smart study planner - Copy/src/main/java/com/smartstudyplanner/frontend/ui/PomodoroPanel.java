package com.smartstudyplanner.frontend.ui;

import com.smartstudyplanner.backend.model.StudyTask;
import com.smartstudyplanner.backend.model.StudyTask.TaskStatus;
import com.smartstudyplanner.backend.service.AnalyticsService;
import com.smartstudyplanner.backend.service.SessionService;
import com.smartstudyplanner.backend.service.SettingsService;
import com.smartstudyplanner.backend.service.TaskService;
import com.smartstudyplanner.backend.timer.PomodoroEngine;
import com.smartstudyplanner.backend.timer.SessionType;
import com.smartstudyplanner.backend.timer.TimerListener;
import com.smartstudyplanner.backend.timer.TimerState;
import com.smartstudyplanner.frontend.components.CircularTimerView;
import com.smartstudyplanner.frontend.components.RoundedCardPanel;
import com.smartstudyplanner.frontend.components.StyledButton;
import com.smartstudyplanner.util.ThemeManager;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagLayout;
import java.awt.Toolkit;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Interactive Pomodoro Timer view with circular progress, task selection, cycle tracking, and thread-safe updates.
 */
public class PomodoroPanel extends JPanel implements TimerListener {

    private static final String GENERAL_STUDY_LABEL = "General Study (No Specific Task)";

    private final PomodoroEngine engine;
    private final TaskService taskService;
    private final SessionService sessionService;
    private final AnalyticsService analyticsService;
    private final SettingsService settingsService;
    private final MainFrame mainFrame;

    private final JLabel headerTitle = new JLabel("Pomodoro Focus Timer");
    private final JComboBox<Object> taskSelector = new JComboBox<>();
    private final JLabel selectedTaskLabel = new JLabel("Selected Task: General Study");
    private final JLabel completedCountLabel = new JLabel("Completed Pomodoros: 0");
    private final JLabel cycleInfoLabel = new JLabel("Cycle: 0 / 4 before Long Break");

    private final CircularTimerView circularTimerView = new CircularTimerView();

    private final StyledButton focusTabBtn = new StyledButton("Focus", StyledButton.Variant.PRIMARY);
    private final StyledButton shortBreakBtn = new StyledButton("Short Break", StyledButton.Variant.OUTLINE);
    private final StyledButton longBreakBtn = new StyledButton("Long Break", StyledButton.Variant.OUTLINE);

    private final StyledButton startPauseBtn = new StyledButton("Start Focus", StyledButton.Variant.PRIMARY);
    private final StyledButton resetBtn = new StyledButton("Reset", StyledButton.Variant.OUTLINE);
    private final StyledButton skipBtn = new StyledButton("Skip Session", StyledButton.Variant.SECONDARY);

    public PomodoroPanel(PomodoroEngine engine, TaskService taskService, SessionService sessionService,
                         AnalyticsService analyticsService, SettingsService settingsService, MainFrame mainFrame) {
        this.engine = engine;
        this.taskService = taskService;
        this.sessionService = sessionService;
        this.analyticsService = analyticsService;
        this.settingsService = settingsService;
        this.mainFrame = mainFrame;

        setLayout(new BorderLayout(0, 16));
        setBorder(new EmptyBorder(24, 28, 24, 28));
        buildUI();
        engine.addListener(this);
        applyTheme();
        refreshData();
        syncInitialTimerView();
    }

    private void buildUI() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        headerTitle.setFont(ThemeManager.FONT_TITLE);
        header.add(headerTitle, BorderLayout.WEST);

        // Center card
        JPanel centerWrapper = new JPanel(new GridBagLayout());
        centerWrapper.setOpaque(false);

        RoundedCardPanel timerCard = new RoundedCardPanel(new BorderLayout(0, 18), 26);
        timerCard.setPreferredSize(new Dimension(560, 560));

        // Top controls inside card: Mode switcher + Task selector
        JPanel topControls = new JPanel();
        topControls.setLayout(new BoxLayout(topControls, BoxLayout.Y_AXIS));
        topControls.setOpaque(false);

        JPanel modeSwitchRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        modeSwitchRow.setOpaque(false);
        focusTabBtn.addActionListener(e -> switchSessionType(SessionType.FOCUS));
        shortBreakBtn.addActionListener(e -> switchSessionType(SessionType.SHORT_BREAK));
        longBreakBtn.addActionListener(e -> switchSessionType(SessionType.LONG_BREAK));
        modeSwitchRow.add(focusTabBtn);
        modeSwitchRow.add(shortBreakBtn);
        modeSwitchRow.add(longBreakBtn);

        JPanel taskRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 6));
        taskRow.setOpaque(false);
        JLabel taskPrompt = new JLabel("Study Task:");
        taskPrompt.setFont(ThemeManager.FONT_BODY_BOLD);
        taskSelector.setPreferredSize(new Dimension(310, 32));
        taskSelector.addActionListener(e -> updateSelectedTaskLabel());
        taskRow.add(taskPrompt);
        taskRow.add(taskSelector);

        topControls.add(modeSwitchRow);
        topControls.add(Box.createVerticalStrut(10));
        topControls.add(taskRow);

        // Center circular timer
        JPanel ringBox = new JPanel(new BorderLayout());
        ringBox.setOpaque(false);
        ringBox.add(circularTimerView, BorderLayout.CENTER);

        // Info + Buttons at bottom
        JPanel bottomBox = new JPanel();
        bottomBox.setLayout(new BoxLayout(bottomBox, BoxLayout.Y_AXIS));
        bottomBox.setOpaque(false);

        selectedTaskLabel.setFont(ThemeManager.FONT_BODY_BOLD);
        selectedTaskLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        completedCountLabel.setFont(ThemeManager.FONT_BODY);
        completedCountLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        cycleInfoLabel.setFont(ThemeManager.FONT_SMALL);
        cycleInfoLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 6));
        btnRow.setOpaque(false);
        startPauseBtn.addActionListener(e -> handleStartPauseResume());
        resetBtn.addActionListener(e -> engine.reset());
        skipBtn.addActionListener(e -> engine.skipSession());

        btnRow.add(startPauseBtn);
        btnRow.add(resetBtn);
        btnRow.add(skipBtn);

        bottomBox.add(selectedTaskLabel);
        bottomBox.add(Box.createVerticalStrut(4));
        bottomBox.add(completedCountLabel);
        bottomBox.add(Box.createVerticalStrut(2));
        bottomBox.add(cycleInfoLabel);
        bottomBox.add(Box.createVerticalStrut(12));
        bottomBox.add(btnRow);

        timerCard.add(topControls, BorderLayout.NORTH);
        timerCard.add(ringBox, BorderLayout.CENTER);
        timerCard.add(bottomBox, BorderLayout.SOUTH);

        centerWrapper.add(timerCard);

        add(header, BorderLayout.NORTH);
        add(centerWrapper, BorderLayout.CENTER);
    }

    private void switchSessionType(SessionType type) {
        if (engine.getState() == TimerState.RUNNING) {
            mainFrame.showToast("Pause or reset the running timer before switching session type.", true);
            return;
        }
        engine.selectSessionType(type);
        updateModeButtons(type);
    }

    private void handleStartPauseResume() {
        TimerState state = engine.getState();
        switch (state) {
            case IDLE -> engine.start();
            case RUNNING -> engine.pause();
            case PAUSED -> engine.resume();
        }
    }

    public void selectTask(StudyTask task) {
        refreshData();
        if (task != null) {
            for (int i = 0; i < taskSelector.getItemCount(); i++) {
                Object item = taskSelector.getItemAt(i);
                if (item instanceof StudyTask st && st.getId().equals(task.getId())) {
                    taskSelector.setSelectedIndex(i);
                    break;
                }
            }
        }
        updateSelectedTaskLabel();
    }

    public void refreshData() {
        Object previous = taskSelector.getSelectedItem();
        taskSelector.removeAllItems();
        taskSelector.addItem(GENERAL_STUDY_LABEL);

        List<StudyTask> tasks = taskService.getAllTasks();
        for (StudyTask t : tasks) {
            if (t.getStatus() != TaskStatus.COMPLETED) {
                taskSelector.addItem(t);
            }
        }

        if (previous instanceof StudyTask prevTask) {
            for (int i = 0; i < taskSelector.getItemCount(); i++) {
                Object item = taskSelector.getItemAt(i);
                if (item instanceof StudyTask st && st.getId().equals(prevTask.getId())) {
                    taskSelector.setSelectedIndex(i);
                    break;
                }
            }
        }
        updateSelectedTaskLabel();
        completedCountLabel.setText("Completed Pomodoros: " + analyticsService.getTotalCompletedPomodoros());
        cycleInfoLabel.setText("Cycle: " + engine.getCompletedFocusInCycle() + " / "
                + engine.getSessionsBeforeLongBreak() + " before Long Break");
    }

    private void updateSelectedTaskLabel() {
        Object sel = taskSelector.getSelectedItem();
        if (sel instanceof StudyTask task) {
            selectedTaskLabel.setText("Selected Task: " + task.getTitle() + " (" + task.getSubject() + ")");
        } else {
            selectedTaskLabel.setText("Selected Task: General Study");
        }
    }

    private void syncInitialTimerView() {
        updateTimerControls(engine.getState(), engine.getCurrentSessionType());
        circularTimerView.updateTimerDisplay(
                engine.getRemainingSeconds(),
                engine.getTotalSessionSeconds(),
                engine.getCurrentSessionType(),
                engine.getState().getDisplayName()
        );
    }

    private void updateModeButtons(SessionType active) {
        focusTabBtn.setVariant(active == SessionType.FOCUS ? StyledButton.Variant.PRIMARY : StyledButton.Variant.OUTLINE);
        shortBreakBtn.setVariant(active == SessionType.SHORT_BREAK ? StyledButton.Variant.SUCCESS : StyledButton.Variant.OUTLINE);
        longBreakBtn.setVariant(active == SessionType.LONG_BREAK ? StyledButton.Variant.SECONDARY : StyledButton.Variant.OUTLINE);
    }

    private void updateTimerControls(TimerState state, SessionType type) {
        updateModeButtons(type);
        switch (state) {
            case IDLE -> {
                startPauseBtn.setText("Start " + (type == SessionType.FOCUS ? "Focus" : "Break"));
                startPauseBtn.setVariant(StyledButton.Variant.PRIMARY);
                taskSelector.setEnabled(true);
            }
            case RUNNING -> {
                startPauseBtn.setText("Pause");
                startPauseBtn.setVariant(StyledButton.Variant.SECONDARY);
                taskSelector.setEnabled(false);
            }
            case PAUSED -> {
                startPauseBtn.setText("Resume");
                startPauseBtn.setVariant(StyledButton.Variant.SUCCESS);
                taskSelector.setEnabled(false);
            }
        }
    }

    @Override
    public void onTick(long remainingSeconds, long totalSeconds, SessionType sessionType, TimerState state) {
        SwingUtilities.invokeLater(() -> circularTimerView.updateTimerDisplay(
                remainingSeconds, totalSeconds, sessionType, state.getDisplayName()
        ));
    }

    @Override
    public void onSessionCompleted(SessionType completedType, LocalDateTime startTime,
                                   LocalDateTime endTime, long durationSeconds) {
        SwingUtilities.invokeLater(() -> {
            if (settingsService.getSettings().isSoundNotificationsEnabled()) {
                Toolkit.getDefaultToolkit().beep();
            }

            if (completedType == SessionType.FOCUS) {
                Object sel = taskSelector.getSelectedItem();
                String taskId = null;
                String taskName = "General Study";
                String subject = "General";

                if (sel instanceof StudyTask task) {
                    taskId = task.getId();
                    taskName = task.getTitle();
                    subject = task.getSubject();
                    taskService.incrementCompletedPomodoro(taskId);
                }

                sessionService.recordCompletedSession(
                        taskId, taskName, subject, completedType, startTime, endTime, durationSeconds
                );
                mainFrame.refreshAllViews();
                mainFrame.showToast("Focus session completed and logged! Time for a break.", false);
            } else {
                mainFrame.showToast(completedType.getDisplayName() + " finished! Ready for next focus session.", false);
            }
        });
    }

    @Override
    public void onStateChanged(TimerState newState, SessionType sessionType) {
        SwingUtilities.invokeLater(() -> updateTimerControls(newState, sessionType));
    }

    @Override
    public void onCycleAdvanced(SessionType nextSessionType, int completedFocusInCycle) {
        SwingUtilities.invokeLater(() -> {
            updateModeButtons(nextSessionType);
            cycleInfoLabel.setText("Cycle: " + completedFocusInCycle + " / "
                    + engine.getSessionsBeforeLongBreak() + " before Long Break");
        });
    }

    public void applyTheme() {
        setBackground(ThemeManager.getBackground());
        headerTitle.setForeground(ThemeManager.getTextPrimary());
        selectedTaskLabel.setForeground(ThemeManager.getTextPrimary());
        completedCountLabel.setForeground(ThemeManager.getTextMuted());
        cycleInfoLabel.setForeground(ThemeManager.getTextMuted());
        updateChildLabels(this);
        repaint();
    }

    private void updateChildLabels(Component c) {
        if (c instanceof JLabel lbl && lbl != headerTitle && lbl != selectedTaskLabel
                && lbl != completedCountLabel && lbl != cycleInfoLabel) {
            lbl.setForeground(ThemeManager.getTextPrimary());
        }
        if (c instanceof java.awt.Container container) {
            for (Component child : container.getComponents()) {
                updateChildLabels(child);
            }
        }
    }
}
