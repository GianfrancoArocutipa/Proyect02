/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package Presentacion;

import Negocio.ClsServicioEventos2;
import Entidad.ClsEvento2;
import java.awt.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.logging.Logger;
import Negocio.ClsVerificadorSesion;
import plogin.SesionUsuario;

public class FrmModificarEventos extends javax.swing.JFrame {
    
    private JTextField txtBusqueda;
    private JButton btnBuscar;
    private JButton btnModificar;
    private JButton btnEliminar;
    private JButton btnVolver;
    private JTable tablaEventos;
    private DefaultTableModel modeloTabla;
    private JLabel lblEstado;
    private final ClsServicioEventos2 servicioEventos;
    private static final Logger logger = Logger.getLogger(FrmModificarEventos.class.getName());
    private ClsVerificadorSesion verificadorSesion;
    private Timer timerMonitoreo;
    
    public FrmModificarEventos() {
        super("Modificar Eventos");
        this.servicioEventos = new ClsServicioEventos2();
        this.verificadorSesion = new ClsVerificadorSesion();
        iniciarMonitoreoSesion();
        iniciarFormulario();
        cargarEventosPrincipales();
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
    
    private void cargarEventosPrincipales() {
        try {
            // ✅ MODIFICADO: Solo obtener eventos con estado "Pendiente" (id_estado = 4)
            List<ClsEvento2> eventos = servicioEventos.obtenerEventosPrincipalesPendientes();
            actualizarTabla(eventos);
            lblEstado.setForeground(new Color(40, 167, 69));
            lblEstado.setText("✔ " + eventos.size() + " eventos principales pendientes cargados");
        } catch (Exception e) {
            lblEstado.setForeground(new Color(220, 53, 69));
            lblEstado.setText("❌ Error al cargar eventos: " + e.getMessage());
            logger.log(java.util.logging.Level.SEVERE, "Error al cargar eventos", e);
        }
    }

    private void buscarEventos() {
        String texto = txtBusqueda.getText().trim();
        if (texto.isEmpty()) {
            lblEstado.setForeground(new Color(220, 53, 69));
            lblEstado.setText("⚠ Ingrese un término de búsqueda");
            return;
        }
        
        try {
            // ✅ MODIFICADO: Buscar solo en eventos pendientes
            List<ClsEvento2> eventos = servicioEventos.buscarEventosPrincipalesPendientes(texto);
            actualizarTabla(eventos);
            lblEstado.setForeground(new Color(40, 167, 69));
            lblEstado.setText("✔ " + eventos.size() + " eventos principales pendientes encontrados para: " + texto);
        } catch (Exception e) {
            lblEstado.setForeground(new Color(220, 53, 69));
            lblEstado.setText("❌ Error en búsqueda: " + e.getMessage());
            logger.log(java.util.logging.Level.SEVERE, "Error en búsqueda de eventos", e);
        }
    }
    
    private void actualizarTabla(List<ClsEvento2> eventos) {
        modeloTabla.setRowCount(0);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        
        for (ClsEvento2 evento : eventos) {
            modeloTabla.addRow(new Object[]{
                evento.getIdEvento(),
                evento.getNombre(),
                evento.getFecha().format(formatter),
                evento.getTipoEvento(),
                evento.getCapacidad(),
                evento.getInscritos()
            });
        }
    }
    
    private void modificarEvento() {
        int filaSeleccionada = tablaEventos.getSelectedRow();
        if (filaSeleccionada == -1) {
            lblEstado.setForeground(new Color(220, 53, 69));
            lblEstado.setText("⚠ Seleccione un evento para modificar");
            return;
        }
        
        try {
            int idEvento = (Integer) modeloTabla.getValueAt(filaSeleccionada, 0);
            
            // Obtener el evento completo de la base de datos
            ClsEvento2 evento = servicioEventos.obtenerEventoPorId(idEvento);
            
            if (evento != null) {
                // Verificar si es un evento compuesto (tiene sub-eventos)
                boolean tieneSubEventos = servicioEventos.tieneSubEventos(idEvento);
                
                // Abrir formulario de edición con gestión de sub-eventos
                abrirFormularioEdicionCompleto(evento, tieneSubEventos);
            } else {
                lblEstado.setForeground(new Color(220, 53, 69));
                lblEstado.setText("❌ No se pudo cargar el evento seleccionado");
            }
            
        } catch (Exception e) {
            lblEstado.setForeground(new Color(220, 53, 69));
            lblEstado.setText("❌ Error: " + e.getMessage());
            logger.log(java.util.logging.Level.SEVERE, "Error al cargar evento para modificar", e);
        }
    }
    
    private void abrirFormularioEdicionCompleto(ClsEvento2 evento, boolean tieneSubEventos) {
        // Crear un diálogo modal para editar el evento con pestañas
        JDialog dialog = new JDialog(this, "Modificar Evento - " + evento.getNombre(), true);
        dialog.setSize(900, 700);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());
        
        // Panel principal con pestañas
        JTabbedPane tabbedPane = new JTabbedPane();
        
        // Pestaña 1: Información básica del evento
        JPanel panelInfoBasica = crearPanelInformacionBasica(evento, tieneSubEventos);
        tabbedPane.addTab("Información Principal", panelInfoBasica);
        
        // Pestaña 2: Gestión de sub-eventos (solo si es evento compuesto)
        if (tieneSubEventos) {
            JPanel panelSubEventos = crearPanelSubEventos(evento);
            tabbedPane.addTab("Sub-Eventos", panelSubEventos);
        }
        
        // Panel de botones
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        JButton btnCancelar = new JButton("Cancelar");
        JButton btnGuardar = new JButton("Guardar Cambios");
        
        btnCancelar.addActionListener(e -> dialog.dispose());
        btnGuardar.addActionListener(e -> {
            // Guardar cambios de la pestaña activa
            if (guardarCambiosDesdePestañas(evento, tabbedPane, tieneSubEventos)) {
                dialog.dispose();
                cargarEventosPrincipales(); // Recargar la tabla
            }
        });
        
        panelBotones.add(btnCancelar);
        panelBotones.add(btnGuardar);
        
        dialog.add(tabbedPane, BorderLayout.CENTER);
        dialog.add(panelBotones, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }
    
    private JPanel crearPanelInformacionBasica(ClsEvento2 evento, boolean tieneSubEventos) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Campos del formulario - DIFERENCIAR ENTRE COMPUESTO Y SIMPLE
        JTextField txtNombre = new JTextField(20);
        JTextField txtTipoEvento = new JTextField(20);
        JTextField txtFechaInicio = new JTextField(10);
        JTextField txtFechaFin = new JTextField(10);
        JTextField txtFechaLimite = new JTextField(15);
        JSpinner spinnerPresupuesto = new JSpinner(new SpinnerNumberModel(0, 0, 1000000, 100));

        // ✅ CAMPOS CONDICIONALES: Solo para eventos SIMPLES
        JTextField txtHoraInicio = new JTextField(10);
        JTextField txtHoraFin = new JTextField(10);
        JSpinner spinnerAforo = new JSpinner(new SpinnerNumberModel(50, 1, 10000, 1));
        JTextField txtPonente = new JTextField(25);
        JTextField txtLugar = new JTextField(25);
        JTextField txtDireccion = new JTextField(25);
        JTextField txtReferencia = new JTextField(25);

        // Llenar campos con datos actuales
        txtNombre.setText(evento.getNombre());
        txtTipoEvento.setText(evento.getTipoEvento());

        // Formateadores para fechas
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");
        DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

        if (evento.getFechaInicio() != null) {
            txtFechaInicio.setText(evento.getFechaInicio().format(dateFormatter));
        }
        if (evento.getFechaFin() != null) {
            txtFechaFin.setText(evento.getFechaFin().format(dateFormatter));
        }
        if (evento.getFechaLimiteInscripcion() != null) {
            txtFechaLimite.setText(evento.getFechaLimiteInscripcion().format(dateTimeFormatter));
        }

        spinnerPresupuesto.setValue(evento.getPresupuesto());

        // ✅ LLENAR CAMPOS CONDICIONALES (solo para eventos simples)
        if (!tieneSubEventos) {
            if (evento.getHoraInicio() != null) {
                txtHoraInicio.setText(evento.getHoraInicio().format(timeFormatter));
            }
            if (evento.getHoraFin() != null) {
                txtHoraFin.setText(evento.getHoraFin().format(timeFormatter));
            }
            spinnerAforo.setValue(evento.getCapacidad());
            txtPonente.setText(evento.getPonente());
            txtLugar.setText(evento.getLugar());
            txtDireccion.setText(evento.getDireccion());
            txtReferencia.setText(evento.getReferencia());
        }

        // Agregar campos al panel - CAMPOS COMUNES
        int fila = 0;
        agregarCampo(panel, gbc, "Nombre del Evento (*):", txtNombre, fila++);
        agregarCampo(panel, gbc, "Tipo de Evento (*):", txtTipoEvento, fila++);
        agregarCampo(panel, gbc, "Fecha Inicio (*):", txtFechaInicio, fila++);
        agregarCampo(panel, gbc, "Fecha Fin:", txtFechaFin, fila++);
        agregarCampo(panel, gbc, "Fecha Límite Inscripción:", txtFechaLimite, fila++);
        agregarCampo(panel, gbc, "Presupuesto (S/):", spinnerPresupuesto, fila++);

        // ✅ AGREGAR CAMPOS ESPECÍFICOS PARA EVENTOS SIMPLES
        if (!tieneSubEventos) {
            agregarCampo(panel, gbc, "Hora Inicio:", txtHoraInicio, fila++);
            agregarCampo(panel, gbc, "Hora Fin:", txtHoraFin, fila++);
            agregarCampo(panel, gbc, "Aforo Máximo (*):", spinnerAforo, fila++);
            agregarCampo(panel, gbc, "Ponente:", txtPonente, fila++);
            agregarCampo(panel, gbc, "Lugar:", txtLugar, fila++);
            agregarCampo(panel, gbc, "Dirección:", txtDireccion, fila++);
            agregarCampo(panel, gbc, "Referencia:", txtReferencia, fila++);
        } else {
            // ✅ Información sobre campos no editables en eventos compuestos
            JLabel lblInfoRestricciones = new JLabel(
                "<html><i>Nota: En eventos compuestos, los horarios, aforo, ponente y ubicación se gestionan en cada sub-evento individualmente.</i></html>"
            );
            lblInfoRestricciones.setForeground(new Color(100, 100, 100));
            lblInfoRestricciones.setFont(new Font("Segoe UI", Font.ITALIC, 11));

            gbc.gridx = 0; gbc.gridy = fila++; gbc.gridwidth = 2;
            panel.add(lblInfoRestricciones, gbc);
        }

        // Guardar referencias para acceso posterior
        panel.putClientProperty("txtNombre", txtNombre);
        panel.putClientProperty("txtTipoEvento", txtTipoEvento);
        panel.putClientProperty("txtFechaInicio", txtFechaInicio);
        panel.putClientProperty("txtFechaFin", txtFechaFin);
        panel.putClientProperty("txtFechaLimite", txtFechaLimite);
        panel.putClientProperty("spinnerPresupuesto", spinnerPresupuesto);
        panel.putClientProperty("tieneSubEventos", tieneSubEventos);

        // ✅ Guardar referencias condicionales
        if (!tieneSubEventos) {
            panel.putClientProperty("txtHoraInicio", txtHoraInicio);
            panel.putClientProperty("txtHoraFin", txtHoraFin);
            panel.putClientProperty("spinnerAforo", spinnerAforo);
            panel.putClientProperty("txtPonente", txtPonente);
            panel.putClientProperty("txtLugar", txtLugar);
            panel.putClientProperty("txtDireccion", txtDireccion);
            panel.putClientProperty("txtReferencia", txtReferencia);
        }

        return panel;
    }
    
