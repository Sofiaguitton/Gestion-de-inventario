import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;

public class VentanaEquipo extends JFrame {
private JLabel lblDueno;
private JLabel lblTipo;
private JTextField txtTipo;
private JLabel lblMarca;
private JTextField txtMarca;
private JLabel lblModelo;
private JTextField txtModelo;
private JLabel lblSerie;
private JTextField txtSerie;
private JButton btnRegistrar;
private Cliente clienteSeleccionado;
private boolean abrirOrdenDespues;
private Equipo equipoExistente;
private Runnable alGuardar;

public VentanaEquipo(Cliente clienteAsignado) {
    this(clienteAsignado, false);
}

public VentanaEquipo(Cliente clienteAsignado, boolean abrirOrdenDespues) {
    this(clienteAsignado, abrirOrdenDespues, null, null);
}

public VentanaEquipo(Equipo equipoAEditar, Runnable alGuardar) {
    this(equipoAEditar.getCliente(), false, equipoAEditar, alGuardar);
}

private VentanaEquipo(Cliente clienteAsignado, boolean abrirOrdenDespues, Equipo equipoExistente, Runnable alGuardar) {
this.clienteSeleccionado = clienteAsignado;
this.abrirOrdenDespues = abrirOrdenDespues;
this.equipoExistente = equipoExistente;
this.alGuardar = alGuardar;
boolean esEdicion = equipoExistente != null;
setTitle((esEdicion ? "Editar Equipo de " : "Registrar Equipo de ") + clienteSeleccionado.getNombreCompleto());
setSize(360, 470);
setLocationRelativeTo(null);
setLayout(new BorderLayout());
setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

JPanel panelPrincipal = EstiloSwing.crearPanelPrincipal();
panelPrincipal.setLayout(new BoxLayout(panelPrincipal, BoxLayout.Y_AXIS));

JPanel panelEncabezado = EstiloSwing.crearEncabezadoConLogo(esEdicion ? "Editar equipo" : "Registrar equipo");
lblTipo = EstiloSwing.crearEtiqueta("Tipo de equipo (ej. Notebook, CPU):");
txtTipo = EstiloSwing.crearCampoTexto();
EstiloSwing.aplicarAccesibilidadBasica(txtTipo, "Tipo de equipo", "Ingrese el tipo de equipo");
EstiloSwing.enlazarEtiqueta(lblTipo, txtTipo, KeyEvent.VK_T);
lblMarca = EstiloSwing.crearEtiqueta("Marca:");
txtMarca = EstiloSwing.crearCampoTexto();
EstiloSwing.aplicarAccesibilidadBasica(txtMarca, "Marca", "Ingrese la marca del equipo");
EstiloSwing.enlazarEtiqueta(lblMarca, txtMarca, KeyEvent.VK_M);
lblModelo = EstiloSwing.crearEtiqueta("Modelo:");
txtModelo = EstiloSwing.crearCampoTexto();
EstiloSwing.aplicarAccesibilidadBasica(txtModelo, "Modelo", "Ingrese el modelo del equipo");
EstiloSwing.enlazarEtiqueta(lblModelo, txtModelo, KeyEvent.VK_O);
lblSerie = EstiloSwing.crearEtiqueta("Número de serie:");
txtSerie = EstiloSwing.crearCampoTexto();
EstiloSwing.aplicarAccesibilidadBasica(txtSerie, "Número de serie", "Ingrese el número de serie del equipo");
EstiloSwing.enlazarEtiqueta(lblSerie, txtSerie, KeyEvent.VK_S);
btnRegistrar = EstiloSwing.crearBoton(esEdicion ? "Guardar cambios" : "Registrar equipo");
EstiloSwing.configurarBotonAccesible(btnRegistrar, esEdicion ? "Guardar cambios" : "Registrar equipo", KeyEvent.VK_R, "Guarda los datos del equipo para el cliente seleccionado");

if (esEdicion) {
    txtTipo.setText(equipoExistente.getTipo());
    txtMarca.setText(equipoExistente.getMarca());
    txtModelo.setText(equipoExistente.getModelo());
    txtSerie.setText(equipoExistente.getNumeroSerie());
}

panelPrincipal.add(panelEncabezado);
panelPrincipal.add(Box.createVerticalStrut(8));
panelPrincipal.add(lblTipo);
panelPrincipal.add(txtTipo);
panelPrincipal.add(Box.createVerticalStrut(8));
panelPrincipal.add(lblMarca);
panelPrincipal.add(txtMarca);
panelPrincipal.add(Box.createVerticalStrut(8));
panelPrincipal.add(lblModelo);
panelPrincipal.add(txtModelo);
panelPrincipal.add(Box.createVerticalStrut(8));
panelPrincipal.add(lblSerie);
panelPrincipal.add(txtSerie);
panelPrincipal.add(Box.createVerticalStrut(14));
panelPrincipal.add(btnRegistrar);
panelPrincipal.add(Box.createVerticalGlue());

add(panelPrincipal, BorderLayout.CENTER);
EstiloSwing.aplicarTemaVentana(this);
txtTipo.requestFocusInWindow();
txtSerie.addActionListener(e -> btnRegistrar.doClick());

btnRegistrar.addActionListener(new ActionListener() {
@Override
public void actionPerformed(ActionEvent e) {
    String tipoIngresado = txtTipo.getText().trim();
    String marcaIngresada = txtMarca.getText().trim();
    String modeloIngresado = txtModelo.getText().trim();
    String serieIngresada = txtSerie.getText().trim();
    if (tipoIngresado.isEmpty() || marcaIngresada.isEmpty() || modeloIngresado.isEmpty() || serieIngresada.isEmpty()) {
        JOptionPane.showMessageDialog(VentanaEquipo.this, "Complete todos los datos del equipo.", "Datos incompletos", JOptionPane.WARNING_MESSAGE);
        return;
    }
    if (VentanaEquipo.this.equipoExistente == null) {
        Equipo nuevoEquipo = new Equipo(marcaIngresada, modeloIngresado, tipoIngresado, serieIngresada, clienteSeleccionado);
        boolean registrado = SistemaSoporte.registrarEquipo(nuevoEquipo);
        if (!registrado) {
            JOptionPane.showMessageDialog(VentanaEquipo.this, "Ya existe un equipo con ese número de serie, o no se pudo guardar. Verifique los datos e intente de nuevo.", "No se pudo registrar", JOptionPane.ERROR_MESSAGE);
            return;
        }
        JOptionPane.showMessageDialog(VentanaEquipo.this, "Equipo registrado para " + clienteSeleccionado.getNombreCompleto(), "Registro exitoso", JOptionPane.INFORMATION_MESSAGE);
        if (abrirOrdenDespues) {
            VentanaOrdenTrabajo ventanaOrden = new VentanaOrdenTrabajo(nuevoEquipo);
            ventanaOrden.setVisible(true);
        }
        dispose();
    } else {
        VentanaEquipo.this.equipoExistente.setTipo(tipoIngresado);
        VentanaEquipo.this.equipoExistente.setMarca(marcaIngresada);
        VentanaEquipo.this.equipoExistente.setModelo(modeloIngresado);
        VentanaEquipo.this.equipoExistente.setNumeroSerie(serieIngresada);
        boolean actualizado = SistemaSoporte.actualizarEquipo(VentanaEquipo.this.equipoExistente);
        if (!actualizado) {
            JOptionPane.showMessageDialog(VentanaEquipo.this, "No se pudieron guardar los cambios del equipo.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        JOptionPane.showMessageDialog(VentanaEquipo.this, "Equipo actualizado correctamente.", "Cambios guardados", JOptionPane.INFORMATION_MESSAGE);
        if (VentanaEquipo.this.alGuardar != null) {
            VentanaEquipo.this.alGuardar.run();
        }
        dispose();
    }
}
});
}
}
