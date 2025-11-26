/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package Presentacion;

import Datos.ClsUsuarioDAO1;
import Negocio.ClsServicioUsuario;
import Entidad.ClsUsuario1;
import java.awt.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.util.List;
import java.util.logging.Logger;
import Negocio.ClsVerificadorSesion;
import plogin.SesionUsuario;

public class FrmModificarUsuarios extends javax.swing.JFrame {
    
    private JTextField txtBusqueda;
    private JButton btnBuscar;
    private JButton btnModificar;
    private JButton btnEditar;
    private JButton btnVolver;
    private JTable tablaUsuarios;
    private DefaultTableModel modeloTabla;
    private JLabel lblEstado;
    private ClsServicioUsuario usuarioService;
    private static final Logger logger = Logger.getLogger(FrmModificarUsuarios.class.getName());
    private ClsVerificadorSesion verificadorSesion;
    private Timer timerMonitoreo;
    
    public FrmModificarUsuarios() {
        super("Modificar Usuarios");
        this.usuarioService = new ClsServicioUsuario();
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
    
    private void buscarUsuarios() {
        String texto = txtBusqueda.getText().trim();
        System.out.println("Buscando usuarios con criterio: '" + texto + "'");

        try {
            List<ClsUsuario1> usuarios = usuarioService.buscarUsuarios(texto);

            // Limpiar tabla
            modeloTabla.setRowCount(0);

            // Llenar tabla con resultados
            for (ClsUsuario1 usuario : usuarios) {
                modeloTabla.addRow(new Object[]{
                    usuario.getIdUsuario(),
                    usuario.getUsuario(),
                    usuario.getNombreRol(),
                    usuario.getCorreo() != null ? usuario.getCorreo() : "",
                    "Editar Usuario",
                    "Cambiar Contraseña"
                });
            }

            if (usuarios.isEmpty()) {
                lblEstado.setForeground(new Color(255, 193, 7));
                lblEstado.setText("ℹ No se encontraron usuarios con: '" + texto + "'");
            } else {
                lblEstado.setForeground(new Color(40, 167, 69));
                lblEstado.setText("✔ " + usuarios.size() + " usuarios encontrados");
            }

        } catch (Exception e) {
            System.out.println("Error en búsqueda: " + e.getMessage());
            e.printStackTrace();
            lblEstado.setForeground(new Color(220, 53, 69));
            lblEstado.setText("⚠ Error en la búsqueda: " + e.getMessage());
        }
    }
    
    private void modificarContraseña() {
        int filaSeleccionada = tablaUsuarios.getSelectedRow();
        if (filaSeleccionada == -1) {
            lblEstado.setForeground(new Color(220, 53, 69));
            lblEstado.setText("⚠ Seleccione un usuario para modificar");
            return;
        }
        
        int idUsuario = (Integer) modeloTabla.getValueAt(filaSeleccionada, 0);
        String usuario = (String) modeloTabla.getValueAt(filaSeleccionada, 1);
        String rol = (String) modeloTabla.getValueAt(filaSeleccionada, 2);
        
        // Diálogo para cambiar contraseña
        JPanel panel = new JPanel(new GridLayout(3, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JLabel lblNueva = new JLabel("Nueva Contraseña:");
        JPasswordField txtNueva = new JPasswordField();
        JLabel lblConfirmar = new JLabel("Confirmar Contraseña:");
        JPasswordField txtConfirmar = new JPasswordField();
        
        panel.add(lblNueva);
        panel.add(txtNueva);
        panel.add(lblConfirmar);
        panel.add(txtConfirmar);
        
        int resultado = JOptionPane.showConfirmDialog(this, panel, 
            "Cambiar contraseña de: " + usuario + " (" + rol + ")", JOptionPane.OK_CANCEL_OPTION);
        
        if (resultado == JOptionPane.OK_OPTION) {
            String nuevaContraseña = new String(txtNueva.getPassword());
            String confirmarContraseña = new String(txtConfirmar.getPassword());
            
            try {
                boolean exito = usuarioService.cambiarContraseña(idUsuario, nuevaContraseña, confirmarContraseña);
                
                if (exito) {
                    lblEstado.setForeground(new Color(40, 167, 69));
                    lblEstado.setText("✔ Contraseña modificada correctamente para: " + usuario + ". Usuario desconectado de todos los dispositivos.");
                } else {
                    lblEstado.setForeground(new Color(220, 53, 69));
                    lblEstado.setText("⚠ Error al modificar la contraseña");
                }
            } catch (IllegalArgumentException e) {
                lblEstado.setForeground(new Color(220, 53, 69));
                lblEstado.setText("⚠ " + e.getMessage());
            } catch (Exception e) {
                lblEstado.setForeground(new Color(220, 53, 69));
                lblEstado.setText("⚠ Error inesperado al modificar contraseña");
                logger.severe("Error al modificar contraseña: " + e.getMessage());
            }
        }
    }
    
    private void editarUsuario() {
        int filaSeleccionada = tablaUsuarios.getSelectedRow();
        if (filaSeleccionada == -1) {
            lblEstado.setForeground(new Color(220, 53, 69));
            lblEstado.setText("⚠ Seleccione un usuario para editar");
            return;
        }
        
        int idUsuario = (Integer) modeloTabla.getValueAt(filaSeleccionada, 0);
        String usuarioActual = (String) modeloTabla.getValueAt(filaSeleccionada, 1);
        String rolActual = (String) modeloTabla.getValueAt(filaSeleccionada, 2);
        String correoActual = (String) modeloTabla.getValueAt(filaSeleccionada, 3);
        
        // Diálogo para editar usuario
        JPanel panel = new JPanel(new GridLayout(4, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JLabel lblUsuario = new JLabel("Usuario:");
        JTextField txtUsuario = new JTextField(usuarioActual);
        
        JLabel lblCorreo = new JLabel("Correo:");
        JTextField txtCorreo = new JTextField(correoActual != null ? correoActual : "");
        
        JLabel lblRol = new JLabel("Rol:");
        JComboBox<String> cmbRoles = new JComboBox<>();
        
        // Cargar roles disponibles
        try {
            List<String> roles = usuarioService.obtenerRoles();
            for (String rol : roles) {
                cmbRoles.addItem(rol);
            }
            cmbRoles.setSelectedItem(rolActual);
        } catch (Exception e) {
            logger.severe("Error al cargar roles: " + e.getMessage());
        }
        
        panel.add(lblUsuario);
        panel.add(txtUsuario);
        panel.add(lblCorreo);
        panel.add(txtCorreo);
        panel.add(lblRol);
        panel.add(cmbRoles);
        
        int resultado = JOptionPane.showConfirmDialog(this, panel, 
            "Editar usuario: " + usuarioActual, JOptionPane.OK_CANCEL_OPTION);
        
        if (resultado == JOptionPane.OK_OPTION) {
            String nuevoUsuario = txtUsuario.getText().trim();
            String nuevoCorreo = txtCorreo.getText().trim();
            String nuevoRol = (String) cmbRoles.getSelectedItem();
            
            try {
                ClsUsuario1 usuario = new ClsUsuario1();
                usuario.setIdUsuario(idUsuario);
                usuario.setUsuario(nuevoUsuario);
                usuario.setCorreo(nuevoCorreo.isEmpty() ? null : nuevoCorreo);
                
                // Obtener ID del rol seleccionado usando reflexión
                ClsUsuarioDAO1 usuarioDAO = new ClsUsuarioDAO1();
                int idRol = usuarioDAO.obtenerIdRolPorNombre(nuevoRol);
                
                if (idRol == -1) {
                    throw new IllegalArgumentException("Rol no válido: " + nuevoRol);
                }
                
                usuario.setIdRol(idRol);
                
                boolean exito = usuarioService.actualizarUsuario(usuario);
                
                if (exito) {
                    // Actualizar tabla
                    modeloTabla.setValueAt(nuevoUsuario, filaSeleccionada, 1);
                    modeloTabla.setValueAt(nuevoRol, filaSeleccionada, 2);
                    modeloTabla.setValueAt(nuevoCorreo, filaSeleccionada, 3);
                    
                    lblEstado.setForeground(new Color(40, 167, 69));
                    lblEstado.setText("✔ Usuario modificado correctamente");
                } else {
                    lblEstado.setForeground(new Color(220, 53, 69));
                    lblEstado.setText("⚠ Error al modificar el usuario");
                }
            } catch (IllegalArgumentException e) {
                lblEstado.setForeground(new Color(220, 53, 69));
                lblEstado.setText("⚠ " + e.getMessage());
            } catch (Exception e) {
                lblEstado.setForeground(new Color(220, 53, 69));
                lblEstado.setText("⚠ Error inesperado al modificar usuario");
                logger.severe("Error al modificar usuario: " + e.getMessage());
            }
        }
    }
    
    // Clases internas para renderizar y editar botones en la tabla
    class ButtonRenderer extends JButton implements javax.swing.table.TableCellRenderer {
        public ButtonRenderer(String text, Color color) {
            setText(text);
            setBackground(color);
            setForeground(Color.WHITE);
            setFocusPainted(false);
            setFont(new Font("Segoe UI", Font.BOLD, 12));
        }

        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            return this;
        }
    }

    class ButtonEditor extends DefaultCellEditor {
        private String label;
        private Runnable action;
        
        public ButtonEditor(JCheckBox checkBox, String label, Runnable action) {
            super(checkBox);
            this.label = label;
            this.action = action;
        }

        public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int column) {
            JButton button = new JButton(label);
            button.addActionListener(e -> {
                fireEditingStopped();
                action.run();
            });
            return button;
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
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new FrmModificarUsuarios().setVisible(true));
    }

    private void iniciarFormulario() {
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1000, 600);
        setLocationRelativeTo(null);

        // Colores
        Color fondoClaro = new Color(245, 247, 250);
        Color panelBlanco = Color.WHITE;
        Color azulClaro = new Color(52, 143, 235);
        Color naranja = new Color(255, 193, 7);
        Color verde = new Color(40, 167, 69);

        // Panel principal
        JPanel panelPrincipal = new JPanel(new BorderLayout(15, 15));
        panelPrincipal.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        panelPrincipal.setBackground(fondoClaro);
        setContentPane(panelPrincipal);

        // Título
        JLabel lblTitulo = new JLabel("Gestión de Usuarios");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblTitulo.setHorizontalAlignment(SwingConstants.CENTER);
        lblTitulo.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));
        panelPrincipal.add(lblTitulo, BorderLayout.NORTH);

        // Panel de búsqueda
        JPanel panelBusqueda = new JPanel(new BorderLayout(10, 10));
        panelBusqueda.setBackground(panelBlanco);
        panelBusqueda.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 220, 220), 1),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)));

        // Cambiar el texto de la etiqueta para indicar que solo busca por nombre
        JLabel lblBuscar = new JLabel("Buscar por nombre de usuario:");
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

        // Tabla de usuarios
        modeloTabla = new DefaultTableModel(new Object[]{"ID", "Usuario", "Rol", "Correo", "Editar", "Contraseña"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { 
                return column == 4 || column == 5; // Solo las columnas de acciones son editables
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 0) return Integer.class; // Columna ID es Integer
                return String.class;
            }
        };

        tablaUsuarios = new JTable(modeloTabla);
        tablaUsuarios.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        tablaUsuarios.setRowHeight(28);
        tablaUsuarios.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        tablaUsuarios.getTableHeader().setBackground(new Color(230, 230, 230));

        // Renderer para botones en la tabla
        tablaUsuarios.getColumnModel().getColumn(4).setCellRenderer(new ButtonRenderer("Editar", naranja));
        tablaUsuarios.getColumnModel().getColumn(5).setCellRenderer(new ButtonRenderer("Contraseña", verde));

        // Editor para botones en la tabla
        tablaUsuarios.getColumnModel().getColumn(4).setCellEditor(new ButtonEditor(new JCheckBox(), "Editar", this::editarUsuario));
        tablaUsuarios.getColumnModel().getColumn(5).setCellEditor(new ButtonEditor(new JCheckBox(), "Contraseña", this::modificarContraseña));

        JScrollPane scrollTabla = new JScrollPane(tablaUsuarios);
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

        btnEditar = new JButton("Editar Seleccionado");
        btnEditar.setBackground(naranja);
        btnEditar.setForeground(Color.WHITE);
        btnEditar.setFocusPainted(false);
        btnEditar.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnEditar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        btnModificar = new JButton("Cambiar Contraseña");
        btnModificar.setBackground(verde);
        btnModificar.setForeground(Color.WHITE);
        btnModificar.setFocusPainted(false);
        btnModificar.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnModificar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        panelInferior.add(btnVolver);
        panelInferior.add(btnEditar);
        panelInferior.add(btnModificar);

        // Estado
        lblEstado = new JLabel(" ");
        lblEstado.setFont(new Font("Segoe UI", Font.ITALIC, 13));
        panelInferior.add(lblEstado);

        panelPrincipal.add(panelInferior, BorderLayout.SOUTH);

        // Action listeners
        btnBuscar.addActionListener(e -> buscarUsuarios());
        btnEditar.addActionListener(e -> editarUsuario());
        btnModificar.addActionListener(e -> modificarContraseña());
        btnVolver.addActionListener(e -> {
            this.dispose();
            new FrmMenuPrincipal().setVisible(true);
        });

        // Búsqueda en tiempo real
        txtBusqueda.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { buscarUsuarios(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { buscarUsuarios(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { buscarUsuarios(); }
        });

        buscarUsuarios();
        setVisible(true);
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    // End of variables declaration//GEN-END:variables
}
