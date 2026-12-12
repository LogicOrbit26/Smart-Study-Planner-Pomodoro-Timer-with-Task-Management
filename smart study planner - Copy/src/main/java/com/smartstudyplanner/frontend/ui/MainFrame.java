package com.smartstudyplanner.frontend.ui;

import com.smartstudyplanner.backend.model.StudyTask;
import com.smartstudyplanner.backend.service.AnalyticsService;
import com.smartstudyplanner.backend.service.SessionService;
import com.smartstudyplanner.backend.service.SettingsService;
import com.smartstudyplanner.backend.service.TaskService;
import com.smartstudyplanner.backend.timer.PomodoroEngine;
import com.smartstudyplanner.backend.timer.TimerState;
import com.smartstudyplanner.util.ThemeManager;
import com.smartstudyplanner.util.ThemeManager.ThemePreset;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Main application window with sidebar navigation, CardLayout views, toast notifications, and safe shutdown.
 */
public class MainFrame extends JFrame implements ThemeManager.ThemeChangeListener {

    public static final String VIEW_DASHBOARD = "DASHBOARD";
    public static final String VIEW_TASKS = "TASKS";
    public static final String VIEW_POMODORO = "POMODORO";
    public static final String VIEW_ANALYTICS = "ANALYTICS";
    public static final String VIEW_HISTORY = "HISTORY";
    public static final String VIEW_SETTINGS = "SETTINGS";

