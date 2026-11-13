package tools;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

/**
 * A small stand-alone check that the database tools are installed correctly.
 * It reads db.properties from the project folder, connects to the database server,
 * and prints the server version. It never prints the password.
 * Run it from NetBeans: right-click this file, then Run File.
 */
public final class DbCheck {
    private DbCheck() { }

    public static void main(String[] args) {
        Path file = Paths.get("db.properties");
        if (!Files.exists(file)) {
            fail("Cannot find db.properties in the project folder. Create it as described in Part 6 of the setup guide. "
                    + "Use the password you chose in Part 3.");
            return;
        }
        Properties settings = new Properties();
        try (InputStream in = Files.newInputStream(file)) {
            settings.load(in);
        } catch (IOException problem) {
            fail("Cannot read db.properties: " + problem.getMessage());
            return;
        }

        String host = settings.getProperty("db.host", "localhost").trim();
        String port = settings.getProperty("db.port", "3306").trim();
        String name = settings.getProperty("db.name", "").trim();
        String user = settings.getProperty("db.user", "").trim();
        String password = settings.getProperty("db.password", "");
        String url = "jdbc:mariadb://" + host + ":" + port + "/" + name;

        System.out.println("Connecting to " + url + " as user '" + user + "' ...");
        try (Connection connection = DriverManager.getConnection(url, user, password);
             Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery("SELECT VERSION(), DATABASE()")) {
            result.next();
            System.out.println("CONNECTED. Server version: " + result.getString(1));
            String database = result.getString(2);
            System.out.println(database == null ? "No database selected (db.name is empty)."
                    : "Using database: " + database);
            System.out.println("DbCheck: PASS");
        } catch (SQLException problem) {
            if (problem.getMessage() != null && problem.getMessage().contains("No suitable driver")) {
                fail("The JDBC driver jar is not on this project's Libraries list.");
            } else {
                fail("Could not connect. SQLState " + problem.getSQLState() + ", error "
                        + problem.getErrorCode() + ": " + problem.getMessage());
            }
        }
    }

    private static void fail(String message) {
        System.out.println("DbCheck: FAIL - " + message);
    }
}