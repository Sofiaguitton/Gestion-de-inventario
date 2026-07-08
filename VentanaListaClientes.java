import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.util.List;

public class VentanaListaClientes extends JFrame {
    private JTextField txtCriterio;
    private JTable tablaClientes;
    private DefaultTableModel modeloTabla;
    private List<Cliente> clientesMostrados;

    public VentanaListaClientes() {
        setTitle("Gestión de Clientes");
        setSize(700, 520);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel panelPrincipal = EstiloSwing.crearPanelPrincipal();
        panelPrincipal.setLayout(new BoxLayout(panelPrincipal, BoxLayout.Y_AXIS));

        JPanel encabezado = EstiloSwing.crearEncabezadoConLogo("Clientes registrados");

        JPanel panelBusqueda = new JPanel();
        panelBusqueda.setOpaque(false);
        panelBusqueda.setLayout(new FlowLayout(FlowLayout.LEFT, 8, 6));
        JLabel lblCriterio = EstiloSwing.crearEtiqueta("Buscar:");
        txtCriterio = EstiloSwing.crearCampoTexto(20);
        EstiloSwing.aplicarAccesibilidadBasica(txtCriterio, "Buscar cliente", "Filtre por nombre, apellido, mail o celular");
        EstiloSwing.enlazarEtiqueta(lblCriterio, txtCriterio, KeyEvent.VK_B);
        JButton btnBuscar = EstiloSwing.crearBoton("Buscar");
        EstiloSwing.configurarBotonAccesible(btnBuscar, "Buscar", KeyEvent.VK_B, "Filtra la lista de clientes");
        JButton btnMostrarTodos = EstiloSwing.crearBoton("Mostrar todos");
        EstiloSwing.configurarBotonAccesible(btnMostrarTodos, "Mostrar todos", KeyEvent.VK_M, "Quita el filtro y muestra todos los clientes");
        JButton btnNuevo = EstiloSwing.crearBoton("Nuevo cliente");
        EstiloSwing.configurarBotonAccesible(btnNuevo, "Nuevo cliente", KeyEvent.VK_N, "Abre el formulario para registrar un cliente nuevo");
        panelBusqueda.add(lblCriterio);
        panelBusqueda.add(txtCriterio);
        panelBusqueda.add(btnBuscar);
        panelBusqueda.add(btnMostrarTodos);
        panelBusqueda.add(btnNuevo);

        modeloTabla = new DefaultTableModel(new Object[]{"Nombre", "Apellido", "Mail", "Celular", "Activo"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tablaClientes = new JTable(modeloTabla);
        tablaClientes.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tablaClientes.setRowHeight(24);
        tablaClientes.getAccessibleContext().setAccessibleName("Tabla de clientes");
        JScrollPane scroll = new JScrollPane(tablaClientes);
        scroll.setPreferredSize(new Dimension(640, 300));

        JPanel panelAcciones = new JPanel();
        panelAcciones.setOpaque(false);
        panelAcciones.setLayout(new FlowLayout(FlowLayout.LEFT, 8, 6));
        JButton btnEditar = EstiloSwing.crearBoton("Editar cliente seleccionado");
        EstiloSwing.configurarBotonAccesible(btnEditar, "Editar cliente seleccionado", KeyEvent.VK_E, "Abre el formulario para modificar el cliente seleccionado");
        JButton btnCambiarActivo = EstiloSwing.crearBoton("Dar de baja / Reactivar");
        EstiloSwing.configurarBotonAccesible(btnCambiarActivo, "Dar de baja o reactivar", KeyEvent.VK_D, "Alterna el estado activo del cliente, sin borrar sus datos");
        panelAcciones.add(btnEditar);
        panelAcciones.add(btnCambiarActivo);

        panelPrincipal.add(encabezado);
        panelPrincipal.add(Box.createVerticalStrut(8));
        panelPrincipal.add(panelBusqueda);
        panelPrincipal.add(Box.createVerticalStrut(8));
        panelPrincipal.add(scroll);
        panelPrincipal.add(Box.createVerticalStrut(8));
        panelPrincipal.add(panelAcciones);
        panelPrincipal.add(Box.createVerticalGlue());

        add(panelPrincipal, BorderLayout.CENTER);
        EstiloSwing.aplicarTemaVentana(this);
        cargarTodos();
        txtCriterio.requestFocusInWindow();
        txtCriterio.addActionListener(e -> btnBuscar.doClick());

        btnBuscar.addActionListener(e -> {
            String criterio = txtCriterio.getText().trim();
            if (criterio.isEmpty()) {
                cargarTodos();
            } else {
                poblarTabla(SistemaSoporte.buscarClientes(criterio));
            }
        });
        btnMostrarTodos.addActionListener(e -> {
            txtCriterio.setText("");
            cargarTodos();
        });
        btnNuevo.addActionListener(e -> {
            VentanaCliente ventana = new VentanaCliente(null, this::cargarTodos);
            ventana.setVisible(true);
        });
        btnEditar.addActionListener(e -> {
            Cliente seleccionado = obtenerSeleccionado();
            if (seleccionado == null) {
                JOptionPane.showMessageDialog(this, "Seleccione un cliente primero.", "Ningún cliente seleccionado", JOptionPane.WARNING_MESSAGE);
                return;
            }
            VentanaCliente ventana = new VentanaCliente(seleccionado, this::cargarTodos);
            ventana.setVisible(true);
        });
        btnCambiarActivo.addActionListener(e -> {
            Cliente seleccionado = obtenerSeleccionado();
            if (seleccionado == null) {
                JOptionPane.showMessageDialog(this, "Seleccione un cliente primero.", "Ningún cliente seleccionado", JOptionPane.WARNING_MESSAGE);
                return;
            }
            boolean nuevoEstado = !seleccionado.isActivo();
            boolean ok = SistemaSoporte.cambiarActivoCliente(seleccionado.getIdCliente(), nuevoEstado);
            if (ok) {
                JOptionPane.showMessageDialog(this, nuevoEstado ? "Cliente reactivado." : "Cliente dado de baja (baja lógica, sus datos no se eliminan).", "Estado actualizado", JOptionPane.INFORMATION_MESSAGE);
                cargarTodos();
            } else {
                JOptionPane.showMessageDialog(this, "No se pudo cambiar el estado del cliente.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
    }

    private Cliente obtenerSeleccionado() {
        int fila = tablaClientes.getSelectedRow();
        if (fila < 0 || fila >= clientesMostrados.size()) {
            return null;
        }
        return clientesMostrados.get(fila);
    }

    private void cargarTodos() {
        poblarTabla(SistemaSoporte.obtenerClientes());
    }

    private void poblarTabla(List<Cliente> clientes) {
        clientesMostrados = clientes;
        modeloTabla.setRowCount(0);
        for (Cliente c : clientes) {
            modeloTabla.addRow(new Object[]{c.getNombre(), c.getApellido(), c.getMail(), c.getCelular(), c.isActivo() ? "Sí" : "No"});
        }
    }
}
