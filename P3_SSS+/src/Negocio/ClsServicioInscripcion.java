package Negocio;

import Datos.ClsInscripcionDAO;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import Datos.ClsConexion;

public class ClsServicioInscripcion {
    private ClsInscripcionDAO inscripcionDAO;

    public ClsServicioInscripcion() {
        this.inscripcionDAO = new ClsInscripcionDAO();
    }

    public List<Object[]> obtenerAsistentesConVerificacion(int idEvento) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Object[]> resultados = new ArrayList<>();

        try {
            conn = ClsConexion.getConnection();
            if (conn == null) {
                System.err.println("Error: No se pudo conectar a la base de datos");
                return resultados;
            }

            String sql = "SELECT " +
                        "u.id_usuario, " +
                        "u.usuario, " +
                        "i.id_inscripcion, " +
                        "COALESCE(v.codigo_verificacion, 'Sin código') as codigo, " +
                        "CASE WHEN v.verificador_id IS NOT NULL AND v.verificador_id != 1 THEN 'Sí' ELSE 'No' END as asistio " +
                        "FROM inscripciones i " +
                        "INNER JOIN usuarios u ON i.id_usuario = u.id_usuario " +
                        "LEFT JOIN verificaciones_asistencia v ON i.id_inscripcion = v.id_inscripcion " +
                        "WHERE i.id_evento = ?";

            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, idEvento);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                Object[] fila = new Object[5];
                fila[0] = rs.getInt("id_usuario");
                fila[1] = rs.getString("usuario");
                fila[2] = rs.getInt("id_inscripcion");
                fila[3] = rs.getString("codigo");
                fila[4] = rs.getString("asistio");
                resultados.add(fila);
                
                // Debug: mostrar los datos obtenidos
                System.out.println("Asistente: " + fila[1] + ", Código: " + fila[3] + ", Asistió: " + fila[4]);
            }

        } catch (SQLException e) {
            System.err.println("Error SQL al obtener asistentes: " + e.getMessage());
            e.printStackTrace();
        } finally {
            // Cerrar recursos
            try { if (rs != null) rs.close(); } catch (Exception e) {}
            try { if (pstmt != null) pstmt.close(); } catch (Exception e) {}
            try { if (conn != null) conn.close(); } catch (Exception e) {}
        }

        return resultados;
    }
}
