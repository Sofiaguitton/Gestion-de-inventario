import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;

public class VentanaCliente extends JFrame {
private JLabel lblTitulo;
private JLabel lblNombre;
private JTextField txtNombre;
private JLabel lblApellido;
private JTextField txtApellido;
private JLabel lblMail;
private JTextField txtMail;
private JLabel lblCelular;
private JTextField txtCelular;
private JButton btnGuardar;
private Cliente clienteExistente;
private Runnable alGuardar;

public VentanaCliente() {
    this(null, null);
}

public VentanaCliente(Cliente clienteAEditar, Runnable alGuardar) {
this.clienteExistente = clienteAEditar;
this.alGuardar = alGuardar;
boolean esEdicion = clienteExistente != null;
setTitle(esEdicion ? "Editar Cliente" : "Registrar Nuevo Cliente");
setSize(360, 440);
setLocationRelativeTo(null);
setLayout(new BorderLayout());
setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

JPanel panelPrincipal = EstiloSwing.crearPanelPrincipal();
panelPrincipal.setLayout(new BoxLayout(panelPrincipal, BoxLayout.Y_AXIS));

JPanel panelEncabezado = EstiloSwing.crearEncabezadoConLogo(esEdicion ? "Editar cliente" : "Registrar cliente");
lblNombre = EstiloSwing.crearEtiqueta("Nombre:");
txtNombre = EstiloSwing.crearCampoTexto();
EstiloSwing.aplicarAccesibilidadBasica(txtNombre, "Nombre", "Ingrese el nombre del cliente");
EstiloSwing.enlazarEtiqueta(lblNombre, txtNombre, KeyEvent.VK_N);
lblApellido = EstiloSwing.crearEtiqueta("Apellido:");
txtApellido = EstiloSwing.crearCampoTexto();
EstiloSwing.aplicarAccesibilidadBasica(txtApellido, "Apellido", "Ingrese el apellido del cliente");
EstiloSwing.enlazarEtiqueta(lblApellido, txtApellido, KeyEvent.VK_A);
lblMail = EstiloSwing.crearEtiqueta("Correo electrónico:");
txtMail = EstiloSwing.crearCampoTexto();
EstiloSwing.aplicarAccesibilidadBasica(txtMail, "Correo electrónico", "Ingrese el correo electrónico del cliente");
EstiloSwing.enlazarEtiqueta(lblMail, txtMail, KeyEvent.VK_M);
lblCelular = EstiloSwing.crearEtiqueta("Teléfono celular:");
txtCelular = EstiloSwing.crearCampoTexto();
EstiloSwing.aplicarAccesibilidadBasica(txtCelular, "Teléfono celular", "Ingrese el teléfono celular del cliente");
EstiloSwing.enlazarEtiqueta(lblCelular, txtCelular, KeyEvent.VK_T);
btnGuardar = EstiloSwing.crearBoton(esEdicion ? "Guardar cambios" : "Guardar cliente");
EstiloSwing.configurarBotonAccesible(btnGuardar, esEdicion ? "Guardar cambios" : "Guardar cliente", KeyEvent.VK_G, "Guarda los datos del cliente");

if (esEdicion) {
    txtNombre.setText(clienteExistente.getNombre());
    txtApellido.setText(clienteExistente.getApellido());
    txtMail.setText(clienteExistente.getMail());
    txtCelular.setText(clienteExistente.getCelular());
}

panelPrincipal.add(panelEncabezado);
panelPrincipal.add(Box.createVerticalStrut(8));
panelPrincipal.add(lblNombre);
panelPrincipal.add(txtNombre);
panelPrincipal.add(Box.createVerticalStrut(8));
panelPrincipal.add(lblApellido);
panelPrincipal.add(txtApellido);
panelPrincipal.add(Box.createVerticalStrut(8));
panelPrincipal.add(lblMail);
panelPrincipal.add(txtMail);
panelPrincipal.add(Box.createVerticalStrut(8));
panelPrincipal.add(lblCelular);
panelPrincipal.add(txtCelular);
panelPrincipal.add(Box.createVerticalStrut(14));
panelPrincipal.add(btnGuardar);
panelPrincipal.add(Box.createVerticalGlue());

add(panelPrincipal, BorderLayout.CENTER);
EstiloSwing.aplicarTemaVentana(this);
txtNombre.requestFocusInWindow();
txtCelular.addActionListener(e -> btnGuardar.doClick());

btnGuardar.addActionListener(new ActionListener() {
@Override
public void actionPerformed(ActionEvent e) {
    String nombreIngresado = txtNombre.getText().trim();
    String apellidoIngresado = txtApellido.getText().trim();
    String mailIngresado = txtMail.getText().trim();
    String celularIngresado = txtCelular.getText().trim();
    if (nombreIngresado.isEmpty() || apellidoIngresado.isEmpty() || mailIngresado.isEmpty() || celularIngresado.isEmpty()) {
        JOptionPane.showMessageDialog(VentanaCliente.this, "Complete todos los campos del cliente.", "Datos incompletos", JOptionPane.WARNING_MESSAGE);
        return;
    }
    if (clienteExistente == null) {
        Cliente nuevoCliente = new Cliente(mailIngresado, nombreIngresado, apellidoIngresado, celularIngresado);
        boolean registrado = SistemaSoporte.registrarCliente(nuevoCliente);
        if (!registrado) {
            JOptionPane.showMessageDialog(VentanaCliente.this, "Ya existe un cliente con ese correo electrónico, o no se pudo guardar. Verifique los datos e intente de nuevo.", "No se pudo registrar", JOptionPane.ERROR_MESSAGE);
            return;
        }
        JOptionPane.showMessageDialog(VentanaCliente.this, "Cliente registrado correctamente.", "Registro exitoso", JOptionPane.INFORMATION_MESSAGE);
        txtNombre.setText("");
        txtApellido.setText("");
        txtMail.setText("");
        txtCelular.setText("");
    } else {
        clienteExistente.setNombre(nombreIngresado);
        clienteExistente.setApellido(apellidoIngresado);
        clienteExistente.setMail(mailIngresado);
        clienteExistente.setCelular(celularIngresado);
        boolean actualizado = SistemaSoporte.actualizarCliente(clienteExistente);
        if (!actualizado) {
            JOptionPane.showMessageDialog(VentanaCliente.this, "No se pudieron guardar los cambios del cliente.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        JOptionPane.showMessageDialog(VentanaCliente.this, "Cliente actualizado correctamente.", "Cambios guardados", JOptionPane.INFORMATION_MESSAGE);
        if (alGuardar != null) {
            alGuardar.run();
        }
        dispose();
    }
}
});
}
}
