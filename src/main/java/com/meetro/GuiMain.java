package com.meetro;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

/**
 * Starts Meetro with the Swing graphical user interface.
 * Run it from the project folder because data is read from data/.
 */
public class GuiMain {

    public static void main(String[] args) {
        List<Line> lines;
        List<Facility> facilities;
        Map<String, String> koreanNames;

        try {
            lines = JsonLoader.loadLines(
                Path.of("data", "lines"));

            koreanNames = JsonLoader.loadKoreanNames(
                Path.of("data", "lines"));

            facilities = JsonLoader.loadFacilities(
                Path.of("data", "facilities"));

        } catch (IOException | RuntimeException e) {
            SwingUtilities.invokeLater(() ->
                    JOptionPane.showMessageDialog(
                            null,
                            "Could not read the data files: "
                                    + e.getMessage()
                                    + "\nPlease check the file named above, and run Meetro from the project folder.",
                            "Meetro - Data Error",
                            JOptionPane.ERROR_MESSAGE));

            return;
        }

        MeetroService service = new MeetroService(
                new SubwayGraph(lines), facilities, koreanNames);

        SwingUtilities.invokeLater(() -> {
            MeetroWindow window = new MeetroWindow(service);
            window.setVisible(true);
        });
    }
}
