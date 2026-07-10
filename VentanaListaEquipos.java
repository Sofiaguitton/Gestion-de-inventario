import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.util.List;
import java.util.Map;

public class VentanaListaEquipos extends JFrame {
    private JTextField txtCriterio;
    private JTable tablaEquipos;
    private DefaultTableModel modeloTabla;
    private List<Equipo> equiposMostrados;

    public VentanaListaEquipos() {
        setTitle("Gestión de Equipos");
        setSize(760, 520);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel panelPrincipal = EstiloSwing.crearPanelPrincipal();
        panelPrincipal.setLayout(new BoxLayout(panelPrincipal, BoxLayout.Y_AXIS));

        JPanel encabezado = EstiloSwing.crearEncabezadoConLogo("Equipos registrados");

        JPanel panelBusqueda = new JPanel();
        panelBusqueda.setOpaque(false);
        panelBusqueda.setLayout(new FlowLayout(FlowLayout.LEFT, 8, 6));
        JLabel lblCriterio = EstiloSwing.crearEtiqueta("Buscar (marca, modelo, tipo, serie o cliente):");
        txtCriterio = EstiloSwing.crearCampoTexto(22);
        EstiloSwing.aplicarAccesibilidadBasica(txtCriterio, "Buscar equipo", "Filtre por marca, modelo, tipo, número de serie o cliente");
        EstiloSwing.enlazarEtiqueta(lblCriterio, txtCriterio, KeyEvent.VK_B);
        JButton btnBuscar = EstiloSwing.crearBoton("Buscar");
        EstiloSwing.configurarBotonAccesible(btnBuscar, "Buscar", KeyEvent.VK_B, "Filtra la lista de equipos");
        JButton btnMostrarTodos = EstiloSwing.crearBoton("Mostrar todos");
        EstiloSwing.configurarBotonAccesible(btnMostrarTodos, "Mostrar todos", KeyEvent.VK_M, "Quita el filtro y muestra todos los equipos");
        panelBusqueda.add(lblCriterio);
        panelBusqueda.add(txtCriterio);
        panelBusqueda.add(btnBuscar);
        panelBusqueda.add(btnMostrarTodos);

        modeloTabla = new DefaultTableModel(new Object[]{"Tipo", "Marca", "Modelo", "Serie", "Cliente", "Activo", "Orden", "Estado orden", "Presupuesto"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tablaEquipos = new JTable(modeloTabla);
        tablaEquipos.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tablaEquipos.setRowHeight(24);
        tablaEquipos.getAccessibleContext().setAccessibleName("Tabla de equipos");
        JScrollPane scroll = new JScrollPane(tablaEquipos);
        scroll.setPreferredSize(new Dimension(700, 300));

        JPanel panelAcciones = new JPanel();
        panelAcciones.setOpaque(false);
        panelAcciones.setLayout(new FlowLayout(FlowLayout.LEFT, 8, 6));
        JButton btnEditar = EstiloSwing.crearBoton("Editar equipo seleccionado");
        EstiloSwing.configurarBotonAccesible(btnEditar, "Editar equipo seleccionado", KeyEvent.VK_E, "Abre el formulario para modificar el equipo seleccionado");
        JButton btnCambiarActivo = EstiloSwing.crearBoton("Dar de baja / Reactivar");
        EstiloSwing.configurarBotonAccesible(btnCambiarActivo, "Dar de baja o reactivar", KeyEvent.VK_D, "Alterna el estado activo del equipo, sin borrar sus datos");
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
                poblarTabla(SistemaSoporte.buscarEquipos(criterio));
            }
        });
        btnMostrarTodos.addActionListener(e -> {
            txtCriterio.setText("");
            cargarTodos();
        });
        btnEditar.addActionListener(e -> {
            Equipo seleccionado = obtenerSeleccionado();
            if (seleccionado == null) {
                JOptionPane.showMessageDialog(this, "Seleccione un equipo primero.", "Ningún equipo seleccionado", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (seleccionado.getCliente() == null) {
                JOptionPane.showMessageDialog(this, "Este equipo no tiene un cliente asociado válido.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            VentanaEquipo ventana = new VentanaEquipo(seleccionado, this::cargarTodos);
            ventana.setVisible(true);
        });
        btnCambiarActivo.addActionListener(e -> {
            Equipo seleccionado = obtenerSeleccionado();
            if (seleccionado == null) {
                JOptionPane.showMessageDialog(this, "Seleccione un equipo primero.", "Ningún equipo seleccionado", JOptionPane.WARNING_MESSAGE);
                return;
            }
            boolean nuevoEstado = !seleccionado.isActivo();
            boolean ok = SistemaSoporte.cambiarActivoEquipo(seleccionado.getIdEquipo(), nuevoEstado);
            if (ok) {
                JOptionPane.showMessageDialog(this, nuevoEstado ? "Equipo reactivado." : "Equipo dado de baja (baja lógica, sus datos no se eliminan).", "Estado actualizado", JOptionPane.INFORMATION_MESSAGE);
                cargarTodos();
            } else {
                JOptionPane.showMessageDialog(this, "No se pudo cambiar el estado del equipo.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
    }

    private Equipo obtenerSeleccionado() {
        int fila = tablaEquipos.getSelectedRow();
        if (fila < 0 || fila >= equiposMostrados.size()) {
            return null;
        }
        return equiposMostrados.get(fila);
    }

    private void cargarTodos() {
        poblarTabla(SistemaSoporte.obtenerEquipos());
    }

    private void poblarTabla(List<Equipo> equipos) {
        equiposMostrados = equipos;
        modeloTabla.setRowCount(0);
        List<Integer> ids = new java.util.ArrayList<>();
        for (Equipo eq : equipos) {
            ids.add(eq.getIdEquipo());
        }
        Map<Integer, OrdenTrabajo> ultimasOrdenes = SistemaSoporte.obtenerUltimaOrdenPorEquipoIds(ids);
        for (Equipo eq : equipos) {
            String clienteTexto = eq.getCliente() != null ? eq.getCliente().getNombreCompleto() : "Sin cliente";
            OrdenTrabajo orden = ultimasOrdenes.get(eq.getIdEquipo());
            String ordenNumero = orden != null ? String.valueOf(orden.getIdOrden()) : "-";
            String ordenEstado = orden != null ? orden.getEstado() : "-";
            String ordenPresupuesto = orden != null ? "$" + String.format("%.2f", orden.getPresupuesto()) : "-";
            modeloTabla.addRow(new Object[]{eq.getTipo(), eq.getMarca(), eq.getModelo(), eq.getNumeroSerie(), clienteTexto, eq.isActivo() ? "Sí" : "No", ordenNumero, ordenEstado, ordenPresupuesto});
        }
    }
}
