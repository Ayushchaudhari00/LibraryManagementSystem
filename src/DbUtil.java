import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DbUtil {
    private final static String url = "jdbc:postgresql://localhost:5432/Db_name";
    private final static String username = "";
    private final static String password = "";

    public static Connection getConnection() {
        Connection cn = null;
        try {
            Class.forName("org.postgresql.Driver");
            cn = DriverManager.getConnection(url, username, password);
           }catch (ClassNotFoundException e) {
            System.out.println("Driver not found: " + e.getMessage());
        }catch(SQLException e){
        System.out.println(e.getMessage());
         }
        return cn;
    }
}

