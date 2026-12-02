package com.meetro;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;

import javax.swing.*;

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

    private final JTextArea resultArea = new JTextArea(16, 50);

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
        JPanel panel = new JPanel(new BorderLayout());

        panel.setBorder(
                BorderFactory.createTitledBorder(
                        "Recommendation results"));

        resultArea.setEditable(false);
        resultArea.setLineWrap(true);
        resultArea.setWrapStyleWord(true);

        resultArea.setText(
                "Enter starting stations and click Find.");

        panel.add(new JScrollPane(resultArea),
                BorderLayout.CENTER);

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
            resultArea.setText(
                    String.join("\n", validation.errors()));

            resultArea.setCaretPosition(0);
            return;
        }

        List<StationResult> results = service.search(
                validation.starts(),
                validation.purpose(),
                validation.mode());

        showResults(results);
    }

    private void showResults(List<StationResult> results) {
        if (results.isEmpty()) {
            resultArea.setText(
                    "No stations match the selected purpose.");

            resultArea.setCaretPosition(0);
            return;
        }

        StringBuilder text = new StringBuilder();

        text.append("Top ")
                .append(results.size())
                .append(" recommendations\n\n");

        for (StationResult result : results) {
            text.append("#")
                    .append(result.rank())
                    .append("  ")
                    .append(result.station())
                    .append("\n");

            text.append("Score: ")
                    .append(result.score())
                    .append("/100\n");

            text.append("Facility score: ")
                    .append(result.facilityScore())
                    .append("/5\n");

            for (int i = 0; i < result.trips().size(); i++) {
                StationResult.Trip trip = result.trips().get(i);

                text.append("  Person ")
                        .append(i + 1)
                        .append(" (")
                        .append(trip.start())
                        .append("): ")
                        .append(trip.stops())
                        .append(" stops, about ")
                        .append(trip.minutes())
                        .append(" min\n");
            }

            text.append("\n");
        }

        resultArea.setText(text.toString());
        resultArea.setCaretPosition(0);
    }
}