    private JPanel crearPanelSubEventos(ClsEvento2 eventoPadre) {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        try {
            // Obtener sub-eventos
            List<ClsEvento2> subEventos = servicioEventos.obtenerSubEventos(eventoPadre.getIdEvento());

            // Crear tabla para mostrar sub-eventos - CON COLUMNA DE ESTADO
            DefaultTableModel modelSubEventos = new DefaultTableModel(
                new Object[]{"ID", "Nombre", "Fecha", "Hora Inicio", "Hora Fin", "Aforo", "Estado", "Ponente", "Lugar"}, 0
            );

            JTable tablaSubEventos = new JTable(modelSubEventos);
            tablaSubEventos.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            tablaSubEventos.setRowHeight(25);
            JScrollPane scrollSubEventos = new JScrollPane(tablaSubEventos);

            // Llenar tabla con sub-eventos
            DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");

            for (ClsEvento2 subEvento : subEventos) {
                String horaInicioStr = subEvento.getHoraInicio() != null ? 
                    subEvento.getHoraInicio().format(timeFormatter) : "";
                String horaFinStr = subEvento.getHoraFin() != null ? 
                    subEvento.getHoraFin().format(timeFormatter) : "";

                // Determinar estado
                String estado = "";
                switch (subEvento.getIdEstado()) {
                    case 4: estado = "Pendiente"; break;
                    case 5: estado = "Publicado"; break;
                    case 6: estado = "Cancelado"; break;
                    case 3: estado = "Eliminado"; break;
                    default: estado = "Desconocido";
                }

                String ponente = subEvento.getPonente() != null ? 
                    (subEvento.getPonente().length() > 15 ? subEvento.getPonente().substring(0, 15) + "..." : subEvento.getPonente()) : "";
                String lugar = subEvento.getLugar() != null ? 
                    (subEvento.getLugar().length() > 15 ? subEvento.getLugar().substring(0, 15) + "..." : subEvento.getLugar()) : "";

                modelSubEventos.addRow(new Object[]{
                    subEvento.getIdEvento(),
                    subEvento.getNombre(),
                    subEvento.getFechaInicio().format(dateFormatter),
                    horaInicioStr,
                    horaFinStr,
                    subEvento.getCapacidad(),
                    estado,
                    ponente,
                    lugar
                });
            }

            // Panel de botones para sub-eventos - MODIFICADO
            JPanel panelBotonesSub = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
            JButton btnModificarSub = new JButton("Modificar Sub-Evento");
            JButton btnPublicadoSub = new JButton("Publicar");
            JButton btnCanceladoSub = new JButton("Cancelar");
            JButton btnEliminarSub = new JButton("Eliminar");

            // Colores para botones de estado
            btnPublicadoSub.setBackground(new Color(40, 167, 69));
            btnPublicadoSub.setForeground(Color.WHITE);
            btnCanceladoSub.setBackground(new Color(220, 53, 69));
            btnCanceladoSub.setForeground(Color.WHITE);
            btnEliminarSub.setBackground(new Color(108, 117, 125));
            btnEliminarSub.setForeground(Color.WHITE);

            btnModificarSub.addActionListener(e -> {
                int filaSeleccionada = tablaSubEventos.getSelectedRow();
                if (filaSeleccionada != -1) {
                    int idSubEvento = (Integer) modelSubEventos.getValueAt(filaSeleccionada, 0);
                    modificarSubEvento(idSubEvento, modelSubEventos);
                } else {
                    JOptionPane.showMessageDialog(panel, "Seleccione un sub-evento para modificar");
                }
            });

            // ✅ NUEVO: Botón Publicar Sub-Evento
            btnPublicadoSub.addActionListener(e -> {
                int filaSeleccionada = tablaSubEventos.getSelectedRow();
                if (filaSeleccionada != -1) {
                    int idSubEvento = (Integer) modelSubEventos.getValueAt(filaSeleccionada, 0);
                    String nombreSubEvento = (String) modelSubEventos.getValueAt(filaSeleccionada, 1);
                    cambiarEstadoSubEvento(idSubEvento, nombreSubEvento, 5, "PUBLICADO", modelSubEventos, filaSeleccionada);
                } else {
                    JOptionPane.showMessageDialog(panel, "Seleccione un sub-evento para publicar");
                }
            });

            // ✅ NUEVO: Botón Cancelar Sub-Evento
            btnCanceladoSub.addActionListener(e -> {
                int filaSeleccionada = tablaSubEventos.getSelectedRow();
                if (filaSeleccionada != -1) {
                    int idSubEvento = (Integer) modelSubEventos.getValueAt(filaSeleccionada, 0);
                    String nombreSubEvento = (String) modelSubEventos.getValueAt(filaSeleccionada, 1);
                    cambiarEstadoSubEvento(idSubEvento, nombreSubEvento, 6, "CANCELADO", modelSubEventos, filaSeleccionada);
                } else {
                    JOptionPane.showMessageDialog(panel, "Seleccione un sub-evento para cancelar");
                }
            });

            btnEliminarSub.addActionListener(e -> {
                int filaSeleccionada = tablaSubEventos.getSelectedRow();
                if (filaSeleccionada != -1) {
                    int idSubEvento = (Integer) modelSubEventos.getValueAt(filaSeleccionada, 0);
                    String nombreSubEvento = (String) modelSubEventos.getValueAt(filaSeleccionada, 1);
                    eliminarSubEvento(idSubEvento, nombreSubEvento, modelSubEventos, filaSeleccionada);
                } else {
                    JOptionPane.showMessageDialog(panel, "Seleccione un sub-evento para eliminar");
                }
            });

            panelBotonesSub.add(btnModificarSub);
            panelBotonesSub.add(btnPublicadoSub);
            panelBotonesSub.add(btnCanceladoSub);
            panelBotonesSub.add(btnEliminarSub);

            // ✅ Información actualizada
            JLabel lblInfo = new JLabel(
                "<html>Nota: Puedes modificar el estado de cada sub-evento individualmente</html>"
            );
            lblInfo.setForeground(new Color(0, 100, 200));
            lblInfo.setFont(new Font("Segoe UI", Font.ITALIC, 12));

            JPanel panelSuperior = new JPanel(new BorderLayout());
            panelSuperior.add(new JLabel("Sub-Eventos del Evento Principal:"), BorderLayout.NORTH);
            panelSuperior.add(lblInfo, BorderLayout.SOUTH);

            panel.add(panelSuperior, BorderLayout.NORTH);
            panel.add(scrollSubEventos, BorderLayout.CENTER);
            panel.add(panelBotonesSub, BorderLayout.SOUTH);

        } catch (Exception e) {
            panel.add(new JLabel("Error al cargar sub-eventos: " + e.getMessage()));
        }

        return panel;
    }
    
