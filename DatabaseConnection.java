import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** STUDENT WORKSPACE: configure a local database using environment variables.
 * Requires MySQL Connector/J on the runtime classpath in --mysql mode.
 */
public final class DatabaseConnection {
    private DatabaseConnection() {}
    public static Connection open() throws SQLException {
        // db parameters
        String url       = "jdbc:mysql://localhost/zybooksdb";
        String user      = "root";
        String password  = "";
        // create a connection to the database
        Connection conn = DriverManager.getConnection(url, user, password);
        return conn;
    }
}
