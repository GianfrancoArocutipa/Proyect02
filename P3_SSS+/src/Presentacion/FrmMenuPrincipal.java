/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package Presentacion;

import Negocio.ClsServicioLogin;
import Negocio.ClsVerificadorSesion;
import java.awt.*;
import javax.swing.*;
import plogin.SesionUsuario;

public class FrmMenuPrincipal extends javax.swing.JFrame {
    
    private JButton btnCrearEventos;
    private JButton btnGestionarEventos;
    private JButton btnModificarUsuarios;
    private JButton btnCerrarSesion;
    private JLabel lblUsuario;
    private ClsServicioLogin servicioLogin;
    private ClsVerificadorSesion verificadorSesion;
    private Timer timerMonitoreo;
    
     public FrmMenuPrincipal() {
        super("Menú Principal - Sistema Gestión de Eventos");
        this.servicioLogin = new ClsServicioLogin();
        this.verificadorSesion = new ClsVerificadorSesion();
        iniciarFormulario();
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
        
        if (idUsuario > 0 && tokenSesion != null) {
            boolean sesionActiva = verificadorSesion.verificarSesionActiva(idUsuario, tokenSesion);
            
            if (!sesionActiva) {
                // Detener el timer primero
                timerMonitoreo.stop();
                
                // Mostrar mensaje y cerrar sesión
                SwingUtilities.invokeLater(() -> {
                    JOptionPane.showMessageDialog(this,
                        "Su sesión ha sido cerrada por el sistema.\n" +
                        "Posibles causas:\n" +
                        "- Cierre de sesión desde otro dispositivo\n" +
                        "- Dispositivo desactivado por administrador\n" +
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
    
    private void cerrarSesionCompleto() {
        try {
            // Detener el monitoreo primero
            if (timerMonitoreo != null) {
                timerMonitoreo.stop();
            }
            
            int idUsuario = SesionUsuario.getIdUsuario();
            String tokenSesion = SesionUsuario.getTokenSesion();
            
            // 1. Actualizar estado en la base de datos (logeado = 0) Y desactivar dispositivo
            if (idUsuario > 0 && tokenSesion != null) {
                servicioLogin.cerrarSesion(idUsuario, tokenSesion);
            } else if (idUsuario > 0) {
                // Fallback: solo actualizar estado de usuario si no hay token
                servicioLogin.cerrarSesion(idUsuario);
            }
            
            // 2. Limpiar datos de la sesión estática
            SesionUsuario.cerrarSesion();
            
            // 3. Cerrar ventana actual y abrir login
            this.dispose();
            new FrmLoginInterfaz().setVisible(true);
            
        } catch (Exception ex) {
            // Si hay error, igualmente cerrar la sesión localmente
            System.err.println("Error al cerrar sesión en BD: " + ex.getMessage());
            SesionUsuario.cerrarSesion();
            this.dispose();
            new FrmLoginInterfaz().setVisible(true);
        }
    }
    
    @Override
    public void dispose() {
        if (timerMonitoreo != null) {
            timerMonitoreo.stop();
        }
        super.dispose();
    } 
    
    private JButton crearBoton(String texto, Color color) {
        JButton boton = new JButton(texto);
        boton.setBackground(color);
        boton.setForeground(Color.WHITE);
        boton.setFocusPainted(false);
        boton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        boton.setBorder(BorderFactory.createEmptyBorder(12, 5, 12, 5));
        boton.setPreferredSize(new Dimension(180, 50));
        return boton;
    }
    
    private void abrirFormulario(JFrame formulario, String titulo) {
        // Detener monitoreo temporalmente al cambiar de formulario
        if (timerMonitoreo != null) {
            timerMonitoreo.stop();
        }
        this.dispose();
        formulario.setTitle(titulo);
        formulario.setVisible(true);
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
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }
            
            // Para pruebas, usar el método actual de tu SesionUsuario
            SesionUsuario.iniciarSesion("admin_test", "Administrador", 1, "token_test", 1);
            new FrmMenuPrincipal().setVisible(true);
        });
    }

    private void iniciarFormulario() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(700, 500);
        setLocationRelativeTo(null);
        setResizable(false);

        // OBTENER DATOS DESDE LA SESIÓN ESTÁTICA
        String usuario = SesionUsuario.getUsuario();
        String rol = SesionUsuario.getRol();

        // Colores
        Color fondoClaro = new Color(245, 247, 250);
        Color azulClaro = new Color(52, 143, 235);
        Color verde = new Color(40, 167, 69);
        Color naranja = new Color(255, 153, 51);
        Color morado = new Color(111, 66, 193);
        Color rojo = new Color(220, 53, 69);
        Color gris = new Color(108, 117, 125);

        // Panel principal
        JPanel panelPrincipal = new JPanel(new BorderLayout(10, 10));
        panelPrincipal.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        panelPrincipal.setBackground(fondoClaro);
        setContentPane(panelPrincipal);

        // Encabezado
        JPanel panelEncabezado = new JPanel(new BorderLayout());
        panelEncabezado.setBackground(fondoClaro);
        panelEncabezado.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));

        JLabel lblTitulo = new JLabel("Sistema de Gestión de Eventos");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTitulo.setHorizontalAlignment(SwingConstants.CENTER);
        lblTitulo.setForeground(new Color(33, 37, 41));

        // USAR DATOS DE LA SESIÓN
        lblUsuario = new JLabel("Usuario: " + usuario + " | Rol: " + rol);
        lblUsuario.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblUsuario.setHorizontalAlignment(SwingConstants.RIGHT);
        lblUsuario.setForeground(new Color(73, 80, 87));

        panelEncabezado.add(lblTitulo, BorderLayout.CENTER);
        panelEncabezado.add(lblUsuario, BorderLayout.EAST);

        panelPrincipal.add(panelEncabezado, BorderLayout.NORTH);

        // Panel de botones central
        JPanel panelBotones = new JPanel();
        panelBotones.setBackground(fondoClaro);
        panelBotones.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));

        // Crear botones según los formularios disponibles
        btnCrearEventos = crearBoton("Crear Eventos", azulClaro);
        btnGestionarEventos = crearBoton("Gestionar Eventos", verde);
        btnModificarUsuarios = crearBoton("Modificar Usuarios", naranja);
        btnCerrarSesion = crearBoton("Cerrar Sesión", rojo);

        // Configurar layout según el rol
        if (SesionUsuario.esAdministrador()) {
            // Administrador: acceso completo
            panelBotones.setLayout(new GridLayout(4, 2, 15, 15));
            panelBotones.add(btnCrearEventos);
            panelBotones.add(btnGestionarEventos);
            panelBotones.add(btnModificarUsuarios);
            panelBotones.add(btnCerrarSesion);
        } else if (SesionUsuario.esAsistente()) {
            // Asistente: acceso mínimo
            panelBotones.setLayout(new GridLayout(2, 2, 15, 15));
            panelBotones.add(btnCerrarSesion);
        } else {
            // Participante: acceso mínimo
            panelBotones.setLayout(new GridLayout(2, 2, 15, 15));
            panelBotones.add(btnCerrarSesion);
        }

        panelPrincipal.add(panelBotones, BorderLayout.CENTER);

        // Footer
        JLabel lblFooter = new JLabel("© 2025 Sistema de Gestión de Eventos - Versión 3.0");
        lblFooter.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblFooter.setHorizontalAlignment(SwingConstants.CENTER);
        lblFooter.setForeground(new Color(108, 117, 125));
        lblFooter.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        panelPrincipal.add(lblFooter, BorderLayout.SOUTH);

        // Action listeners - CONEXIÓN REAL CON LOS FORMULARIOS
        btnCrearEventos.addActionListener(e -> {
            abrirFormulario(new FrmCrearEventos(), "Crear Eventos");
        });

        btnGestionarEventos.addActionListener(e -> {
            // Usar FrmEventos para gestión (puede necesitar adaptación)
            abrirFormulario(new FrmModificarEventos(), "Gestionar Eventos");
        });

        btnModificarUsuarios.addActionListener(e -> {
            abrirFormulario(new FrmModificarUsuarios(), "Modificar Usuarios");
        });

        btnCerrarSesion.addActionListener(e -> {
            int confirmacion = JOptionPane.showConfirmDialog(this, 
                "¿Está seguro de cerrar sesión?", 
                "Confirmar Cierre de Sesión", JOptionPane.YES_NO_OPTION);

            if (confirmacion == JOptionPane.YES_OPTION) {
                cerrarSesionCompleto();
            }
        });

        setVisible(true);
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    // End of variables declaration//GEN-END:variables
}
