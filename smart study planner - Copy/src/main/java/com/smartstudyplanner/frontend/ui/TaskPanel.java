package com.smartstudyplanner.frontend.ui;

import com.smartstudyplanner.backend.model.StudyTask;
import com.smartstudyplanner.backend.model.StudyTask.Priority;
import com.smartstudyplanner.backend.model.StudyTask.TaskStatus;
import com.smartstudyplanner.backend.service.TaskService;
import com.smartstudyplanner.frontend.components.RoundedCardPanel;
import com.smartstudyplanner.frontend.components.StyledButton;
import com.smartstudyplanner.util.DateTimeUtils;
import com.smartstudyplanner.util.ThemeManager;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableCellRenderer;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Full CRUD Task Management panel with search, filtering, sorting, progress bars, and validation.
 */
public class TaskPanel extends JPanel {

    private final TaskService taskService;
    private final MainFrame mainFrame;

    private final JLabel headerTitle = new JLabel("My Study Tasks");
    private final JTextField searchField = new JTextField(16);
    private final JComboBox<String> subjectFilterBox = new JComboBox<>();
    private final JComboBox<Object> priorityFilterBox = new JComboBox<>();
    private final JComboBox<Object> statusFilterBox = new JComboBox<>();
    private final JCheckBox sortByDueDateCheck = new JCheckBox("Sort by Due Date", true);

    private final TaskTableModel tableModel = new TaskTableModel();
    private final JTable taskTable = new JTable(tableModel);

    public TaskPanel(TaskService taskService, MainFrame mainFrame) {
        this.taskService = taskService;
        this.mainFrame = mainFrame;

        setLayout(new BorderLayout(0, 16));
        setBorder(new EmptyBorder(24, 28, 24, 28));
        buildUI();
        applyTheme();
        refreshData();
    }

