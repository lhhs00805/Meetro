package com.meetro;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

/**
 * Swing window for entering starting stations and displaying
 * meeting station recommendations.
 */
public class MeetroWindow extends JFrame {

    private final MeetroService service;
    private final SearchForm searchForm;

    private final List<JTextField> stationFields = new ArrayList<>();

    private final JPanel stationPanel =
            new JPanel(new GridLayout(0, 1, 5, 5));

    private final JButton addButton = new JButton("+ Add person");
    private final JButton removeButton = new JButton("- Remove");

    private final JComboBox<String> purposeBox = new JComboBox<>(
            InputRules.PURPOSES.stream()
                    .map(p -> Character.toUpperCase(p.charAt(0))
                            + p.substring(1))
                    .toArray(String[]::new));

    private final JRadioButton fairButton =
            new JRadioButton("Fair (default)", true);

    private final JRadioButton totalButton =
            new JRadioButton("Total");

        private final JTable resultTable = new JTable() {
        @Override
        public String getToolTipText(MouseEvent event) {
            int row = rowAtPoint(event.getPoint());
            int column = columnAtPoint(event.getPoint());

            if (row < 0 || column < 0) {
                return null;
            }

            Object value = getValueAt(row, column);

            return value == null ? null : value.toString();
        }

        @Override
        protected JTableHeader createDefaultTableHeader() {
            return new JTableHeader(getColumnModel()) {
                @Override
                public String getToolTipText(MouseEvent event) {
                    int column = columnAtPoint(event.getPoint());

                    if (column < 0) {
                        return null;
                    }

                    return getColumnModel().getColumn(column)
                            .getHeaderValue().toString();
                }
            };
        }
    };

    private final JTextArea resultMessage = new JTextArea(
            "Enter starting stations and click Find.");

    public MeetroWindow(MeetroService service) {
        super("Meetro - Meeting Station Finder");

        this.service = service;
        this.searchForm = new SearchForm(service.matcher());

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel content = new JPanel(new BorderLayout(10, 10));
        content.setBorder(
                BorderFactory.createEmptyBorder(15, 15, 15, 15));

        setContentPane(content);

        content.add(createInputPanel(), BorderLayout.NORTH);
        content.add(createResultPanel(), BorderLayout.CENTER);
        content.add(createNotesPanel(), BorderLayout.SOUTH);

        for (int i = 0; i < InputRules.MIN_PEOPLE; i++) {
            addPerson();
        }

        pack();
        setMinimumSize(new Dimension(620, 700));
        setLocationRelativeTo(null);
    }

    private JPanel createInputPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Find your meeting station");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 22f));

        panel.add(title);
        panel.add(Box.createVerticalStrut(10));

        stationPanel.setBorder(
                BorderFactory.createTitledBorder(
                        "Starting stations (2-6 people)"));

        panel.add(stationPanel);

        JPanel personButtons = new JPanel(
                new FlowLayout(FlowLayout.LEFT));

        personButtons.add(addButton);
        personButtons.add(removeButton);

        addButton.addActionListener(e -> addPerson());
        removeButton.addActionListener(e -> removePerson());

        panel.add(personButtons);

        JPanel purposePanel = new JPanel(
                new FlowLayout(FlowLayout.LEFT));

        purposePanel.add(new JLabel("Purpose:"));
        purposePanel.add(purposeBox);

        panel.add(purposePanel);

        ButtonGroup modes = new ButtonGroup();
        modes.add(fairButton);
        modes.add(totalButton);

        JPanel modePanel = new JPanel(new GridLayout(0, 1));

        modePanel.setBorder(
                BorderFactory.createTitledBorder("Travel mode"));

        modePanel.add(fairButton);
        modePanel.add(new JLabel(
                "Make the longest trip as short as possible."));

        modePanel.add(totalButton);
        modePanel.add(new JLabel(
                "Minimize everyone's combined travel."));

        panel.add(modePanel);

        JButton findButton = new JButton("Find meeting stations");
        findButton.addActionListener(e -> findStations());

        JPanel findPanel = new JPanel(
                new FlowLayout(FlowLayout.CENTER));

        findPanel.add(findButton);
        panel.add(findPanel);

        getRootPane().setDefaultButton(findButton);

