package easyride.evaluation;

import easyride.domain.Driver;
import easyride.domain.GeoPoint;
import easyride.domain.Stop;
import easyride.export.ReportExporter;
import easyride.matching.*;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.stream.Collectors;

/** A small reproducible comparison, not a real-world performance benchmark. No database is changed. */
public final class MatchingExperiment {
    private MatchingExperiment() {}
    public static void main(String[] args) throws IOException {
        List<Driver> fixtures = List.of(
                new Driver("D01", "Rakib", 4.6, new GeoPoint(23.7330, 90.3930), true),
                new Driver("D02", "Sakib", 4.9, new GeoPoint(23.7510, 90.3810), true),
                new Driver("D03", "Mim", 4.8, new GeoPoint(23.7465, 90.3760), true),
                new Driver("D04", "Hasan", 4.7, new GeoPoint(23.7800, 90.4070), true));
        List<Stop> stops = List.of(
                new Stop("DU / TSC", new GeoPoint(23.7328, 90.3959)),
                new Stop("Dhanmondi 27", new GeoPoint(23.7516, 90.3740)),
                new Stop("Shahbag", new GeoPoint(23.7389, 90.3958)),
                new Stop("Mohakhali", new GeoPoint(23.7776, 90.4056)),
                new Stop("Farmgate", new GeoPoint(23.7574, 90.3903)));
        Map<String, List<Driver>> scenarios = new LinkedHashMap<>();
        scenarios.put("All available", fixtures);
        scenarios.put("D01 busy", fixtures.stream().map(d -> new Driver(d.id(), d.name(), d.rating(), d.point(), !d.id().equals("D01"))).toList());
        List<String> rows = new ArrayList<>();
        rows.add("Scenario,Pickup,Policy,Chosen driver,Pickup km,Rating,Candidate count");
        for (var scenario : scenarios.entrySet()) {
            for (Stop stop : stops) {
                for (DriverMatchingStrategy policy : List.of(new NearestDriverStrategy(), new HighestRatedDriverStrategy())) {
                    var ranked = policy.rank(stop.point(), scenario.getValue());
                    var chosen = ranked.stream().findFirst().orElseThrow();
                    rows.add(List.of(scenario.getKey(), stop.name(), policy.name(), chosen.driver().id(),
                            String.format(Locale.ROOT, "%.6f", chosen.pickupKm()), Double.toString(chosen.driver().rating()),
                            Integer.toString(ranked.size())).stream().map(ReportExporter::csvCell).collect(Collectors.joining(",")));
                }
            }
        }
        Path output = Path.of(System.getProperty("easyride.experiment", "evaluation/matching-results.csv")).toAbsolutePath();
        Files.createDirectories(output.getParent());
        Files.write(output, rows);
        System.out.println("Saved " + (rows.size() - 1) + " controlled comparison rows to " + output);
    }
}
