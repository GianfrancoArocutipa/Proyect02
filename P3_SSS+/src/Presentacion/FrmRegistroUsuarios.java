/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package Presentacion;

import Negocio.ClsServicioLogin;
import Negocio.ClsVerificadorSesion;
import javax.swing.*;
import java.awt.*;
import java.util.regex.Pattern;
import plogin.SesionUsuario;

public class FrmRegistroUsuarios extends javax.swing.JFrame {
    
    private final ClsServicioLogin servicioLogin = new ClsServicioLogin();
    private JTextField txtUsuario;
    private JTextField txtCorreo;
    private JPasswordField txtContraseña;
    private JPasswordField txtConfirmarContraseña;
    private JComboBox<String> cmbCargo;
    private JButton btnRegistrar;
    private JButton btnCancelar;
    private JButton btnRegresar;
    private JLabel lblEstado;
    private ClsVerificadorSesion verificadorSesion;
    private Timer timerMonitoreo;
    
    public FrmRegistroUsuarios() {
        super("Registro de Usuarios");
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
    
    private void estiloBoton(JButton boton, Color colorFondo) {
        boton.setBackground(colorFondo);
        boton.setForeground(Color.WHITE);
        boton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        boton.setFocusPainted(false);
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }
    
    private void validarYRegistrar() {
        String usuario = txtUsuario.getText().trim();
        String correo = txtCorreo.getText().trim();
        String contraseña = new String(txtContraseña.getPassword());
        String confirmarContraseña = new String(txtConfirmarContraseña.getPassword());
        String cargo = (String) cmbCargo.getSelectedItem();

        // Validaciones
        if (usuario.isEmpty()) {
            mostrarError("⚠ El nombre de usuario es obligatorio");
            return;
        }

        if (contraseña.isEmpty()) {
            mostrarError("⚠ La contraseña es obligatoria");
            return;
        }

        if (contraseña.length() < 6) {
            mostrarError("⚠ La contraseña debe tener al menos 6 caracteres");
            return;
        }

        if (!contraseña.equals(confirmarContraseña)) {
            mostrarError("⚠ Las contraseñas no coinciden");
            return;
        }

        if (!Pattern.matches("^[a-zA-Z0-9_]+$", usuario)) {
            mostrarError("⚠ El usuario solo puede contener letras, números y guiones bajos");
            return;
        }

        // Validar formato de correo si se ingresó (opcional)
        if (!correo.isEmpty() && !Pattern.matches("^[\\w._%+-]+@[\\w.-]+\\.[a-zA-Z]{2,}$", correo)) {
            mostrarError("⚠ El formato del correo electrónico no es válido");
            return;
        }

        // Mapear cargo al idRol (solo Asistente y Participante)
        int idRol;
        switch (cargo) {
            case "Asistente":
                idRol = 2;
                break;
            case "Participante":
                idRol = 3;
                break;
            default:
                idRol = 3; // Por defecto Participante
        }

        try {
            if (servicioLogin.registrar(usuario, contraseña, idRol, correo)) {
                mostrarExito("✅ Usuario registrado correctamente en la base de datos");
                limpiarCampos();
            } else {
                mostrarError("❌ No se pudo registrar el usuario. El nombre de usuario ya existe.");
            }
        } catch (Exception ex) {
            mostrarError("Error: " + ex.getMessage());
        }
    }

    private void mostrarError(String mensaje) {
        lblEstado.setForeground(new Color(220, 53, 69));
        lblEstado.setText(mensaje);
    }

    private void mostrarExito(String mensaje) {
        lblEstado.setForeground(new Color(40, 167, 69));
        lblEstado.setText(mensaje);
    }

    private void mostrarInfo(String mensaje) {
        lblEstado.setForeground(new Color(23, 162, 184));
        lblEstado.setText(mensaje);
    }

    private void limpiarCampos() {
        txtUsuario.setText("");
        txtCorreo.setText("");
        txtContraseña.setText("");
        txtConfirmarContraseña.setText("");
        cmbCargo.setSelectedIndex(0);
        mostrarInfo("Complete los campos obligatorios (*)");
    }
    
    private void regresarALogin() {
        this.dispose();
        // Abrir el formulario de login
        new FrmLoginInterfaz().setVisible(true);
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
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception e) {
            // Usar look and feel por defecto
        }

        SwingUtilities.invokeLater(() -> {
            FrmRegistroUsuarios ventana = new FrmRegistroUsuarios();
            ventana.setVisible(true);
        });
    }

