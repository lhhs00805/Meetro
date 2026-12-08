package com.meetro;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Connects the Recommender to any screen: it runs a search and builds results
 * with stops, minutes, facility scores, and the reason for each score. It does not print anything.
 */
public class MeetroService {

    public static final int MINUTES_PER_STOP = 2;

    private final SubwayGraph graph;
    private final Recommender recommender;
    private final StationMatcher matcher;
    private final Map<String, Facility> facilityByStation = new HashMap<>();
    private final int stationsWithFacilities;

    public MeetroService(SubwayGraph graph, List<Facility> facilities) {
        this(graph, facilities, Map.of());
    }

    public MeetroService(SubwayGraph graph, List<Facility> facilities,
                        Map<String, String> koreanNames) {
        this.graph = graph;
        this.recommender = new Recommender(graph, facilities);
        this.matcher = new StationMatcher(graph, koreanNames);
        for (Facility facility : facilities) {
            facilityByStation.put(facility.station(), facility);
        }
        this.stationsWithFacilities = (int) facilities.stream()
                .filter(f -> graph.hasStation(f.station()))
                .count();
    }

    public StationMatcher matcher() {
        return matcher;
    }

    /** Returns up to 3 results, best first. Empty if no station fits the purpose. */
    public List<StationResult> search(List<String> starts, String purpose, TravelMode mode) {
        List<StationResult> results = new ArrayList<>();
        int rank = 1;
        for (Recommendation r : recommender.recommend(starts, purpose, mode)) {
            List<StationResult.Trip> trips = new ArrayList<>();
            for (int i = 0; i < starts.size(); i++) {
                int stops = r.stopsPerPerson().get(i);
                trips.add(new StationResult.Trip(starts.get(i), stops, stops * MINUTES_PER_STOP));
            }
            Facility facility = facilityByStation.get(r.station());
            results.add(new StationResult(rank++, r.station(), r.score(), facility.scoreFor(purpose),
                    List.copyOf(trips), facility.reasonFor(purpose)));
        }
        return results;
    }

    /** Short notes to show under the results, so users know the limits. */
    public List<String> notes() {
        List<String> notes = new ArrayList<>(List.of(
                "Score compares the stations in this search (0-100).",
                "Travel time is an estimate (about " + MINUTES_PER_STOP
                        + " minutes per stop). Transfer time is not included."));
        if (!allStationsHaveFacilities()) {
            notes.add("Only stations with facility data (" + stationsWithFacilities + " of "
                    + graph.stations().size() + ") can be recommended.");
        }
        return List.copyOf(notes);
    }

    public int totalStations() {
        return graph.stations().size();
    }

    public boolean allStationsHaveFacilities() {
        return stationsWithFacilities == graph.stations().size();
    }

    public int stationsWithFacilities() {
        return stationsWithFacilities;
    }
}
