import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;

public class VentanaOrdenTrabajo extends JFrame {
private JLabel lblEquipoAsociado;
private JLabel lblProblema;
private JTextArea txtProblemaReportado;
private JLabel lblPresupuesto;
private JTextField txtPresupuesto;
private JButton btnRegistrarOrden;
private Equipo equipoSeleccionado;

public VentanaOrdenTrabajo(Equipo equipoAsignado) {
this.equipoSeleccionado = equipoAsignado;
setTitle("Nueva Orden de Trabajo");
setSize(380, 520);
setLayout(new BorderLayout());
setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

JPanel panelPrincipal = EstiloSwing.crearPanelPrincipal();
panelPrincipal.setLayout(new BoxLayout(panelPrincipal, BoxLayout.Y_AXIS));

lblEquipoAsociado = EstiloSwing.crearTitulo("Equipo: " + equipoSeleccionado.getTipo() + " " + equipoSeleccionado.getMarca() + " - Serie: " + equipoSeleccionado.getNumeroSerie());
lblProblema = EstiloSwing.crearEtiqueta("Descripción del problema o falla:");
txtProblemaReportado = EstiloSwing.crearAreaTexto(6, 20);
EstiloSwing.aplicarAccesibilidadBasica(txtProblemaReportado, "Descripción del problema", "Describa el problema o falla detectada");
EstiloSwing.enlazarEtiqueta(lblProblema, txtProblemaReportado, KeyEvent.VK_D);
lblPresupuesto = EstiloSwing.crearEtiqueta("Presupuesto estimado (0.0 si es a revisar):");
txtPresupuesto = EstiloSwing.crearCampoTexto();
EstiloSwing.aplicarAccesibilidadBasica(txtPresupuesto, "Presupuesto", "Ingrese el presupuesto estimado para la reparación");
EstiloSwing.enlazarEtiqueta(lblPresupuesto, txtPresupuesto, KeyEvent.VK_P);
btnRegistrarOrden = EstiloSwing.crearBoton("Crear orden");
EstiloSwing.configurarBotonAccesible(btnRegistrarOrden, "Crear orden", KeyEvent.VK_O, "Registra la orden de trabajo para el equipo");

panelPrincipal.add(lblEquipoAsociado);
panelPrincipal.add(Box.createVerticalStrut(8));
panelPrincipal.add(lblProblema);
panelPrincipal.add(txtProblemaReportado);
panelPrincipal.add(Box.createVerticalStrut(8));
panelPrincipal.add(lblPresupuesto);
panelPrincipal.add(txtPresupuesto);
panelPrincipal.add(Box.createVerticalStrut(14));
panelPrincipal.add(btnRegistrarOrden);
panelPrincipal.add(Box.createVerticalGlue());

add(panelPrincipal, BorderLayout.CENTER);
EstiloSwing.aplicarTemaVentana(this);
txtProblemaReportado.requestFocusInWindow();
txtPresupuesto.addActionListener(e -> btnRegistrarOrden.doClick());

btnRegistrarOrden.addActionListener(new ActionListener() {
@Override
public void actionPerformed(ActionEvent e) {
String problema = txtProblemaReportado.getText().trim();
String presupuestoTexto = txtPresupuesto.getText().trim();
if (problema.isEmpty() || presupuestoTexto.isEmpty()) {
    JOptionPane.showMessageDialog(VentanaOrdenTrabajo.this, "Complete el problema reportado y el presupuesto.", "Datos incompletos", JOptionPane.WARNING_MESSAGE);
    return;
}
double presupuestoDouble;
try {
    presupuestoDouble = Double.parseDouble(presupuestoTexto);
} catch (NumberFormatException ex) {
    JOptionPane.showMessageDialog(VentanaOrdenTrabajo.this, "Ingrese un valor numérico válido para el presupuesto.", "Presupuesto inválido", JOptionPane.ERROR_MESSAGE);
    return;
}
OrdenTrabajo orden = new OrdenTrabajo(equipoSeleccionado, problema);
orden.setPresupuesto(presupuestoDouble);
orden.setEstado("Ingresado");
boolean guardada = SistemaSoporte.guardarOrdenTrabajo(orden);
if (!guardada) {
    JOptionPane.showMessageDialog(VentanaOrdenTrabajo.this, "No se pudo registrar la orden de trabajo. Verifique que el equipo esté registrado correctamente.", "Error al guardar", JOptionPane.ERROR_MESSAGE);
    return;
}
JOptionPane.showMessageDialog(VentanaOrdenTrabajo.this, "Orden de trabajo registrada correctamente.", "Registro exitoso", JOptionPane.INFORMATION_MESSAGE);
dispose();
}
});
}
}