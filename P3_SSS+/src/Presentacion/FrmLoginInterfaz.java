
package Presentacion;

import Entidad.ClsUsuario;
import Negocio.ClsServicioLogin;
import javax.swing.JOptionPane;
import plogin.SesionUsuario;
import java.util.UUID;

public class FrmLoginInterfaz extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(FrmLoginInterfaz.class.getName());
    private final ClsServicioLogin servicioLogin = new ClsServicioLogin();
    private String captchaActual;

    public FrmLoginInterfaz() {
        initComponents();
        inicializarFormulario();
        verificarConexionInicial();
    }
    
    private void verificarConexionInicial() {
        System.out.println("Verificando conexión inicial...");
        boolean conexionOk = Datos.ClsConexion.verificarConexion();
        
        if (conexionOk) {
            System.out.println("Conexión a la base de datos: EXITOSA");
        } else {
            System.out.println("Conexión a la base de datos: FALLIDA");
            JOptionPane.showMessageDialog(this, 
                "No se pudo conectar a la base de datos.\n" +
                "Verifique su conexión a internet e intente nuevamente.",
                "Error de Conexión", 
                JOptionPane.WARNING_MESSAGE);
        }
    }
    
    private void inicializarFormulario() {
        captchaActual = servicioLogin.generarCaptcha();
        lblCaptchaImagen.setText(captchaActual);

        btnActualizar.addActionListener(e -> {
            captchaActual = servicioLogin.generarCaptcha();
            lblCaptchaImagen.setText(captchaActual);
            txtIngresado.setText("");
        });
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        jLabel4 = new javax.swing.JLabel();
        jPanel3 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        txtContraseña = new javax.swing.JPasswordField();
        txtUsuario = new javax.swing.JTextField();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        btnIngresar = new javax.swing.JButton();
        lblCaptchaImagen = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        txtIngresado = new javax.swing.JTextField();
        jLabel7 = new javax.swing.JLabel();
        btnActualizar = new javax.swing.JButton();
        jLabel5 = new javax.swing.JLabel();
        btnRegistrar = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));
        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel2.setBackground(new java.awt.Color(45, 54, 111));

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jLabel4, javax.swing.GroupLayout.DEFAULT_SIZE, 320, Short.MAX_VALUE)
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                .addContainerGap(110, Short.MAX_VALUE)
                .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 288, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(82, 82, 82))
        );

        jPanel1.add(jPanel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 320, 480));

        jPanel3.setBackground(new java.awt.Color(204, 204, 204));

        jLabel1.setFont(new java.awt.Font("Century Gothic", 1, 18)); // NOI18N
        jLabel1.setText("LOGIN");

        jLabel2.setText("Usuario ");

        jLabel3.setText("Contraseña");

        btnIngresar.setText("Ingresar");
        btnIngresar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnIngresarActionPerformed(evt);
            }
        });

        lblCaptchaImagen.setText("Imagen del Captcha");

        jLabel6.setText("Hola como estas , bienvenido");

        jLabel7.setText("Resultado");

        btnActualizar.setText("Actualizar");

        jLabel5.setText("¿No tienes cuenta?");

        btnRegistrar.setText("Registrar");
        btnRegistrar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRegistrarActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGap(23, 23, 23)
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel7)
                            .addGroup(jPanel3Layout.createSequentialGroup()
                                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel2)
                                    .addComponent(jLabel3))
                                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(jPanel3Layout.createSequentialGroup()
                                        .addGap(18, 18, 18)
                                        .addComponent(txtUsuario, javax.swing.GroupLayout.PREFERRED_SIZE, 141, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addGroup(jPanel3Layout.createSequentialGroup()
                                        .addGap(18, 18, 18)
                                        .addComponent(txtContraseña, javax.swing.GroupLayout.PREFERRED_SIZE, 141, javax.swing.GroupLayout.PREFERRED_SIZE))))
                            .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                .addComponent(jLabel5)
                                .addGroup(jPanel3Layout.createSequentialGroup()
                                    .addComponent(btnIngresar, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGap(18, 18, 18)
                                    .addComponent(btnRegistrar, javax.swing.GroupLayout.PREFERRED_SIZE, 97, javax.swing.GroupLayout.PREFERRED_SIZE)))))
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGap(103, 103, 103)
                        .addComponent(jLabel1))
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGap(57, 57, 57)
                        .addComponent(jLabel6)))
                .addContainerGap(18, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(btnActualizar)
                    .addComponent(lblCaptchaImagen)
                    .addComponent(txtIngresado, javax.swing.GroupLayout.PREFERRED_SIZE, 133, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(22, 22, 22))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel6)
                .addGap(38, 38, 38)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtUsuario, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel2))
                .addGap(18, 18, 18)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel3)
                    .addComponent(txtContraseña, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 92, Short.MAX_VALUE)
                .addComponent(lblCaptchaImagen, javax.swing.GroupLayout.PREFERRED_SIZE, 39, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtIngresado, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel7))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(btnActualizar)
                .addGap(41, 41, 41)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnRegistrar)
                    .addComponent(btnIngresar))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel5)
                .addGap(10, 10, 10))
        );

        jPanel1.add(jPanel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(360, 20, 260, 450));

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, 651, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnIngresarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnIngresarActionPerformed
        String usuario = txtUsuario.getText().trim();
        String contrasena = new String(txtContraseña.getPassword());
        String captchaIngresado = txtIngresado.getText().trim();

        // Validaciones básicas
        if (usuario.isEmpty() || contrasena.isEmpty() || captchaIngresado.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Debes completar todos los campos.");
            return;
        }

        if (!captchaIngresado.equals(captchaActual)) {
            JOptionPane.showMessageDialog(this, "Captcha incorrecto.");
            actualizarCaptcha();
            return;
        }

        try {
            System.out.println("Intentando login para usuario: " + usuario);
            
            // Intentar login directamente
            ClsUsuario usuarioLogueado = servicioLogin.login(usuario, contrasena);

            if (usuarioLogueado != null) {
                procesarLoginExitoso(usuarioLogueado);
            } else {
                JOptionPane.showMessageDialog(this, "Usuario o contraseña incorrectos.");
                actualizarCaptcha();
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, 
                "Error de conexion:\n" + ex.getMessage() +
                "\n\nVerifique su conexion a internet y que la base de datos este disponible.",
                "Error de Conexion", JOptionPane.ERROR_MESSAGE);
            logger.severe("Error en login: " + ex.getMessage());
            actualizarCaptcha();
        }
    }//GEN-LAST:event_btnIngresarActionPerformed

    private void procesarLoginExitoso(ClsUsuario usuario) {
        try {
            String tokenDispositivo = generarTokenDispositivo();
            String dispositivoInfo = "PC-" + System.getProperty("user.name") + " (" + System.getProperty("os.name") + ")";
            
            // Verificar si es el primer login del usuario
            if (!servicioLogin.tieneDispositivoRegistrado(usuario.getIdUsuario())) {
                // Primer login - registrar dispositivo automáticamente sin verificación
                if (servicioLogin.registrarPrimerDispositivo(usuario.getIdUsuario(), dispositivoInfo, tokenDispositivo)) {
                    completarLogin(usuario, tokenDispositivo, "Primer acceso - Dispositivo registrado automaticamente");
                } else {
                    JOptionPane.showMessageDialog(this, "Error al registrar dispositivo inicial.");
                    servicioLogin.cerrarSesion(usuario.getIdUsuario());
                    return;
                }
            } else {
                // Login posterior - verificar dispositivo
                if (servicioLogin.verificarDispositivo(usuario.getIdUsuario(), tokenDispositivo)) {
                    completarLogin(usuario, tokenDispositivo, "Acceso concedido");
                } else {
                    // Dispositivo no autorizado - VERIFICAR SI ESTÁ INACTIVO
                    if (servicioLogin.esDispositivoInactivo(usuario.getIdUsuario(), tokenDispositivo)) {
                        // Reactivar dispositivo inactivo (cerrado sesión anteriormente)
                        if (servicioLogin.reactivarDispositivo(usuario.getIdUsuario(), tokenDispositivo)) {
                            completarLogin(usuario, tokenDispositivo, "Dispositivo reactivado - Acceso concedido");
                        } else {
                            JOptionPane.showMessageDialog(this, 
                                "Error al reactivar dispositivo.\nContacte al administrador.",
                                "Error", JOptionPane.ERROR_MESSAGE);
                            servicioLogin.cerrarSesion(usuario.getIdUsuario());
                        }
                    }
                    return;
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, 
                "Error despues del login: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void completarLogin(ClsUsuario usuario, String tokenDispositivo, String mensaje) {
        // Guardar en sesión
        SesionUsuario.iniciarSesion(
            usuario.getUsuario(), 
            usuario.getRol(), 
            usuario.getIdUsuario(), 
            tokenDispositivo, 
            usuario.getTokenVersion()
        );

        JOptionPane.showMessageDialog(this,
            mensaje + "\nBienvenido " + usuario.getUsuario() + " (" + usuario.getRol() + ")");

        // Redirigir al menú principal
        this.dispose();
        new FrmMenuPrincipal().setVisible(true);
    }

    private void actualizarCaptcha() {
        captchaActual = servicioLogin.generarCaptcha();
        lblCaptchaImagen.setText(captchaActual);
        txtIngresado.setText("");
    }

    private String generarTokenDispositivo() {
        // Generar token único basado en información del sistema
        String sistema = System.getProperty("os.name") + "-" + System.getProperty("user.name");
        return sistema.hashCode() + "-" + UUID.randomUUID().toString().substring(0, 8);
    }
    
    private void btnRegistrarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRegistrarActionPerformed
        this.dispose();
        new FrmRegistroUsuarios().setVisible(true);
    }//GEN-LAST:event_btnRegistrarActionPerformed


    public static void main(String args[]) {
        System.setProperty("java.util.logging.SimpleFormatter.format", 
            "%1$tY-%1$tm-%1$td %1$tH:%1$tM:%1$tS %4$s %2$s %5$s%6$s%n");
        
        java.util.logging.Logger.getLogger("com.mysql.jdbc.Driver").setLevel(java.util.logging.Level.SEVERE);
        java.util.logging.Logger.getLogger("com.mysql.cj.jdbc.Driver").setLevel(java.util.logging.Level.SEVERE);

        java.awt.EventQueue.invokeLater(() -> {
            new FrmLoginInterfaz().setVisible(true);
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnActualizar;
    private javax.swing.JButton btnIngresar;
    private javax.swing.JButton btnRegistrar;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JLabel lblCaptchaImagen;
    private javax.swing.JPasswordField txtContraseña;
    private javax.swing.JTextField txtIngresado;
    private javax.swing.JTextField txtUsuario;
    // End of variables declaration//GEN-END:variables
}