package com.meetro;

import java.util.ArrayList;
import java.util.List;

/**
 * Validates search inputs independently of the Swing window.
 * Reuses the same station matching and input rules as the console.
 */
public class SearchForm {

    private final StationMatcher matcher;

    public SearchForm(StationMatcher matcher) {
        this.matcher = matcher;
    }

    public record ValidationResult(
            List<String> starts,
            String purpose,
            TravelMode mode,
            List<String> errors) {

        public boolean isValid() {
            return errors.isEmpty();
        }
    }

    public ValidationResult validate(
            List<String> stationInputs,
            String purposeInput,
            TravelMode mode) {

        List<String> starts = new ArrayList<>();
        List<String> errors = new ArrayList<>();

        // Validate the number of people.
        if (InputRules.parsePeople(
                String.valueOf(stationInputs.size())) == null) {
            errors.add("Please enter between 2 and 6 starting stations.");
        }

        // Validate each starting station.
        for (int i = 0; i < stationInputs.size(); i++) {
            String input = stationInputs.get(i);
            String person = "Person " + (i + 1);

            if (input == null || input.isBlank()) {
                errors.add(person + ": Please enter a station name.");
                continue;
            }

            String station = matcher.find(input);

            if (station == null) {
                List<String> suggestions = matcher.suggest(input);

                String message = person
                        + ": Unknown station: " + input;

                if (!suggestions.isEmpty()) {
                    message += ". Did you mean: "
                            + String.join(", ", suggestions) + "?";
                }

                errors.add(message);
            } else {
                starts.add(station);
            }
        }

        // Validate the purpose.
        String purpose = purposeInput == null
                ? null : InputRules.parsePurpose(purposeInput);

        if (purpose == null) {
            errors.add("Please select a valid purpose.");
        }

        // Validate the travel mode.
        if (mode == null) {
            errors.add("Please select a travel mode.");
        }

        return new ValidationResult(
                List.copyOf(starts),
                purpose,
                mode,
                List.copyOf(errors));
    }
}