        return panel;
    }

        private JPanel createResultPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));

        panel.setBorder(
                BorderFactory.createTitledBorder(
                        "Recommendation results"));

        resultMessage.setEditable(false);
        resultMessage.setLineWrap(true);
        resultMessage.setWrapStyleWord(true);
        resultMessage.setOpaque(false);

        resultTable.setRowHeight(30);
        resultTable.setFillsViewportHeight(true);
        resultTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        resultTable.getTableHeader().setReorderingAllowed(false);

        DefaultTableCellRenderer centerRenderer =
                new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        resultTable.setDefaultRenderer(Object.class, centerRenderer);

        JScrollPane tableScroll = new JScrollPane(resultTable);
        tableScroll.setPreferredSize(new Dimension(850, 280));

        panel.add(resultMessage, BorderLayout.NORTH);
        panel.add(tableScroll, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createNotesPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        panel.setBorder(
                BorderFactory.createTitledBorder("Notes"));

        JTextArea notesArea = new JTextArea(
                String.join("\n", service.notes()), 4, 50);

        notesArea.setEditable(false);
        notesArea.setLineWrap(true);
        notesArea.setWrapStyleWord(true);
        notesArea.setOpaque(false);

        panel.add(new JScrollPane(notesArea),
                BorderLayout.CENTER);

        return panel;
    }

    private void addPerson() {
        if (stationFields.size() >= InputRules.MAX_PEOPLE) {
            return;
        }

        stationFields.add(new JTextField(25));
        refreshStationPanel();
    }

    private void removePerson() {
        if (stationFields.size() <= InputRules.MIN_PEOPLE) {
            return;
        }

        stationFields.remove(stationFields.size() - 1);
        refreshStationPanel();
    }

    private void refreshStationPanel() {
        stationPanel.removeAll();

        for (int i = 0; i < stationFields.size(); i++) {
            JPanel row = new JPanel(new BorderLayout(8, 0));

            row.add(new JLabel("Person " + (i + 1) + ":"),
                    BorderLayout.WEST);

            row.add(stationFields.get(i),
                    BorderLayout.CENTER);

            stationPanel.add(row);
        }

        addButton.setEnabled(
                stationFields.size() < InputRules.MAX_PEOPLE);

        removeButton.setEnabled(
                stationFields.size() > InputRules.MIN_PEOPLE);

        stationPanel.revalidate();
        stationPanel.repaint();
    }

        private void findStations() {
        List<String> inputs = stationFields.stream()
                .map(JTextField::getText)
                .toList();

        String purpose = (String) purposeBox.getSelectedItem();

        TravelMode mode = fairButton.isSelected()
                ? TravelMode.LONGEST
                : TravelMode.TOTAL;

        SearchForm.ValidationResult validation =
                searchForm.validate(inputs, purpose, mode);

        if (!validation.isValid()) {
            resultTable.setModel(new DefaultTableModel());

            resultMessage.setText(
                    String.join("\n", validation.errors()));

            resultMessage.setCaretPosition(0);
            return;
        }

        List<StationResult> results = service.search(
                validation.starts(),
                validation.purpose(),
                validation.mode());

        showResults(results, validation.purpose());
    }

        private void showResults(List<StationResult> results, String purpose) {
        if (results.isEmpty()) {
            resultTable.setModel(new DefaultTableModel());
            resultMessage.setText(ResultText.noResult(purpose));
            resultMessage.setCaretPosition(0);
            return;
        }

        ResultTableData data = ResultTableData.from(results, purpose);

        String[] columns = data.columns().toArray(String[]::new);

        String[][] rows = data.rows().stream()
                .map(row -> row.toArray(String[]::new))
                .toArray(String[][]::new);

        DefaultTableModel model = new DefaultTableModel(rows, columns) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        resultTable.setModel(model);

        resultTable.getColumnModel().getColumn(0)
                .setPreferredWidth(190);

        for (int i = 1; i < resultTable.getColumnCount(); i++) {
            resultTable.getColumnModel().getColumn(i)
                    .setPreferredWidth(210);
        }

        resultMessage.setText(
                "Recommended stations for "
                        + ResultText.capitalize(purpose));

        resultMessage.setCaretPosition(0);
    }
}
