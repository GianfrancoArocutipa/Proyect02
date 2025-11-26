package Datos;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import javax.swing.JOptionPane;

public class ClsConexion {
    private static final String URL = "jdbc:mysql://bkna5lh23m46ymtfxdpu-mysql.services.clever-cloud.com:3306/bkna5lh23m46ymtfxdpu";
    private static final String USER = "ugmxca58t57gnfrx";
    private static final String PASSWORD = "rXYyUsupXPiPpQ0ho0Hm";

    static {
        // Suprimir específicamente el warning del driver deprecated
        System.setProperty("java.util.logging.SimpleFormatter.format", 
            "%1$tY-%1$tm-%1$td %1$tH:%1$tM:%1$tS %4$s %2$s %5$s%6$s%n");
    }
    
    public static Connection getConnection() {
        try {
            // Para MySQL Connector 9.4.0, usa Properties para una configuración más precisa
            Properties properties = new Properties();
            properties.setProperty("user", USER);
            properties.setProperty("password", PASSWORD);
            properties.setProperty("useSSL", "false");
            properties.setProperty("allowPublicKeyRetrieval", "true");
            properties.setProperty("serverTimezone", "UTC-5");
            properties.setProperty("logger", "com.mysql.cj.log.StandardLogger");
            properties.setProperty("profileSQL", "false");
            
            return DriverManager.getConnection(URL, properties);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, 
                "Error de conexión: " + e.getMessage(),
                "Error de Base de Datos", JOptionPane.ERROR_MESSAGE);
            return null;
        }
    }
    
    public static boolean verificarConexion() {
        try (Connection conn = getConnection()) {
            return conn != null;
        } catch (SQLException e) {
            return false;
        }
    }
}