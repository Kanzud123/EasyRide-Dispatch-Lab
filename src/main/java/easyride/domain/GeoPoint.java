package easyride.domain;

public record GeoPoint(double latitude, double longitude) {
    public GeoPoint {
        Checks.require(Double.isFinite(latitude) && Math.abs(latitude) <= 90, "Invalid latitude.");
        Checks.require(Double.isFinite(longitude) && Math.abs(longitude) <= 180, "Invalid longitude.");
    }
    /** Great-circle pickup distance, deliberately not a road route or ETA. */
    public double distanceKm(GeoPoint other) {
        double dLat = Math.toRadians(other.latitude - latitude);
        double dLon = Math.toRadians(other.longitude - longitude);
        double a = Math.pow(Math.sin(dLat / 2), 2)
                + Math.cos(Math.toRadians(latitude)) * Math.cos(Math.toRadians(other.latitude))
                * Math.pow(Math.sin(dLon / 2), 2);
        double bounded = Math.min(1, Math.max(0, a));
        return 6371.0088 * 2 * Math.atan2(Math.sqrt(bounded), Math.sqrt(1 - bounded));
    }
}
