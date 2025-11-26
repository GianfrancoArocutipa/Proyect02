/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package Presentacion;

import Negocio.ClsServicioEventos3;
import Negocio.ClsServicioInscripcion;
import Negocio.ClsServicioVerificacion;
import Entidad.ClsVerificacion;
import java.awt.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.util.List;
import java.util.ArrayList;
import java.util.logging.Logger;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableRowSorter;
import javax.swing.RowFilter;
import plogin.SesionUsuario;
import Negocio.ClsVerificadorSesion;
import plogin.SesionUsuario;
import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Element;
import com.itextpdf.text.PageSize;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.Chunk;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class FrmVerificacion extends javax.swing.JFrame {
    
    private JTextField txtBusquedaEvento;
    private JTextField txtBuscarUsuario;
    private JButton btnBuscarEvento;
    private JButton btnVerificarAsistencia;
    private JButton btnGenerarReporte;
    private JButton btnGenerarPDF;
    private JButton btnVolver;
    private JTable tablaAsistentes;
    private DefaultTableModel modeloTabla;
    private JLabel lblEstado;
    private JLabel lblEventoSeleccionado;
    private TableRowSorter<DefaultTableModel> rowSorter;
    private ClsServicioEventos3 servicioEventos;
    private ClsServicioInscripcion servicioInscripcion;
    private ClsServicioVerificacion servicioVerificacion;
    private int eventoSeleccionadoId = -1;
    private static final Logger logger = Logger.getLogger(FrmVerificacion.class.getName());
    private ClsVerificadorSesion verificadorSesion;
    private Timer timerMonitoreo;
    
    public FrmVerificacion() {
        super("Verificación de Asistencia");
        this.servicioEventos = new ClsServicioEventos3();
        this.servicioInscripcion = new ClsServicioInscripcion();
        this.servicioVerificacion = new ClsServicioVerificacion();
        this.verificadorSesion = new ClsVerificadorSesion();
        iniciarMonitoreoSesion();
        iniciarFormulario();
    }
    
    private void iniciarMonitoreoSesion() {
        // Timer que verifique cada 3 segundos
        timerMonitoreo = new Timer(3000, e -> verificarEstadoSesion());
        timerMonitoreo.start();
    }
    
    private void verificarEstadoSesion() {
        int idUsuario = SesionUsuario.getIdUsuario();
        String tokenSesion = SesionUsuario.getTokenSesion();
        
        if (idUsuario > 0 && tokenSesion != null && SesionUsuario.sesionActiva()) {
            boolean sesionActiva = verificadorSesion.verificarSesionActiva(idUsuario, tokenSesion);
            
            if (!sesionActiva) {
                timerMonitoreo.stop();
                
                // Mostrar mensaje y cerrar sesión
                SwingUtilities.invokeLater(() -> {
                    JOptionPane.showMessageDialog(this,
                        "Su sesión ha sido cerrada por el sistema.\n" +
                        "Posibles causas:\n" +
                        "- Cierre de sesión desde otro dispositivo\n" +
                        "- Cambio de contraseña por administrador\n" +
                        "",
                        "Sesión Cerrada",
                        JOptionPane.WARNING_MESSAGE);
                    
                    cerrarSesionForzada();
                });
            }
        }
    }
    
    private void cerrarSesionForzada() {
        try {
            int idUsuario = SesionUsuario.getIdUsuario();
            String tokenSesion = SesionUsuario.getTokenSesion();

            if (idUsuario > 0 && tokenSesion != null) {
                verificadorSesion.forzarCierreSesion(idUsuario, tokenSesion);
            }
            SesionUsuario.cerrarSesion();

            this.dispose();
            new FrmLoginInterfaz().setVisible(true);
            
        } catch (Exception ex) {
            System.err.println("Error al cerrar sesión forzada: " + ex.getMessage());
            System.exit(0);
        }
    }
    
    @Override
    public void dispose() {
        if (timerMonitoreo != null) {
            timerMonitoreo.stop();
        }
        super.dispose();
    }
    
    private void buscarEvento() {
        String nombreEvento = txtBusquedaEvento.getText().trim();
        if (nombreEvento.isEmpty()) {
            mostrarError("⚠ Ingrese el nombre del evento");
            return;
        }
        
        // Buscar evento por nombre - SOLO eventos en estado "Finalizado" (id_estado = 2)
        Integer idEvento = servicioEventos.obtenerIdEventoFinalizadoPorNombre(nombreEvento);
        if (idEvento == null) {
            mostrarError("⚠ Evento no encontrado o no está en estado Finalizado");
            return;
        }
        
        eventoSeleccionadoId = idEvento;
        String fechaEvento = servicioEventos.obtenerFechaEvento(idEvento);
        String nombreEventoCompleto = servicioEventos.obtenerNombreEvento(idEvento);
        
        lblEventoSeleccionado.setText("Evento: " + nombreEventoCompleto + " - Fecha: " + fechaEvento);
        mostrarExito("✔ Evento seleccionado correctamente");
        
        // Habilitar búsqueda de usuarios
        txtBuscarUsuario.setEnabled(true);
        txtBuscarUsuario.setBackground(Color.WHITE);
        
        // Cargar asistentes
        cargarAsistentesEvento(idEvento);
    }
    
    private void cargarAsistentesEvento(int idEvento) {
        modeloTabla.setRowCount(0); // Limpiar tabla

        List<Object[]> asistentes = servicioInscripcion.obtenerAsistentesConVerificacion(idEvento);

        for (Object[] asistente : asistentes) {
            boolean asistio = true;
            modeloTabla.addRow(new Object[]{
                asistio,        // Checkbox - todos marcados por defecto
                asistente[0],   // ID usuario
                asistente[1],   // Nombre usuario
                asistente[3]    // Código verificación
            });
        }
        
        // Configurar el rowSorter para la búsqueda
        rowSorter = new TableRowSorter<>(modeloTabla);
        tablaAsistentes.setRowSorter(rowSorter);
        
        mostrarExito("✔ " + asistentes.size() + " inscritos cargados. Marque los que NO asistieron.");
    }
    
    private void buscarUsuario() {
        if (eventoSeleccionadoId == -1) {
            mostrarError("⚠ Primero seleccione un evento");
            return;
        }
        
        String textoBusqueda = txtBuscarUsuario.getText().trim();
        if (textoBusqueda.isEmpty()) {
            // Si está vacío, mostrar todos los registros
            rowSorter.setRowFilter(null);
        } else {
            // Filtrar por nombre de usuario (columna 2)
            rowSorter.setRowFilter(RowFilter.regexFilter("(?i)" + textoBusqueda, 2));
        }
    }
    
    private void verificarAsistencia() {
        if (eventoSeleccionadoId == -1) {
            mostrarError("⚠ Primero seleccione un evento");
            return;
        }

        int idUsuarioVerificador = SesionUsuario.getIdUsuario();
        int verificacionesRealizadas = 0;
        int verificacionesFallidas = 0;

        // Obtener la lista actualizada de asistentes para obtener los IDs de inscripción
        List<Object[]> asistentes = servicioInscripcion.obtenerAsistentesConVerificacion(eventoSeleccionadoId);

        // Procesar cada fila de la tabla (incluyendo las filas filtradas)
        for (int i = 0; i < modeloTabla.getRowCount(); i++) {
            boolean asistio = (boolean) modeloTabla.getValueAt(i, 0);
            int idUsuario = (int) modeloTabla.getValueAt(i, 1);
            String codigoVerificacion = (String) modeloTabla.getValueAt(i, 3);
            String nombreUsuario = (String) modeloTabla.getValueAt(i, 2);

            // Buscar el ID de inscripción correspondiente en la lista de asistentes
            int idInscripcion = -1;
            for (Object[] asistente : asistentes) {
                if (asistente[0].equals(idUsuario) && asistente[1].equals(nombreUsuario)) {
                    idInscripcion = (int) asistente[2]; // ID de inscripción
                    break;
                }
            }

            if (idInscripcion == -1) {
                System.out.println("No se encontró inscripción para: " + nombreUsuario);
                continue;
            }

            if (asistio) {
                // Registrar verificación solo para los que asistieron
                ClsVerificacion verificacion = new ClsVerificacion();
                verificacion.setIdInscripcion(idInscripcion);
                verificacion.setCodigoVerificacion(codigoVerificacion);
                verificacion.setVerificadorId(idUsuarioVerificador);

                if (servicioVerificacion.registrarVerificacion(verificacion)) {
                    verificacionesRealizadas++;
                    System.out.println("Asistencia verificada: " + nombreUsuario);
                } else {
                    verificacionesFallidas++;
                    System.out.println("Error al verificar: " + nombreUsuario);
                }
            } else {
                // Los que no asistieron se eliminan de las verificaciones (si existían)
                servicioVerificacion.eliminarVerificacionSiExiste(idInscripcion);
                System.out.println("Asistencia NO verificada: " + nombreUsuario);
            }
        }

        if (verificacionesFallidas == 0) {
            mostrarExito("✔ Verificación completada: " + verificacionesRealizadas + " asistencias registradas");
        } else {
            mostrarError("⚠ Verificación parcial: " + verificacionesRealizadas + " exitosas, " + verificacionesFallidas + " fallidas");
        }

        // Recargar la tabla para reflejar los cambios
        cargarAsistentesEvento(eventoSeleccionadoId);
    }
    
    private void generarReporte() {
        if (eventoSeleccionadoId == -1) {
            mostrarError("⚠ Primero seleccione un evento");
            return;
        }
        
        int totalAsistentes = modeloTabla.getRowCount();
        int asistentesConfirmados = 0;
        
        for (int i = 0; i < totalAsistentes; i++) {
            if ((boolean) modeloTabla.getValueAt(i, 0)) {
                asistentesConfirmados++;
            }
        }
        
        String mensaje = String.format(
            "Reporte de Asistencia:\n\n" +
            "Total de inscritos: %d\n" +
            "Total de confirmados: %d\n" +
            "Ausentes: %d\n" +
            "Porcentaje de asistencia: %.1f%%",
            totalAsistentes, asistentesConfirmados, 
            totalAsistentes - asistentesConfirmados,
            (totalAsistentes > 0) ? (asistentesConfirmados * 100.0 / totalAsistentes) : 0
        );
        
        JOptionPane.showMessageDialog(this, mensaje, "Reporte de Asistencia", JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void generarPDF() {
        if (eventoSeleccionadoId == -1) {
            mostrarError("⚠ Primero seleccione un evento");
            return;
        }

        if (modeloTabla.getRowCount() == 0) {
            mostrarError("⚠ No hay datos para generar el PDF");
            return;
        }

        try {
            // Crear el documento PDF
            Document document = new Document(PageSize.A4.rotate()); // Horizontal para mejor visualización de la tabla
            String fileName = "lista_asistencia_" + System.currentTimeMillis() + ".pdf";
            PdfWriter.getInstance(document, new FileOutputStream(fileName));
            document.open();

            // Fuentes - Usar com.itextpdf.text.Font completamente calificado
            com.itextpdf.text.Font titleFont = new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 16, com.itextpdf.text.Font.BOLD);
            com.itextpdf.text.Font headerFont = new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 10, com.itextpdf.text.Font.BOLD);
            com.itextpdf.text.Font normalFont = new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 9);

            // Título
            Paragraph title = new Paragraph("LISTA DE ASISTENCIA", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            title.setSpacingAfter(20);
            document.add(title);

            // Información del evento
            String nombreEvento = servicioEventos.obtenerNombreEvento(eventoSeleccionadoId);
            String fechaEvento = servicioEventos.obtenerFechaEvento(eventoSeleccionadoId);

            Paragraph eventInfo = new Paragraph();
            eventInfo.add(new Chunk("Evento: ", headerFont));
            eventInfo.add(new Chunk(nombreEvento, normalFont));
            eventInfo.add(Chunk.NEWLINE);
            eventInfo.add(new Chunk("Fecha: ", headerFont));
            eventInfo.add(new Chunk(fechaEvento, normalFont));
            eventInfo.add(Chunk.NEWLINE);
            eventInfo.add(new Chunk("Total de inscritos: ", headerFont));
            eventInfo.add(new Chunk(String.valueOf(modeloTabla.getRowCount()), normalFont));
            eventInfo.setSpacingAfter(15);
            document.add(eventInfo);

            // Crear tabla para PDF (4 columnas: ID Usuario, Usuario, Código, Firma)
            PdfPTable pdfTable = new PdfPTable(4); // 4 columnas ahora
            pdfTable.setWidthPercentage(100);
            pdfTable.setSpacingBefore(10f);
            pdfTable.setSpacingAfter(10f);

            // Anchos de columnas (ajustados para 4 columnas)
            float[] columnWidths = {1f, 3f, 2f, 2f};
            pdfTable.setWidths(columnWidths);

            // Encabezados de la tabla
            pdfTable.addCell(createCell("ID Usuario", headerFont, Element.ALIGN_CENTER));
            pdfTable.addCell(createCell("Nombre del Asistente", headerFont, Element.ALIGN_CENTER));
            pdfTable.addCell(createCell("Código verificacion", headerFont, Element.ALIGN_CENTER));
            pdfTable.addCell(createCell("Firma", headerFont, Element.ALIGN_CENTER));

            // Datos de la tabla (sin la columna "Asistió", pero con "Código" y "Firma")
            for (int i = 0; i < modeloTabla.getRowCount(); i++) {
                int idUsuario = (int) modeloTabla.getValueAt(i, 1);
                String nombreUsuario = (String) modeloTabla.getValueAt(i, 2);
                String codigoVerificacion = (String) modeloTabla.getValueAt(i, 3);

                pdfTable.addCell(createCell(String.valueOf(idUsuario), normalFont, Element.ALIGN_CENTER));
                pdfTable.addCell(createCell(nombreUsuario, normalFont, Element.ALIGN_LEFT));
                pdfTable.addCell(createCell("", normalFont, Element.ALIGN_CENTER)); // Columna código vacía
                pdfTable.addCell(createCell("", normalFont, Element.ALIGN_CENTER)); // Columna firma vacía
            }

            document.add(pdfTable);

            // Pie de página
            Paragraph footer = new Paragraph();
            footer.add(Chunk.NEWLINE);
            footer.add(new Chunk("Generado el: " + 
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")), normalFont));
            footer.setAlignment(Element.ALIGN_RIGHT);
            document.add(footer);

            document.close();

            // Mostrar mensaje de éxito
            mostrarExito("✔ PDF generado exitosamente: " + fileName);

            // Preguntar si desea abrir el archivo
            int option = JOptionPane.showConfirmDialog(this,
                "¿Desea abrir el archivo PDF generado?",
                "PDF Generado",
                JOptionPane.YES_NO_OPTION);

            if (option == JOptionPane.YES_OPTION) {
                File file = new File(fileName);
                if (file.exists()) {
                    Desktop.getDesktop().open(file);
                }
            }

        } catch (Exception e) {
            mostrarError("❌ Error al generar PDF: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // Método auxiliar para crear celdas de la tabla PDF - también actualizar el parámetro Font
    private PdfPCell createCell(String content, com.itextpdf.text.Font font, int alignment) {
        PdfPCell cell = new PdfPCell(new Phrase(content, font));
        cell.setHorizontalAlignment(alignment);
        cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        cell.setPadding(5);
        return cell;
    }
    
    private void mostrarError(String mensaje) {
        lblEstado.setForeground(new Color(220, 53, 69));
        lblEstado.setText(mensaje);
    }
    
    private void mostrarExito(String mensaje) {
        lblEstado.setForeground(new Color(40, 167, 69));
        lblEstado.setText(mensaje);
    }
    
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 400, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 300, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }

        java.awt.EventQueue.invokeLater(() -> new FrmVerificacion().setVisible(true));
    }

    private void iniciarFormulario() {
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1000, 700); // Aumenté el tamaño para acomodar el nuevo campo
        setLocationRelativeTo(null);
        
        // Colores
        Color fondoClaro = new Color(245, 247, 250);
        Color panelBlanco = Color.WHITE;
        Color azulClaro = new Color(52, 143, 235);
        Color verde = new Color(40, 167, 69);
        Color morado = new Color(111, 66, 193);
        Color naranja = new Color(253, 126, 20);
        Color grisDeshabilitado = new Color(240, 240, 240);
        
        // Panel principal
        JPanel panelPrincipal = new JPanel(new BorderLayout(15, 15));
        panelPrincipal.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        panelPrincipal.setBackground(fondoClaro);
        setContentPane(panelPrincipal);
        
        // Título
        JLabel lblTitulo = new JLabel("Verificación de Asistencia a Eventos");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblTitulo.setHorizontalAlignment(SwingConstants.CENTER);
        lblTitulo.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));
        panelPrincipal.add(lblTitulo, BorderLayout.NORTH);
        
        // Panel superior con controles
        JPanel panelSuperior = new JPanel(new GridLayout(2, 1, 10, 10));
        panelSuperior.setBackground(fondoClaro);
        
        // Panel de selección de evento
        JPanel panelSeleccionEvento = new JPanel(new BorderLayout(10, 10));
        panelSeleccionEvento.setBackground(panelBlanco);
        panelSeleccionEvento.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 220, 220), 1),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)));
        
        JLabel lblBuscarEvento = new JLabel("Buscar evento (solo eventos finalizados):");
        lblBuscarEvento.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        txtBusquedaEvento = new JTextField();
        txtBusquedaEvento.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        btnBuscarEvento = new JButton("Buscar Evento");
        btnBuscarEvento.setBackground(azulClaro);
        btnBuscarEvento.setForeground(Color.WHITE);
        btnBuscarEvento.setFocusPainted(false);
        btnBuscarEvento.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnBuscarEvento.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        
        JPanel panelBusquedaEvento = new JPanel(new BorderLayout(5, 5));
        panelBusquedaEvento.setBackground(panelBlanco);
        panelBusquedaEvento.add(txtBusquedaEvento, BorderLayout.CENTER);
        panelBusquedaEvento.add(btnBuscarEvento, BorderLayout.EAST);
        
        panelSeleccionEvento.add(lblBuscarEvento, BorderLayout.WEST);
        panelSeleccionEvento.add(panelBusquedaEvento, BorderLayout.CENTER);
        
        // Panel de búsqueda de usuarios
        JPanel panelBusquedaUsuario = new JPanel(new BorderLayout(10, 10));
        panelBusquedaUsuario.setBackground(panelBlanco);
        panelBusquedaUsuario.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 220, 220), 1),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)));
        
        JLabel lblBuscarUsuario = new JLabel("Buscar usuario:");
        lblBuscarUsuario.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        txtBuscarUsuario = new JTextField();
        txtBuscarUsuario.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtBuscarUsuario.setEnabled(false); // Inicialmente deshabilitado
        txtBuscarUsuario.setBackground(grisDeshabilitado);
        txtBuscarUsuario.setToolTipText("Primero seleccione un evento para habilitar la búsqueda");
        
        // Agregar DocumentListener para búsqueda en tiempo real
        javax.swing.event.DocumentListener documentListener = new javax.swing.event.DocumentListener() {
            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                buscarUsuario();
            }
            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                buscarUsuario();
            }
            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                buscarUsuario();
            }
        };
        txtBuscarUsuario.getDocument().addDocumentListener(documentListener);
        
        JPanel panelBusquedaUsuarioInput = new JPanel(new BorderLayout(5, 5));
        panelBusquedaUsuarioInput.setBackground(panelBlanco);
        panelBusquedaUsuarioInput.add(txtBuscarUsuario, BorderLayout.CENTER);
        
        panelBusquedaUsuario.add(lblBuscarUsuario, BorderLayout.WEST);
        panelBusquedaUsuario.add(panelBusquedaUsuarioInput, BorderLayout.CENTER);
        
        panelSuperior.add(panelSeleccionEvento);
        panelSuperior.add(panelBusquedaUsuario);
        
        panelPrincipal.add(panelSuperior, BorderLayout.NORTH);
        
        // Evento seleccionado
        lblEventoSeleccionado = new JLabel("Evento: Ninguno seleccionado");
        lblEventoSeleccionado.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblEventoSeleccionado.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        lblEventoSeleccionado.setForeground(azulClaro);
        panelPrincipal.add(lblEventoSeleccionado, BorderLayout.CENTER);
        
        // Tabla de asistentes con checkbox
        modeloTabla = new DefaultTableModel(new Object[]{"Asistió", "ID Usuario", "Usuario", "Código"}, 0) {
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                // La primera columna es Boolean para el checkbox
                return columnIndex == 0 ? Boolean.class : Object.class;
            }
            
            @Override
            public boolean isCellEditable(int row, int column) { 
                // Solo la columna del checkbox es editable
                return column == 0;
            }
        };
        
        tablaAsistentes = new JTable(modeloTabla);
        tablaAsistentes.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        tablaAsistentes.setRowHeight(28);
        tablaAsistentes.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        tablaAsistentes.getTableHeader().setBackground(new Color(230, 230, 230));
        
        // Centrar los datos en las columnas
        tablaAsistentes.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (column != 0) { // No centrar los checkboxes
                    ((JLabel) c).setHorizontalAlignment(SwingConstants.CENTER);
                }
                return c;
            }
        });
        
        JScrollPane scrollTabla = new JScrollPane(tablaAsistentes);
        scrollTabla.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 220, 220), 1),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)));
        
        panelPrincipal.add(scrollTabla, BorderLayout.CENTER);
        
        // Panel inferior con botones
        JPanel panelInferior = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        panelInferior.setBackground(fondoClaro);
        
        btnVolver = new JButton("Volver");
        btnVolver.setBackground(new Color(108, 117, 125));
        btnVolver.setForeground(Color.WHITE);
        btnVolver.setFocusPainted(false);
        btnVolver.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnVolver.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        
        btnVerificarAsistencia = new JButton("Confirmar Asistencias");
        btnVerificarAsistencia.setBackground(verde);
        btnVerificarAsistencia.setForeground(Color.WHITE);
        btnVerificarAsistencia.setFocusPainted(false);
        btnVerificarAsistencia.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnVerificarAsistencia.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        
        btnGenerarReporte = new JButton("Generar Reporte");
        btnGenerarReporte.setBackground(morado);
        btnGenerarReporte.setForeground(Color.WHITE);
        btnGenerarReporte.setFocusPainted(false);
        btnGenerarReporte.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnGenerarReporte.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        
        btnGenerarPDF = new JButton("Generar PDF");
        btnGenerarPDF.setBackground(naranja);
        btnGenerarPDF.setForeground(Color.WHITE);
        btnGenerarPDF.setFocusPainted(false);
        btnGenerarPDF.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnGenerarPDF.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnGenerarPDF.setToolTipText("Generar lista de asistencia en PDF para imprimir");
        
        panelInferior.add(btnVolver);
        panelInferior.add(btnVerificarAsistencia);
        panelInferior.add(btnGenerarReporte);
        panelInferior.add(btnGenerarPDF);
        
        // Estado
        lblEstado = new JLabel(" ");
        lblEstado.setFont(new Font("Segoe UI", Font.ITALIC, 13));
        panelInferior.add(lblEstado);
        
        panelPrincipal.add(panelInferior, BorderLayout.SOUTH);
        
        // Action listeners
        btnBuscarEvento.addActionListener(e -> buscarEvento());
        btnVerificarAsistencia.addActionListener(e -> verificarAsistencia());
        btnGenerarReporte.addActionListener(e -> generarReporte());
        btnGenerarPDF.addActionListener(e -> generarPDF());
        btnVolver.addActionListener(e -> {
            this.dispose();
            new FrmMenuPrincipal().setVisible(true);
        });
        
        setVisible(true);
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    // End of variables declaration//GEN-END:variables
}
