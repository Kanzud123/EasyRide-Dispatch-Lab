package easyride.storage;

import easyride.domain.Checks;
import easyride.port.Store;
import easyride.port.UnitOfWork;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import java.util.function.Function;

public final class SqliteDatabase implements UnitOfWork {
    private final String url;
    private final Properties properties = new Properties();
    public SqliteDatabase(Path file) {
        Path absolute = file.toAbsolutePath().normalize();
        try { Files.createDirectories(absolute.getParent()); }
        catch (IOException ex) { throw new StorageFailure("Cannot create the data directory.", ex); }
        url = "jdbc:sqlite:" + absolute;
        properties.setProperty("foreign_keys", "true");
        properties.setProperty("busy_timeout", "5000");
        // Acquire the SQLite write reservation before reading booking/payment state.
        properties.setProperty("transaction_mode", "IMMEDIATE");
        try (Connection connection = connect()) {
            connection.setAutoCommit(false);
            Schema.initialize(connection);
            connection.commit();
        } catch (SQLException ex) { throw new StorageFailure("Cannot open the EasyRide database: " + absolute, ex); }
    }
    private Connection connect() throws SQLException { return DriverManager.getConnection(url, properties); }
    @Override public <T> T execute(Function<Store, T> work) {
        try (Connection connection = connect()) {
            connection.setAutoCommit(false);
            try {
                T result = work.apply(new JdbcStore(connection));
                connection.commit();
                return result;
            } catch (RuntimeException | SQLException ex) {
                try { connection.rollback(); }
                catch (SQLException rollbackFailure) { ex.addSuppressed(rollbackFailure); }
                throw ex;
            }
        } catch (SQLException ex) { throw new StorageFailure("Database operation failed. No partial change was saved.", ex); }
    }
}