    private void iniciarFormulario() {
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(500, 550); // Tamaño más compacto
        setLocationRelativeTo(null);

        // Colores modernos
        Color fondoClaro = new Color(245, 247, 250);
        Color panelBlanco = Color.WHITE;
        Color azulPrincipal = new Color(52, 143, 235);
        Color verdeExito = new Color(40, 167, 69);
        Color rojoError = new Color(220, 53, 69);
        Color grisClaro = new Color(220, 220, 220);
        Color naranja = new Color(255, 140, 0);

        // Panel principal
        JPanel panelPrincipal = new JPanel(new BorderLayout(15, 15));
        panelPrincipal.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        panelPrincipal.setBackground(fondoClaro);
        setContentPane(panelPrincipal);

        // Título
        JLabel lblTitulo = new JLabel("REGISTRO DE NUEVO USUARIO", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblTitulo.setForeground(azulPrincipal);
        lblTitulo.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        panelPrincipal.add(lblTitulo, BorderLayout.NORTH);

        // Panel formulario
        JPanel panelForm = new JPanel(new GridBagLayout());
        panelForm.setBackground(panelBlanco);
        panelForm.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(grisClaro, 1),
                BorderFactory.createEmptyBorder(25, 25, 25, 25)));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        // Campo Usuario
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.4;
        JLabel lblUsuario = new JLabel("Usuario *:");
        lblUsuario.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        panelForm.add(lblUsuario, gbc);

        txtUsuario = new JTextField();
        txtUsuario.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        gbc.gridx = 1; gbc.gridy = 0; gbc.weightx = 0.6;
        panelForm.add(txtUsuario, gbc);

        // Campo Correo (opcional)
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.4;
        JLabel lblCorreo = new JLabel("Correo:");
        lblCorreo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        panelForm.add(lblCorreo, gbc);

        txtCorreo = new JTextField();
        txtCorreo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        gbc.gridx = 1; gbc.gridy = 1; gbc.weightx = 0.6;
        panelForm.add(txtCorreo, gbc);

        // Campo Contraseña
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0.4;
        JLabel lblContraseña = new JLabel("Contraseña *:");
        lblContraseña.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        panelForm.add(lblContraseña, gbc);

        txtContraseña = new JPasswordField();
        txtContraseña.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        gbc.gridx = 1; gbc.gridy = 2; gbc.weightx = 0.6;
        panelForm.add(txtContraseña, gbc);

        // Campo Confirmar Contraseña
        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0.4;
        JLabel lblConfirmar = new JLabel("Confirmar Contraseña *:");
        lblConfirmar.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        panelForm.add(lblConfirmar, gbc);

        txtConfirmarContraseña = new JPasswordField();
        txtConfirmarContraseña.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        gbc.gridx = 1; gbc.gridy = 3; gbc.weightx = 0.6;
        panelForm.add(txtConfirmarContraseña, gbc);

        // Campo Tipo de Usuario (solo Asistente y Participante)
        gbc.gridx = 0; gbc.gridy = 4; gbc.weightx = 0.4;
        JLabel lblCargo = new JLabel("Tipo de Usuario *:");
        lblCargo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        panelForm.add(lblCargo, gbc);

        cmbCargo = new JComboBox<>(new String[]{"Participante", "Asistente"});
        cmbCargo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        gbc.gridx = 1; gbc.gridy = 4; gbc.weightx = 0.6;
        panelForm.add(cmbCargo, gbc);

        // Etiqueta estado
        lblEstado = new JLabel("Complete los campos obligatorios (*)", SwingConstants.CENTER);
        lblEstado.setFont(new Font("Segoe UI", Font.ITALIC, 13));
        lblEstado.setForeground(new Color(108, 117, 125));
        lblEstado.setBorder(BorderFactory.createEmptyBorder(15, 0, 10, 0));
        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 2; gbc.weightx = 1;
        panelForm.add(lblEstado, gbc);

        // Botones
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        panelBotones.setBackground(panelBlanco);
        
        btnRegresar = new JButton("Regresar");
        estiloBoton(btnRegresar, naranja);
        btnRegresar.setPreferredSize(new Dimension(100, 35));
        
        btnRegistrar = new JButton("Registrar");
        estiloBoton(btnRegistrar, azulPrincipal);
        btnRegistrar.setPreferredSize(new Dimension(100, 35));
        
        btnCancelar = new JButton("Cancelar");
        estiloBoton(btnCancelar, new Color(108, 117, 125));
        btnCancelar.setPreferredSize(new Dimension(100, 35));
        
        panelBotones.add(btnRegresar);
        panelBotones.add(btnRegistrar);
        panelBotones.add(btnCancelar);
        
        gbc.gridx = 0; gbc.gridy = 6; gbc.gridwidth = 2; gbc.weightx = 1;
        gbc.anchor = GridBagConstraints.CENTER;
        panelForm.add(panelBotones, gbc);

        panelPrincipal.add(panelForm, BorderLayout.CENTER);

        // Listeners
        btnRegistrar.addActionListener(e -> validarYRegistrar());
        btnCancelar.addActionListener(e -> {
            limpiarCampos();
            mostrarInfo("Campos limpiados. Complete los campos obligatorios (*)");
        });
        btnRegresar.addActionListener(e -> regresarALogin());

        // Enter en campos de texto también registra
        txtConfirmarContraseña.addActionListener(e -> validarYRegistrar());

        setVisible(true);
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    // End of variables declaration//GEN-END:variables
}
