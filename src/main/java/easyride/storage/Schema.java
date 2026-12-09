package easyride.storage;

import easyride.domain.Checks;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import java.util.Map;

final class Schema {
    private static final int VERSION = 4;
    private Schema() {}
    static void initialize(Connection connection) throws SQLException {
        try (Statement statement = connection.createStatement()) {
            int version;
            try (var result = statement.executeQuery("PRAGMA user_version")) {
                result.next();
                version = result.getInt(1);
                Checks.require(version <= VERSION, "Database was created by a newer EasyRide version.");
            }
            for (String sql : TABLES) { statement.execute(sql); }
            // TABLES brings fresh and older databases up to the version 3 baseline.
            for (int from = Math.max(version, 3); from < VERSION; from++) {
                for (String sql : UPGRADES.get(from)) { statement.execute(sql); }
            }
            statement.execute("PRAGMA user_version = " + VERSION);
        }
    }
    private static final List<String> TABLES = List.of(
        """
        CREATE TABLE IF NOT EXISTS operators (
          id INTEGER PRIMARY KEY CHECK(id = 1), username TEXT NOT NULL UNIQUE COLLATE NOCASE,
          display_name TEXT NOT NULL, salt TEXT NOT NULL, password_hash TEXT NOT NULL,
          iterations INTEGER NOT NULL, created_at TEXT NOT NULL)
        """,
        """
        CREATE TABLE IF NOT EXISTS customers (
          id TEXT PRIMARY KEY, name TEXT NOT NULL, balance INTEGER NOT NULL CHECK(balance >= 0))
        """,
        """
        CREATE TABLE IF NOT EXISTS drivers (
          id TEXT PRIMARY KEY, name TEXT NOT NULL, rating REAL NOT NULL CHECK(rating BETWEEN 0 AND 5),
          lat REAL NOT NULL CHECK(lat BETWEEN -90 AND 90), lon REAL NOT NULL CHECK(lon BETWEEN -180 AND 180))
        """,
        """
        CREATE TABLE IF NOT EXISTS trips (
          id TEXT PRIMARY KEY, customer_id TEXT NOT NULL REFERENCES customers(id),
          driver_id TEXT NOT NULL REFERENCES drivers(id),
          pickup TEXT NOT NULL, pickup_lat REAL NOT NULL, pickup_lon REAL NOT NULL,
          destination TEXT NOT NULL, dest_lat REAL NOT NULL, dest_lon REAL NOT NULL,
          distance TEXT NOT NULL, strategy TEXT NOT NULL, breakdown TEXT NOT NULL,
          fare INTEGER NOT NULL CHECK(fare >= 0),
          status TEXT NOT NULL CHECK(status IN ('REQUESTED','EN_ROUTE','COMPLETED','CANCELLED')),
          created_at TEXT NOT NULL, updated_at TEXT NOT NULL)
        """,
        "CREATE UNIQUE INDEX IF NOT EXISTS one_active_driver ON trips(driver_id) WHERE status IN ('REQUESTED','EN_ROUTE')",
        "CREATE UNIQUE INDEX IF NOT EXISTS one_active_customer ON trips(customer_id) WHERE status IN ('REQUESTED','EN_ROUTE')",
        """
        CREATE TABLE IF NOT EXISTS payments (
          trip_id TEXT PRIMARY KEY REFERENCES trips(id), customer_id TEXT NOT NULL REFERENCES customers(id),
          method TEXT NOT NULL, reference TEXT NOT NULL, amount INTEGER NOT NULL CHECK(amount >= 0), at TEXT NOT NULL)
        """,
        """
        CREATE TABLE IF NOT EXISTS accounts (
          username TEXT PRIMARY KEY COLLATE NOCASE, display_name TEXT NOT NULL, salt TEXT NOT NULL,
          password_hash TEXT NOT NULL, iterations INTEGER NOT NULL, created_at TEXT NOT NULL,
          role TEXT NOT NULL CHECK(role IN ('RIDER','DISPATCHER')), customer_id TEXT NOT NULL)
        """,
        // The old single dispatcher account keeps working after the upgrade.
        """
        INSERT OR IGNORE INTO accounts(username, display_name, salt, password_hash, iterations, created_at, role, customer_id)
          SELECT username, display_name, salt, password_hash, iterations, created_at, 'DISPATCHER', '' FROM operators
        """,
        """
        CREATE TABLE IF NOT EXISTS trip_events (
          sequence INTEGER PRIMARY KEY AUTOINCREMENT, trip_id TEXT NOT NULL REFERENCES trips(id),
          action TEXT NOT NULL, status TEXT NOT NULL, at TEXT NOT NULL)
        """,
        "INSERT OR IGNORE INTO customers VALUES ('C01','Kanzud',0),('C02','Nusrat',0),('C03','Rafi',0)",
        """
        INSERT OR IGNORE INTO drivers VALUES
          ('D01','Rakib',4.6,23.7330,90.3930), ('D02','Sakib',4.9,23.7510,90.3810),
          ('D03','Mim',4.8,23.7465,90.3760), ('D04','Hasan',4.7,23.7800,90.4070)
        """
    );
    private static final Map<Integer, List<String>> UPGRADES = Map.of(3, List.of(
        "ALTER TABLE accounts RENAME TO accounts_v3",
        """
        CREATE TABLE accounts (
          username TEXT PRIMARY KEY COLLATE NOCASE, display_name TEXT NOT NULL, salt TEXT NOT NULL,
          password_hash TEXT NOT NULL, iterations INTEGER NOT NULL, created_at TEXT NOT NULL,
          role TEXT NOT NULL CHECK(role IN ('RIDER','DISPATCHER','DRIVER')), customer_id TEXT NOT NULL,
          driver_id TEXT UNIQUE REFERENCES drivers(id),
          CHECK ((role = 'DRIVER' AND driver_id IS NOT NULL AND customer_id = '')
              OR (role <> 'DRIVER' AND driver_id IS NULL)))
        """,
        """
        INSERT INTO accounts(username,display_name,salt,password_hash,iterations,created_at,role,customer_id)
          SELECT username,display_name,salt,password_hash,iterations,created_at,role,customer_id FROM accounts_v3
        """,
        "DROP TABLE accounts_v3"
    ));
}
