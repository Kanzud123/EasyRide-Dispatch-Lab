package easyride.storage;

import easyride.domain.*;
import easyride.port.Store;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

final class JdbcStore implements Store {
    private final Connection connection;
    JdbcStore(Connection connection) { this.connection = connection; }
    @FunctionalInterface private interface RowMapper<T> { T map(ResultSet row) throws SQLException; }
    private PreparedStatement prepare(String sql, Object... args) throws SQLException {
        PreparedStatement statement = connection.prepareStatement(sql);
        for (int i = 0; i < args.length; i++) { statement.setObject(i + 1, args[i]); }
        return statement;
    }
    private int update(String sql, Object... args) {
        try (PreparedStatement statement = prepare(sql, args)) { return statement.executeUpdate(); }
        catch (SQLException ex) { throw new StorageFailure("Database write failed; changes were rolled back.", ex); }
    }
    private <T> List<T> query(String sql, RowMapper<T> mapper, Object... args) {
        try (PreparedStatement statement = prepare(sql, args); ResultSet rows = statement.executeQuery()) {
            List<T> result = new ArrayList<>();
            while (rows.next()) { result.add(mapper.map(rows)); }
            return List.copyOf(result);
        } catch (SQLException ex) { throw new StorageFailure("Cannot read saved data.", ex); }
    }
    private Customer customerRow(ResultSet r) throws SQLException {
        return new Customer(r.getString("id"), r.getString("name"));
    }
    public List<Customer> customers() { return query("SELECT * FROM customers ORDER BY id", this::customerRow); }
    public Optional<Customer> customer(String id) {
        return query("SELECT * FROM customers WHERE id=?", this::customerRow, id).stream().findFirst();
    }
    public void addCustomer(Customer c) { update("INSERT INTO customers(id,name,balance) VALUES (?,?,0)", c.id(), c.name()); }
    public List<Driver> drivers() {
        return query("""
            SELECT d.*, a.driver_id IS NOT NULL AS has_login, NOT EXISTS(SELECT 1 FROM trips t WHERE t.driver_id=d.id
              AND t.status IN ('REQUESTED','EN_ROUTE')) AS available
              FROM drivers d LEFT JOIN accounts a ON a.driver_id=d.id ORDER BY d.id
            """, r -> new Driver(r.getString("id"), r.getString("name"), r.getDouble("rating"),
                new GeoPoint(r.getDouble("lat"), r.getDouble("lon")), r.getBoolean("available"), r.getBoolean("has_login")));
    }
    public void addDriver(Driver d) {
        update("INSERT INTO drivers VALUES (?,?,?,?,?)", d.id(), d.name(), d.rating(), d.point().latitude(), d.point().longitude());
    }
    private easyride.auth.StoredOperator operatorRow(ResultSet r) throws SQLException {
        return new easyride.auth.StoredOperator(r.getString("username"), r.getString("display_name"),
                new easyride.auth.PasswordDigest(r.getString("salt"), r.getString("password_hash"), r.getInt("iterations")),
                Instant.parse(r.getString("created_at")),
                easyride.auth.Role.valueOf(r.getString("role")), r.getString("customer_id"),
                Optional.ofNullable(r.getString("driver_id")).orElse(""));
    }
    public Optional<easyride.auth.StoredOperator> firstOperator() {
        return query("SELECT * FROM accounts LIMIT 1", this::operatorRow).stream().findFirst();
    }
    public Optional<easyride.auth.StoredOperator> operator(String username) {
        return query("SELECT * FROM accounts WHERE username=?", this::operatorRow, username).stream().findFirst();
    }
    public void addOperator(easyride.auth.StoredOperator account) {
        update("""
                INSERT INTO accounts(username,display_name,salt,password_hash,iterations,created_at,role,customer_id,driver_id)
                VALUES (?,?,?,?,?,?,?,?,NULLIF(?, ''))
                """, account.username(), account.displayName(),
                account.password().saltBase64(), account.password().hashBase64(), account.password().iterations(), account.createdAt().toString(),
                account.role().name(), account.customerId(), account.driverId());
    }
    private static final String TRIP_SELECT = """
        SELECT t.*, c.name AS customer_name, d.name AS driver_name FROM trips t
          JOIN customers c ON t.customer_id=c.id JOIN drivers d ON t.driver_id=d.id
        """;
    private Trip tripRow(ResultSet r) throws SQLException {
        return new Trip(r.getString("id"), r.getString("customer_id"), r.getString("customer_name"),
                r.getString("driver_id"), r.getString("driver_name"),
                new Stop(r.getString("pickup"), new GeoPoint(r.getDouble("pickup_lat"), r.getDouble("pickup_lon"))),
                new Stop(r.getString("destination"), new GeoPoint(r.getDouble("dest_lat"), r.getDouble("dest_lon"))),
                new BigDecimal(r.getString("distance")), r.getString("strategy"), r.getString("breakdown"),
                new Money(r.getLong("fare")), TripStatus.valueOf(r.getString("status")),
                Instant.parse(r.getString("created_at")), Instant.parse(r.getString("updated_at")));
    }
    public List<Trip> trips() { return query(TRIP_SELECT + " ORDER BY t.created_at DESC, t.rowid DESC", this::tripRow); }
    public Optional<Trip> trip(String id) { return query(TRIP_SELECT + " WHERE t.id=?", this::tripRow, id).stream().findFirst(); }
    public boolean hasActiveTrip(String customerId) {
        return !query("SELECT id FROM trips WHERE customer_id=? AND status IN ('REQUESTED','EN_ROUTE')",
                r -> r.getString(1), customerId).isEmpty();
    }
    public void addTrip(Trip t) {
        update("INSERT INTO trips VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)", t.id(), t.customerId(), t.driverId(),
                t.pickup().name(), t.pickup().point().latitude(), t.pickup().point().longitude(),
                t.destination().name(), t.destination().point().latitude(), t.destination().point().longitude(),
                t.distanceKm().toPlainString(), t.strategy(), t.fareBreakdown(), t.fare().poisha(),
                t.status().name(), t.createdAt().toString(), t.updatedAt().toString());
    }
    public void changeStatus(String id, TripStatus expected, TripStatus target, Instant at) {
        Checks.require(update("UPDATE trips SET status=?, updated_at=? WHERE id=? AND status=?",
                target.name(), at.toString(), id, expected.name()) == 1, "Trip changed. Refresh and try again.");
    }
    public void addEvent(TripEvent e) {
        update("INSERT INTO trip_events(trip_id,action,status,at) VALUES (?,?,?,?)",
                e.tripId(), e.action(), e.status().name(), e.at().toString());
    }
    public List<TripEvent> events() {
        return query("SELECT * FROM trip_events ORDER BY sequence", r -> new TripEvent(r.getString("trip_id"),
                r.getString("action"), TripStatus.valueOf(r.getString("status")), Instant.parse(r.getString("at"))));
    }
    public void addPayment(Payment p) {
        update("INSERT INTO payments VALUES (?,?,?,?,?,?)", p.tripId(), p.customerId(), p.method(), p.reference(),
                p.amount().poisha(), p.at().toString());
    }
    public List<Payment> payments() {
        return query("SELECT * FROM payments ORDER BY at DESC, rowid DESC", r -> new Payment(r.getString("trip_id"),
                r.getString("customer_id"), r.getString("method"), r.getString("reference"),
                new Money(r.getLong("amount")), Instant.parse(r.getString("at"))));
    }
}
