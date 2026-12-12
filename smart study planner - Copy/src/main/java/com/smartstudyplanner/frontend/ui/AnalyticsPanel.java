package com.smartstudyplanner.frontend.ui;

import com.smartstudyplanner.backend.model.StudyTask;
import com.smartstudyplanner.backend.model.StudyTask.TaskStatus;
import com.smartstudyplanner.backend.service.AnalyticsService;
import com.smartstudyplanner.backend.service.TaskService;
import com.smartstudyplanner.frontend.charts.BarChartPanel;
import com.smartstudyplanner.frontend.charts.LineChartPanel;
import com.smartstudyplanner.frontend.charts.PieChartPanel;
import com.smartstudyplanner.frontend.charts.TaskProgressChartPanel;
import com.smartstudyplanner.frontend.components.RoundedCardPanel;
import com.smartstudyplanner.util.DateTimeUtils;
import com.smartstudyplanner.util.ThemeManager;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Study Analytics Dashboard displaying dynamic KPIs and 4 custom productivity charts.
 */
public class AnalyticsPanel extends JPanel {

    private final AnalyticsService analyticsService;
    private final TaskService taskService;

    private final JLabel headerTitle = new JLabel("Study Analytics & Insights");

    private final JLabel totalStudyVal = new JLabel("0s");
    private final JLabel dailyStudyVal = new JLabel("0s");
    private final JLabel weeklyStudyVal = new JLabel("0s");
    private final JLabel monthlyStudyVal = new JLabel("0s");
    private final JLabel pomodorosVal = new JLabel("0");
    private final JLabel taskCompletionVal = new JLabel("0%");
    private final JLabel bestDayVal = new JLabel("No sessions yet");
    private final JLabel currentStreakVal = new JLabel("0 days");
    private final JLabel longestStreakVal = new JLabel("0 days");
    private final JLabel subjectsCountVal = new JLabel("0");

    private final BarChartPanel dailyBarChart = new BarChartPanel();
    private final LineChartPanel weeklyLineChart = new LineChartPanel();
    private final PieChartPanel subjectPieChart = new PieChartPanel();
    private final TaskProgressChartPanel taskProgressChart = new TaskProgressChartPanel();

    public AnalyticsPanel(AnalyticsService analyticsService, TaskService taskService) {
        this.analyticsService = analyticsService;
        this.taskService = taskService;

        setLayout(new BorderLayout(0, 16));
        setBorder(new EmptyBorder(24, 28, 24, 28));
        buildUI();
        applyTheme();
        refreshData();
    }

    private void buildUI() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        headerTitle.setFont(ThemeManager.FONT_TITLE);
        header.add(headerTitle, BorderLayout.WEST);

        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setOpaque(false);

        JPanel kpiGrid1 = new JPanel(new GridLayout(1, 5, 12, 12));
        kpiGrid1.setOpaque(false);
        kpiGrid1.setMaximumSize(new Dimension(Integer.MAX_VALUE, 96));
        kpiGrid1.add(createMetricCard("Total Study Time", totalStudyVal, ThemeManager.getPrimary()));
        kpiGrid1.add(createMetricCard("Daily Study Time", dailyStudyVal, ThemeManager.SUCCESS));
        kpiGrid1.add(createMetricCard("Weekly Study Time", weeklyStudyVal, ThemeManager.getSecondary()));
        kpiGrid1.add(createMetricCard("Monthly Study Time", monthlyStudyVal, ThemeManager.getPrimary()));
        kpiGrid1.add(createMetricCard("Completed Pomodoros", pomodorosVal, ThemeManager.SUCCESS));

        JPanel kpiGrid2 = new JPanel(new GridLayout(1, 5, 12, 12));
        kpiGrid2.setOpaque(false);
        kpiGrid2.setMaximumSize(new Dimension(Integer.MAX_VALUE, 96));
        kpiGrid2.add(createMetricCard("Task Completion", taskCompletionVal, ThemeManager.getPrimary()));
        kpiGrid2.add(createMetricCard("Most Productive Day", bestDayVal, ThemeManager.WARNING));
        kpiGrid2.add(createMetricCard("Current Streak", currentStreakVal, ThemeManager.SUCCESS));
        kpiGrid2.add(createMetricCard("Longest Streak", longestStreakVal, ThemeManager.getSecondary()));
        kpiGrid2.add(createMetricCard("Subjects Studied", subjectsCountVal, ThemeManager.getPrimary()));

        JPanel chartsTop = new JPanel(new GridLayout(1, 2, 16, 16));
        chartsTop.setOpaque(false);
        chartsTop.setMaximumSize(new Dimension(Integer.MAX_VALUE, 265));
        chartsTop.setPreferredSize(new Dimension(800, 255));
        chartsTop.add(wrapChart("Daily Study Hours / Minutes (Bar Chart)", dailyBarChart));
        chartsTop.add(wrapChart("Weekly Productivity Trend (Line Chart)", weeklyLineChart));

        JPanel chartsBottom = new JPanel(new GridLayout(1, 2, 16, 16));
        chartsBottom.setOpaque(false);
        chartsBottom.setMaximumSize(new Dimension(Integer.MAX_VALUE, 265));
        chartsBottom.setPreferredSize(new Dimension(800, 255));
        chartsBottom.add(wrapChart("Subject-Wise Study Distribution (Pie Chart)", subjectPieChart));
        chartsBottom.add(wrapChart("Task Completion Breakdown (Progress Chart)", taskProgressChart));