    // ✅ NUEVO: Cambiar estado de sub-evento
    private void cambiarEstadoSubEvento(int idSubEvento, String nombreSubEvento, int nuevoEstado, 
                                      String nombreEstado, DefaultTableModel model, int fila) {
        String mensajeConfirmacion = "";
        int tipoMensaje = JOptionPane.QUESTION_MESSAGE;

        if (nuevoEstado == 5) { // Publicado
            mensajeConfirmacion = "¿Está seguro de marcar como PUBLICADO el sub-evento: " + nombreSubEvento + "?";
        } else if (nuevoEstado == 6) { // Cancelado
            mensajeConfirmacion = "¿Está seguro de marcar como CANCELADO el sub-evento: " + nombreSubEvento + "?";
            tipoMensaje = JOptionPane.WARNING_MESSAGE;
        }

        int confirmacion = JOptionPane.showConfirmDialog(this,
            mensajeConfirmacion,
            "Confirmar Cambio de Estado", JOptionPane.YES_NO_OPTION, tipoMensaje);

        if (confirmacion == JOptionPane.YES_OPTION) {
            try {
                boolean estadoCambiado = servicioEventos.cambiarEstadoSubEvento(idSubEvento, nuevoEstado);

                if (estadoCambiado) {
                    // Actualizar la tabla
                    String nuevoEstadoStr = "";
                    switch (nuevoEstado) {
                        case 4: nuevoEstadoStr = "Pendiente"; break;
                        case 5: nuevoEstadoStr = "Publicado"; break;
                        case 6: nuevoEstadoStr = "Cancelado"; break;
                    }
                    model.setValueAt(nuevoEstadoStr, fila, 6);

                    JOptionPane.showMessageDialog(this, 
                        "Sub-evento marcado como " + nombreEstado + " correctamente.",
                        "Estado Cambiado", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this, "No se pudo cambiar el estado del sub-evento");
                }
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error al cambiar estado: " + e.getMessage());
            }
        }
    }
    
