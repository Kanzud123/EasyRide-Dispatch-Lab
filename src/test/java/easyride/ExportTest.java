package easyride;


import easyride.export.ReportExporter;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.*;
import static org.junit.jupiter.api.Assertions.*;

class ExportTest {
    @TempDir Path dir;
    @Test void csvEscapesQuotesCommasNewlinesAndFormulaPrefixes() {
        assertEquals("\"A,\"\"B\"\"\nC\"", ReportExporter.csvCell("A,\"B\"\nC"));
        assertEquals("\"'=1+1\"", ReportExporter.csvCell("=1+1"));
        assertEquals("\"'  @SUM(1)\"", ReportExporter.csvCell("  @SUM(1)"));
    }
    @Test void csvContainsSavedTripAndUtf8Bom() throws Exception {
        TestSupport.enableFleet(dir.resolve("db.sqlite"));
        var service = TestSupport.service(dir.resolve("db.sqlite")); var trip = service.book(TestSupport.request("C01"));
        var file = new ReportExporter(dir.resolve("exports")).trips(service.snapshot().trips());
        String csv = Files.readString(file);
        assertTrue(csv.startsWith("\uFEFFTrip ID")); assertTrue(csv.contains(trip.id())); assertTrue(csv.contains(trip.fare().amount()));
    }
    @Test void receiptShowsPaymentOnlyAfterCompletion() throws Exception {
        TestSupport.enableFleet(dir.resolve("db.sqlite"));
        var service = TestSupport.service(dir.resolve("db.sqlite")); var trip = service.book(TestSupport.request("C01"));
        var exporter = new ReportExporter(dir.resolve("exports"));
        assertTrue(Files.readString(exporter.receipt(trip, service.snapshot())).contains("Payment: Not paid yet"));
        service.accept(trip.id(), trip.driverId()); var complete = service.complete(trip.id(), "Cash", "");
        String receipt = Files.readString(exporter.receipt(complete, service.snapshot()));
        assertTrue(receipt.contains("Payment: Cash " + trip.fare())); assertTrue(receipt.contains("COMPLETE -> COMPLETED"));
    }
}
