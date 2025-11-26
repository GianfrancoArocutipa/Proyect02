/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package Presentacion;

import Negocio.ClsServicioEventos1;
import Negocio.ClsVerificadorSesion;
import Entidad.ClsEvento1;
import java.awt.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.util.List;
import java.time.format.DateTimeFormatter;
import plogin.SesionUsuario;

public class FrmEventos extends javax.swing.JFrame {
    
    private JTextField txtBusqueda;
    private JButton btnBuscar;
    private JButton btnInscribirse;
    private JButton btnVolver;
    private JTable tablaEventos;
    private DefaultTableModel modeloTabla;
    private JLabel lblEstado;
    private JLabel lblUsuarioConectado;
    private final ClsServicioEventos1 servicioEventos;
    private final ClsVerificadorSesion verificadorSesion;
    private Timer timerMonitoreo;
    private int idUsuarioActual;
    
     public FrmEventos(int idUsuario) {
        super("Eventos Disponibles");
        this.idUsuarioActual = idUsuario;
        this.servicioEventos = new ClsServicioEventos1();
        this.verificadorSesion = new ClsVerificadorSesion();
        iniciarformulario();
        cargarEventos();
        iniciarMonitoreoSesion();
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
     
    private void cargarEventos() {
        try {
            servicioEventos.actualizarEstadosEventos();
            
            //Cargar solo eventos activos y pendientes
            List<ClsEvento1> eventos = servicioEventos.obtenerEventosActivosYPendientes();
            modeloTabla.setRowCount(0); // Limpiar tabla
            
            DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");
            DateTimeFormatter datetimeFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
            
            for (ClsEvento1 evento : eventos) {
                // Formatear fecha límite de inscripción
                String fechaLimiteStr = "Sin límite";
                if (evento.getFechaLimiteInscripcion() != null) {
                    fechaLimiteStr = evento.getFechaLimiteInscripcion().format(datetimeFormatter);
                }
                
                // Formatear horario del evento
                String horarioEvento = evento.getHoraInicio().format(timeFormatter) + " - " + 
                                     evento.getHoraFin().format(timeFormatter);
                
                // Determinar si es evento compuesto
                boolean esCompuesto = servicioEventos.tieneSubeventos(evento.getIdEvento());
                String botonDetalle = esCompuesto ? "📋 Ver Detalles" : "Inscribirse";
                
                modeloTabla.addRow(new Object[]{
                    evento.getIdEvento(),
                    evento.getNombre(),
                    evento.getFecha().format(dateFormatter),
                    evento.getDescripcion(),
                    evento.getCapacidad(),
                    evento.getInscritos(),
                    evento.getEstadoDisplay(),
                    fechaLimiteStr,
                    horarioEvento,
                    botonDetalle
                });
            }
            
            lblEstado.setForeground(new Color(40, 167, 69));
            lblEstado.setText("✔ " + eventos.size() + " eventos activos/pendientes cargados");
            
        } catch (Exception e) {
            lblEstado.setForeground(new Color(220, 53, 69));
            lblEstado.setText("❌ Error al cargar eventos: " + e.getMessage());
            e.printStackTrace(); // Para debugging
        }
    }
    
    private void buscarEventos() {
        String texto = txtBusqueda.getText().trim().toLowerCase();
        if (texto.isEmpty()) {
            // Mostrar todos los eventos
            for (int i = 0; i < modeloTabla.getRowCount(); i++) {
                tablaEventos.setRowSelectionInterval(i, i);
            }
            lblEstado.setForeground(new Color(40, 167, 69));
            lblEstado.setText("✔ Mostrando todos los eventos");
            return;
        }
        
        // Filtrar eventos
        boolean encontrado = false;
        for (int i = 0; i < modeloTabla.getRowCount(); i++) {
            String nombreEvento = ((String) modeloTabla.getValueAt(i, 1)).toLowerCase();
            String tipoEvento = ((String) modeloTabla.getValueAt(i, 3)).toLowerCase();
            
            if (nombreEvento.contains(texto) || tipoEvento.contains(texto)) {
                tablaEventos.setRowSelectionInterval(i, i);
                encontrado = true;
            } else {
                tablaEventos.removeRowSelectionInterval(i, i);
            }
        }
        
        if (encontrado) {
            lblEstado.setForeground(new Color(40, 167, 69));
            lblEstado.setText("✔ Eventos encontrados para: " + texto);
        } else {
            lblEstado.setForeground(new Color(220, 53, 69));
            lblEstado.setText("⚠ No se encontraron eventos para: " + texto);
        }
    }
    
    private void inscribirseEvento() {
        int filaSeleccionada = tablaEventos.getSelectedRow();
        if (filaSeleccionada == -1) {
            lblEstado.setForeground(new Color(220, 53, 69));
            lblEstado.setText("⚠ Seleccione un evento para inscribirse");
            return;
        }

        int idEvento = (Integer) modeloTabla.getValueAt(filaSeleccionada, 0);
        String nombreEvento = (String) modeloTabla.getValueAt(filaSeleccionada, 1);
        String estadoEvento = (String) modeloTabla.getValueAt(filaSeleccionada, 6);

        // Verificar estados que impiden la inscripción
        if ("Finalizado".equals(estadoEvento) || "Lleno".equals(estadoEvento) || "Inscripciones Cerradas".equals(estadoEvento)) {
            lblEstado.setForeground(new Color(220, 53, 69));
            lblEstado.setText("⚠ No puede inscribirse: " + estadoEvento);
            return;
        }

        // Verificar si ya está inscrito
        try {
            if (servicioEventos.estaInscrito(idUsuarioActual, idEvento)) {
                lblEstado.setForeground(new Color(220, 53, 69));
                lblEstado.setText("⚠ Ya está inscrito en este evento");
                return;
            }
        } catch (Exception e) {
            lblEstado.setForeground(new Color(220, 53, 69));
            lblEstado.setText("❌ Error al verificar inscripción: " + e.getMessage());
            return;
        }

        // Diálogo para confirmar inscripción
        int confirmacion = JOptionPane.showConfirmDialog(this, 
            "¿Desea inscribirse al evento: " + nombreEvento + "?", 
            "Confirmar Inscripción", JOptionPane.YES_NO_OPTION);

        if (confirmacion == JOptionPane.YES_OPTION) {
            try {
                boolean inscrito = servicioEventos.inscribirUsuarioEnEvento(idUsuarioActual, idEvento);

                if (inscrito) {
                    // Generar y guardar código de verificación
                    String codigoVerificacion = servicioEventos.generarYGuardarCodigoVerificacion(idUsuarioActual, idEvento);

                    JOptionPane.showMessageDialog(this, 
                        "Inscripción exitosa!\n\n" +
                        "Evento: " + nombreEvento + "\n" +
                        "Código de verificación: " + codigoVerificacion + "\n\n" +
                        "Guarde este código para verificar su asistencia el día del evento.",
                        "Inscripción Confirmada", JOptionPane.INFORMATION_MESSAGE);

                    // Recargar eventos para actualizar contadores
                    cargarEventos();

                    lblEstado.setForeground(new Color(40, 167, 69));
                    lblEstado.setText("✔ Inscripción exitosa al evento: " + nombreEvento);
                }
            } catch (Exception e) {
                lblEstado.setForeground(new Color(220, 53, 69));
                lblEstado.setText("❌ Error: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }
    
    private void mostrarDetallesEvento(int filaSeleccionada) {
        int idEvento = (Integer) modeloTabla.getValueAt(filaSeleccionada, 0);
        String nombreEvento = (String) modeloTabla.getValueAt(filaSeleccionada, 1);

        try {
            List<ClsEvento1> subeventos = servicioEventos.obtenerSubeventos(idEvento);

            if (subeventos.isEmpty()) {
                JOptionPane.showMessageDialog(this, 
                    "Este evento no tiene subeventos.", 
                    "Detalles del Evento", 
                    JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            // Crear ventana de detalles
            JDialog dialog = new JDialog(this, "Detalles del Evento: " + nombreEvento, true);
            dialog.setSize(700, 450); // Aumentado el tamaño para más columnas
            dialog.setLocationRelativeTo(this);

            JPanel panel = new JPanel(new BorderLayout(10, 10));
            panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

            // Tabla de subeventos
            String[] columnNames = {"Subevento", "Fecha", "Horario", "Capacidad", "Inscritos", "Estado"};
            DefaultTableModel subeventosModel = new DefaultTableModel(columnNames, 0);
            JTable tablaSubeventos = new JTable(subeventosModel);
            tablaSubeventos.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            tablaSubeventos.setRowHeight(25);

            // Ajustar anchos de columnas
            tablaSubeventos.getColumnModel().getColumn(0).setPreferredWidth(150); // Subevento
            tablaSubeventos.getColumnModel().getColumn(1).setPreferredWidth(80);  // Fecha
            tablaSubeventos.getColumnModel().getColumn(2).setPreferredWidth(100); // Horario
            tablaSubeventos.getColumnModel().getColumn(3).setPreferredWidth(70);  // Capacidad
            tablaSubeventos.getColumnModel().getColumn(4).setPreferredWidth(70);  // Inscritos
            tablaSubeventos.getColumnModel().getColumn(5).setPreferredWidth(80);  // Estado

            DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");

            for (ClsEvento1 subevento : subeventos) {
                String fecha = subevento.getFecha().format(dateFormatter);
                String horario = subevento.getHoraInicio().format(timeFormatter) + " - " + 
                               subevento.getHoraFin().format(timeFormatter);

                subeventosModel.addRow(new Object[]{
                    subevento.getNombre(),
                    fecha,
                    horario,
                    subevento.getCapacidad(),
                    subevento.getInscritos(),
                    subevento.getEstadoDisplay()
                });
            }

            // Definir colores locales para el renderizador
            Color verdeLocal = new Color(40, 167, 69);
            Color azulClaroLocal = new Color(52, 143, 235);
            Color rojoLocal = new Color(220, 53, 69);
            Color naranjaLocal = new Color(253, 126, 20);
            Color amarilloLocal = new Color(255, 193, 7);

            // Personalizar renderizador para la columna de estado en subeventos
            tablaSubeventos.getColumnModel().getColumn(5).setCellRenderer(new javax.swing.table.DefaultTableCellRenderer() {
                @Override
                public Component getTableCellRendererComponent(JTable table, Object value, 
                        boolean isSelected, boolean hasFocus, int row, int column) {
                    Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                    String estado = (String) value;

                    if ("Activo".equals(estado)) {
                        c.setForeground(verdeLocal);
                        setText("✅ " + estado);
                    } else if ("Pendiente".equals(estado)) {
                        c.setForeground(azulClaroLocal);
                        setText("⏳ " + estado);
                    } else if ("Finalizado".equals(estado)) {
                        c.setForeground(rojoLocal);
                        setText("❌ " + estado);
                    } else if ("Lleno".equals(estado)) {
                        c.setForeground(naranjaLocal);
                        setText("🔴 " + estado);
                    } else if ("Inscripciones Cerradas".equals(estado)) {
                        c.setForeground(amarilloLocal);
                        setText("⏰ " + estado);
                    } else {
                        c.setForeground(Color.BLACK);
                        setText(estado);
                    }

                    return c;
                }
            });

            JScrollPane scrollPane = new JScrollPane(tablaSubeventos);

            // Información adicional del evento principal
            JPanel panelInfoPrincipal = new JPanel(new GridLayout(0, 1, 5, 5));
            panelInfoPrincipal.setBorder(BorderFactory.createTitledBorder("Información del Evento Principal"));

            // Obtener información del evento principal para mostrar
            String fechaPrincipal = (String) modeloTabla.getValueAt(filaSeleccionada, 2);
            String tipoPrincipal = (String) modeloTabla.getValueAt(filaSeleccionada, 3);
            String capacidadPrincipal = modeloTabla.getValueAt(filaSeleccionada, 4).toString();
            String inscritosPrincipal = modeloTabla.getValueAt(filaSeleccionada, 5).toString();
            String estadoPrincipal = (String) modeloTabla.getValueAt(filaSeleccionada, 6);
            String fechaLimitePrincipal = (String) modeloTabla.getValueAt(filaSeleccionada, 7);
            String horarioPrincipal = (String) modeloTabla.getValueAt(filaSeleccionada, 8);

            panelInfoPrincipal.add(new JLabel("Nombre: " + nombreEvento));
            panelInfoPrincipal.add(new JLabel("Tipo: " + tipoPrincipal));
            panelInfoPrincipal.add(new JLabel("Fecha: " + fechaPrincipal));
            panelInfoPrincipal.add(new JLabel("Horario: " + horarioPrincipal));
            panelInfoPrincipal.add(new JLabel("Capacidad: " + capacidadPrincipal + " personas"));
            panelInfoPrincipal.add(new JLabel("Inscritos: " + inscritosPrincipal + " personas"));
            panelInfoPrincipal.add(new JLabel("Estado: " + estadoPrincipal));
            panelInfoPrincipal.add(new JLabel("Límite inscripción: " + fechaLimitePrincipal));

            // Botón de inscripción
            JButton btnInscribirEnCompuesto = new JButton("Inscribirse en Todo el Evento");
            btnInscribirEnCompuesto.setBackground(new Color(40, 167, 69));
            btnInscribirEnCompuesto.setForeground(Color.WHITE);
            btnInscribirEnCompuesto.setFont(new Font("Segoe UI", Font.BOLD, 14));
            btnInscribirEnCompuesto.addActionListener(e -> {
                dialog.dispose();
                tablaEventos.setRowSelectionInterval(filaSeleccionada, filaSeleccionada);
                inscribirseEvento();
            });

            JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
            panelBotones.add(btnInscribirEnCompuesto);

            // Panel principal con toda la información
            JPanel panelContenido = new JPanel(new BorderLayout(10, 10));
            panelContenido.add(panelInfoPrincipal, BorderLayout.NORTH);
            panelContenido.add(new JLabel("Subeventos del evento principal:"), BorderLayout.CENTER);
            panelContenido.add(scrollPane, BorderLayout.CENTER);
            panelContenido.add(panelBotones, BorderLayout.SOUTH);

            panel.add(panelContenido, BorderLayout.CENTER);

            dialog.setContentPane(panel);
            dialog.setVisible(true);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, 
                "Error al cargar los detalles del evento: " + e.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    // Clases para el renderizado de botones en la tabla
    class ButtonRenderer extends JButton implements javax.swing.table.TableCellRenderer {
        public ButtonRenderer() {
            setOpaque(true);
            setFont(new Font("Segoe UI", Font.BOLD, 12));
        }
        
        public Component getTableCellRendererComponent(JTable table, Object value,
            boolean isSelected, boolean hasFocus, int row, int column) {
            setText((value == null) ? "" : value.toString());
            
            // Cambiar color según el tipo de botón
            if (getText().contains("Ver Detalles")) {
                setBackground(new Color(108, 117, 125)); // Gris para detalles
                setForeground(Color.WHITE);
            } else {
                setBackground(new Color(52, 143, 235)); // Azul para inscribirse
                setForeground(Color.WHITE);
            }
            
            return this;
        }
    }
    
    class ButtonEditor extends DefaultCellEditor {
        private JButton button;
        private String label;
        private boolean isPushed;
        private int currentRow;
        
        public ButtonEditor(JCheckBox checkBox) {
            super(checkBox);
            button = new JButton();
            button.setOpaque(true);
            button.addActionListener(e -> fireEditingStopped());
        }
        
        public Component getTableCellEditorComponent(JTable table, Object value,
            boolean isSelected, int row, int column) {
            label = (value == null) ? "" : value.toString();
            currentRow = row;
            button.setText(label);
            
            // Cambiar color según el tipo de botón
            if (label.contains("Ver Detalles")) {
                button.setBackground(new Color(108, 117, 125));
                button.setForeground(Color.WHITE);
            } else {
                button.setBackground(new Color(52, 143, 235));
                button.setForeground(Color.WHITE);
            }
            
            isPushed = true;
            return button;
        }
        
        public Object getCellEditorValue() {
            if (isPushed) {
                if (label.contains("Ver Detalles")) {
                    mostrarDetallesEvento(currentRow);
                } else {
                    // Simular clic en el botón de inscripción
                    tablaEventos.setRowSelectionInterval(currentRow, currentRow);
                    inscribirseEvento();
                }
            }
            isPushed = false;
            return label;
        }
        
        public boolean stopCellEditing() {
            isPushed = false;
            return super.stopCellEditing();
        }
        
        protected void fireEditingStopped() {
            super.fireEditingStopped();
        }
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
        SwingUtilities.invokeLater(() -> {
            new FrmEventos(1).setVisible(true);
        });
    }

    private void iniciarformulario() {
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1200, 700); // Aumentado el tamaño para más columnas
        setLocationRelativeTo(null);
        
        // Colores
        Color fondoClaro = new Color(245, 247, 250);
        Color panelBlanco = Color.WHITE;
        Color azulClaro = new Color(52, 143, 235);
        Color verde = new Color(40, 167, 69);
        Color rojo = new Color(220, 53, 69);
        Color amarillo = new Color(255, 193, 7);
        Color naranja = new Color(253, 126, 20);
        
        // Panel principal
        JPanel panelPrincipal = new JPanel(new BorderLayout(15, 15));
        panelPrincipal.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        panelPrincipal.setBackground(fondoClaro);
        setContentPane(panelPrincipal);
        
        // Panel superior con información de usuario
        JPanel panelSuperior = new JPanel(new BorderLayout());
        panelSuperior.setBackground(fondoClaro);
        panelSuperior.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        
        JLabel lblTitulo = new JLabel("Eventos Disponibles");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTitulo.setHorizontalAlignment(SwingConstants.CENTER);
        
        lblUsuarioConectado = new JLabel("Usuario ID: " + idUsuarioActual);
        lblUsuarioConectado.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblUsuarioConectado.setForeground(new Color(108, 117, 125));
        
        panelSuperior.add(lblTitulo, BorderLayout.CENTER);
        panelSuperior.add(lblUsuarioConectado, BorderLayout.EAST);
        
        panelPrincipal.add(panelSuperior, BorderLayout.NORTH);
        
        // Panel de búsqueda
        JPanel panelBusqueda = new JPanel(new BorderLayout(10, 10));
        panelBusqueda.setBackground(panelBlanco);
        panelBusqueda.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 220, 220), 1),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)));
        
        JLabel lblBuscar = new JLabel("Buscar evento:");
        lblBuscar.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        txtBusqueda = new JTextField();
        txtBusqueda.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        btnBuscar = new JButton("Buscar");
        btnBuscar.setBackground(azulClaro);
        btnBuscar.setForeground(Color.WHITE);
        btnBuscar.setFocusPainted(false);
        btnBuscar.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnBuscar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        
        JPanel panelCampoBoton = new JPanel(new BorderLayout(5, 5));
        panelCampoBoton.setBackground(panelBlanco);
        panelCampoBoton.add(txtBusqueda, BorderLayout.CENTER);
        panelCampoBoton.add(btnBuscar, BorderLayout.EAST);
        
        panelBusqueda.add(lblBuscar, BorderLayout.WEST);
        panelBusqueda.add(panelCampoBoton, BorderLayout.CENTER);
        
        panelPrincipal.add(panelBusqueda, BorderLayout.NORTH);
        
        // Tabla de eventos - NUEVAS COLUMNAS
        modeloTabla = new DefaultTableModel(new Object[]{
            "ID", "Nombre", "Fecha", "Tipo", "Capacidad", "Inscritos", "Estado", 
            "Límite Inscripción", "Horario Evento", "Acción"
        }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { 
                return column == 9; // Solo la columna de acción es editable
            }
            
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 0) return Integer.class;
                if (columnIndex == 4) return Integer.class;
                if (columnIndex == 5) return Integer.class;
                if (columnIndex == 9) return JButton.class;
                return Object.class;
            }
        };
        
        tablaEventos = new JTable(modeloTabla);
        tablaEventos.setFont(new Font("Segoe UI", Font.PLAIN, 12)); // Reducido para más columnas
        tablaEventos.setRowHeight(35);
        tablaEventos.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        tablaEventos.getTableHeader().setBackground(new Color(230, 230, 230));
        
        // Ajustar anchos de columnas
        tablaEventos.getColumnModel().getColumn(0).setPreferredWidth(40);  // ID
        tablaEventos.getColumnModel().getColumn(1).setPreferredWidth(150); // Nombre
        tablaEventos.getColumnModel().getColumn(2).setPreferredWidth(80);  // Fecha
        tablaEventos.getColumnModel().getColumn(3).setPreferredWidth(100); // Tipo
        tablaEventos.getColumnModel().getColumn(4).setPreferredWidth(70);  // Capacidad
        tablaEventos.getColumnModel().getColumn(5).setPreferredWidth(70);  // Inscritos
        tablaEventos.getColumnModel().getColumn(6).setPreferredWidth(100); // Estado
        tablaEventos.getColumnModel().getColumn(7).setPreferredWidth(150); // Límite Inscripción
        tablaEventos.getColumnModel().getColumn(8).setPreferredWidth(100); // Horario Evento
        tablaEventos.getColumnModel().getColumn(9).setPreferredWidth(120); // Acción
        
        // Personalizar la columna de acción
        tablaEventos.getColumnModel().getColumn(9).setCellRenderer(new ButtonRenderer());
        tablaEventos.getColumnModel().getColumn(9).setCellEditor(new ButtonEditor(new JCheckBox()));
        
        // Personalizar renderizador para la columna de estado
        tablaEventos.getColumnModel().getColumn(6).setCellRenderer(new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, 
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                String estado = (String) value;
                
                if ("Activo".equals(estado)) {
                    c.setForeground(verde);
                    setText("✅ " + estado);
                } else if ("Pendiente".equals(estado)) {
                    c.setForeground(azulClaro);
                    setText("⏳ " + estado);
                } else if ("Finalizado".equals(estado)) {
                    c.setForeground(rojo);
                    setText("❌ " + estado);
                } else if ("Lleno".equals(estado)) {
                    c.setForeground(naranja);
                    setText("🔴 " + estado);
                } else if ("Inscripciones Cerradas".equals(estado)) {
                    c.setForeground(amarillo);
                    setText("⏰ " + estado);
                } else {
                    c.setForeground(Color.BLACK);
                    setText(estado);
                }
                
                return c;
            }
        });
        