        body.add(kpiGrid1);
        body.add(Box.createVerticalStrut(12));
        body.add(kpiGrid2);
        body.add(Box.createVerticalStrut(16));
        body.add(chartsTop);
        body.add(Box.createVerticalStrut(16));
        body.add(chartsBottom);

        JScrollPane scroll = new JScrollPane(body);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        add(header, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
    }

    private RoundedCardPanel createMetricCard(String title, JLabel valLabel, Color accent) {
        RoundedCardPanel card = new RoundedCardPanel(new BorderLayout(0, 6), 14);
        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(ThemeManager.FONT_SMALL_BOLD);
        titleLbl.setForeground(ThemeManager.getTextMuted());

        valLabel.setFont(ThemeManager.FONT_SUBTITLE);
        valLabel.setForeground(accent);

        card.add(titleLbl, BorderLayout.NORTH);
        card.add(valLabel, BorderLayout.CENTER);
        return card;
    }

    private RoundedCardPanel wrapChart(String title, JPanel chart) {
        RoundedCardPanel card = new RoundedCardPanel(new BorderLayout(0, 8));
        JLabel lbl = new JLabel(title);
        lbl.setFont(ThemeManager.FONT_SUBTITLE);
        card.add(lbl, BorderLayout.NORTH);
        card.add(chart, BorderLayout.CENTER);
        return card;
    }

    public void refreshData() {
        totalStudyVal.setText(DateTimeUtils.formatDurationHuman(analyticsService.getTotalStudySeconds()));
        dailyStudyVal.setText(DateTimeUtils.formatDurationHuman(analyticsService.getDailyStudySeconds(LocalDate.now())));
        weeklyStudyVal.setText(DateTimeUtils.formatDurationHuman(analyticsService.getWeeklyStudySeconds()));
        monthlyStudyVal.setText(DateTimeUtils.formatDurationHuman(analyticsService.getMonthlyStudySeconds()));
        pomodorosVal.setText(String.valueOf(analyticsService.getTotalCompletedPomodoros()));
        taskCompletionVal.setText(String.format("%.0f%%", analyticsService.getTaskCompletionPercentage()));
        bestDayVal.setText(analyticsService.getMostProductiveDaySummary());

        int curStreak = analyticsService.getCurrentStreak();
        int maxStreak = analyticsService.getLongestStreak();
        currentStreakVal.setText(curStreak + (curStreak == 1 ? " day" : " days"));
        longestStreakVal.setText(maxStreak + (maxStreak == 1 ? " day" : " days"));

        Map<String, Double> subjectMinutes = analyticsService.getSubjectWiseStudyMinutes();
        subjectsCountVal.setText(String.valueOf(subjectMinutes.size()));

        Map<LocalDate, Double> last7 = analyticsService.getLastNDaysStudyMinutes(7);
        Map<String, Double> barData = new LinkedHashMap<>();
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("MMM d");
        for (Map.Entry<LocalDate, Double> e : last7.entrySet()) {
            barData.put(e.getKey().format(fmt), e.getValue());
        }
        dailyBarChart.setData(barData, "m");
        weeklyLineChart.setData(barData, "m");
        subjectPieChart.setData(subjectMinutes);

        List<StudyTask> tasks = taskService.getAllTasks();
        int completed = (int) tasks.stream().filter(t -> t.getStatus() == TaskStatus.COMPLETED).count();
        int inProgress = (int) tasks.stream().filter(t -> t.getStatus() == TaskStatus.IN_PROGRESS).count();
        int pending = (int) tasks.stream().filter(t -> t.getStatus() == TaskStatus.PENDING).count();
        taskProgressChart.setTaskCounts(completed, inProgress, pending);

        applyTheme();
        repaint();
    }

    public void applyTheme() {
        setBackground(ThemeManager.getBackground());
        headerTitle.setForeground(ThemeManager.getTextPrimary());
        totalStudyVal.setForeground(ThemeManager.getPrimary());
        weeklyStudyVal.setForeground(ThemeManager.getSecondary());
        monthlyStudyVal.setForeground(ThemeManager.getPrimary());
        taskCompletionVal.setForeground(ThemeManager.getPrimary());
        longestStreakVal.setForeground(ThemeManager.getSecondary());
        subjectsCountVal.setForeground(ThemeManager.getPrimary());
        updateChildLabels(this);
        repaint();
    }

    private void updateChildLabels(Component c) {
        if (c instanceof JLabel lbl && lbl != totalStudyVal && lbl != dailyStudyVal
                && lbl != weeklyStudyVal && lbl != monthlyStudyVal && lbl != pomodorosVal
                && lbl != taskCompletionVal && lbl != bestDayVal && lbl != currentStreakVal
                && lbl != longestStreakVal && lbl != subjectsCountVal) {
            lbl.setForeground(lbl.getFont().equals(ThemeManager.FONT_SMALL_BOLD)
                    ? ThemeManager.getTextMuted()
                    : ThemeManager.getTextPrimary());
        }
        if (c instanceof java.awt.Container container) {
            for (Component child : container.getComponents()) {
                updateChildLabels(child);
            }
        }
    }
}
