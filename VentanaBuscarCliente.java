import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;

public class VentanaBuscarCliente extends JFrame {
private JLabel lblBuscar;
private JTextField txtCriterio;
private JButton btnBuscar;
private java.awt.List lstResultados;
private JButton btnSeleccionar;
private java.util.List<Cliente> resultados;
private String modo;

public VentanaBuscarCliente() {
    this("equipo");
}

public VentanaBuscarCliente(String modo) {
    this.modo = modo;
    resultados = new java.util.ArrayList<>();
setTitle("Buscar Cliente para Ingreso");
setSize(380, 520);
setLayout(new BorderLayout());
setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

JPanel panelPrincipal = EstiloSwing.crearPanelPrincipal();
panelPrincipal.setLayout(new BoxLayout(panelPrincipal, BoxLayout.Y_AXIS));

lblBuscar = EstiloSwing.crearTitulo("Buscar cliente");
txtCriterio = EstiloSwing.crearCampoTexto();
EstiloSwing.aplicarAccesibilidadBasica(txtCriterio, "Buscar cliente", "Ingrese un apellido, correo o teléfono para encontrar clientes");
EstiloSwing.enlazarEtiqueta(lblBuscar, txtCriterio, KeyEvent.VK_B);
btnBuscar = EstiloSwing.crearBoton("Buscar");
EstiloSwing.configurarBotonAccesible(btnBuscar, "Buscar", KeyEvent.VK_B, "Busca clientes según el criterio ingresado");
lstResultados = new java.awt.List(10, false);
lstResultados.setFont(new Font("Segoe UI", Font.PLAIN, 13));
btnSeleccionar = EstiloSwing.crearBoton("Continuar con este cliente");
EstiloSwing.configurarBotonAccesible(btnSeleccionar, "Continuar con este cliente", KeyEvent.VK_C, "Continúa con el cliente seleccionado");

panelPrincipal.add(lblBuscar);
panelPrincipal.add(Box.createVerticalStrut(8));
panelPrincipal.add(txtCriterio);
panelPrincipal.add(Box.createVerticalStrut(8));
panelPrincipal.add(btnBuscar);
panelPrincipal.add(Box.createVerticalStrut(10));
panelPrincipal.add(lstResultados);
panelPrincipal.add(Box.createVerticalStrut(10));
panelPrincipal.add(btnSeleccionar);
panelPrincipal.add(Box.createVerticalGlue());

add(panelPrincipal, BorderLayout.CENTER);
EstiloSwing.aplicarTemaVentana(this);
txtCriterio.requestFocusInWindow();
txtCriterio.addActionListener(e -> btnBuscar.doClick());

btnBuscar.addActionListener(new ActionListener() {
@Override
public void actionPerformed(ActionEvent e) {
    String criterio = txtCriterio.getText().trim();
    resultados.clear();
    lstResultados.removeAll();
    if (criterio.isEmpty()) {
        JOptionPane.showMessageDialog(VentanaBuscarCliente.this, "Ingrese un apellido, mail o celular para buscar.", "Busqueda vacía", JOptionPane.WARNING_MESSAGE);
        return;
    }
    resultados.addAll(SistemaSoporte.buscarClientes(criterio));
    for (Cliente c : resultados) {
        lstResultados.add(c.getNombreCompleto() + " - " + c.getMail() + " - Cel: " + c.getCelular());
    }
    if (resultados.isEmpty()) {
        lstResultados.add("No se encontraron clientes.");
    }
}
});
btnSeleccionar.addActionListener(new ActionListener() {
@Override
public void actionPerformed(ActionEvent e) {
    int indice = lstResultados.getSelectedIndex();
    if (indice != -1 && indice < resultados.size()) {
        Cliente clienteSeleccionado = resultados.get(indice);
        System.out.println("Se selecciono el cliente: " + clienteSeleccionado.getNombreCompleto());
        if ("orden".equalsIgnoreCase(modo)) {
            VentanaEquipo vEquipo = new VentanaEquipo(clienteSeleccionado, true);
            vEquipo.setVisible(true);
        } else {
            VentanaEquipo vEquipo = new VentanaEquipo(clienteSeleccionado);
            vEquipo.setVisible(true);
        }
        dispose();
    } else {
        JOptionPane.showMessageDialog(VentanaBuscarCliente.this, "Seleccione un cliente valido primero.", "Cliente no seleccionado", JOptionPane.WARNING_MESSAGE);
    }
}
});
}
}