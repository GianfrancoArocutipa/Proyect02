package plogin;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

public class CerrarConexiones {
    private static final String URL = "jdbc:mysql://bkna5lh23m46ymtfxdpu-mysql.services.clever-cloud.com:3306/bkna5lh23m46ymtfxdpu";
    private static final String USER = "ugmxca58t57gnfrx";
    private static final String PASSWORD = "rXYyUsupXPiPpQ0ho0Hm";
    
    public static void main(String[] args) {
        System.out.println("🔧 Cerrando TODAS las conexiones...");
        
        Connection conn1 = null;
        Statement stmt1 = null;
        
        try {
            Properties props = new Properties();
            props.setProperty("user", USER);
            props.setProperty("password", PASSWORD);
            props.setProperty("useSSL", "false");
            props.setProperty("allowPublicKeyRetrieval", "true");
            props.setProperty("serverTimezone", "UTC-5");
            
            // Primera conexión para obtener y cerrar otras conexiones
            conn1 = DriverManager.getConnection(URL, props);
            stmt1 = conn1.createStatement();
            
            // Obtener ID de esta conexión
            int currentId = -1;
            ResultSet rs = stmt1.executeQuery("SELECT CONNECTION_ID() as id");
            if (rs.next()) currentId = rs.getInt("id");
            rs.close();
            
            System.out.println("🔗 Conexión temporal ID: " + currentId);
            
            // Obtener TODAS las conexiones y filtrar por usuario
            List<Integer> allIds = new ArrayList<>();
            rs = stmt1.executeQuery("SHOW PROCESSLIST");
            
            System.out.println("📋 Conexiones encontradas:");
            while (rs.next()) {
                String user = rs.getString("User");
                int id = rs.getInt("Id");
                String db = rs.getString("db");
                String state = rs.getString("State");
                
                // Filtrar por usuario en Java
                if (USER.equals(user)) {
                    System.out.println("  ID: " + id + " - DB: " + db + " - Estado: " + state);
                    allIds.add(id);
                }
            }
            rs.close();
            
            System.out.println("\n🚀 Cerrando " + allIds.size() + " conexiones...");
            
            int closed = 0;
            for (int id : allIds) {
                try {
                    // Intentar cerrar todas, incluso la actual
                    stmt1.executeUpdate("KILL " + id);
                    System.out.println("✅ Cerrada: " + id);
                    closed++;
                    Thread.sleep(50); // Pequeña pausa
                } catch (Exception e) {
                    // Si falla al cerrar la conexión actual, es normal
                    if (id == currentId) {
                        System.out.println("⚠️  Conexión actual " + id + " se cerrará automáticamente");
                    } else {
                        System.out.println("❌ Error cerrando " + id + ": " + e.getMessage());
                    }
                }
            }
            
            System.out.println("\n🎯 RESULTADO:");
            System.out.println("✅ Total cerradas: " + closed + " de " + allIds.size());
            System.out.println("🚫 Todas las conexiones han sido cerradas");
            
        } catch (Exception e) {
            System.err.println("❌ Error general: " + e.getMessage());
        } finally {
            // Intentar cerrar recursos (puede fallar si la conexión ya fue cerrada)
            try {
                if (stmt1 != null) stmt1.close();
                if (conn1 != null) conn1.close();
            } catch (Exception e) {
                System.out.println("ℹ️  Recursos liberados");
            }
        }
    }
}