    private void buildUI() {
        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        headerTitle.setFont(ThemeManager.FONT_TITLE);

        StyledButton addBtn = new StyledButton("+ Add Task", StyledButton.Variant.PRIMARY);
        addBtn.addActionListener(e -> openTaskDialog(null));

        header.add(headerTitle, BorderLayout.WEST);
        header.add(addBtn, BorderLayout.EAST);

        // Filter bar card
        RoundedCardPanel filterCard = new RoundedCardPanel(new FlowLayout(FlowLayout.LEFT, 10, 6), 12);
        searchField.setToolTipText("Search by title, subject, or description");
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { reloadTable(); }
            @Override public void removeUpdate(DocumentEvent e) { reloadTable(); }
            @Override public void changedUpdate(DocumentEvent e) { reloadTable(); }
        });

        priorityFilterBox.addItem("All Priorities");
        for (Priority p : Priority.values()) priorityFilterBox.addItem(p);

        statusFilterBox.addItem("All Statuses");
        for (TaskStatus s : TaskStatus.values()) statusFilterBox.addItem(s);

        subjectFilterBox.addActionListener(e -> reloadTable());
        priorityFilterBox.addActionListener(e -> reloadTable());
        statusFilterBox.addActionListener(e -> reloadTable());
        sortByDueDateCheck.setOpaque(false);
        sortByDueDateCheck.addActionListener(e -> reloadTable());

        StyledButton clearFiltersBtn = new StyledButton("Clear", StyledButton.Variant.OUTLINE);
        clearFiltersBtn.addActionListener(e -> {
            searchField.setText("");
            subjectFilterBox.setSelectedIndex(0);
            priorityFilterBox.setSelectedIndex(0);
            statusFilterBox.setSelectedIndex(0);
            sortByDueDateCheck.setSelected(true);
            reloadTable();
        });

        filterCard.add(new JLabel("Search:"));
        filterCard.add(searchField);
        filterCard.add(new JLabel("Subject:"));
        filterCard.add(subjectFilterBox);
        filterCard.add(new JLabel("Priority:"));
        filterCard.add(priorityFilterBox);
        filterCard.add(new JLabel("Status:"));
        filterCard.add(statusFilterBox);
        filterCard.add(sortByDueDateCheck);
        filterCard.add(clearFiltersBtn);

        // Table card
        RoundedCardPanel tableCard = new RoundedCardPanel(new BorderLayout(0, 12));
        taskTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        taskTable.setRowHeight(38);
        taskTable.setShowGrid(false);
        taskTable.setIntercellSpacing(new Dimension(0, 4));
        taskTable.getTableHeader().setFont(ThemeManager.FONT_SMALL_BOLD);
        taskTable.setFont(ThemeManager.FONT_BODY);

        taskTable.getColumnModel().getColumn(5).setCellRenderer(new ProgressBarRenderer());
        taskTable.getColumnModel().getColumn(2).setCellRenderer(new PriorityBadgeRenderer());
        taskTable.getColumnModel().getColumn(6).setCellRenderer(new StatusBadgeRenderer());

        JScrollPane scrollPane = new JScrollPane(taskTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());

        // Action bar
        JPanel actionBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actionBar.setOpaque(false);

        StyledButton focusBtn = new StyledButton("Start Focus on Task", StyledButton.Variant.SECONDARY);
        focusBtn.addActionListener(e -> focusSelectedTask());

        StyledButton completeBtn = new StyledButton("Mark Completed", StyledButton.Variant.SUCCESS);
        completeBtn.addActionListener(e -> markSelectedCompleted());

        StyledButton editBtn = new StyledButton("Edit Task", StyledButton.Variant.OUTLINE);
        editBtn.addActionListener(e -> editSelectedTask());

        StyledButton deleteBtn = new StyledButton("Delete Task", StyledButton.Variant.DANGER);
        deleteBtn.addActionListener(e -> deleteSelectedTask());

        actionBar.add(focusBtn);
        actionBar.add(completeBtn);
        actionBar.add(editBtn);
        actionBar.add(deleteBtn);

        tableCard.add(scrollPane, BorderLayout.CENTER);
        tableCard.add(actionBar, BorderLayout.SOUTH);

        JPanel topStack = new JPanel();
        topStack.setLayout(new BoxLayout(topStack, BoxLayout.Y_AXIS));
        topStack.setOpaque(false);
        topStack.add(header);
        topStack.add(Box.createVerticalStrut(12));
        topStack.add(filterCard);

        add(topStack, BorderLayout.NORTH);
        add(tableCard, BorderLayout.CENTER);
    }

    public void openAddTaskDialog() {
        openTaskDialog(null);
    }

    private void openTaskDialog(StudyTask existing) {
        Frame owner = (Frame) SwingUtilities.getWindowAncestor(this);
        JDialog dialog = new JDialog(owner, existing == null ? "Add New Task" : "Edit Task", true);
        dialog.setSize(480, 470);
        dialog.setLocationRelativeTo(this);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(new EmptyBorder(18, 20, 18, 20));
        form.setBackground(ThemeManager.getCardBackground());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        JTextField titleField = new JTextField(existing != null ? existing.getTitle() : "", 22);
        JTextField subjectField = new JTextField(existing != null ? existing.getSubject() : "", 22);
        JTextArea descArea = new JTextArea(existing != null ? existing.getDescription() : "", 3, 22);
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);
        JComboBox<Priority> priorityBox = new JComboBox<>(Priority.values());
        if (existing != null) priorityBox.setSelectedItem(existing.getPriority());

        JTextField dueDateField = new JTextField(
                existing != null && existing.getDueDate() != null
                        ? DateTimeUtils.formatIsoDate(existing.getDueDate())
                        : DateTimeUtils.formatIsoDate(LocalDate.now()),
                22
        );
        JSpinner estPomodoroSpinner = new JSpinner(new SpinnerNumberModel(
                existing != null ? existing.getEstimatedPomodoros() : 2, 1, 100, 1));
        JComboBox<TaskStatus> statusBox = new JComboBox<>(TaskStatus.values());
        if (existing != null) statusBox.setSelectedItem(existing.getStatus());

        int row = 0;
        addFormRow(form, gbc, row++, "Task Title *:", titleField);
        addFormRow(form, gbc, row++, "Subject *:", subjectField);
        addFormRow(form, gbc, row++, "Description:", new JScrollPane(descArea));
        addFormRow(form, gbc, row++, "Priority:", priorityBox);
        addFormRow(form, gbc, row++, "Due Date (YYYY-MM-DD) *:", dueDateField);
        addFormRow(form, gbc, row++, "Estimated Pomodoros *:", estPomodoroSpinner);
        addFormRow(form, gbc, row++, "Task Status:", statusBox);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setOpaque(false);
        StyledButton cancelBtn = new StyledButton("Cancel", StyledButton.Variant.OUTLINE);
        cancelBtn.addActionListener(e -> dialog.dispose());

        StyledButton saveBtn = new StyledButton(existing == null ? "Create Task" : "Save Changes", StyledButton.Variant.PRIMARY);
        saveBtn.addActionListener(e -> {
            try {
                String title = titleField.getText();
                String subject = subjectField.getText();
                String desc = descArea.getText();
                Priority priority = (Priority) priorityBox.getSelectedItem();
                String dueDate = dueDateField.getText();
                int est = (Integer) estPomodoroSpinner.getValue();
                TaskStatus status = (TaskStatus) statusBox.getSelectedItem();

                if (existing == null) {
                    taskService.addTask(title, subject, desc, priority, dueDate, est, status);
                    mainFrame.showToast("Task created successfully.", false);
                } else {
                    taskService.updateTask(existing.getId(), title, subject, desc, priority, dueDate, est, status);
                    mainFrame.showToast("Task updated successfully.", false);
                }
                dialog.dispose();
                mainFrame.refreshAllViews();
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(dialog, ex.getMessage(), "Validation Error", JOptionPane.WARNING_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Could not save task: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        buttons.add(cancelBtn);
        buttons.add(saveBtn);

        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 2;
        form.add(buttons, gbc);

        dialog.setContentPane(form);
        dialog.setVisible(true);
    }

    private void addFormRow(JPanel panel, GridBagConstraints gbc, int row, String label, Component field) {
        gbc.gridy = row;
        gbc.gridx = 0;
        gbc.gridwidth = 1;
        gbc.weightx = 0.35;
        JLabel lbl = new JLabel(label);
        lbl.setFont(ThemeManager.FONT_BODY_BOLD);
        lbl.setForeground(ThemeManager.getTextPrimary());
        panel.add(lbl, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.65;
        panel.add(field, gbc);
    }

    private StudyTask getSelectedTask() {
        int row = taskTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a task first.", "No Selection", JOptionPane.INFORMATION_MESSAGE);
            return null;
        }
        return tableModel.getTaskAt(row);
    }

    private void editSelectedTask() {
        StudyTask selected = getSelectedTask();
        if (selected != null) {
            openTaskDialog(selected);
        }
    }

    private void markSelectedCompleted() {
        StudyTask selected = getSelectedTask();
        if (selected == null) return;
        taskService.markTaskCompleted(selected.getId());
        mainFrame.showToast("Marked '" + selected.getTitle() + "' as Completed.", false);
        mainFrame.refreshAllViews();
    }

    private void deleteSelectedTask() {
        StudyTask selected = getSelectedTask();
        if (selected == null) return;
        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete \"" + selected.getTitle() + "\"?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );
        if (choice == JOptionPane.YES_OPTION) {
            taskService.deleteTask(selected.getId());
            mainFrame.showToast("Task deleted.", false);
            mainFrame.refreshAllViews();
        }
    }

    private void focusSelectedTask() {
        StudyTask selected = getSelectedTask();
        if (selected != null) {
            mainFrame.focusOnTask(selected);
        }
    }

    public void refreshData() {
        Object prevSubject = subjectFilterBox.getSelectedItem();
        subjectFilterBox.removeAllItems();
        subjectFilterBox.addItem("All Subjects");
        for (String sub : taskService.getDistinctSubjects()) {
            subjectFilterBox.addItem(sub);
        }
        if (prevSubject != null) {
            subjectFilterBox.setSelectedItem(prevSubject);
        }
        reloadTable();
    }

    private void reloadTable() {
        String query = searchField.getText();
        String subject = (String) subjectFilterBox.getSelectedItem();
        Priority priority = priorityFilterBox.getSelectedItem() instanceof Priority p ? p : null;
        TaskStatus status = statusFilterBox.getSelectedItem() instanceof TaskStatus s ? s : null;
        boolean sortDue = sortByDueDateCheck.isSelected();

        List<StudyTask> filtered = taskService.searchAndFilter(query, subject, priority, status, sortDue);
        tableModel.setTasks(filtered);
    }

    public void applyTheme() {
        setBackground(ThemeManager.getBackground());
        headerTitle.setForeground(ThemeManager.getTextPrimary());
        taskTable.setBackground(ThemeManager.getCardBackground());
        taskTable.setForeground(ThemeManager.getTextPrimary());
        if (taskTable.getParent() instanceof javax.swing.JViewport vp) {
            vp.setBackground(ThemeManager.getCardBackground());
        }
        taskTable.getTableHeader().setBackground(ThemeManager.getSurfaceAlt());
        taskTable.getTableHeader().setForeground(ThemeManager.getTextPrimary());
        sortByDueDateCheck.setForeground(ThemeManager.getTextPrimary());
        updateChildLabels(this);
        repaint();
    }

    private void updateChildLabels(Component c) {
        if (c instanceof JLabel lbl && lbl != headerTitle) {
            lbl.setForeground(ThemeManager.getTextPrimary());
        }
        if (c instanceof java.awt.Container container) {
            for (Component child : container.getComponents()) {
                updateChildLabels(child);
            }
        }
    }

    private static class TaskTableModel extends AbstractTableModel {
        private final String[] columns = {"Title", "Subject", "Priority", "Due Date", "Pomodoros", "Progress", "Status"};
        private List<StudyTask> tasks = new ArrayList<>();

        public void setTasks(List<StudyTask> tasks) {
            this.tasks = new ArrayList<>(tasks);
            fireTableDataChanged();
        }

        public StudyTask getTaskAt(int row) {
            return tasks.get(row);
        }

        @Override public int getRowCount() { return tasks.size(); }
        @Override public int getColumnCount() { return columns.length; }
        @Override public String getColumnName(int col) { return columns[col]; }

        @Override
        public Object getValueAt(int rowIndex, int columnIndex) {
            StudyTask t = tasks.get(rowIndex);
            return switch (columnIndex) {
                case 0 -> t.getTitle();
                case 1 -> t.getSubject();
                case 2 -> t.getPriority();
                case 3 -> DateTimeUtils.formatIsoDate(t.getDueDate());
                case 4 -> t.getCompletedPomodoros() + " / " + t.getEstimatedPomodoros();
                case 5 -> t.getProgressPercentage();
                case 6 -> t.getStatus();
                default -> "";
            };
        }
    }

    private static class ProgressBarRenderer extends JProgressBar implements TableCellRenderer {
        ProgressBarRenderer() {
            super(0, 100);
            setStringPainted(true);
            setBorder(new EmptyBorder(6, 6, 6, 6));
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            double pct = value instanceof Double d ? d : 0.0;
            setValue((int) Math.round(pct));
            setString(String.format("%.0f%%", pct));
            setForeground(pct >= 100.0 ? ThemeManager.SUCCESS : ThemeManager.getPrimary());
            setBackground(isSelected ? table.getSelectionBackground() : ThemeManager.getSurfaceAlt());
            return this;
        }
    }

    private static class PriorityBadgeRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            setFont(ThemeManager.FONT_SMALL_BOLD);
            if (value instanceof Priority p) {
                setForeground(switch (p) {
                    case HIGH -> ThemeManager.DANGER;
                    case MEDIUM -> ThemeManager.WARNING;
                    case LOW -> ThemeManager.SUCCESS;
                });
            }
            return this;
        }
    }

    private static class StatusBadgeRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            setFont(ThemeManager.FONT_SMALL_BOLD);
            if (value instanceof TaskStatus s) {
                setForeground(switch (s) {
                    case COMPLETED -> ThemeManager.SUCCESS;
                    case IN_PROGRESS -> ThemeManager.getPrimary();
                    case PENDING -> ThemeManager.getTextMuted();
                });
            }
            return this;
        }
    }
}