    private void modificarSubEvento(int idSubEvento, DefaultTableModel modelTabla) {
        try {
            ClsEvento2 subEvento = servicioEventos.obtenerEventoPorId(idSubEvento);
            if (subEvento != null) {
                abrirFormularioEdicionSubEvento(subEvento, modelTabla);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error al cargar sub-evento: " + e.getMessage());
        }
    }
    
    private void abrirFormularioEdicionSubEvento(ClsEvento2 subEvento, DefaultTableModel modelTabla) {
        JDialog dialog = new JDialog(this, "Modificar Sub-Evento: " + subEvento.getNombre(), true);
        dialog.setSize(700, 600); // Tamaño aumentado para los nuevos campos
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // ✅ CAMPOS EDITABLES EN SUB-EVENTOS
        JTextField txtNombre = new JTextField(25);
        JTextField txtTipoEvento = new JTextField(25);
        JTextField txtFecha = new JTextField(10);
        JTextField txtHoraInicio = new JTextField(10);
        JTextField txtHoraFin = new JTextField(10);
        JSpinner spinnerAforo = new JSpinner(new SpinnerNumberModel(50, 1, 10000, 1)); // ✅ AHORA EDITABLE
        JTextField txtPonente = new JTextField(25);
        JTextField txtLugar = new JTextField(25);
        JTextField txtDireccion = new JTextField(25);
        JTextField txtReferencia = new JTextField(25);

        // Llenar campos con datos actuales
        txtNombre.setText(subEvento.getNombre());
        txtTipoEvento.setText(subEvento.getTipoEvento());

        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");

        if (subEvento.getFechaInicio() != null) {
            txtFecha.setText(subEvento.getFechaInicio().format(dateFormatter));
        }
        if (subEvento.getHoraInicio() != null) {
            txtHoraInicio.setText(subEvento.getHoraInicio().format(timeFormatter));
        }
        if (subEvento.getHoraFin() != null) {
            txtHoraFin.setText(subEvento.getHoraFin().format(timeFormatter));
        }

        spinnerAforo.setValue(subEvento.getCapacidad()); // ✅ Aforo editable
        txtPonente.setText(subEvento.getPonente() != null ? subEvento.getPonente() : "");
        txtLugar.setText(subEvento.getLugar() != null ? subEvento.getLugar() : "");
        txtDireccion.setText(subEvento.getDireccion() != null ? subEvento.getDireccion() : "");
        txtReferencia.setText(subEvento.getReferencia() != null ? subEvento.getReferencia() : "");

        // Agregar campos al panel
        int fila = 0;
        agregarCampo(panel, gbc, "Nombre (*):", txtNombre, fila++);
        agregarCampo(panel, gbc, "Tipo (*):", txtTipoEvento, fila++);
        agregarCampo(panel, gbc, "Fecha (*):", txtFecha, fila++);

        // Panel para horarios
        JPanel panelHorarios = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        panelHorarios.add(new JLabel("Hora Inicio:"));
        panelHorarios.add(txtHoraInicio);
        panelHorarios.add(new JLabel("Hora Fin:"));
        panelHorarios.add(txtHoraFin);

        gbc.gridx = 0; gbc.gridy = fila++; gbc.gridwidth = 2;
        panel.add(panelHorarios, gbc);

        // ✅ Campos específicos de sub-eventos
        agregarCampo(panel, gbc, "Aforo Máximo (*):", spinnerAforo, fila++);
        agregarCampo(panel, gbc, "Ponente:", txtPonente, fila++);
        agregarCampo(panel, gbc, "Lugar:", txtLugar, fila++);
        agregarCampo(panel, gbc, "Dirección:", txtDireccion, fila++);
        agregarCampo(panel, gbc, "Referencia:", txtReferencia, fila++);

        // Panel de botones
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        JButton btnCancelar = new JButton("Cancelar");
        JButton btnGuardar = new JButton("Guardar Cambios");

        btnCancelar.addActionListener(e -> dialog.dispose());
        btnGuardar.addActionListener(e -> {
            if (guardarCambiosSubEvento(subEvento, txtNombre, txtTipoEvento, txtFecha, 
                                      txtHoraInicio, txtHoraFin, spinnerAforo,
                                      txtPonente, txtLugar, txtDireccion, txtReferencia)) {
                // Actualizar la tabla de sub-eventos
                actualizarFilaTablaSubEventos(modelTabla, subEvento);
                dialog.dispose();
                JOptionPane.showMessageDialog(dialog, "Sub-evento actualizado correctamente");
            }
        });

        panelBotones.add(btnCancelar);
        panelBotones.add(btnGuardar);

        dialog.add(panel, BorderLayout.CENTER);
        dialog.add(panelBotones, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }
    
    private void actualizarFilaTablaSubEventos(DefaultTableModel modelTabla, ClsEvento2 subEventoActualizado) {
        // Buscar la fila que corresponde al sub-evento actualizado
        for (int i = 0; i < modelTabla.getRowCount(); i++) {
            int idEventoEnTabla = (Integer) modelTabla.getValueAt(i, 0);
            if (idEventoEnTabla == subEventoActualizado.getIdEvento()) {
                // Actualizar los valores en la tabla
                DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
                DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");

                String horaInicioStr = subEventoActualizado.getHoraInicio() != null ? 
                    subEventoActualizado.getHoraInicio().format(timeFormatter) : "";
                String horaFinStr = subEventoActualizado.getHoraFin() != null ? 
                    subEventoActualizado.getHoraFin().format(timeFormatter) : "";
                String ponente = subEventoActualizado.getPonente() != null ? 
                    (subEventoActualizado.getPonente().length() > 20 ? 
                     subEventoActualizado.getPonente().substring(0, 20) + "..." : 
                     subEventoActualizado.getPonente()) : "";
                String lugar = subEventoActualizado.getLugar() != null ? 
                    (subEventoActualizado.getLugar().length() > 20 ? 
                     subEventoActualizado.getLugar().substring(0, 20) + "..." : 
                     subEventoActualizado.getLugar()) : "";

                modelTabla.setValueAt(subEventoActualizado.getNombre(), i, 1);
                modelTabla.setValueAt(subEventoActualizado.getFechaInicio().format(dateFormatter), i, 2);
                modelTabla.setValueAt(horaInicioStr, i, 3);
                modelTabla.setValueAt(horaFinStr, i, 4);
                modelTabla.setValueAt(subEventoActualizado.getCapacidad(), i, 5);
                modelTabla.setValueAt(ponente, i, 6);
                modelTabla.setValueAt(lugar, i, 7);

                break;
            }
        }
    }
    
    private boolean guardarCambiosSubEvento(ClsEvento2 subEvento, JTextField txtNombre, JTextField txtTipoEvento,
                                            JTextField txtFecha, JTextField txtHoraInicio, JTextField txtHoraFin,
                                            JSpinner spinnerAforo, JTextField txtPonente, JTextField txtLugar,
                                            JTextField txtDireccion, JTextField txtReferencia) {
          try {
              // Validaciones
              if (txtNombre.getText().trim().isEmpty() || txtTipoEvento.getText().trim().isEmpty() || 
                  txtFecha.getText().trim().isEmpty()) {
                  JOptionPane.showMessageDialog(this, "Nombre, tipo y fecha son obligatorios");
                  return false;
              }

              int nuevoAforo = (Integer) spinnerAforo.getValue();
              if (nuevoAforo <= 0) {
                  JOptionPane.showMessageDialog(this, "El aforo debe ser mayor a 0");
                  return false;
              }

              // Actualizar objeto con TODOS los campos editables
              subEvento.setNombre(txtNombre.getText().trim());
              subEvento.setTipoEvento(txtTipoEvento.getText().trim());
              subEvento.setCapacidad(nuevoAforo); // ✅ AHORA SE ACTUALIZA EL AFORO
              subEvento.setPonente(txtPonente.getText().trim().isEmpty() ? null : txtPonente.getText().trim());
              subEvento.setLugar(txtLugar.getText().trim().isEmpty() ? null : txtLugar.getText().trim());
              subEvento.setDireccion(txtDireccion.getText().trim().isEmpty() ? null : txtDireccion.getText().trim());
              subEvento.setReferencia(txtReferencia.getText().trim().isEmpty() ? null : txtReferencia.getText().trim());

              // Convertir fechas
              DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
              DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");

              subEvento.setFechaInicio(java.time.LocalDate.parse(txtFecha.getText().trim(), dateFormatter));

              if (!txtHoraInicio.getText().trim().isEmpty()) {
                  subEvento.setHoraInicio(java.time.LocalTime.parse(txtHoraInicio.getText().trim(), timeFormatter));
              } else {
                  subEvento.setHoraInicio(null);
              }

              if (!txtHoraFin.getText().trim().isEmpty()) {
                  subEvento.setHoraFin(java.time.LocalTime.parse(txtHoraFin.getText().trim(), timeFormatter));
              } else {
                  subEvento.setHoraFin(null);
              }

              // Guardar en base de datos
              return servicioEventos.actualizarEventoCompleto(subEvento);

          } catch (Exception e) {
              JOptionPane.showMessageDialog(this, "Error al guardar sub-evento: " + e.getMessage());
              return false;
          }
      }
    
    private void eliminarSubEvento(int idSubEvento, String nombreSubEvento, 
                                DefaultTableModel model, int fila) {
       int confirmacion = JOptionPane.showConfirmDialog(this,
           "¿Está seguro de ELIMINAR el sub-evento: " + nombreSubEvento + "?\n\n" +
           "⚠ El sub-evento cambiará a estado 'Eliminado' y ya no será visible.\n" +
           "", 
           "Confirmar Eliminación", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

       if (confirmacion == JOptionPane.YES_OPTION) {
           try {
               // ✅ MODIFICADO: Usar eliminación lógica (estado 3)
               boolean eliminado = servicioEventos.cambiarEstadoSubEvento(idSubEvento, 3);

               if (eliminado) {
                   model.removeRow(fila);
                   JOptionPane.showMessageDialog(this, 
                       "Sub-evento marcado como eliminado correctamente.\n" +
                       "Ya no aparecerá en la lista de sub-eventos activos.",
                       "Sub-Evento Eliminado", JOptionPane.INFORMATION_MESSAGE);
               } else {
                   JOptionPane.showMessageDialog(this, "No se pudo eliminar el sub-evento");
               }
           } catch (Exception e) {
               JOptionPane.showMessageDialog(this, "Error al eliminar sub-evento: " + e.getMessage());
           }
       }
   }
    
    private boolean guardarCambiosDesdePestañas(ClsEvento2 evento, JTabbedPane tabbedPane, boolean tieneSubEventos) {
        try {
            // Obtener panel de información básica
            JPanel panelInfo = (JPanel) tabbedPane.getComponentAt(0);

            // Obtener referencias a los componentes COMUNES
            JTextField txtNombre = (JTextField) panelInfo.getClientProperty("txtNombre");
            JTextField txtTipoEvento = (JTextField) panelInfo.getClientProperty("txtTipoEvento");
            JTextField txtFechaInicio = (JTextField) panelInfo.getClientProperty("txtFechaInicio");
            JTextField txtFechaFin = (JTextField) panelInfo.getClientProperty("txtFechaFin");
            JTextField txtFechaLimite = (JTextField) panelInfo.getClientProperty("txtFechaLimite");
            JSpinner spinnerPresupuesto = (JSpinner) panelInfo.getClientProperty("spinnerPresupuesto");

            // ✅ Obtener referencias CONDICIONALES para eventos simples
            JTextField txtHoraInicio = tieneSubEventos ? null : (JTextField) panelInfo.getClientProperty("txtHoraInicio");
            JTextField txtHoraFin = tieneSubEventos ? null : (JTextField) panelInfo.getClientProperty("txtHoraFin");
            JSpinner spinnerAforo = tieneSubEventos ? null : (JSpinner) panelInfo.getClientProperty("spinnerAforo");
            JTextField txtPonente = tieneSubEventos ? null : (JTextField) panelInfo.getClientProperty("txtPonente");
            JTextField txtLugar = tieneSubEventos ? null : (JTextField) panelInfo.getClientProperty("txtLugar");
            JTextField txtDireccion = tieneSubEventos ? null : (JTextField) panelInfo.getClientProperty("txtDireccion");
            JTextField txtReferencia = tieneSubEventos ? null : (JTextField) panelInfo.getClientProperty("txtReferencia");

            return guardarCambiosEvento(evento, txtNombre, txtTipoEvento, txtFechaInicio, txtFechaFin,
                                      txtFechaLimite, spinnerPresupuesto, tieneSubEventos,
                                      txtHoraInicio, txtHoraFin, spinnerAforo,
                                      txtPonente, txtLugar, txtDireccion, txtReferencia);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error al guardar cambios: " + e.getMessage());
            return false;
        }
    }
    
    private boolean guardarCambiosEvento(ClsEvento2 evento, JTextField txtNombre, JTextField txtTipoEvento,
                                        JTextField txtFechaInicio, JTextField txtFechaFin,
                                        JTextField txtFechaLimite, JSpinner spinnerPresupuesto, 
                                        boolean tieneSubEventos,
                                        JTextField txtHoraInicio, JTextField txtHoraFin, JSpinner spinnerAforo,
                                        JTextField txtPonente, JTextField txtLugar, 
                                        JTextField txtDireccion, JTextField txtReferencia) {
         try {
             // Validar campos obligatorios
             if (txtNombre.getText().trim().isEmpty() || txtTipoEvento.getText().trim().isEmpty() || 
                 txtFechaInicio.getText().trim().isEmpty()) {
                 JOptionPane.showMessageDialog(this, "Nombre, tipo y fecha inicio son obligatorios", 
                     "Error de Validación", JOptionPane.ERROR_MESSAGE);
                 return false;
             }

             // Actualizar el objeto evento con los nuevos valores COMUNES
             evento.setNombre(txtNombre.getText().trim());
             evento.setTipoEvento(txtTipoEvento.getText().trim());
             evento.setPresupuesto((Integer) spinnerPresupuesto.getValue());

             // ✅ ACTUALIZAR CAMPOS ESPECÍFICOS PARA EVENTOS SIMPLES
             if (!tieneSubEventos) {
                 if (spinnerAforo != null) {
                     int nuevoAforo = (Integer) spinnerAforo.getValue();
                     if (nuevoAforo <= 0) {
                         JOptionPane.showMessageDialog(this, "El aforo debe ser mayor a 0", 
                             "Error de Validación", JOptionPane.ERROR_MESSAGE);
                         return false;
                     }
                     evento.setCapacidad(nuevoAforo);
                 }

                 evento.setPonente(txtPonente != null ? txtPonente.getText().trim() : null);
                 evento.setLugar(txtLugar != null ? txtLugar.getText().trim() : null);
                 evento.setDireccion(txtDireccion != null ? txtDireccion.getText().trim() : null);
                 evento.setReferencia(txtReferencia != null ? txtReferencia.getText().trim() : null);
             }

             // Convertir y validar fechas
             DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
             DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");
             DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

             try {
                 evento.setFechaInicio(java.time.LocalDate.parse(txtFechaInicio.getText().trim(), dateFormatter));

                 if (!txtFechaFin.getText().trim().isEmpty()) {
                     evento.setFechaFin(java.time.LocalDate.parse(txtFechaFin.getText().trim(), dateFormatter));
                 } else {
                     evento.setFechaFin(null);
                 }

                 if (!txtFechaLimite.getText().trim().isEmpty()) {
                     evento.setFechaLimiteInscripcion(java.time.LocalDateTime.parse(txtFechaLimite.getText().trim(), dateTimeFormatter));
                 } else {
                     evento.setFechaLimiteInscripcion(null);
                 }

                 // ✅ CONVERTIR HORAS SOLO PARA EVENTOS SIMPLES
                 if (!tieneSubEventos) {
                     if (txtHoraInicio != null && !txtHoraInicio.getText().trim().isEmpty()) {
                         evento.setHoraInicio(java.time.LocalTime.parse(txtHoraInicio.getText().trim(), timeFormatter));
                     } else {
                         evento.setHoraInicio(null);
                     }

                     if (txtHoraFin != null && !txtHoraFin.getText().trim().isEmpty()) {
                         evento.setHoraFin(java.time.LocalTime.parse(txtHoraFin.getText().trim(), timeFormatter));
                     } else {
                         evento.setHoraFin(null);
                     }
                 }

             } catch (Exception e) {
                 JOptionPane.showMessageDialog(this, "Error en formato de fecha/hora: " + e.getMessage(), 
                     "Error de Formato", JOptionPane.ERROR_MESSAGE);
                 return false;
             }

             // ✅ GUARDAR CAMBIOS - DIFERENCIAR ENTRE COMPUESTO Y SIMPLE
             boolean actualizado;
             if (tieneSubEventos) {
                 // Para eventos compuestos, NO propagar aforo a sub-eventos
                 actualizado = servicioEventos.actualizarEventoCompleto(evento);
             } else {
                 // Para eventos simples, actualizar normalmente
                 actualizado = servicioEventos.actualizarEventoCompleto(evento);
             }

             if (actualizado) {
                 String mensaje = "Evento actualizado correctamente";
                 if (tieneSubEventos) {
                     mensaje += "\nLos sub-eventos mantienen su configuración individual";
                 }
                 JOptionPane.showMessageDialog(this, mensaje, 
                     "Éxito", JOptionPane.INFORMATION_MESSAGE);
                 return true;
             } else {
                 JOptionPane.showMessageDialog(this, "No se pudieron guardar los cambios", 
                     "Error", JOptionPane.ERROR_MESSAGE);
                 return false;
             }

         } catch (Exception e) {
             JOptionPane.showMessageDialog(this, "Error al guardar cambios: " + e.getMessage(), 
                 "Error", JOptionPane.ERROR_MESSAGE);
             return false;
         }
     }
    
    // ✅ NUEVO: Marcar evento como Publicado
    private void marcarComoPublicado() {
        int filaSeleccionada = tablaEventos.getSelectedRow();
        if (filaSeleccionada == -1) {
            lblEstado.setForeground(new Color(220, 53, 69));
            lblEstado.setText("⚠ Seleccione un evento para marcar como Publicado");
            return;
        }

        int idEvento = (Integer) modeloTabla.getValueAt(filaSeleccionada, 0);
        String nombreEvento = (String) modeloTabla.getValueAt(filaSeleccionada, 1);

        int confirmacion = JOptionPane.showConfirmDialog(this, 
            "¿Está seguro de marcar como PUBLICADO el evento: " + nombreEvento + "?\n\n" +
            "✅ El evento será visible para todos los usuarios.\n" +
            "", 
            "Confirmar Publicación", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);

        if (confirmacion == JOptionPane.YES_OPTION) {
            try {
                boolean marcadoComoPublicado = servicioEventos.marcarEventoComoPublicado(idEvento);

                if (marcadoComoPublicado) {
                    // Remover de la tabla (ya que solo muestra eventos pendientes)
                    modeloTabla.removeRow(filaSeleccionada);
                    lblEstado.setForeground(new Color(40, 167, 69));
                    lblEstado.setText("✔ Evento marcado como publicado correctamente");

                    JOptionPane.showMessageDialog(this,
                        "El evento '" + nombreEvento + "' ha sido marcado como PUBLICADO.\n" +
                        "Ya está disponible para todos los usuarios.",
                        "Evento Publicado", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    lblEstado.setForeground(new Color(220, 53, 69));
                    lblEstado.setText("⚠ No se pudo marcar el evento como publicado");
                }
            } catch (Exception e) {
                lblEstado.setForeground(new Color(220, 53, 69));
                lblEstado.setText("❌ Error: " + e.getMessage());
                logger.log(java.util.logging.Level.SEVERE, "Error al marcar evento como publicado", e);
            }
        }
    }

    // ✅ NUEVO: Marcar evento como Cancelado
    private void marcarComoCancelado() {
        int filaSeleccionada = tablaEventos.getSelectedRow();
        if (filaSeleccionada == -1) {
            lblEstado.setForeground(new Color(220, 53, 69));
            lblEstado.setText("⚠ Seleccione un evento para marcar como Cancelado");
            return;
        }

        int idEvento = (Integer) modeloTabla.getValueAt(filaSeleccionada, 0);
        String nombreEvento = (String) modeloTabla.getValueAt(filaSeleccionada, 1);

        int confirmacion = JOptionPane.showConfirmDialog(this, 
            "¿Está seguro de marcar como CANCELADO el evento: " + nombreEvento + "?\n\n" +
            "⚠ El evento será marcado como cancelado y no estará disponible.\n" +
            "", 
            "Confirmar Cancelación", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirmacion == JOptionPane.YES_OPTION) {
            try {
                boolean marcadoComoCancelado = servicioEventos.marcarEventoComoCancelado(idEvento);

                if (marcadoComoCancelado) {
                    // Remover de la tabla (ya que solo muestra eventos pendientes)
                    modeloTabla.removeRow(filaSeleccionada);
                    lblEstado.setForeground(new Color(40, 167, 69));
                    lblEstado.setText("✔ Evento marcado como cancelado correctamente");

                    JOptionPane.showMessageDialog(this,
                        "El evento '" + nombreEvento + "' ha sido marcado como CANCELADO.",
                        "Evento Cancelado", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    lblEstado.setForeground(new Color(220, 53, 69));
                    lblEstado.setText("⚠ No se pudo marcar el evento como cancelado");
                }
            } catch (Exception e) {
                lblEstado.setForeground(new Color(220, 53, 69));
                lblEstado.setText("❌ Error: " + e.getMessage());
                logger.log(java.util.logging.Level.SEVERE, "Error al marcar evento como cancelado", e);
            }
        }
    }
    
    private void agregarCampo(JPanel panel, GridBagConstraints gbc, String label, JComponent campo, int fila) {
        gbc.gridx = 0; gbc.gridy = fila; gbc.weightx = 0.3;
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        panel.add(lbl, gbc);
        
        gbc.gridx = 1; gbc.gridy = fila; gbc.weightx = 0.7;
        panel.add(campo, gbc);
    }
    
    // ✅ MODIFICADO: Cambiar estado a "Eliminado" en lugar de eliminar físicamente
    private void eliminarEvento() {
        int filaSeleccionada = tablaEventos.getSelectedRow();
        if (filaSeleccionada == -1) {
            lblEstado.setForeground(new Color(220, 53, 69));
            lblEstado.setText("⚠ Seleccione un evento para eliminar");
            return;
        }
        
        int idEvento = (Integer) modeloTabla.getValueAt(filaSeleccionada, 0);
        String nombreEvento = (String) modeloTabla.getValueAt(filaSeleccionada, 1);
        
        int confirmacion = JOptionPane.showConfirmDialog(this, 
            "¿Está seguro de marcar como ELIMINADO el evento: " + nombreEvento + "?\n\n" +
            "⚠ El evento cambiará a estado 'Eliminado' y ya no será visible en el sistema.\n" +
            "", 
            "Confirmar Eliminación Lógica", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        
        if (confirmacion == JOptionPane.YES_OPTION) {
            try {
                // ✅ MODIFICADO: Cambiar estado a "Eliminado" (id_estado = 3)
                boolean marcadoComoEliminado = servicioEventos.marcarEventoComoEliminado(idEvento);
                
                if (marcadoComoEliminado) {
                    // Remover de la tabla (ya que solo muestra eventos pendientes)
                    modeloTabla.removeRow(filaSeleccionada);
                    lblEstado.setForeground(new Color(40, 167, 69));
                    lblEstado.setText("✔ Evento marcado como eliminado correctamente");
                    
                    // Mostrar mensaje informativo
                    JOptionPane.showMessageDialog(this,
                        "El evento '" + nombreEvento + "' ha sido marcado como ELIMINADO.\n" +
                        "Ya no aparecerá en la lista de eventos pendientes.",
                        "Evento Eliminado", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    lblEstado.setForeground(new Color(220, 53, 69));
                    lblEstado.setText("⚠ No se pudo marcar el evento como eliminado");
                }
            } catch (Exception e) {
                lblEstado.setForeground(new Color(220, 53, 69));
                lblEstado.setText("❌ Error al eliminar: " + e.getMessage());
                logger.log(java.util.logging.Level.SEVERE, "Error al eliminar evento", e);
            }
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
        } catch (Exception ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new FrmModificarEventos().setVisible(true));
    }

    private void iniciarFormulario() {
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(900, 500);
        setLocationRelativeTo(null);
        
        // Colores
        Color fondoClaro = new Color(245, 247, 250);
        Color panelBlanco = Color.WHITE;
        Color azulClaro = new Color(52, 143, 235);
        Color rojo = new Color(220, 53, 69);
        Color naranja = new Color(255, 193, 7);
        
        // Panel principal
        JPanel panelPrincipal = new JPanel(new BorderLayout(15, 15));
        panelPrincipal.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        panelPrincipal.setBackground(fondoClaro);
        setContentPane(panelPrincipal);
        
        // Título
        JLabel lblTitulo = new JLabel("Modificar Eventos Principales - Solo Pendientes");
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
        
        JLabel lblBuscar = new JLabel("Buscar evento principal pendiente:");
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
        
        // Tabla de eventos
        modeloTabla = new DefaultTableModel(new Object[]{"ID", "Nombre", "Fecha", "Tipo Evento", "Capacidad", "Inscritos"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { 
                return false; // No editar directamente en la tabla
            }
            
            @Override
            public Class<?> getColumnClass(int column) {
                switch (column) {
                    case 0: return Integer.class; // ID
                    case 4: return Integer.class; // Capacidad
                    case 5: return Integer.class; // Inscritos
                    default: return String.class;
                }
            }
        };
        
        tablaEventos = new JTable(modeloTabla);
        tablaEventos.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        tablaEventos.setRowHeight(28);
        tablaEventos.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        tablaEventos.getTableHeader().setBackground(new Color(230, 230, 230));
        
        JScrollPane scrollTabla = new JScrollPane(tablaEventos);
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

        btnModificar = new JButton("Modificar Evento");
        btnModificar.setBackground(naranja);
        btnModificar.setForeground(Color.WHITE);
        btnModificar.setFocusPainted(false);
        btnModificar.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnModificar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        // ✅ NUEVO: Botón Publicado
        JButton btnPublicado = new JButton("Marcar como Publicado");
        btnPublicado.setBackground(new Color(40, 167, 69)); // Verde
        btnPublicado.setForeground(Color.WHITE);
        btnPublicado.setFocusPainted(false);
        btnPublicado.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnPublicado.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        // ✅ NUEVO: Botón Cancelado
        JButton btnCancelado = new JButton("Marcar como Cancelado");
        btnCancelado.setBackground(new Color(220, 53, 69)); // Rojo
        btnCancelado.setForeground(Color.WHITE);
        btnCancelado.setFocusPainted(false);
        btnCancelado.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnCancelado.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        btnEliminar = new JButton("Eliminar Evento");
        btnEliminar.setBackground(new Color(108, 117, 125)); // Gris
        btnEliminar.setForeground(Color.WHITE);
        btnEliminar.setFocusPainted(false);
        btnEliminar.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnEliminar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        panelInferior.add(btnVolver);
        panelInferior.add(btnModificar);
        panelInferior.add(btnPublicado);    // ✅ NUEVO
        panelInferior.add(btnCancelado);    // ✅ NUEVO
        panelInferior.add(btnEliminar);

        // Estado
        lblEstado = new JLabel(" ");
        lblEstado.setFont(new Font("Segoe UI", Font.ITALIC, 13));
        panelInferior.add(lblEstado);

        panelPrincipal.add(panelInferior, BorderLayout.SOUTH);

        // Action listeners - AGREGAR NUEVOS
        btnBuscar.addActionListener(e -> buscarEventos());
        btnModificar.addActionListener(e -> modificarEvento());
        btnPublicado.addActionListener(e -> marcarComoPublicado());    // ✅ NUEVO
        btnCancelado.addActionListener(e -> marcarComoCancelado());    // ✅ NUEVO
        btnEliminar.addActionListener(e -> eliminarEvento());
        btnVolver.addActionListener(e -> {
            this.dispose();
            new FrmMenuPrincipal().setVisible(true);
        });
        
        // Enter para buscar
        txtBusqueda.addActionListener(e -> buscarEventos());
        
        setVisible(true);
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    // End of variables declaration//GEN-END:variables
}