        // Personalizar columna de límite de inscripción
        tablaEventos.getColumnModel().getColumn(7).setCellRenderer(new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, 
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                String fechaLimite = (String) value;
                
                if ("Sin límite".equals(fechaLimite)) {
                    c.setForeground(new Color(108, 117, 125)); // Gris
                    setFont(getFont().deriveFont(Font.ITALIC));
                } else {
                    c.setForeground(Color.BLACK);
                    setFont(getFont().deriveFont(Font.PLAIN));
                }
                
                return c;
            }
        });
        
        JScrollPane scrollTabla = new JScrollPane(tablaEventos);
        scrollTabla.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 220, 220), 1),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)));
        
        panelPrincipal.add(scrollTabla, BorderLayout.CENTER);
        
        // Panel inferior con botones
        JPanel panelInferior = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        panelInferior.setBackground(fondoClaro);
        
        btnVolver = new JButton("Volver al Menú");
        btnVolver.setBackground(new Color(108, 117, 125));
        btnVolver.setForeground(Color.WHITE);
        btnVolver.setFocusPainted(false);
        btnVolver.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnVolver.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        
        btnInscribirse = new JButton("Inscribirse al Seleccionado");
        btnInscribirse.setBackground(verde);
        btnInscribirse.setForeground(Color.WHITE);
        btnInscribirse.setFocusPainted(false);
        btnInscribirse.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnInscribirse.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        
        panelInferior.add(btnVolver);
        panelInferior.add(btnInscribirse);
        
        // Estado
        lblEstado = new JLabel("Cargando eventos...");
        lblEstado.setFont(new Font("Segoe UI", Font.ITALIC, 13));
        panelInferior.add(lblEstado);
        
        panelPrincipal.add(panelInferior, BorderLayout.SOUTH);
        
        // Action listeners
        btnBuscar.addActionListener(e -> buscarEventos());
        btnInscribirse.addActionListener(e -> inscribirseEvento());
        btnVolver.addActionListener(e -> {
            this.dispose();
            new FrmMenuPrincipal().setVisible(true);
        });
        
        // Listener para doble clic en la tabla
        tablaEventos.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (evt.getClickCount() == 2) {
                    int row = tablaEventos.getSelectedRow();
                    int col = tablaEventos.getSelectedColumn();
                    if (col == 9) {
                        // Si es doble clic en la columna de acción, ejecutar la acción
                        String accion = (String) modeloTabla.getValueAt(row, 9);
                        if (accion.contains("Ver Detalles")) {
                            mostrarDetallesEvento(row);
                        } else {
                            inscribirseEvento();
                        }
                    }
                }
            }
        });
        
        // Listener para Enter en el campo de búsqueda
        txtBusqueda.addActionListener(e -> buscarEventos());
        
        setVisible(true);
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    // End of variables declaration//GEN-END:variables
}
