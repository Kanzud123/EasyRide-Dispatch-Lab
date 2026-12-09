package easyride.domain;

public record Driver(String id, String name, double rating, GeoPoint point, boolean available, boolean hasLogin) {
    public Driver(String id, String name, double rating, GeoPoint point, boolean available) {
        this(id, name, rating, point, available, false);
    }
    public Driver {
        id = Checks.text(id, "Driver ID");
        name = Checks.text(name, "Driver name");
        Checks.require(Double.isFinite(rating) && rating >= 0 && rating <= 5, "Rating must be 0 to 5.");
    }
}
