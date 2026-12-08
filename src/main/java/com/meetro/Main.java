package com.meetro;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * Starts Meetro in the console.
 * Run it from the project folder, because the data is read from data/.
 */
public class Main {
    public static void main(String[] args) {
        List<Line> lines;
        List<Facility> facilities;
        Map<String, String> koreanNames;
        try {
            lines = JsonLoader.loadLines(Path.of("data", "lines"));
            koreanNames = JsonLoader.loadKoreanNames(Path.of("data", "lines"));
            facilities = JsonLoader.loadFacilities(Path.of("data", "facilities"));
        } catch (IOException | RuntimeException e) {
            // RuntimeException: a data problem that JsonLoader does not check yet (GuiMain catches it the same way)
            System.out.println("Could not read the data files: " + e.getMessage());
            System.out.println("Please check the file named above, and run Meetro from the project folder (the folder that has data/).");
            return;
        }

        MeetroService service = new MeetroService(new SubwayGraph(lines), facilities, koreanNames);
        new ConsoleApp(new Scanner(System.in), System.out, service).run();
    }
}

