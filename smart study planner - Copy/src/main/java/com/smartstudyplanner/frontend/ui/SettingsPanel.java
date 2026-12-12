package com.smartstudyplanner.frontend.ui;

import com.smartstudyplanner.backend.model.UserSettings;
import com.smartstudyplanner.backend.service.SettingsService;
import com.smartstudyplanner.backend.timer.PomodoroEngine;
import com.smartstudyplanner.frontend.components.RoundedCardPanel;
import com.smartstudyplanner.frontend.components.StyledButton;
import com.smartstudyplanner.util.ThemeManager;
import com.smartstudyplanner.util.ThemeManager.ThemePreset;

import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

/**
 * Settings panel for Pomodoro durations, daily goals, notifications, and Light/Dark theme switching.
 */
public class SettingsPanel extends JPanel {

    private final SettingsService settingsService;
    private final PomodoroEngine pomodoroEngine;
    private final MainFrame mainFrame;

    private final JLabel headerTitle = new JLabel("Application Settings");
    private final JSpinner focusMinutesSpinner = new JSpinner(new SpinnerNumberModel(25, 1, 180, 1));
    private final JSpinner shortBreakSpinner = new JSpinner(new SpinnerNumberModel(5, 1, 60, 1));
    private final JSpinner longBreakSpinner = new JSpinner(new SpinnerNumberModel(15, 1, 90, 1));
    private final JSpinner sessionsBeforeLongSpinner = new JSpinner(new SpinnerNumberModel(4, 1, 12, 1));
    private final JSpinner dailyGoalSpinner = new JSpinner(new SpinnerNumberModel(120, 10, 1440, 15));
    private final JCheckBox soundNotificationsCheck = new JCheckBox("Play sound notification when session completes");
    private final JComboBox<ThemePreset> themeSelector = new JComboBox<>(ThemePreset.values());

    public SettingsPanel(SettingsService settingsService, PomodoroEngine pomodoroEngine, MainFrame mainFrame) {
        this.settingsService = settingsService;
        this.pomodoroEngine = pomodoroEngine;
        this.mainFrame = mainFrame;

        setLayout(new BorderLayout(0, 16));
        setBorder(new EmptyBorder(24, 28, 24, 28));
        buildUI();
        loadFromSettings();
        applyTheme();
    }

    private void buildUI() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        headerTitle.setFont(ThemeManager.FONT_TITLE);
        header.add(headerTitle, BorderLayout.WEST);

        JPanel wrapper = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        wrapper.setOpaque(false);

        RoundedCardPanel card = new RoundedCardPanel(new GridBagLayout(), 24);
        card.setPreferredSize(new Dimension(620, 440));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        int row = 0;
        addRow(card, gbc, row++, "Focus Session Duration (minutes):", focusMinutesSpinner);
        addRow(card, gbc, row++, "Short Break Duration (minutes):", shortBreakSpinner);
        addRow(card, gbc, row++, "Long Break Duration (minutes):", longBreakSpinner);
        addRow(card, gbc, row++, "Focus Sessions Before Long Break:", sessionsBeforeLongSpinner);
        addRow(card, gbc, row++, "Daily Study Goal (minutes):", dailyGoalSpinner);

        soundNotificationsCheck.setOpaque(false);
        soundNotificationsCheck.setFont(ThemeManager.FONT_BODY);
        addRow(card, gbc, row++, "Sound Notifications:", soundNotificationsCheck);
        addRow(card, gbc, row++, "Application Theme:", themeSelector);

        JPanel btnBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 8));
        btnBar.setOpaque(false);

        StyledButton restoreBtn = new StyledButton("Restore Defaults", StyledButton.Variant.OUTLINE);
        restoreBtn.addActionListener(e -> restoreDefaults());

        StyledButton saveBtn = new StyledButton("Save Settings", StyledButton.Variant.PRIMARY);
        saveBtn.addActionListener(e -> saveSettings());

        btnBar.add(restoreBtn);
        btnBar.add(saveBtn);

        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 2;
        card.add(btnBar, gbc);

        wrapper.add(card);
        add(header, BorderLayout.NORTH);
        add(wrapper, BorderLayout.CENTER);
    }

    private void addRow(JPanel panel, GridBagConstraints gbc, int row, String labelText, Component comp) {
        gbc.gridy = row;
        gbc.gridx = 0;
        gbc.gridwidth = 1;
        gbc.weightx = 0.55;
        JLabel lbl = new JLabel(labelText);
        lbl.setFont(ThemeManager.FONT_BODY_BOLD);
        panel.add(lbl, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.45;
        panel.add(comp, gbc);
    }

    public void loadFromSettings() {
        UserSettings s = settingsService.getSettings();
        focusMinutesSpinner.setValue(s.getFocusDurationMinutes());
        shortBreakSpinner.setValue(s.getShortBreakDurationMinutes());
        longBreakSpinner.setValue(s.getLongBreakDurationMinutes());
        sessionsBeforeLongSpinner.setValue(s.getSessionsBeforeLongBreak());
        dailyGoalSpinner.setValue(s.getDailyStudyGoalMinutes());
        soundNotificationsCheck.setSelected(s.isSoundNotificationsEnabled());
        themeSelector.setSelectedItem(s.getThemePreset());
    }

    private void saveSettings() {
        try {
            UserSettings updated = new UserSettings();
            updated.setFocusDurationMinutes((Integer) focusMinutesSpinner.getValue());
            updated.setShortBreakDurationMinutes((Integer) shortBreakSpinner.getValue());
            updated.setLongBreakDurationMinutes((Integer) longBreakSpinner.getValue());
            updated.setSessionsBeforeLongBreak((Integer) sessionsBeforeLongSpinner.getValue());
            updated.setDailyStudyGoalMinutes((Integer) dailyGoalSpinner.getValue());
            updated.setSoundNotificationsEnabled(soundNotificationsCheck.isSelected());
            ThemePreset selectedPreset = (ThemePreset) themeSelector.getSelectedItem();
            updated.setThemePreset(selectedPreset);

            settingsService.updateSettings(updated);
            pomodoroEngine.applySettings(updated);
            ThemeManager.setActivePreset(updated.getThemePreset());
            mainFrame.refreshAllViews();
            mainFrame.showToast("Settings saved permanently.", false);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Invalid Settings", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Failed to save settings: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void restoreDefaults() {
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Restore all settings to default values (25/5/15 min, 4 sessions, Forest & Sage theme)?",
                "Restore Defaults",
                JOptionPane.YES_NO_OPTION
        );
        if (confirm == JOptionPane.YES_OPTION) {
            UserSettings defaults = settingsService.restoreDefaults();
            loadFromSettings();
            pomodoroEngine.applySettings(defaults);
            ThemeManager.setActivePreset(defaults.getThemePreset());
            mainFrame.refreshAllViews();
            mainFrame.showToast("Default settings restored.", false);
        }
    }

    public void applyTheme() {
        setBackground(ThemeManager.getBackground());
        headerTitle.setForeground(ThemeManager.getTextPrimary());
        soundNotificationsCheck.setForeground(ThemeManager.getTextPrimary());
        updateLabels(this);
        repaint();
    }

    private void updateLabels(Component c) {
        if (c instanceof JLabel lbl && lbl != headerTitle) {
            lbl.setForeground(ThemeManager.getTextPrimary());
        }
        if (c instanceof java.awt.Container container) {
            for (Component child : container.getComponents()) {
                updateLabels(child);
            }
        }
    }
}
