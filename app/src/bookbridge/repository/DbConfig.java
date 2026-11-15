package bookbridge.repository;

import bookbridge.exception.StorageException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.SQLNonTransientConnectionException;
import java.sql.SQLTransientConnectionException;
import java.util.Properties;

/**
 * Connection settings read from db.properties (host, port, user, password, name).
 * The file is NOT stored in Git, so the password never leaves the laptop.
 * By default it is read from the project folder; -Ddb.config=path can point somewhere else.
 * toString() never shows the password.
 */
public final class DbConfig {
    private final String host;
    private final String port;
    private final String database;
    private final String user;
    private final String password;

    private DbConfig(String host, String port, String database, String user, String password) {
        this.host = host;
        this.port = port;
        this.database = database;
        this.user = user;
        this.password = password;
    }

    /** Reads db.properties, or throws a StorageException that says how to fix the problem. */
    public static DbConfig load() {
        Path file = Paths.get(System.getProperty("db.config", "db.properties"));
        if (!Files.exists(file)) {
            throw new StorageException("The settings file db.properties was not found in the project folder ("
                    + file.toAbsolutePath() + "). Create it as described in the setup guide.");
        }
        Properties settings = new Properties();
        try (InputStream in = Files.newInputStream(file)) {
            settings.load(in);
        } catch (IOException problem) {
            throw new StorageException("The settings file db.properties could not be read: " + problem.getMessage(),
                    problem);
        }
        String name = settings.getProperty("db.name", "").trim();
        String user = settings.getProperty("db.user", "").trim();
        if (name.isEmpty() || user.isEmpty()) {
            throw new StorageException("db.properties must contain db.user and db.name (see the setup guide).");
        }
        return new DbConfig(settings.getProperty("db.host", "localhost").trim(),
                settings.getProperty("db.port", "3306").trim(), name, user, settings.getProperty("db.password", ""));
    }

    public String databaseName() {
        return database;
    }

    /**
     * Opens a NEW connection. The short time-outs keep the window from hanging when MySQL is stopped.
     * useAffectedRows=false makes UPDATE report "rows found", so an update that changes nothing still counts as 1.
     */
    public Connection open() throws SQLException {
        String url = "jdbc:mariadb://" + host + ":" + port + "/" + database
                + "?connectTimeout=3000&socketTimeout=15000&useAffectedRows=false";
        return DriverManager.getConnection(url, user, password);
    }

    /** Turns a SQLException into a StorageException with a message a student can act on. */
    public StorageException problem(SQLException failure) {
        String state = failure.getSQLState() == null ? "" : failure.getSQLState();
        int code = failure.getErrorCode();
        String message;
        if (failure instanceof SQLNonTransientConnectionException || failure instanceof SQLTransientConnectionException
                || state.startsWith("08")) {
            message = "The database cannot be reached. Open the XAMPP Control Panel, make sure MySQL is running "
                    + "(green), then try again. Nothing was changed by this action.";
        } else if (code == 1045 || "28000".equals(state)) {
            message = "The database refused the login. Check db.user and db.password in db.properties.";
        } else if (code == 1049) {
            message = "The database \"" + database + "\" does not exist yet. Import schema.sql in phpMyAdmin first.";
        } else if (code == 1146) {
            message = "A table is missing in \"" + database + "\". Import schema.sql in phpMyAdmin again.";
        } else if (code == 1062 || (state.startsWith("23") && code != 1451 && code != 1452)) {
            message = "The database refused the change because it would duplicate or break a rule ("
                    + failure.getMessage() + ").";
        } else if (code == 1451 || code == 1452) {
            message = "The database refused the change because other records depend on it ("
                    + failure.getMessage() + ").";
        } else {
            message = "The database reported a problem (error " + code + ", SQLState " + state + "): "
                    + failure.getMessage();
        }
        return new StorageException(message, failure);
    }

    @Override
    public String toString() {
        return "DbConfig[" + user + "@" + host + ":" + port + "/" + database + "]";
    }
}
