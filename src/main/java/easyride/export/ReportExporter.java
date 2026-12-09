package easyride.export;

import easyride.application.DashboardSnapshot;
import easyride.domain.Trip;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public final class ReportExporter implements easyride.port.ReportWriter {
    private final Path directory;
    public ReportExporter(Path directory) { this.directory = directory.toAbsolutePath().normalize(); }
    public static String csvCell(String value) {
        String safe = value.replaceFirst("^(\\s*[=+@-])", "'$1");
        return "\"" + safe.replace("\"", "\"\"") + "\"";
    }
    public Path trips(List<Trip> trips) {
        String header = "Trip ID,Rider,Driver,Pickup,Destination,Distance km,Strategy,Status,Fare BDT,Created UTC\r\n";
        String rows = trips.stream().map(t -> List.of(t.id(), t.customerName(), t.driverName(),
                t.pickup().name(), t.destination().name(), t.distanceKm().toPlainString(), t.strategy(),
                t.status().name(), t.fare().amount(), t.createdAt().toString()).stream()
                .map(ReportExporter::csvCell).collect(Collectors.joining(","))).collect(Collectors.joining("\r\n"));
        return save("trips", ".csv", "\uFEFF" + header + rows + "\r\n");
    }
    public Path receipt(Trip trip, DashboardSnapshot snapshot) {
        String payment = snapshot.payments().stream().filter(p -> p.tripId().equals(trip.id()))
                .map(p -> p.method() + " " + p.amount() + " (" + p.reference() + ")").findFirst().orElse("Not paid yet");
        String content = "EASYRIDE | TRIP RECEIPT\n"
                + "\nTrip: " + trip.id() + "\nStatus: " + trip.status()
                + "\nRider: " + trip.customerName() + "\nDriver: " + trip.driverName()
                + "\nFrom: " + trip.pickup().name() + "\nTo: " + trip.destination().name()
                + "\nRoute distance: " + trip.distanceKm() + " km\nMatching: " + trip.strategy()
                + "\nCreated (UTC): " + trip.createdAt() + "\n\n" + trip.fareBreakdown()
                + "\nQuoted total: " + trip.fare() + "\nPayment: " + payment
                + "\n\nTrip events\n" + snapshot.events().stream().filter(e -> e.tripId().equals(trip.id()))
                .map(e -> e.at() + " | " + e.action() + " -> " + e.status()).collect(Collectors.joining("\n")) + "\n";
        return save("receipt", ".txt", content);
    }
    private Path save(String prefix, String suffix, String content) {
        try {
            Files.createDirectories(directory);
            Path file = directory.resolve(prefix + "-" + UUID.randomUUID() + suffix);
            Files.writeString(file, content, StandardCharsets.UTF_8, StandardOpenOption.CREATE_NEW);
            return file;
        } catch (IOException ex) { throw new IllegalStateException("Cannot save report in " + directory, ex); }
    }
}
