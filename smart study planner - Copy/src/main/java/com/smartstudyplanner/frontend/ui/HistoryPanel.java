package com.smartstudyplanner.frontend.ui;

import com.smartstudyplanner.backend.model.StudySessionLog;
import com.smartstudyplanner.backend.service.SessionService;
import com.smartstudyplanner.frontend.components.RoundedCardPanel;
import com.smartstudyplanner.frontend.components.StyledButton;
import com.smartstudyplanner.util.DateTimeUtils;
import com.smartstudyplanner.util.ThemeManager;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.AbstractTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Displays permanent study session history with search, subject/date filtering, and session detail view.
 */
public class HistoryPanel extends JPanel {

    private final SessionService sessionService;

    private final JLabel headerTitle = new JLabel("Study Session History");
    private final JLabel summaryLabel = new JLabel("Total Completed Sessions: 0  •  Total Study Duration: 0s");

    private final JTextField taskSearchField = new JTextField(16);
    private final JComboBox<String> subjectFilterBox = new JComboBox<>();
    private final JTextField dateFilterField = new JTextField(10);

    private final HistoryTableModel tableModel = new HistoryTableModel();
    private final JTable historyTable = new JTable(tableModel);

    public HistoryPanel(SessionService sessionService) {
        this.sessionService = sessionService;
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
        summaryLabel.setFont(ThemeManager.FONT_BODY_BOLD);
        header.add(headerTitle, BorderLayout.WEST);
        header.add(summaryLabel, BorderLayout.EAST);

        RoundedCardPanel filterCard = new RoundedCardPanel(new FlowLayout(FlowLayout.LEFT, 10, 6), 12);
        taskSearchField.setToolTipText("Search by task name or subject");
        taskSearchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { reloadTable(); }
            @Override public void removeUpdate(DocumentEvent e) { reloadTable(); }
            @Override public void changedUpdate(DocumentEvent e) { reloadTable(); }
        });

        subjectFilterBox.addActionListener(e -> reloadTable());
        dateFilterField.setToolTipText("Filter by date (YYYY-MM-DD)");

        StyledButton applyDateBtn = new StyledButton("Apply Date", StyledButton.Variant.PRIMARY);
        applyDateBtn.addActionListener(e -> reloadTable());

        StyledButton clearBtn = new StyledButton("Clear", StyledButton.Variant.OUTLINE);
        clearBtn.addActionListener(e -> {
            taskSearchField.setText("");
            subjectFilterBox.setSelectedIndex(0);
            dateFilterField.setText("");
            reloadTable();
        });

        filterCard.add(new JLabel("Search Task:"));
        filterCard.add(taskSearchField);
        filterCard.add(new JLabel("Subject:"));
        filterCard.add(subjectFilterBox);
        filterCard.add(new JLabel("Date (YYYY-MM-DD):"));
        filterCard.add(dateFilterField);
        filterCard.add(applyDateBtn);
        filterCard.add(clearBtn);

        RoundedCardPanel tableCard = new RoundedCardPanel(new BorderLayout(0, 12));
        historyTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        historyTable.setRowHeight(34);
        historyTable.setShowGrid(false);
        historyTable.setIntercellSpacing(new Dimension(0, 4));
        historyTable.setFont(ThemeManager.FONT_BODY);
        historyTable.getTableHeader().setFont(ThemeManager.FONT_SMALL_BOLD);
        historyTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    viewSelectedDetails();
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(historyTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());

        JPanel actionBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actionBar.setOpaque(false);
        StyledButton detailsBtn = new StyledButton("View Session Details", StyledButton.Variant.OUTLINE);
        detailsBtn.addActionListener(e -> viewSelectedDetails());
        actionBar.add(detailsBtn);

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

    private void viewSelectedDetails() {
        int row = historyTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a session from the table.", "No Selection", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        StudySessionLog log = tableModel.getSessionAt(row);
        String msg = String.format(
                "Session ID: %s%nTask: %s%nTask ID: %s%nSubject: %s%nType: %s%nStart Time: %s%nEnd Time: %s%nDuration: %s%nStatus: %s",
                log.getSessionId(),
                log.getTaskName(),
                log.getTaskId() != null ? log.getTaskId() : "General Study",
                log.getSubject(),
                log.getSessionType(),
                DateTimeUtils.formatDisplayDateTime(log.getStartTime()),
                DateTimeUtils.formatDisplayDateTime(log.getEndTime()),
                DateTimeUtils.formatDurationHuman(log.getDurationSeconds()),
                log.getCompletionStatus()
        );
        JOptionPane.showMessageDialog(this, msg, "Session Details", JOptionPane.INFORMATION_MESSAGE);
    }

    public void refreshData() {
        Object prevSubject = subjectFilterBox.getSelectedItem();
        subjectFilterBox.removeAllItems();
        subjectFilterBox.addItem("All Subjects");
        for (String s : sessionService.getDistinctSubjects()) {
            subjectFilterBox.addItem(s);
        }
        if (prevSubject != null) {
            subjectFilterBox.setSelectedItem(prevSubject);
        }

        int totalSessions = sessionService.getCompletedFocusSessions().size();
        long totalSec = sessionService.getTotalCompletedFocusSeconds();
        summaryLabel.setText("Total Completed Sessions: " + totalSessions
                + "  •  Total Study Duration: " + DateTimeUtils.formatDurationHuman(totalSec));

        reloadTable();
    }

    private void reloadTable() {
        LocalDate dateFilter = null;
        String dateText = dateFilterField.getText().trim();
        if (!dateText.isEmpty()) {
            try {
                dateFilter = DateTimeUtils.parseIsoDate(dateText);
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Invalid Date", JOptionPane.WARNING_MESSAGE);
                return;
            }
        }
        String subject = (String) subjectFilterBox.getSelectedItem();
        List<StudySessionLog> list = sessionService.filterSessions(taskSearchField.getText(), subject, dateFilter);
        tableModel.setSessions(list);
    }

    public void applyTheme() {
        setBackground(ThemeManager.getBackground());
        headerTitle.setForeground(ThemeManager.getTextPrimary());
        summaryLabel.setForeground(ThemeManager.getPrimary());
        historyTable.setBackground(ThemeManager.getCardBackground());
        historyTable.setForeground(ThemeManager.getTextPrimary());
        if (historyTable.getParent() instanceof javax.swing.JViewport vp) {
            vp.setBackground(ThemeManager.getCardBackground());
        }
        historyTable.getTableHeader().setBackground(ThemeManager.getSurfaceAlt());
        historyTable.getTableHeader().setForeground(ThemeManager.getTextPrimary());
        updateChildLabels(this);
        repaint();
    }

    private void updateChildLabels(java.awt.Component c) {
        if (c instanceof JLabel lbl && lbl != headerTitle && lbl != summaryLabel) {
            lbl.setForeground(ThemeManager.getTextPrimary());
        }
        if (c instanceof java.awt.Container container) {
            for (java.awt.Component child : container.getComponents()) {
                updateChildLabels(child);
            }
        }
    }

    private static class HistoryTableModel extends AbstractTableModel {
        private final String[] columns = {"Session ID", "Task Name", "Subject", "Session Type", "Start Time", "End Time", "Duration", "Status"};
        private List<StudySessionLog> sessions = new ArrayList<>();

        public void setSessions(List<StudySessionLog> sessions) {
            this.sessions = new ArrayList<>(sessions);
            fireTableDataChanged();
        }

        public StudySessionLog getSessionAt(int row) {
            return sessions.get(row);
        }

        @Override public int getRowCount() { return sessions.size(); }
        @Override public int getColumnCount() { return columns.length; }
        @Override public String getColumnName(int col) { return columns[col]; }

        @Override
        public Object getValueAt(int rowIndex, int columnIndex) {
            StudySessionLog s = sessions.get(rowIndex);
            return switch (columnIndex) {
                case 0 -> s.getSessionId() != null && s.getSessionId().length() > 8
                        ? s.getSessionId().substring(0, 8) : s.getSessionId();
                case 1 -> s.getTaskName();
                case 2 -> s.getSubject();
                case 3 -> s.getSessionType();
                case 4 -> DateTimeUtils.formatDisplayDateTime(s.getStartTime());
                case 5 -> DateTimeUtils.formatTimeOnly(s.getEndTime());
                case 6 -> DateTimeUtils.formatDurationHuman(s.getDurationSeconds());
                case 7 -> s.getCompletionStatus();
                default -> "";
            };
        }
    }
}