    private final PomodoroEngine pomodoroEngine;
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);

    private final JPanel sidebarPanel = new JPanel();
    private final JLabel appTitleLabel = new JLabel("Smart Study");
    private final JLabel appSubLabel = new JLabel("Planner & Pomodoro");
    private final Map<String, SidebarButton> navButtons = new LinkedHashMap<>();
    private String currentView = VIEW_DASHBOARD;

    private final JPanel toastBanner = new JPanel(new BorderLayout());
    private final JLabel toastLabel = new JLabel();
    private Timer toastHideTimer;

    private final DashboardPanel dashboardPanel;
    private final TaskPanel taskPanel;
    private final PomodoroPanel pomodoroPanel;
    private final AnalyticsPanel analyticsPanel;
    private final HistoryPanel historyPanel;
    private final SettingsPanel settingsPanel;

    public MainFrame(TaskService taskService, SessionService sessionService,
                     AnalyticsService analyticsService, SettingsService settingsService,
                     PomodoroEngine pomodoroEngine, List<String> startupWarnings) {
        super("Smart Study Planner – Pomodoro Timer and Task Management System");
        this.pomodoroEngine = pomodoroEngine;

        ThemeManager.setActivePreset(settingsService.getSettings().getThemePreset());
        ThemeManager.addListener(this);

        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(1280, 800);
        setMinimumSize(new Dimension(1024, 680));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        this.dashboardPanel = new DashboardPanel(taskService, analyticsService, settingsService, this);
        this.taskPanel = new TaskPanel(taskService, this);
        this.pomodoroPanel = new PomodoroPanel(pomodoroEngine, taskService, sessionService, analyticsService, settingsService, this);
        this.analyticsPanel = new AnalyticsPanel(analyticsService, taskService);
        this.historyPanel = new HistoryPanel(sessionService);
        this.settingsPanel = new SettingsPanel(settingsService, pomodoroEngine, this);

        buildSidebar();
        buildContentArea();
        setupCloseHandler();
        applyTheme();
        navigateTo(VIEW_DASHBOARD);

        if (startupWarnings != null && !startupWarnings.isEmpty()) {
            showToast(startupWarnings.get(0), true);
        }
    }

    private void buildSidebar() {
        sidebarPanel.setLayout(new BoxLayout(sidebarPanel, BoxLayout.Y_AXIS));
        sidebarPanel.setPreferredSize(new Dimension(245, 0));
        sidebarPanel.setBorder(new EmptyBorder(22, 16, 22, 16));

        // Brand logo + title
        JPanel brandRow = new JPanel(new BorderLayout(12, 0));
        brandRow.setOpaque(false);
        brandRow.setMaximumSize(new Dimension(220, 52));
        brandRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel logoIcon = new LogoIcon();
        JPanel titleStack = new JPanel();
        titleStack.setLayout(new BoxLayout(titleStack, BoxLayout.Y_AXIS));
        titleStack.setOpaque(false);
        appTitleLabel.setFont(ThemeManager.FONT_SUBTITLE);
        appSubLabel.setFont(ThemeManager.FONT_SMALL);
        titleStack.add(appTitleLabel);
        titleStack.add(appSubLabel);

        brandRow.add(logoIcon, BorderLayout.WEST);
        brandRow.add(titleStack, BorderLayout.CENTER);

        sidebarPanel.add(brandRow);
        sidebarPanel.add(Box.createVerticalStrut(28));

        addNavButton(VIEW_DASHBOARD, "Dashboard");
        addNavButton(VIEW_TASKS, "My Tasks");
        addNavButton(VIEW_POMODORO, "Pomodoro Timer");
        addNavButton(VIEW_ANALYTICS, "Study Analytics");
        addNavButton(VIEW_HISTORY, "Study History");
        addNavButton(VIEW_SETTINGS, "Settings");

        sidebarPanel.add(Box.createVerticalGlue());

        JLabel footerHint = new JLabel("Offline • JSON Storage");
        footerHint.setFont(ThemeManager.FONT_SMALL);
        footerHint.setForeground(ThemeManager.getTextMuted());
        footerHint.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebarPanel.add(footerHint);

        add(sidebarPanel, BorderLayout.WEST);
    }

    private void addNavButton(String viewKey, String label) {
        SidebarButton btn = new SidebarButton(label);
        btn.addActionListener(e -> navigateTo(viewKey));
        navButtons.put(viewKey, btn);
        sidebarPanel.add(btn);
        sidebarPanel.add(Box.createVerticalStrut(6));
    }

    private void buildContentArea() {
        contentPanel.add(dashboardPanel, VIEW_DASHBOARD);
        contentPanel.add(taskPanel, VIEW_TASKS);
        contentPanel.add(pomodoroPanel, VIEW_POMODORO);
        contentPanel.add(analyticsPanel, VIEW_ANALYTICS);
        contentPanel.add(historyPanel, VIEW_HISTORY);
        contentPanel.add(settingsPanel, VIEW_SETTINGS);

        toastBanner.setVisible(false);
        toastBanner.setBorder(new EmptyBorder(10, 20, 10, 20));
        toastLabel.setFont(ThemeManager.FONT_BODY_BOLD);
        toastLabel.setForeground(Color.WHITE);
        toastBanner.add(toastLabel, BorderLayout.CENTER);

        JPanel rightContainer = new JPanel(new BorderLayout());
        rightContainer.add(toastBanner, BorderLayout.NORTH);
        rightContainer.add(contentPanel, BorderLayout.CENTER);

        add(rightContainer, BorderLayout.CENTER);
    }

    public void navigateTo(String viewKey) {
        this.currentView = viewKey;
        cardLayout.show(contentPanel, viewKey);
        for (Map.Entry<String, SidebarButton> entry : navButtons.entrySet()) {
            entry.getValue().setActive(entry.getKey().equals(viewKey));
        }
        refreshView(viewKey);
    }

    public void openAddTaskFlow() {
        navigateTo(VIEW_TASKS);
        taskPanel.openAddTaskDialog();
    }

    public void focusOnTask(StudyTask task) {
        pomodoroPanel.selectTask(task);
        navigateTo(VIEW_POMODORO);
    }

    public void refreshAllViews() {
        dashboardPanel.refreshData();
        taskPanel.refreshData();
        pomodoroPanel.refreshData();
        analyticsPanel.refreshData();
        historyPanel.refreshData();
    }

    private void refreshView(String viewKey) {
        switch (viewKey) {
            case VIEW_DASHBOARD -> dashboardPanel.refreshData();
            case VIEW_TASKS -> taskPanel.refreshData();
            case VIEW_POMODORO -> pomodoroPanel.refreshData();
            case VIEW_ANALYTICS -> analyticsPanel.refreshData();
            case VIEW_HISTORY -> historyPanel.refreshData();
            case VIEW_SETTINGS -> settingsPanel.loadFromSettings();
        }
    }

    public void showToast(String message, boolean isError) {
        toastBanner.setBackground(isError ? ThemeManager.DANGER : ThemeManager.SUCCESS);
        toastLabel.setText(message);
        toastBanner.setVisible(true);

        if (toastHideTimer != null && toastHideTimer.isRunning()) {
            toastHideTimer.stop();
        }
        toastHideTimer = new Timer(3500, e -> toastBanner.setVisible(false));
        toastHideTimer.setRepeats(false);
        toastHideTimer.start();
    }

    private void setupCloseHandler() {
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                if (pomodoroEngine.getState() == TimerState.RUNNING) {
                    int choice = JOptionPane.showConfirmDialog(
                            MainFrame.this,
                            "A Pomodoro timer session is currently running. Incomplete sessions will not be logged.\nExit anyway?",
                            "Confirm Exit",
                            JOptionPane.YES_NO_OPTION,
                            JOptionPane.WARNING_MESSAGE
                    );
                    if (choice != JOptionPane.YES_OPTION) {
                        return;
                    }
                }
                pomodoroEngine.shutdown();
                ThemeManager.removeListener(MainFrame.this);
                dispose();
                System.exit(0);
            }
        });
    }

    @Override
    public void onThemeChanged(ThemePreset preset) {
        applyTheme();
    }

    private void applyTheme() {
        sidebarPanel.setBackground(ThemeManager.getSidebarBackground());
        sidebarPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, ThemeManager.getBorder()),
                new EmptyBorder(22, 16, 22, 16)
        ));
        appTitleLabel.setForeground(ThemeManager.getTextPrimary());
        appSubLabel.setForeground(ThemeManager.getTextMuted());
        contentPanel.setBackground(ThemeManager.getBackground());

        dashboardPanel.applyTheme();
        taskPanel.applyTheme();
        pomodoroPanel.applyTheme();
        analyticsPanel.applyTheme();
        historyPanel.applyTheme();
        settingsPanel.applyTheme();

        for (Map.Entry<String, SidebarButton> entry : navButtons.entrySet()) {
            entry.getValue().setActive(entry.getKey().equals(currentView));
        }
        repaint();
    }

    private static class LogoIcon extends JPanel {
        LogoIcon() {
            setPreferredSize(new Dimension(38, 38));
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(ThemeManager.getPrimary());
            g2.fillRoundRect(2, 2, 34, 34, 12, 12);

            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke(2.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawOval(10, 10, 18, 18);
            g2.drawLine(19, 14, 19, 19);
            g2.drawLine(19, 19, 23, 21);
            g2.dispose();
        }
    }

    private static class SidebarButton extends JButton {
        private boolean active = false;

        SidebarButton(String text) {
            super(text);
            setFont(ThemeManager.FONT_BODY_BOLD);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setHorizontalAlignment(LEFT);
            setMaximumSize(new Dimension(215, 42));
            setPreferredSize(new Dimension(215, 42));
            setBorder(new EmptyBorder(8, 14, 8, 14));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setAlignmentX(Component.LEFT_ALIGNMENT);
        }

        void setActive(boolean active) {
            this.active = active;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            if (active) {
                g2.setColor(ThemeManager.getPrimarySoft());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                setForeground(ThemeManager.getPrimary());
            } else if (getModel().isRollover()) {
                g2.setColor(ThemeManager.getSurfaceAlt());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                setForeground(ThemeManager.getTextPrimary());
            } else {
                setForeground(ThemeManager.getTextMuted());
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
