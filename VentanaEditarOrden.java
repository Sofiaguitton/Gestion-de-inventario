import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.io.File;
import java.time.LocalDate;

public class VentanaEditarOrden extends JFrame {
    private OrdenTrabajo orden;
    private Runnable alActualizarResumen;
    private Runnable alActualizarTabla;

    private JComboBox<String> comboEstado;
    private JTextField txtPresupuesto;
    private JCheckBox chkMarcarEgreso;
    private JButton btnGuardar;
    private JButton btnDarDeBaja;
    private JButton btnGenerarPDF;

    public VentanaEditarOrden(OrdenTrabajo orden, Runnable alActualizarResumen, Runnable alActualizarTabla) {
        this.orden = orden;
        this.alActualizarResumen = alActualizarResumen;
        this.alActualizarTabla = alActualizarTabla;

        setTitle("Orden Nro " + orden.getIdOrden());
        setSize(400, 520);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel panelPrincipal = EstiloSwing.crearPanelPrincipal();
        panelPrincipal.setLayout(new BoxLayout(panelPrincipal, BoxLayout.Y_AXIS));

        Equipo equipo = orden.getEquipo();
        String tituloEquipo = equipo != null ? equipo.getTipo() + " " + equipo.getMarca() + " " + equipo.getModelo() + " - Serie: " + equipo.getNumeroSerie() : "Equipo no disponible";
        String tituloCliente = equipo != null && equipo.getCliente() != null ? equipo.getCliente().getNombreCompleto() : "Sin cliente";

        JLabel lblOrden = EstiloSwing.crearTitulo("Orden Nro " + orden.getIdOrden());
        JLabel lblCliente = EstiloSwing.crearEtiqueta("Cliente: " + tituloCliente);
        JLabel lblEquipo = EstiloSwing.crearEtiqueta("Equipo: " + tituloEquipo);
        JLabel lblProblema = EstiloSwing.crearEtiqueta("Problema reportado: " + orden.getProblemaReportado());
        lblProblema.setText("<html>Problema reportado:<br>" + orden.getProblemaReportado() + "</html>");

        JLabel lblEstado = EstiloSwing.crearEtiqueta("Estado de la orden:");
        comboEstado = new JComboBox<>(new String[]{"Ingresado", "EnDiagnostico", "EnReparacion", "Presupuestado", "Entregado"});
        comboEstado.setSelectedItem(orden.getEstado());
        EstiloSwing.aplicarAccesibilidadBasica(comboEstado, "Estado de la orden", "Seleccione el nuevo estado de la orden");

        JLabel lblPresupuesto = EstiloSwing.crearEtiqueta("Presupuesto:");
        txtPresupuesto = EstiloSwing.crearCampoTexto();
        txtPresupuesto.setText(String.valueOf(orden.getPresupuesto()));
        EstiloSwing.aplicarAccesibilidadBasica(txtPresupuesto, "Presupuesto", "Ingrese el presupuesto actualizado de la orden");

        chkMarcarEgreso = new JCheckBox("Marcar fecha de egreso como hoy (" + LocalDate.now() + ")");
        chkMarcarEgreso.setSelected(orden.getFechaEgreso() != null);
        chkMarcarEgreso.setOpaque(false);
        chkMarcarEgreso.setAlignmentX(Component.LEFT_ALIGNMENT);

        btnGuardar = EstiloSwing.crearBoton("Guardar cambios");
        EstiloSwing.configurarBotonAccesible(btnGuardar, "Guardar cambios", KeyEvent.VK_G, "Guarda el nuevo estado y presupuesto de la orden");
        btnGenerarPDF = EstiloSwing.crearBoton("Generar comprobante PDF");
        EstiloSwing.configurarBotonAccesible(btnGenerarPDF, "Generar comprobante PDF", KeyEvent.VK_P, "Genera un archivo PDF con los datos de la orden");
        btnDarDeBaja = EstiloSwing.crearBoton("Dar de baja esta orden");
        EstiloSwing.configurarBotonAccesible(btnDarDeBaja, "Dar de baja esta orden", KeyEvent.VK_B, "Da de baja lógica la orden, sin borrar sus datos");

        panelPrincipal.add(lblOrden);
        panelPrincipal.add(Box.createVerticalStrut(6));
        panelPrincipal.add(lblCliente);
        panelPrincipal.add(lblEquipo);
        panelPrincipal.add(Box.createVerticalStrut(6));
        panelPrincipal.add(lblProblema);
        panelPrincipal.add(Box.createVerticalStrut(12));
        panelPrincipal.add(lblEstado);
        panelPrincipal.add(comboEstado);
        panelPrincipal.add(Box.createVerticalStrut(8));
        panelPrincipal.add(lblPresupuesto);
        panelPrincipal.add(txtPresupuesto);
        panelPrincipal.add(Box.createVerticalStrut(8));
        panelPrincipal.add(chkMarcarEgreso);
        panelPrincipal.add(Box.createVerticalStrut(16));
        panelPrincipal.add(btnGuardar);
        panelPrincipal.add(Box.createVerticalStrut(8));
        panelPrincipal.add(btnGenerarPDF);
        panelPrincipal.add(Box.createVerticalStrut(8));
        panelPrincipal.add(btnDarDeBaja);
        panelPrincipal.add(Box.createVerticalGlue());

        add(panelPrincipal, BorderLayout.CENTER);
        EstiloSwing.aplicarTemaVentana(this);

        btnGuardar.addActionListener(e -> guardarCambios());
        btnGenerarPDF.addActionListener(e -> generarPdf());
        btnDarDeBaja.addActionListener(e -> darDeBaja());
    }

