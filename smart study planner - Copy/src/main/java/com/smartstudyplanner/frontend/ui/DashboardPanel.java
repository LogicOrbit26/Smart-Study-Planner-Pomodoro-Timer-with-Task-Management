package com.smartstudyplanner.frontend.ui;

import com.smartstudyplanner.backend.model.StudyTask;
import com.smartstudyplanner.backend.model.UserSettings;
import com.smartstudyplanner.backend.service.AnalyticsService;
import com.smartstudyplanner.backend.service.SettingsService;
import com.smartstudyplanner.backend.service.TaskService;
import com.smartstudyplanner.frontend.charts.BarChartPanel;
import com.smartstudyplanner.frontend.charts.LineChartPanel;
import com.smartstudyplanner.frontend.components.RoundedCardPanel;
import com.smartstudyplanner.frontend.components.StyledButton;
import com.smartstudyplanner.util.DateTimeUtils;
import com.smartstudyplanner.util.ThemeManager;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListModel;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.ListCellRenderer;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Interactive Dashboard displaying live KPIs, today's tasks, productivity charts, and quick actions.
 */
public class DashboardPanel extends JPanel {

    private final TaskService taskService;
    private final AnalyticsService analyticsService;
    private final SettingsService settingsService;
    private final MainFrame mainFrame;

    private final JLabel welcomeTitle = new JLabel("Welcome Back! Ready to Focus?");
    private final JLabel welcomeSubtitle = new JLabel();

    private final JLabel totalTasksValue = new JLabel("0");
    private final JLabel completedTasksValue = new JLabel("0");
    private final JLabel pendingTasksValue = new JLabel("0");
    private final JLabel totalHoursValue = new JLabel("0.0 hrs");
    private final JLabel completedPomodorosValue = new JLabel("0");
    private final JLabel streakValue = new JLabel("0 days");
    private final JLabel dailyGoalValue = new JLabel("0 / 120m");
    private final JProgressBar dailyGoalBar = new JProgressBar(0, 100);

    private final DefaultListModel<StudyTask> todaysTaskModel = new DefaultListModel<>();
    private final JList<StudyTask> todaysTaskList = new JList<>(todaysTaskModel);
    private final JLabel todaysEmptyLabel = new JLabel("No tasks due today. Add a task or focus on upcoming work!");
    private final CardLayout todaysContentLayout = new CardLayout();
    private final JPanel todaysContentPanel = new JPanel(todaysContentLayout);

    private final BarChartPanel dailyChart = new BarChartPanel();
    private final LineChartPanel weeklyChart = new LineChartPanel();

    public DashboardPanel(TaskService taskService, AnalyticsService analyticsService,
                          SettingsService settingsService, MainFrame mainFrame) {
        this.taskService = taskService;
        this.analyticsService = analyticsService;
        this.settingsService = settingsService;
        this.mainFrame = mainFrame;

        setLayout(new BorderLayout(0, 16));
        setBorder(new EmptyBorder(24, 28, 24, 28));
        buildUI();
        applyTheme();
        refreshData();
    }

