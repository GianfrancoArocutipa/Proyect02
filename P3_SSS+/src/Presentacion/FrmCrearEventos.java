/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package Presentacion;

import Entidad.ClsEvento;
import Negocio.ClsServicioEventos;
import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.time.temporal.ChronoUnit;
import Negocio.ClsVerificadorSesion;
import plogin.SesionUsuario;

public class FrmCrearEventos extends javax.swing.JFrame {
    
    private JTextField txtTipoEvento;
    private JTextField txtNombreEvento;
    private JFormattedTextField txtFechaInicio;
    private JFormattedTextField txtFechaFin;
    private JFormattedTextField txtHoraInicio;
    private JFormattedTextField txtHoraFin;
    private JFormattedTextField txtFechaLimite;
    private JSpinner spinnerAforo;
    private JCheckBox chkEventoCompuesto;
    private JCheckBox chkEventoPago;
    private JTextField txtPonente;
    private JTextField txtLugar;
    private JTextField txtDireccion;
    private JTextField txtReferencia;
    private JCheckBox chkFirmaDecano;
    private JCheckBox chkFirmaDirector;
    private JSpinner spinnerPresupuesto;
    private JPanel panelSubEventos;
    private JButton btnAgregarCharla;
    private JButton btnEliminarCharla;
    private JList<String> listaCharlas;
    private DefaultListModel<String> modelCharlas;
    private List<ClsEvento> listaSubEventos;
    private JButton btnRegistrar;
    private JButton btnVolver;
    private JLabel lblEstado;
    private JTabbedPane tabbedPane;
    private final ClsServicioEventos servicioEventos;
    private ClsVerificadorSesion verificadorSesion;
    private Timer timerMonitoreo;
    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private final DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");
    private final DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    
    public FrmCrearEventos() {
        super("Crear Evento");
        this.servicioEventos = new ClsServicioEventos();
        this.listaSubEventos = new ArrayList<>();
        this.modelCharlas = new DefaultListModel<>();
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
    
    private void configurarBloqueosCampos() {
        boolean esCompuesto = chkEventoCompuesto.isSelected();
        
        // Para eventos simples: fecha fin bloqueada
        if (!esCompuesto) {
            txtFechaFin.setEnabled(false);
            txtFechaFin.setBackground(Color.LIGHT_GRAY);
            // Copiar fecha inicio a fecha fin automáticamente
            if (!txtFechaInicio.getText().trim().isEmpty()) {
                txtFechaFin.setText(txtFechaInicio.getText().trim());
            }
            
            // Habilitar aforo máximo para eventos simples
            spinnerAforo.setEnabled(true);
            spinnerAforo.setBackground(Color.WHITE);
            
            // Habilitar campos de información general para eventos simples
            txtPonente.setEnabled(true);
            txtPonente.setBackground(Color.WHITE);
            txtLugar.setEnabled(true);
            txtLugar.setBackground(Color.WHITE);
            txtDireccion.setEnabled(true);
            txtDireccion.setBackground(Color.WHITE);
            txtReferencia.setEnabled(true);
            txtReferencia.setBackground(Color.WHITE);
            
        } else {
            // Para eventos compuestos: fecha fin habilitada
            txtFechaFin.setEnabled(true);
            txtFechaFin.setBackground(Color.WHITE);
            
            // Bloquear aforo máximo para eventos compuestos
            spinnerAforo.setEnabled(false);
            spinnerAforo.setBackground(Color.LIGHT_GRAY);
            spinnerAforo.setValue(0); // Aforo se calcula de los subeventos
            
            // Bloquear campos de información general para eventos compuestos
            txtPonente.setEnabled(false);
            txtPonente.setBackground(Color.LIGHT_GRAY);
            txtPonente.setText(""); // Limpiar campo
            txtLugar.setEnabled(false);
            txtLugar.setBackground(Color.LIGHT_GRAY);
            txtLugar.setText(""); // Limpiar campo
            txtDireccion.setEnabled(false);
            txtDireccion.setBackground(Color.LIGHT_GRAY);
            txtDireccion.setText(""); // Limpiar campo
            txtReferencia.setEnabled(false);
            txtReferencia.setBackground(Color.LIGHT_GRAY);
            txtReferencia.setText(""); // Limpiar campo
            
            // Verificar si dura 2 días o mas para bloquear horas
            if (!txtFechaInicio.getText().trim().isEmpty() && !txtFechaFin.getText().trim().isEmpty()) {
                try {
                    LocalDate fechaInicio = parseFecha(txtFechaInicio.getText().trim());
                    LocalDate fechaFin = parseFecha(txtFechaFin.getText().trim());
                    
                    if (fechaInicio != null && fechaFin != null) {
                        long diasDiferencia = ChronoUnit.DAYS.between(fechaInicio, fechaFin);
                        
                        // Si dura 2 días o mas, bloquear campos de hora
                        if (diasDiferencia >= 1) {
                            txtHoraInicio.setEnabled(false);
                            txtHoraInicio.setBackground(Color.LIGHT_GRAY);
                            txtHoraInicio.setText("");
                            
                            txtHoraFin.setEnabled(false);
                            txtHoraFin.setBackground(Color.LIGHT_GRAY);
                            txtHoraFin.setText("");
                            
                            mostrarExito("Evento compuesto de larga duración (>2 días). Campos de hora bloqueados.");
                        } else {
                            txtHoraInicio.setEnabled(true);
                            txtHoraInicio.setBackground(Color.WHITE);
                            
                            txtHoraFin.setEnabled(true);
                            txtHoraFin.setBackground(Color.WHITE);
                        }
                    }
                } catch (Exception e) {
                    // En caso de error, mantener campos habilitados
                    txtHoraInicio.setEnabled(true);
                    txtHoraInicio.setBackground(Color.WHITE);
                    txtHoraFin.setEnabled(true);
                    txtHoraFin.setBackground(Color.WHITE);
                }
            }
        }
    }
    
    private void validarYCrearEvento() {
        try {
            if (!validarCamposObligatorios()) {
                return;
            }

            if (!validarFechasEventoPrincipal()) {
                return;
            }

            if (!validarHorasEventoPrincipal()) {
                return;
            }

            ClsEvento evento = crearEventoDesdeFormulario();
            if (evento == null) {
                return;
            }

            if (!fechasSonCoherentes(evento)) {
                mostrarError("Las fechas del evento no son coherentes");
                return;
            }

            if (servicioEventos.existeEvento(evento.getNombre())) {
                mostrarError("Ya existe un evento con ese nombre");
                return;
            }
            
            // Validar que los subeventos estén dentro del rango de fechas del evento principal
            if (chkEventoCompuesto.isSelected() && !listaSubEventos.isEmpty()) {
                if (!validarFechasSubEventos(evento)) {
                    return;
                }
            }
            
            // Crear el evento (simple o compuesto)
            if (chkEventoCompuesto.isSelected() && !listaSubEventos.isEmpty()) {
                crearEventoCompuesto(evento);
            } else {
                crearEventoSimple(evento);
            }
            
        } catch (Exception ex) {
            mostrarError("Error inesperado: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    private boolean fechasSonCoherentes(ClsEvento evento) {
        if (evento.getFechaInicio() == null) {
            return false;
        }
        
        // Si hay fecha fin, debe ser mayor o igual a fecha inicio
        if (evento.getFechaFin() != null && evento.getFechaFin().isBefore(evento.getFechaInicio())) {
            return false;
        }
        
        // Si hay hora fin, debe ser mayor a hora inicio
        if (evento.getHoraInicio() != null && evento.getHoraFin() != null) {
            if (evento.getHoraFin().isBefore(evento.getHoraInicio())) {
                return false;
            }
        }
        return true;
    }

    private boolean validarFechasEventoPrincipal() {
        LocalDate fechaInicio = parseFecha(txtFechaInicio.getText().trim());
        LocalDate fechaFin = parseFecha(txtFechaFin.getText().trim());
        
        if (fechaInicio == null) {
            return true;
        }

        if (fechaInicio.isBefore(LocalDate.now())) {
            mostrarError("La fecha de inicio no puede ser anterior a la fecha actual (" + 
                       LocalDate.now().format(dateFormatter) + ")");
            return false;
        }

        if (fechaFin != null && fechaFin.isBefore(fechaInicio)) {
            mostrarError("La fecha fin no puede ser menor que la fecha inicio");
            return false;
        }
        return true;
    }

    private boolean validarHorasEventoPrincipal() {
        LocalTime horaInicio = parseHora(txtHoraInicio.getText().trim());
        LocalTime horaFin = parseHora(txtHoraFin.getText().trim());

        if (horaInicio != null && horaFin != null) {
            if (horaFin.isBefore(horaInicio)) {
                mostrarError("La hora fin no puede ser menor que la hora inicio");
                return false;
            }
        }

        LocalDate fechaInicio = parseFecha(txtFechaInicio.getText().trim());
        if (fechaInicio != null && fechaInicio.equals(LocalDate.now()) && horaInicio != null) {
            if (horaInicio.isBefore(LocalTime.now())) {
                mostrarError("La hora inicio no puede ser anterior a la hora actual para eventos de hoy");
                return false;
            }
        }
        return true;
    }

    private boolean validarFechasSubEventos(ClsEvento eventoPrincipal) {
        LocalDate fechaInicioPrincipal = eventoPrincipal.getFechaInicio();
        LocalDate fechaFinPrincipal = eventoPrincipal.getFechaFin() != null ? 
            eventoPrincipal.getFechaFin() : eventoPrincipal.getFechaInicio();
        
        for (ClsEvento subEvento : listaSubEventos) {
            LocalDate fechaSubEvento = subEvento.getFechaInicio();
            if (fechaSubEvento == null) {
                mostrarError("Todos los subeventos deben tener una fecha asignada");
                return false;
            }
            
            if (fechaSubEvento.isBefore(fechaInicioPrincipal) || fechaSubEvento.isAfter(fechaFinPrincipal)) {
                mostrarError("El subevento '" + subEvento.getNombre() + "' tiene una fecha (" + 
                           fechaSubEvento.format(dateFormatter) + ") fuera del rango del evento principal (" +
                           fechaInicioPrincipal.format(dateFormatter) + " - " + 
                           fechaFinPrincipal.format(dateFormatter) + ")");
                return false;
            }
        }
        return true;
    }

    private boolean validarCamposObligatorios() {
        String tipo = txtTipoEvento.getText().trim();
        String nombre = txtNombreEvento.getText().trim();
        String fechaInicio = txtFechaInicio.getText().trim();
        
        if (tipo.isEmpty() || nombre.isEmpty() || fechaInicio.isEmpty()) {
            mostrarError("Campos obligatorios: Tipo, Nombre y Fecha Inicio");
            return false;
        }
        
        // Para eventos compuestos, validar que tenga al menos un subevento
        if (chkEventoCompuesto.isSelected() && listaSubEventos.isEmpty()) {
            mostrarError("Los eventos compuestos deben tener al menos un sub-evento");
            return false;
        }
        
        return true;
    }

    private ClsEvento crearEventoDesdeFormulario() {
        try {
            LocalDate fechaInicio = parseFecha(txtFechaInicio.getText().trim());
            if (fechaInicio == null) {
                mostrarError("Formato de fecha inicio incorrecto. Use dd/mm/aaaa");
                return null;
            }
            
            LocalDate fechaFin = parseFecha(txtFechaFin.getText().trim());
            LocalTime horaInicio = parseHora(txtHoraInicio.getText().trim());
            LocalTime horaFin = parseHora(txtHoraFin.getText().trim());
            LocalDateTime fechaLimite = parseFechaHora(txtFechaLimite.getText().trim());
            boolean eventoPago = chkEventoPago.isSelected();
            String ponente = txtPonente.getText().trim();
            String lugar = txtLugar.getText().trim();
            String direccion = txtDireccion.getText().trim();
            String referencia = txtReferencia.getText().trim();
            Integer presupuesto = (Integer) spinnerPresupuesto.getValue();
            Boolean firmaDecano = chkFirmaDecano.isSelected();
            Boolean firmaDirector = chkFirmaDirector.isSelected();

            ClsEvento evento = new ClsEvento();
            evento.setTipoEvento(txtTipoEvento.getText().trim());
            evento.setNombre(txtNombreEvento.getText().trim());
            evento.setFechaInicio(fechaInicio);
            evento.setFechaFin(fechaFin);
            evento.setFirmaDecano(firmaDecano);
            evento.setFirmaDirector(firmaDirector);

            if (txtHoraInicio.isEnabled() && !txtHoraInicio.getText().trim().isEmpty()) {
                evento.setHoraInicio(horaInicio);
            } else {
                evento.setHoraInicio(null);
            }
            
            if (txtHoraFin.isEnabled() && !txtHoraFin.getText().trim().isEmpty()) {
                evento.setHoraFin(horaFin);
            } else {
                evento.setHoraFin(null);
            }
            
            evento.setFechaLimiteInscripcion(fechaLimite);
            
            // Para eventos compuestos, el aforo máximo es 0 (se calcula de los subeventos)
            if (chkEventoCompuesto.isSelected()) {
                evento.setAforoMaximo(0);
            } else {
                evento.setAforoMaximo((Integer) spinnerAforo.getValue());
            }
            
            evento.setAforoActual(0);
            evento.setIdEstado(4); // Estado por defecto (Pendiente)
            
            // Nuevos campos - solo se asignan si están habilitados
            evento.setEventoPago(eventoPago);
            
            // Para eventos compuestos, estos campos vienen de los subeventos
            if (!chkEventoCompuesto.isSelected()) {
                evento.setPonente(ponente.isEmpty() ? null : ponente);
                evento.setLugar(lugar.isEmpty() ? null : lugar);
                evento.setDireccion(direccion.isEmpty() ? null : direccion);
                evento.setReferencia(referencia.isEmpty() ? null : referencia);
            } else {
                // Para eventos compuestos, estos campos son nulos en el evento principal
                evento.setPonente(null);
                evento.setLugar(null);
                evento.setDireccion(null);
                evento.setReferencia(null);
            }
            
            evento.setPresupuesto(presupuesto == 0 ? null : presupuesto);
            
            return evento;
            
        } catch (Exception e) {
            mostrarError("Error al crear objeto evento: " + e.getMessage());
            return null;
        }
    }

    private void crearEventoSimple(ClsEvento evento) {
        try {
            boolean exito = servicioEventos.crearEventoSimple(evento);
            
            if (exito) {
                mostrarExito("Evento simple creado correctamente. ID: " + evento.getIdEvento());
                limpiarCampos();
            } else {
                mostrarError("Error al guardar el evento en la base de datos");
            }
            
        } catch (IllegalArgumentException ex) {
            mostrarError(ex.getMessage());
        } catch (Exception ex) {
            mostrarError("Error al crear evento simple: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    private void crearEventoCompuesto(ClsEvento eventoPrincipal) {
        try {
            boolean exito = servicioEventos.crearEventoCompuesto(eventoPrincipal, listaSubEventos);
            
            if (exito) {
                mostrarExito("Evento compuesto creado correctamente con " + 
                           listaSubEventos.size() + " sub-eventos. ID Principal: " + 
                           eventoPrincipal.getIdEvento());
                limpiarCampos();
            } else {
                mostrarError("Error al crear el evento compuesto");
            }
            
        } catch (IllegalArgumentException ex) {
            mostrarError(ex.getMessage());
        } catch (Exception ex) {
            mostrarError("Error al crear evento compuesto: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    private void agregarSubEvento() {
        try {
            LocalDate fechaInicioPrincipal = parseFecha(txtFechaInicio.getText().trim());
            LocalDate fechaFinPrincipal = parseFecha(txtFechaFin.getText().trim());
            
            if (fechaInicioPrincipal == null) {
                mostrarError("Primero debe establecer la fecha de inicio del evento principal");
                return;
            }
            
            if (fechaFinPrincipal == null) {
                fechaFinPrincipal = fechaInicioPrincipal;
            }

            JPanel panel = new JPanel(new GridLayout(0, 2, 5, 5));
            JTextField txtNombre = new JTextField(20);
            JTextField txtTipo = new JTextField(20);
            JTextField txtFechaSubEvento = new JFormattedTextField();
            txtFechaSubEvento.setToolTipText("Formato: dd/mm/aaaa - Debe estar entre " + 
                fechaInicioPrincipal.format(dateFormatter) + " y " + fechaFinPrincipal.format(dateFormatter));
            JTextField txtHoraInicio = new JTextField(10);
            JTextField txtHoraFin = new JTextField(10);
            JTextField txtPonenteSub = new JTextField(20);
            JTextField txtLugarSub = new JTextField(20);
            JTextField txtDireccionSub = new JTextField(20);
            JTextField txtReferenciaSub = new JTextField(20);
            JSpinner spinnerAforoSub = new JSpinner(new SpinnerNumberModel(50, 1, 10000, 1));
            
            panel.add(new JLabel("Nombre (*):"));
            panel.add(txtNombre);
            panel.add(new JLabel("Tipo (*):"));
            panel.add(txtTipo);
            panel.add(new JLabel("Fecha del Subevento (*):"));
            panel.add(txtFechaSubEvento);
            panel.add(new JLabel("Hora Inicio (HH:mm):"));
            panel.add(txtHoraInicio);
            panel.add(new JLabel("Hora Fin (HH:mm):"));
            panel.add(txtHoraFin);
            panel.add(new JLabel("Ponente:"));
            panel.add(txtPonenteSub);
            panel.add(new JLabel("Lugar:"));
            panel.add(txtLugarSub);
            panel.add(new JLabel("Dirección:"));
            panel.add(txtDireccionSub);
            panel.add(new JLabel("Referencia:"));
            panel.add(txtReferenciaSub);
            panel.add(new JLabel("Aforo Máximo:"));
            panel.add(spinnerAforoSub);
            
            int result = JOptionPane.showConfirmDialog(this, panel, 
                "Agregar Sub-Evento", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            
            if (result == JOptionPane.OK_OPTION) {
                String nombre = txtNombre.getText().trim();
                String tipo = txtTipo.getText().trim();
                String fechaSubEventoStr = txtFechaSubEvento.getText().trim();
                String horaInicioStr = txtHoraInicio.getText().trim();
                String horaFinStr = txtHoraFin.getText().trim();
                String ponenteSub = txtPonenteSub.getText().trim();
                String lugarSub = txtLugarSub.getText().trim();
                String direccionSub = txtDireccionSub.getText().trim();
                String referenciaSub = txtReferenciaSub.getText().trim();
                int aforoSub = (Integer) spinnerAforoSub.getValue();
                
                if (nombre.isEmpty() || tipo.isEmpty() || fechaSubEventoStr.isEmpty()) {
                    mostrarError("Nombre, tipo y fecha son obligatorios para sub-eventos");
                    return;
                }

                LocalDate fechaSubEvento = parseFecha(fechaSubEventoStr);
                if (fechaSubEvento == null) {
                    mostrarError("Formato de fecha incorrecto. Use dd/mm/aaaa");
                    return;
                }

                if (fechaSubEvento.isBefore(LocalDate.now())) {
                    mostrarError("La fecha del subevento no puede ser anterior a la fecha actual (" + 
                               LocalDate.now().format(dateFormatter) + ")");
                    return;
                }

                if (fechaSubEvento.isBefore(fechaInicioPrincipal) || fechaSubEvento.isAfter(fechaFinPrincipal)) {
                    mostrarError("La fecha del subevento debe estar entre " + 
                               fechaInicioPrincipal.format(dateFormatter) + " y " + 
                               fechaFinPrincipal.format(dateFormatter));
                    return;
                }

                LocalTime horaInicio = parseHora(horaInicioStr);
                LocalTime horaFin = parseHora(horaFinStr);

                if (horaInicio != null && horaFin != null) {
                    if (horaFin.isBefore(horaInicio)) {
                        mostrarError("La hora fin no puede ser menor que la hora inicio");
                        return;
                    }
                }

                if (fechaSubEvento.equals(LocalDate.now()) && horaInicio != null) {
                    if (horaInicio.isBefore(LocalTime.now())) {
                        mostrarError("La hora inicio no puede ser anterior a la hora actual para eventos de hoy");
                        return;
                    }
                }

                ClsEvento subEvento = new ClsEvento();
                subEvento.setTipoEvento(tipo);
                subEvento.setNombre(nombre);
                subEvento.setFechaInicio(fechaSubEvento);
                subEvento.setHoraInicio(horaInicio); // Puede ser null
                subEvento.setHoraFin(horaFin); // Puede ser null
                subEvento.setAforoMaximo(aforoSub);
                subEvento.setIdEstado(4); // Estado Pendiente
                subEvento.setPonente(ponenteSub.isEmpty() ? null : ponenteSub);
                subEvento.setLugar(lugarSub.isEmpty() ? null : lugarSub);
                subEvento.setDireccion(direccionSub.isEmpty() ? null : direccionSub);
                subEvento.setReferencia(referenciaSub.isEmpty() ? null : referenciaSub);

                if (servicioEventos.existeEvento(nombre)) {
                    mostrarError("Ya existe un evento con el nombre: " + nombre);
                    return;
                }

                listaSubEventos.add(subEvento);
                String horaTexto = (horaInicio != null ? horaInicio.format(timeFormatter) : "") +
                                 (horaFin != null ? " - " + horaFin.format(timeFormatter) : "");
                String infoAdicional = "";
                if (!ponenteSub.isEmpty()) infoAdicional += " - Ponente: " + ponenteSub;
                if (!lugarSub.isEmpty()) infoAdicional += " - Lugar: " + lugarSub;
                
                modelCharlas.addElement(nombre + " (" + tipo + ") - " + 
                    fechaSubEvento.format(dateFormatter) + " " + horaTexto + infoAdicional);
                
                mostrarExito("Sub-evento agregado: " + nombre + " para el " + 
                    fechaSubEvento.format(dateFormatter));
            }
            
        } catch (Exception e) {
            mostrarError("Error al agregar sub-evento: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void eliminarSubEvento() {
        int selectedIndex = listaCharlas.getSelectedIndex();
        if (selectedIndex != -1) {
            ClsEvento subEvento = listaSubEventos.get(selectedIndex);
            listaSubEventos.remove(selectedIndex);
            modelCharlas.remove(selectedIndex);
            mostrarExito("Sub-evento eliminado: " + subEvento.getNombre());
        } else {
            mostrarError("Seleccione un sub-evento para eliminar");
        }
    }

    private LocalDate parseFecha(String fechaStr) {
        if (fechaStr == null || fechaStr.trim().isEmpty()) return null;
        try {
            return LocalDate.parse(fechaStr.trim(), dateFormatter);
        } catch (DateTimeParseException e) {
            return null;
        }
    }
    
    private LocalTime parseHora(String horaStr) {
        if (horaStr == null || horaStr.trim().isEmpty()) return null;
        try {
            return LocalTime.parse(horaStr.trim(), timeFormatter);
        } catch (DateTimeParseException e) {
            return null;
        }
    }
    
    private LocalDateTime parseFechaHora(String fechaHoraStr) {
        if (fechaHoraStr == null || fechaHoraStr.trim().isEmpty()) return null;
        try {
            return LocalDateTime.parse(fechaHoraStr.trim(), dateTimeFormatter);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    private void limpiarCampos() {
        txtTipoEvento.setText("");
        txtNombreEvento.setText("");
        txtFechaInicio.setText("");
        txtFechaFin.setText("");
        txtHoraInicio.setText("");
        txtHoraFin.setText("");
        txtFechaLimite.setText("");
        spinnerAforo.setValue(50);
        chkEventoCompuesto.setSelected(false);
        chkEventoPago.setSelected(false);
        txtPonente.setText("");
        txtLugar.setText("");
        txtDireccion.setText("");
        txtReferencia.setText("");
        spinnerPresupuesto.setValue(0);
        modelCharlas.clear();
        listaSubEventos.clear();
        chkFirmaDecano.setSelected(false);
        chkFirmaDirector.setSelected(false);
        toggleCamposCompuestos();
        configurarBloqueosCampos();
        mostrarExito("Campos limpiados. Puede crear un nuevo evento.");
    }
    
    private void volverAlMenu() {
        this.dispose();
        new FrmMenuPrincipal().setVisible(true);
    }
    
    private void mostrarError(String mensaje) {
        lblEstado.setForeground(new Color(220, 53, 69));
        lblEstado.setText(mensaje);
    }
    
    private void mostrarExito(String mensaje) {
        lblEstado.setForeground(new Color(40, 167, 69));
        lblEstado.setText(mensaje);
    }

    private JPanel crearPanelEventoPrincipal(Color fondo) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(fondo);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        int fila = 0;
        
        // Campos principales
        agregarCampoConNegrita(panel, gbc, "Tipo de Evento (*):", txtTipoEvento, fila++);
        agregarCampoConNegrita(panel, gbc, "Nombre del Evento (*):", txtNombreEvento, fila++);
        agregarCampoConNegrita(panel, gbc, "Fecha Inicio (*):", txtFechaInicio, fila++);
        agregarCampoConNegrita(panel, gbc, "Fecha Fin:", txtFechaFin, fila++);
        agregarCampoConNegrita(panel, gbc, "Hora Inicio:", txtHoraInicio, fila++);
        agregarCampoConNegrita(panel, gbc, "Hora Fin:", txtHoraFin, fila++);
        agregarCampoConNegrita(panel, gbc, "Fecha Límite Inscripción:", txtFechaLimite, fila++);
        agregarCampoConNegrita(panel, gbc, "Aforo Máximo:", spinnerAforo, fila++);
        
        // Campos adicionales
        agregarCampoConNegrita(panel, gbc, "Ponente:", txtPonente, fila++);
        agregarCampoConNegrita(panel, gbc, "Lugar:", txtLugar, fila++);
        agregarCampoConNegrita(panel, gbc, "Dirección:", txtDireccion, fila++);
        agregarCampoConNegrita(panel, gbc, "Referencia:", txtReferencia, fila++);
        agregarCampoConNegrita(panel, gbc, "Presupuesto:", spinnerPresupuesto, fila++);

        // Checkbox al final - primero el checkbox y luego el texto
        gbc.gridx = 0; gbc.gridy = fila++; gbc.gridwidth = 2;
        JPanel panelCheckboxes = new JPanel(new GridLayout(0, 2, 10, 5)); // 2 columnas
        panelCheckboxes.setBackground(fondo);

        // Primera columna
        JPanel panelColumna1 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelColumna1.setBackground(fondo);
        panelColumna1.add(chkEventoCompuesto);
        JLabel lblCompuesto = new JLabel("Evento compuesto");
        lblCompuesto.setFont(new Font("Segoe UI", Font.BOLD, 12));
        panelColumna1.add(lblCompuesto);

        // Segunda columna  
        JPanel panelColumna2 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelColumna2.setBackground(fondo);
        panelColumna2.add(chkEventoPago);
        JLabel lblPago = new JLabel("Evento de pago");
        lblPago.setFont(new Font("Segoe UI", Font.BOLD, 12));
        panelColumna2.add(lblPago);

        // Tercera columna
        JPanel panelColumna3 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelColumna3.setBackground(fondo);
        panelColumna3.add(chkFirmaDecano);
        JLabel lblDecano = new JLabel("Firma Decano");
        lblDecano.setFont(new Font("Segoe UI", Font.BOLD, 12));
        panelColumna3.add(lblDecano);

        // Cuarta columna
        JPanel panelColumna4 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelColumna4.setBackground(fondo);
        panelColumna4.add(chkFirmaDirector);
        JLabel lblDirector = new JLabel("Firma Director");
        lblDirector.setFont(new Font("Segoe UI", Font.BOLD, 12));
        panelColumna4.add(lblDirector);

        // Agregar todas las columnas al panel principal
        panelCheckboxes.add(panelColumna1);
        panelCheckboxes.add(panelColumna2);
        panelCheckboxes.add(panelColumna3);
        panelCheckboxes.add(panelColumna4);

        panel.add(panelCheckboxes, gbc);
        
        return panel;
    }

    private JPanel crearPanelSubEventos(Color fondo) {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(fondo);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JLabel lblTitulo = new JLabel("Gestión de Sub-Eventos/Actividades");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 16));
        panel.add(lblTitulo, BorderLayout.NORTH);
        
        // Panel de lista
        JPanel panelLista = new JPanel(new BorderLayout());
        panelLista.setBorder(BorderFactory.createTitledBorder("Sub-Eventos Agregados"));
        
        listaCharlas.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollLista = new JScrollPane(listaCharlas);
        panelLista.add(scrollLista, BorderLayout.CENTER);
        
        // Panel de botones
        JPanel panelBotonesSub = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        
        btnEliminarCharla.addActionListener(e -> eliminarSubEvento());
        
        panelBotonesSub.add(btnAgregarCharla);
        panelBotonesSub.add(btnEliminarCharla);
        panelLista.add(panelBotonesSub, BorderLayout.SOUTH);
        
        panel.add(panelLista, BorderLayout.CENTER);
        
        return panel;
    }

    private JPanel crearPanelControl(Color fondo) {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(fondo);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        
        // Label de estado
        lblEstado = new JLabel("Complete los campos obligatorios (*) y haga clic en Crear Evento");
        lblEstado.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblEstado.setHorizontalAlignment(SwingConstants.CENTER);
        panel.add(lblEstado, BorderLayout.CENTER);
        
        // Panel de botones
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 15));
        panelBotones.setBackground(fondo);

        btnVolver = new JButton("Volver");
        configurarBoton(btnVolver, new Color(108, 117, 125));
        btnVolver.addActionListener(e -> volverAlMenu());
        
        btnRegistrar = new JButton("Crear Evento");
        configurarBoton(btnRegistrar, new Color(40, 167, 69));
        btnRegistrar.addActionListener(e -> validarYCrearEvento());

        panelBotones.add(btnVolver);
        panelBotones.add(btnRegistrar);
        
        panel.add(panelBotones, BorderLayout.SOUTH);
        
        return panel;
    }

    private void agregarCampoConNegrita(JPanel panel, GridBagConstraints gbc, String label, JComponent campo, int fila) {
        gbc.gridx = 0; gbc.gridy = fila; gbc.weightx = 0.3;
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        panel.add(lbl, gbc);
        
        gbc.gridx = 1; gbc.gridy = fila; gbc.weightx = 0.7;
        panel.add(campo, gbc);
    }
    
    private void configurarBoton(JButton boton, Color colorFondo) {
        boton.setBackground(colorFondo);
        boton.setForeground(Color.WHITE);
        boton.setFocusPainted(false);
        boton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        boton.setPreferredSize(new Dimension(120, 35));
    }

    private void toggleCamposCompuestos() {
        boolean esCompuesto = chkEventoCompuesto.isSelected();

        btnAgregarCharla.setEnabled(esCompuesto);
        if (btnEliminarCharla != null) {
            btnEliminarCharla.setEnabled(esCompuesto);
        }

        if (esCompuesto) {
            btnAgregarCharla.setBackground(new Color(40, 167, 69));
            if (btnEliminarCharla != null) {
                btnEliminarCharla.setBackground(new Color(220, 53, 69));
            }
            mostrarExito("Modo evento compuesto activado. Los campos de información general se han bloqueado.");
        } else {
            btnAgregarCharla.setBackground(Color.GRAY);
            if (btnEliminarCharla != null) {
                btnEliminarCharla.setBackground(Color.GRAY);
            }
            modelCharlas.clear();
            listaSubEventos.clear();
            mostrarExito("Modo evento simple activado. Los campos de información general se han habilitado.");
        }
    }

    private void agregarValidadoresTiempoReal() {
        txtFechaInicio.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusLost(java.awt.event.FocusEvent evt) {
                validarFechasEventoPrincipal();
                configurarBloqueosCampos();
            }
        });
        
        txtFechaFin.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusLost(java.awt.event.FocusEvent evt) {
                validarFechasEventoPrincipal();
                configurarBloqueosCampos();
            }
        });
        
        txtHoraInicio.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusLost(java.awt.event.FocusEvent evt) {
                validarHorasEventoPrincipal();
            }
        });
        
        txtHoraFin.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusLost(java.awt.event.FocusEvent evt) {
                validarHorasEventoPrincipal();
            }
        });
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
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        SwingUtilities.invokeLater(() -> {
            new FrmCrearEventos().setVisible(true);
        });
    }

    private void iniciarFormulario() {
        // INICIALIZAR TODOS LOS COMPONENTES
        txtTipoEvento = new JTextField(20);
        txtNombreEvento = new JTextField(20);
        txtFechaInicio = new JFormattedTextField();
        txtFechaFin = new JFormattedTextField();
        txtHoraInicio = new JFormattedTextField();
        txtHoraFin = new JFormattedTextField();
        txtFechaLimite = new JFormattedTextField();
        spinnerAforo = new JSpinner(new SpinnerNumberModel(50, 1, 10000, 1));
        
        chkEventoCompuesto = new JCheckBox();
        chkEventoPago = new JCheckBox();
        chkFirmaDecano = new JCheckBox();
        chkFirmaDirector = new JCheckBox();
        txtPonente = new JTextField(20);
        txtLugar = new JTextField(20);
        txtDireccion = new JTextField(20);
        txtReferencia = new JTextField(20);
        spinnerPresupuesto = new JSpinner(new SpinnerNumberModel(0, 0, 1000000, 100));
        
        listaCharlas = new JList<>(modelCharlas);
        btnAgregarCharla = new JButton("Agregar Sub-Evento");
        btnEliminarCharla = new JButton("Eliminar Seleccionado");
        
        // Configurar placeholders o tooltips
        txtFechaInicio.setToolTipText("Formato: dd/mm/aaaa - No puede ser anterior a hoy");
        txtFechaFin.setToolTipText("Formato: dd/mm/aaaa - Para eventos simples se bloquea automáticamente");
        txtHoraInicio.setToolTipText("Formato: hh:mm (24 horas) - Para eventos >2 días se bloquea automáticamente");
        txtHoraFin.setToolTipText("Formato: hh:mm (24 horas) - Para eventos >2 días se bloquea automáticamente");
        txtFechaLimite.setToolTipText("Formato: dd/mm/aaaa hh:mm");
        txtPonente.setToolTipText("Nombre del ponente o expositor principal");
        txtLugar.setToolTipText("Lugar donde se realizará el evento (opcional)");
        txtDireccion.setToolTipText("Dirección completa del lugar");
        txtReferencia.setToolTipText("Puntos de referencia o indicaciones adicionales");
        
        // Configurar action listeners
        btnAgregarCharla.addActionListener(e -> agregarSubEvento());
        btnEliminarCharla.addActionListener(e -> eliminarSubEvento());
        
        // BLOQUEAR LOS BOTONES DE SUB-EVENTOS INICIALMENTE
        btnAgregarCharla.setEnabled(false);
        btnAgregarCharla.setBackground(Color.GRAY);
        btnEliminarCharla.setEnabled(false);
        btnEliminarCharla.setBackground(Color.GRAY);
        
        // VALIDACIÓN EN TIEMPO REAL
        agregarValidadoresTiempoReal();
        
        // BLOQUEOS INICIALES
        configurarBloqueosCampos();
        
        // Configuración de la ventana
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1000, 850);
        setLocationRelativeTo(null);
        setTitle("Sistema de Gestión de Eventos - Crear Nuevo Evento");

        Color fondoClaro = new Color(245, 247, 250);
        Color panelBlanco = Color.WHITE;

        JPanel panelPrincipal = new JPanel(new BorderLayout(15, 15));
        panelPrincipal.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        panelPrincipal.setBackground(fondoClaro);
        setContentPane(panelPrincipal);

        // Título
        JLabel lblTitulo = new JLabel("Sistema de Gestión de Eventos - Crear Nuevo Evento");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblTitulo.setHorizontalAlignment(SwingConstants.CENTER);
        panelPrincipal.add(lblTitulo, BorderLayout.NORTH);

        // Pestañas
        tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Evento Principal", crearPanelEventoPrincipal(panelBlanco));
        tabbedPane.addTab("Actividades/Sub-Eventos", crearPanelSubEventos(panelBlanco));
        panelPrincipal.add(tabbedPane, BorderLayout.CENTER);
        
        // Panel de control
        panelPrincipal.add(crearPanelControl(fondoClaro), BorderLayout.SOUTH);
        
        setVisible(true);
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    // End of variables declaration//GEN-END:variables
}