    private void guardarCambios() {
        String presupuestoTexto = txtPresupuesto.getText().trim();
        double presupuesto;
        try {
            presupuesto = Double.parseDouble(presupuestoTexto);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Ingrese un valor numérico válido para el presupuesto.", "Presupuesto inválido", JOptionPane.ERROR_MESSAGE);
            return;
        }
        orden.setEstado((String) comboEstado.getSelectedItem());
        orden.setPresupuesto(presupuesto);
        orden.setFechaEgreso(chkMarcarEgreso.isSelected() ? LocalDate.now() : null);
        boolean ok = SistemaSoporte.actualizarOrden(orden);
        if (ok) {
            JOptionPane.showMessageDialog(this, "Orden actualizada correctamente.", "Cambios guardados", JOptionPane.INFORMATION_MESSAGE);
            if (alActualizarResumen != null) alActualizarResumen.run();
            if (alActualizarTabla != null) alActualizarTabla.run();
        } else {
            JOptionPane.showMessageDialog(this, "No se pudieron guardar los cambios de la orden.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void generarPdf() {
        File archivo = SistemaSoporte.generarPDF(orden);
        if (archivo == null) {
            JOptionPane.showMessageDialog(this, "No se pudo generar el PDF.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        boolean abierto = false;
        try {
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.OPEN)) {
                Desktop.getDesktop().open(archivo);
                abierto = true;
            }
        } catch (Exception ignored) {
            abierto = false;
        }
        String mensaje = "PDF generado en:\n" + archivo.getAbsolutePath();
        if (!abierto) {
            mensaje += "\n\n(Ábralo manualmente con su lector de PDF habitual).";
        }
        JOptionPane.showMessageDialog(this, mensaje, "Comprobante generado", JOptionPane.INFORMATION_MESSAGE);
    }

    private void darDeBaja() {
        int confirmacion = JOptionPane.showConfirmDialog(this, "¿Dar de baja esta orden? No se eliminará de la base de datos, solo dejará de aparecer en el listado activo.", "Confirmar baja lógica", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirmacion != JOptionPane.YES_OPTION) {
            return;
        }
        boolean ok = SistemaSoporte.cambiarActivoOrden(orden.getIdOrden(), false);
        if (ok) {
            JOptionPane.showMessageDialog(this, "Orden dada de baja.", "Baja realizada", JOptionPane.INFORMATION_MESSAGE);
            if (alActualizarResumen != null) alActualizarResumen.run();
            if (alActualizarTabla != null) alActualizarTabla.run();
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "No se pudo dar de baja la orden.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