    private void buildUI() {
        // Header + Quick Actions
        JPanel headerPanel = new JPanel(new BorderLayout(16, 8));
        headerPanel.setOpaque(false);

        JPanel welcomeBox = new JPanel();
        welcomeBox.setLayout(new BoxLayout(welcomeBox, BoxLayout.Y_AXIS));
        welcomeBox.setOpaque(false);
        welcomeTitle.setFont(ThemeManager.FONT_TITLE);
        welcomeSubtitle.setFont(ThemeManager.FONT_BODY);
        welcomeBox.add(welcomeTitle);
        welcomeBox.add(Box.createVerticalStrut(4));
        welcomeBox.add(welcomeSubtitle);

        JPanel quickActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        quickActions.setOpaque(false);

        StyledButton addTaskBtn = new StyledButton("+ Add New Task", StyledButton.Variant.PRIMARY);
        addTaskBtn.addActionListener(e -> mainFrame.openAddTaskFlow());

        StyledButton startFocusBtn = new StyledButton("Start Focus Session", StyledButton.Variant.SUCCESS);
        startFocusBtn.addActionListener(e -> mainFrame.navigateTo(MainFrame.VIEW_POMODORO));

        StyledButton viewAnalyticsBtn = new StyledButton("View Analytics", StyledButton.Variant.OUTLINE);
        viewAnalyticsBtn.addActionListener(e -> mainFrame.navigateTo(MainFrame.VIEW_ANALYTICS));

        quickActions.add(addTaskBtn);
        quickActions.add(startFocusBtn);
        quickActions.add(viewAnalyticsBtn);

        headerPanel.add(welcomeBox, BorderLayout.WEST);
        headerPanel.add(quickActions, BorderLayout.EAST);

        // Main scrollable content
        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setOpaque(false);

        // KPI Row 1 (4 cards)
        JPanel kpiRow1 = new JPanel(new GridLayout(1, 4, 14, 14));
        kpiRow1.setOpaque(false);
        kpiRow1.setMaximumSize(new Dimension(Integer.MAX_VALUE, 105));
        kpiRow1.add(createKpiCard("Total Tasks", totalTasksValue, ThemeManager.getPrimary()));
        kpiRow1.add(createKpiCard("Completed Tasks", completedTasksValue, ThemeManager.SUCCESS));
        kpiRow1.add(createKpiCard("Pending Tasks", pendingTasksValue, ThemeManager.WARNING));
        kpiRow1.add(createKpiCard("Total Study Hours", totalHoursValue, ThemeManager.getSecondary()));

        // KPI Row 2 (3 cards: Pomodoros, Streak, Daily Goal)
        JPanel kpiRow2 = new JPanel(new GridLayout(1, 3, 14, 14));
        kpiRow2.setOpaque(false);
        kpiRow2.setMaximumSize(new Dimension(Integer.MAX_VALUE, 115));
        kpiRow2.add(createKpiCard("Completed Pomodoros", completedPomodorosValue, ThemeManager.getPrimary()));
        kpiRow2.add(createKpiCard("Current Study Streak", streakValue, ThemeManager.SUCCESS));
        kpiRow2.add(createDailyGoalCard());

        // Middle Row: Charts
        JPanel chartsRow = new JPanel(new GridLayout(1, 2, 16, 16));
        chartsRow.setOpaque(false);
        chartsRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 280));
        chartsRow.setPreferredSize(new Dimension(800, 265));

        RoundedCardPanel dailyCard = new RoundedCardPanel(new BorderLayout(0, 8));
        JLabel dailyTitle = new JLabel("Daily Productivity (Last 7 Days)");
        dailyTitle.setFont(ThemeManager.FONT_SUBTITLE);
        dailyCard.add(dailyTitle, BorderLayout.NORTH);
        dailyCard.add(dailyChart, BorderLayout.CENTER);

        RoundedCardPanel weeklyCard = new RoundedCardPanel(new BorderLayout(0, 8));
        JLabel weeklyTitle = new JLabel("Weekly Study Overview");
        weeklyTitle.setFont(ThemeManager.FONT_SUBTITLE);
        weeklyCard.add(weeklyTitle, BorderLayout.NORTH);
        weeklyCard.add(weeklyChart, BorderLayout.CENTER);

        chartsRow.add(dailyCard);
        chartsRow.add(weeklyCard);

        // Bottom Row: Today's Tasks
        RoundedCardPanel todaysCard = new RoundedCardPanel(new BorderLayout(0, 10));
        todaysCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 240));
        todaysCard.setPreferredSize(new Dimension(800, 210));

        JPanel todaysHeader = new JPanel(new BorderLayout());
        todaysHeader.setOpaque(false);
        JLabel todaysTitle = new JLabel("Today's Tasks");
        todaysTitle.setFont(ThemeManager.FONT_SUBTITLE);
        StyledButton manageTasksBtn = new StyledButton("Manage All Tasks", StyledButton.Variant.OUTLINE);
        manageTasksBtn.addActionListener(e -> mainFrame.navigateTo(MainFrame.VIEW_TASKS));
        todaysHeader.add(todaysTitle, BorderLayout.WEST);
        todaysHeader.add(manageTasksBtn, BorderLayout.EAST);

        todaysTaskList.setCellRenderer(new TodayTaskRenderer());
        todaysTaskList.setOpaque(false);
        JScrollPane listScroll = new JScrollPane(todaysTaskList);
        listScroll.setBorder(BorderFactory.createEmptyBorder());
        listScroll.setOpaque(false);
        listScroll.getViewport().setOpaque(false);

        todaysEmptyLabel.setFont(ThemeManager.FONT_BODY);
        todaysEmptyLabel.setHorizontalAlignment(JLabel.CENTER);

        todaysContentPanel.setOpaque(false);
        todaysContentPanel.add(listScroll, "LIST");
        todaysContentPanel.add(todaysEmptyLabel, "EMPTY");

        todaysCard.add(todaysHeader, BorderLayout.NORTH);
        todaysCard.add(todaysContentPanel, BorderLayout.CENTER);

        body.add(kpiRow1);
        body.add(Box.createVerticalStrut(14));
        body.add(kpiRow2);
        body.add(Box.createVerticalStrut(16));
        body.add(chartsRow);
        body.add(Box.createVerticalStrut(16));
        body.add(todaysCard);

        JScrollPane mainScroll = new JScrollPane(body);
        mainScroll.setBorder(BorderFactory.createEmptyBorder());
        mainScroll.setOpaque(false);
        mainScroll.getViewport().setOpaque(false);
        mainScroll.getVerticalScrollBar().setUnitIncrement(16);

        add(headerPanel, BorderLayout.NORTH);
        add(mainScroll, BorderLayout.CENTER);
    }

    private RoundedCardPanel createKpiCard(String title, JLabel valueLabel, Color accent) {
        RoundedCardPanel card = new RoundedCardPanel(new BorderLayout(0, 6));
        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(ThemeManager.FONT_SMALL_BOLD);
        titleLbl.setForeground(ThemeManager.getTextMuted());

        valueLabel.setFont(ThemeManager.FONT_KPI);
        valueLabel.setForeground(accent);

        card.add(titleLbl, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    private RoundedCardPanel createDailyGoalCard() {
        RoundedCardPanel card = new RoundedCardPanel(new BorderLayout(0, 6));
        JLabel titleLbl = new JLabel("Daily Study Goal");
        titleLbl.setFont(ThemeManager.FONT_SMALL_BOLD);
        titleLbl.setForeground(ThemeManager.getTextMuted());

        dailyGoalValue.setFont(ThemeManager.FONT_SUBTITLE);
        dailyGoalBar.setStringPainted(true);
        dailyGoalBar.setPreferredSize(new Dimension(120, 18));

        JPanel center = new JPanel(new BorderLayout(0, 6));
        center.setOpaque(false);
        center.add(dailyGoalValue, BorderLayout.NORTH);
        center.add(dailyGoalBar, BorderLayout.SOUTH);

        card.add(titleLbl, BorderLayout.NORTH);
        card.add(center, BorderLayout.CENTER);
        return card;
    }

    public void refreshData() {
        welcomeSubtitle.setText("Today is " + DateTimeUtils.formatDisplayDate(LocalDate.now())
                + " — Stay consistent and track your study milestones.");

        totalTasksValue.setText(String.valueOf(taskService.getTotalTaskCount()));
        completedTasksValue.setText(String.valueOf(taskService.getCompletedTaskCount()));
        pendingTasksValue.setText(String.valueOf(taskService.getPendingTaskCount()));
        totalHoursValue.setText(DateTimeUtils.formatHours(analyticsService.getTotalStudyHours()));
        completedPomodorosValue.setText(String.valueOf(analyticsService.getTotalCompletedPomodoros()));

        int streak = analyticsService.getCurrentStreak();
        streakValue.setText(streak + (streak == 1 ? " day" : " days"));

        UserSettings settings = settingsService.getSettings();
        long todayMinutes = Math.round(analyticsService.getDailyStudyMinutes(LocalDate.now()));
        int goalMinutes = Math.max(1, settings.getDailyStudyGoalMinutes());
        int goalPct = (int) Math.min(100, Math.round((todayMinutes * 100.0) / goalMinutes));
        dailyGoalValue.setText(todayMinutes + " / " + goalMinutes + " min");
        dailyGoalBar.setValue(goalPct);
        dailyGoalBar.setString(goalPct + "%");

        // Today's tasks
        todaysTaskModel.clear();
        List<StudyTask> todays = taskService.getTodaysTasks();
        for (StudyTask t : todays) {
            todaysTaskModel.addElement(t);
        }
        todaysContentLayout.show(todaysContentPanel, todays.isEmpty() ? "EMPTY" : "LIST");

        // Charts (last 7 days)
        Map<LocalDate, Double> last7 = analyticsService.getLastNDaysStudyMinutes(7);
        Map<String, Double> chartSeries = new LinkedHashMap<>();
        DateTimeFormatter shortDay = DateTimeFormatter.ofPattern("EEE");
        for (Map.Entry<LocalDate, Double> e : last7.entrySet()) {
            chartSeries.put(e.getKey().format(shortDay), e.getValue());
        }
        dailyChart.setData(chartSeries, "m");
        weeklyChart.setData(chartSeries, "m");

        applyTheme();
        revalidate();
        repaint();
    }

    public void applyTheme() {
        setBackground(ThemeManager.getBackground());
        welcomeTitle.setForeground(ThemeManager.getTextPrimary());
        welcomeSubtitle.setForeground(ThemeManager.getTextSecondary());
        totalTasksValue.setForeground(ThemeManager.getPrimary());
        totalHoursValue.setForeground(ThemeManager.getSecondary());
        completedPomodorosValue.setForeground(ThemeManager.getPrimary());
        dailyGoalValue.setForeground(ThemeManager.getTextPrimary());
        dailyGoalBar.setForeground(ThemeManager.getPrimary());
        todaysEmptyLabel.setForeground(ThemeManager.getTextSecondary());
        updateComponentTreeColors(this);
        repaint();
    }

    private void updateComponentTreeColors(Component comp) {
        if (comp instanceof JLabel lbl && lbl != totalTasksValue && lbl != completedTasksValue
                && lbl != pendingTasksValue && lbl != totalHoursValue
                && lbl != completedPomodorosValue && lbl != streakValue) {
            if (lbl.getFont().equals(ThemeManager.FONT_SMALL_BOLD)) {
                lbl.setForeground(ThemeManager.getTextMuted());
            } else if (lbl != welcomeSubtitle) {
                lbl.setForeground(ThemeManager.getTextPrimary());
            }
        }
        if (comp instanceof java.awt.Container container) {
            for (Component child : container.getComponents()) {
                updateComponentTreeColors(child);
            }
        }
    }

    private static class TodayTaskRenderer extends JPanel implements ListCellRenderer<StudyTask> {
        private final JLabel titleLbl = new JLabel();
        private final JLabel metaLbl = new JLabel();
        private final JLabel statusLbl = new JLabel();

        TodayTaskRenderer() {
            setLayout(new BorderLayout(12, 0));
            setBorder(new EmptyBorder(8, 12, 8, 12));
            setOpaque(true);

            titleLbl.setFont(ThemeManager.FONT_BODY_BOLD);
            metaLbl.setFont(ThemeManager.FONT_SMALL);
            statusLbl.setFont(ThemeManager.FONT_SMALL_BOLD);

            JPanel left = new JPanel(new BorderLayout(0, 2));
            left.setOpaque(false);
            left.add(titleLbl, BorderLayout.NORTH);
            left.add(metaLbl, BorderLayout.SOUTH);

            add(left, BorderLayout.CENTER);
            add(statusLbl, BorderLayout.EAST);
        }

        @Override
        public Component getListCellRendererComponent(JList<? extends StudyTask> list, StudyTask value,
                                                      int index, boolean isSelected, boolean cellHasFocus) {
            setBackground(isSelected ? ThemeManager.getPrimarySoft() : ThemeManager.getSurfaceAlt());
            titleLbl.setText(value.getTitle());
            titleLbl.setForeground(ThemeManager.getTextPrimary());

            metaLbl.setText(value.getSubject() + "  •  Pomodoros: "
                    + value.getCompletedPomodoros() + "/" + value.getEstimatedPomodoros()
                    + "  •  Priority: " + value.getPriority());
            metaLbl.setForeground(ThemeManager.getTextMuted());

            statusLbl.setText(value.getStatus().getDisplayName());
            Color statusColor = switch (value.getStatus()) {
                case COMPLETED -> ThemeManager.SUCCESS;
                case IN_PROGRESS -> ThemeManager.getPrimary();
                case PENDING -> ThemeManager.WARNING;
            };
            statusLbl.setForeground(statusColor);
            return this;
        }
    }
}
