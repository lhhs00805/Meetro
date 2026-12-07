package com.meetro;

import java.util.ArrayList;
import java.util.List;

/**
 * Prepares recommendation table data independently of Swing,
 * so the table content can be tested without opening a GUI.
 */
public record ResultTableData(
        List<String> columns,
        List<List<String>> rows) {

    public static ResultTableData from(
            List<StationResult> results, String purpose) {

        List<String> columns = new ArrayList<>();
        List<List<String>> rows = new ArrayList<>();

        columns.add("Station");

        for (StationResult result : results) {
            columns.add(result.rank() + ". " + result.station());
        }

        if (results.isEmpty()) {
            return new ResultTableData(columns, rows);
        }

        // Overall scores
        List<String> overallRow = new ArrayList<>();
        overallRow.add("Overall score");

        for (StationResult result : results) {
            overallRow.add(result.score() + " / 100");
        }

        rows.add(overallRow);

        // Facility scores
        List<String> facilityRow = new ArrayList<>();
        facilityRow.add(ResultText.capitalize(purpose) + " score");

        for (StationResult result : results) {
            facilityRow.add(result.facilityScore() + " / 5");
        }

        rows.add(facilityRow);

        // Facility score explanations
        List<String> reasonRow = new ArrayList<>();
        reasonRow.add("Why this score?");

        for (StationResult result : results) {
            ScoreReason reason = result.reason();
            reasonRow.add(reason.isEmpty() ? "—" : reason.text());
        }

        rows.add(reasonRow);

        // Individual travel information
        int people = results.get(0).trips().size();

        for (int i = 0; i < people; i++) {
            List<String> tripRow = new ArrayList<>();

            String start = results.get(0).trips().get(i).start();

            tripRow.add("Person " + (i + 1) + " (" + start + ")");

            for (StationResult result : results) {
                StationResult.Trip trip = result.trips().get(i);

                tripRow.add(trip.stops()
                    + (trip.stops() == 1 ? " stop, about " : " stops, about ")
                    + trip.minutes() + " min");
            }

            rows.add(tripRow);
        }

        return new ResultTableData(columns, rows);
    }
}