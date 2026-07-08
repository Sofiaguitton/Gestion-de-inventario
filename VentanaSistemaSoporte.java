import javax.swing.*;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.Map;

public class VentanaSistemaSoporte extends JFrame {
private JLabel lblBienvenida;
private JLabel lblMenu;
private JPanel panelResumen;
private JLabel lblAlertas;
private JButton btnTema;
private JButton btnHistorial;
private JButton btnGestionUsuarios;
private JButton btnBuscarCliente;
private JButton btnRegistrarEquipo;
private JButton btnNuevaOrden;
private JButton btnNuevoCliente;
private JButton btnCerrarSesion;
private JTextField txtBuscarOrdenes;
private JComboBox<String> comboEstado;
private JTable tablaOrdenes;
private DefaultTableModel modeloTabla;
private List<OrdenTrabajo> ordenesMostradas = new java.util.ArrayList<>();
private Usuario usuarioActual;
private boolean esAdministrador;
private boolean temaOscuro = EstiloSwing.isTemaOscuro();

private JButton btnTarjetaClientes;
private JButton btnTarjetaEquipos;
private JButton btnTarjetaOrdenes;
private JButton btnTarjetaPendientes;

public VentanaSistemaSoporte(Usuario usuarioActual) {
this.usuarioActual = usuarioActual;
this.esAdministrador = usuarioActual != null && "Administrador".equalsIgnoreCase(usuarioActual.getRol());
setTitle("Panel Principal - Sistema de Gestion 2026");
setSize(950, 760);
setLayout(new BorderLayout());
setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
setLocationRelativeTo(null);

JPanel panelPrincipal = EstiloSwing.crearPanelPrincipal();
panelPrincipal.setLayout(new BoxLayout(panelPrincipal, BoxLayout.Y_AXIS));

JPanel panelEncabezado = EstiloSwing.crearEncabezadoConLogo("Panel principal");
String nombreMostrado = usuarioActual != null ? usuarioActual.getNombreUsuario() : "";
String rolMostrado = usuarioActual != null ? usuarioActual.getRol() : "";
lblBienvenida = EstiloSwing.crearTitulo("Bienvenido/a, " + nombreMostrado + " (" + rolMostrado + ")");
lblMenu = EstiloSwing.crearEtiqueta("Panel de control del taller");

JPanel panelCabecera = new JPanel();
panelCabecera.setLayout(new BoxLayout(panelCabecera, BoxLayout.X_AXIS));
panelCabecera.setOpaque(false);
btnTema = new JButton(temaOscuro ? "☀️ Modo claro" : "🌙 Modo oscuro");
btnTema.setFont(new Font("Segoe UI", Font.BOLD, 12));
btnTema.setFocusPainted(false);
btnTema.setBorder(BorderFactory.createEmptyBorder(7, 10, 7, 10));
btnTema.setCursor(new Cursor(Cursor.HAND_CURSOR));
btnTema.setAlignmentX(Component.LEFT_ALIGNMENT);
panelCabecera.add(lblBienvenida);
panelCabecera.add(Box.createHorizontalGlue());
panelCabecera.add(btnTema);
if (esAdministrador) {
    btnHistorial = EstiloSwing.crearBoton("Ver historial");
    btnGestionUsuarios = EstiloSwing.crearBoton("Gestión de usuarios");
    EstiloSwing.configurarBotonAccesible(btnGestionUsuarios, "Gestión de usuarios", KeyEvent.VK_G, "Administrar usuarios, roles y bajas (solo Administrador)");
    panelCabecera.add(Box.createHorizontalStrut(8));
    panelCabecera.add(btnHistorial);
    panelCabecera.add(Box.createHorizontalStrut(8));
    panelCabecera.add(btnGestionUsuarios);
}

panelResumen = crearPanelResumen();
lblAlertas = EstiloSwing.crearEtiqueta("Resumen operativo del taller");

JPanel panelAcciones = new JPanel();
panelAcciones.setOpaque(false);
panelAcciones.setLayout(new FlowLayout(FlowLayout.LEFT, 8, 0));
btnBuscarCliente = EstiloSwing.crearBoton("Buscar cliente");
EstiloSwing.configurarBotonAccesible(btnBuscarCliente, "Buscar cliente", KeyEvent.VK_B, "Abre la búsqueda de clientes");
btnRegistrarEquipo = EstiloSwing.crearBoton("Registrar equipo");
EstiloSwing.configurarBotonAccesible(btnRegistrarEquipo, "Registrar equipo", KeyEvent.VK_E, "Abre el flujo para registrar equipos");
btnNuevaOrden = EstiloSwing.crearBoton("Crear orden");
EstiloSwing.configurarBotonAccesible(btnNuevaOrden, "Crear orden", KeyEvent.VK_O, "Inicia la creación de una nueva orden");
btnNuevoCliente = EstiloSwing.crearBoton("Nuevo cliente");
EstiloSwing.configurarBotonAccesible(btnNuevoCliente, "Nuevo cliente", KeyEvent.VK_N, "Abre el formulario para crear un cliente");
panelAcciones.add(btnBuscarCliente);
panelAcciones.add(btnRegistrarEquipo);
panelAcciones.add(btnNuevaOrden);
panelAcciones.add(btnNuevoCliente);

JPanel panelBusqueda = new JPanel();
panelBusqueda.setOpaque(false);
panelBusqueda.setLayout(new FlowLayout(FlowLayout.LEFT, 8, 6));
JLabel lblBuscar = EstiloSwing.crearEtiqueta("Buscar órdenes:");
txtBuscarOrdenes = EstiloSwing.crearCampoTexto(24);
EstiloSwing.aplicarAccesibilidadBasica(txtBuscarOrdenes, "Buscar órdenes", "Filtre la tabla de órdenes por texto");
EstiloSwing.enlazarEtiqueta(lblBuscar, txtBuscarOrdenes, KeyEvent.VK_B);
comboEstado = new JComboBox<>(new String[]{"Todas", "Ingresado", "EnDiagnostico", "EnReparacion", "Entregado", "Presupuestado"});
comboEstado.setFont(new Font("Segoe UI", Font.PLAIN, 12));
comboEstado.getAccessibleContext().setAccessibleName("Estado");
comboEstado.getAccessibleContext().setAccessibleDescription("Filtra las órdenes por estado");
JButton btnFiltrar = EstiloSwing.crearBoton("Filtrar");
EstiloSwing.configurarBotonAccesible(btnFiltrar, "Filtrar", KeyEvent.VK_F, "Filtra la tabla según el criterio ingresado");
JButton btnActualizar = EstiloSwing.crearBoton("Actualizar");
EstiloSwing.configurarBotonAccesible(btnActualizar, "Actualizar", KeyEvent.VK_A, "Limpia el filtro y recarga la tabla");
panelBusqueda.add(lblBuscar);
panelBusqueda.add(txtBuscarOrdenes);
panelBusqueda.add(comboEstado);
panelBusqueda.add(btnFiltrar);
panelBusqueda.add(btnActualizar);

modeloTabla = new DefaultTableModel(new Object[]{"ID", "Estado", "Cliente", "Equipo", "Presupuesto"}, 0) {
    @Override
    public boolean isCellEditable(int row, int column) {
        return false;
    }
};
tablaOrdenes = new JTable(modeloTabla);
tablaOrdenes.setFont(new Font("Segoe UI", Font.PLAIN, 12));
tablaOrdenes.setRowHeight(24);
tablaOrdenes.setFillsViewportHeight(true);
tablaOrdenes.getAccessibleContext().setAccessibleName("Tabla de órdenes de trabajo");
tablaOrdenes.getAccessibleContext().setAccessibleDescription("Doble clic en una fila para editar el estado, el presupuesto o generar el PDF de la orden");
tablaOrdenes.addMouseListener(new MouseAdapter() {
    @Override
    public void mouseClicked(MouseEvent e) {
        if (e.getClickCount() == 2) {
            abrirEdicionOrdenSeleccionada();
        }
    }
});
JScrollPane scrollTabla = new JScrollPane(tablaOrdenes);
scrollTabla.setPreferredSize(new Dimension(860, 240));

JButton btnEditarOrden = EstiloSwing.crearBoton("Ver / editar orden seleccionada");
EstiloSwing.configurarBotonAccesible(btnEditarOrden, "Ver o editar orden seleccionada", KeyEvent.VK_V, "Abre la orden seleccionada para cambiar su estado, presupuesto o generar el PDF");

btnCerrarSesion = new JButton("Cerrar sesión");
btnCerrarSesion.setFont(new Font("Segoe UI", Font.BOLD, 13));
btnCerrarSesion.setBackground(new Color(92, 107, 115));
btnCerrarSesion.setForeground(Color.WHITE);
btnCerrarSesion.setFocusPainted(false);
btnCerrarSesion.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
btnCerrarSesion.setCursor(new Cursor(Cursor.HAND_CURSOR));
btnCerrarSesion.setAlignmentX(Component.LEFT_ALIGNMENT);

panelPrincipal.add(panelEncabezado);
panelPrincipal.add(Box.createVerticalStrut(8));
panelPrincipal.add(panelCabecera);
panelPrincipal.add(Box.createVerticalStrut(6));
panelPrincipal.add(lblMenu);
panelPrincipal.add(Box.createVerticalStrut(10));
panelPrincipal.add(panelResumen);
panelPrincipal.add(Box.createVerticalStrut(12));
panelPrincipal.add(lblAlertas);
panelPrincipal.add(Box.createVerticalStrut(10));
panelPrincipal.add(panelAcciones);
panelPrincipal.add(Box.createVerticalStrut(8));
panelPrincipal.add(panelBusqueda);
panelPrincipal.add(Box.createVerticalStrut(8));
panelPrincipal.add(scrollTabla);
panelPrincipal.add(Box.createVerticalStrut(8));
panelPrincipal.add(btnEditarOrden);
panelPrincipal.add(Box.createVerticalStrut(10));
panelPrincipal.add(btnCerrarSesion);
panelPrincipal.add(Box.createVerticalGlue());

add(panelPrincipal, BorderLayout.CENTER);
actualizarResumen();
actualizarTablaOrdenes();
EstiloSwing.aplicarTemaVentana(this);
txtBuscarOrdenes.requestFocusInWindow();
txtBuscarOrdenes.addActionListener(e -> btnFiltrar.doClick());

btnBuscarCliente.addActionListener(new ActionListener() {
@Override
public void actionPerformed(ActionEvent e) {
    System.out.println("[MENU]: Abriendo Ventana de Busqueda de Clientes...");
    VentanaBuscarCliente vBuscar = new VentanaBuscarCliente();
    vBuscar.setVisible(true);
}
});
btnRegistrarEquipo.addActionListener(new ActionListener() {
@Override
public void actionPerformed(ActionEvent e) {
    System.out.println("[MENU]: Abriendo Ventana de Registro de Equipo...");
    VentanaBuscarCliente vBuscar = new VentanaBuscarCliente("equipo");
    vBuscar.setVisible(true);
}
});
btnNuevaOrden.addActionListener(new ActionListener() {
@Override
public void actionPerformed(ActionEvent e) {
    VentanaBuscarCliente vBuscar = new VentanaBuscarCliente("orden");
    vBuscar.setVisible(true);
}
});
btnNuevoCliente.addActionListener(new ActionListener() {
@Override
public void actionPerformed(ActionEvent e) {
    VentanaCliente ventanaCliente = new VentanaCliente();
    ventanaCliente.setVisible(true);
}
});
btnTema.addActionListener(new ActionListener() {
@Override
public void actionPerformed(ActionEvent e) {
    temaOscuro = !temaOscuro;
    EstiloSwing.setTemaOscuro(temaOscuro);
    btnTema.setText(temaOscuro ? "☀️ Modo claro" : "🌙 Modo oscuro");
    actualizarResumen();
    actualizarTablaOrdenes();
    EstiloSwing.aplicarTemaVentana(VentanaSistemaSoporte.this);
}
});
if (esAdministrador) {
    btnHistorial.addActionListener(new ActionListener() {
        @Override
        public void actionPerformed(ActionEvent e) {
            StringBuilder contenido = new StringBuilder("Últimas órdenes registradas:\n\n");
            for (OrdenTrabajo orden : SistemaSoporte.obtenerOrdenesRecientes(5)) {
                if (orden.getEquipo() != null) {
                    contenido.append("• #").append(orden.getIdOrden()).append(" | ").append(orden.getEstado())
                            .append(" | ").append(orden.getEquipo().getMarca()).append(" / ").append(orden.getEquipo().getNumeroSerie())
                            .append("\n");
                }
            }
            JTextArea areaHistorial = new JTextArea(contenido.toString());
            areaHistorial.setEditable(false);
            areaHistorial.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            JScrollPane scroll = new JScrollPane(areaHistorial);
            scroll.setPreferredSize(new Dimension(360, 220));
            JOptionPane.showMessageDialog(VentanaSistemaSoporte.this, scroll, "Historial reciente (Administrador)", JOptionPane.INFORMATION_MESSAGE);
        }
    });
    btnGestionUsuarios.addActionListener(new ActionListener() {
        @Override
        public void actionPerformed(ActionEvent e) {
            VentanaGestionUsuarios ventana = new VentanaGestionUsuarios(usuarioActual);
            ventana.setVisible(true);
        }
    });
}
btnFiltrar.addActionListener(new ActionListener() {
@Override
public void actionPerformed(ActionEvent e) {
    actualizarTablaOrdenes();
}
});
btnActualizar.addActionListener(new ActionListener() {
@Override
public void actionPerformed(ActionEvent e) {
    txtBuscarOrdenes.setText("");
    comboEstado.setSelectedIndex(0);
    actualizarTablaOrdenes();
}
});
btnEditarOrden.addActionListener(e -> abrirEdicionOrdenSeleccionada());
btnCerrarSesion.addActionListener(new ActionListener() {
@Override
public void actionPerformed(ActionEvent e) {
System.out.println("[MENU]: Cerrando sesion de " + nombreMostrado);
VentanaUsuario login = new VentanaUsuario();
login.setVisible(true);
dispose();
}
});
}

private void abrirEdicionOrdenSeleccionada() {
    int fila = tablaOrdenes.getSelectedRow();
    if (fila < 0 || fila >= ordenesMostradas.size()) {
        JOptionPane.showMessageDialog(this, "Seleccione primero una orden de la tabla.", "Ninguna orden seleccionada", JOptionPane.WARNING_MESSAGE);
        return;
    }
    OrdenTrabajo orden = ordenesMostradas.get(fila);
    VentanaEditarOrden ventana = new VentanaEditarOrden(orden, this::actualizarResumen, this::actualizarTablaOrdenes);
    ventana.setVisible(true);
}

private JPanel crearPanelResumen() {
    JPanel panel = new JPanel(new GridLayout(2, 2, 10, 10));
    panel.setOpaque(false);
    panel.setAlignmentX(Component.LEFT_ALIGNMENT);
    btnTarjetaClientes = crearTarjetaBoton("Clientes", "Ver y gestionar clientes registrados");
    btnTarjetaEquipos = crearTarjetaBoton("Equipos", "Ver y gestionar equipos registrados");
    btnTarjetaOrdenes = crearTarjetaBoton("Órdenes", "Mostrar todas las órdenes de trabajo activas");
    btnTarjetaPendientes = crearTarjetaBoton("Pendientes", "Mostrar solo las órdenes pendientes de entrega");
    btnTarjetaClientes.addActionListener(e -> new VentanaListaClientes().setVisible(true));
    btnTarjetaEquipos.addActionListener(e -> new VentanaListaEquipos().setVisible(true));
    btnTarjetaOrdenes.addActionListener(e -> {
        txtBuscarOrdenes.setText("");
        comboEstado.setSelectedIndex(0);
        actualizarTablaOrdenes();
        tablaOrdenes.requestFocusInWindow();
    });
    btnTarjetaPendientes.addActionListener(e -> {
        txtBuscarOrdenes.setText("");
        comboEstado.setSelectedIndex(0);
        poblarTabla(SistemaSoporte.obtenerOrdenesPendientes());
        tablaOrdenes.requestFocusInWindow();
    });
    panel.add(btnTarjetaClientes);
    panel.add(btnTarjetaEquipos);
    panel.add(btnTarjetaOrdenes);
    panel.add(btnTarjetaPendientes);
    return panel;
}

private JButton crearTarjetaBoton(String titulo, String descripcionAccesible) {
    JButton boton = new JButton();
    boton.putClientProperty("tituloTarjeta", titulo);
    aplicarTextoTarjeta(boton, "0");
    boton.setBackground(EstiloSwing.getPanelColor());
    boton.setForeground(EstiloSwing.getTextoColor());
    boton.setBorder(new LineBorder(EstiloSwing.getBordeColor(), 1, true));
    boton.setFocusPainted(true);
    boton.setCursor(new Cursor(Cursor.HAND_CURSOR));
    boton.setPreferredSize(new Dimension(180, 90));
    boton.setHorizontalAlignment(SwingConstants.CENTER);
    boton.setContentAreaFilled(true);
    EstiloSwing.aplicarAccesibilidadBasica(boton, titulo, descripcionAccesible);
    return boton;
}

private void aplicarTextoTarjeta(JButton boton, String valor) {
    String titulo = (String) boton.getClientProperty("tituloTarjeta");
    boton.setText("<html><div style='text-align:center;'><span style='font-size:13px;font-weight:bold;'>"
            + titulo + "</span><br><span style='font-size:22px;font-weight:bold;'>" + valor + "</span></div></html>");
}

private void actualizarResumen() {
    Map<String, Integer> estadisticas = SistemaSoporte.obtenerEstadisticasResumen();
    aplicarTextoTarjeta(btnTarjetaClientes, String.valueOf(estadisticas.getOrDefault("clientes", 0)));
    aplicarTextoTarjeta(btnTarjetaEquipos, String.valueOf(estadisticas.getOrDefault("equipos", 0)));
    aplicarTextoTarjeta(btnTarjetaOrdenes, String.valueOf(estadisticas.getOrDefault("ordenes", 0)));
    aplicarTextoTarjeta(btnTarjetaPendientes, String.valueOf(estadisticas.getOrDefault("pendientes", 0)));
    lblAlertas.setText("<html>Alertas activas: <b>" + estadisticas.getOrDefault("pendientes", 0) + "</b> órdenes en seguimiento<br>Presupuestos en revisión: <b>" + estadisticas.getOrDefault("presupuestados", 0) + "</b></html>");
}

private void actualizarTablaOrdenes() {
    List<OrdenTrabajo> ordenes = SistemaSoporte.buscarOrdenes(txtBuscarOrdenes.getText(), (String) comboEstado.getSelectedItem());
    poblarTabla(ordenes);
}

private void poblarTabla(List<OrdenTrabajo> ordenes) {
    ordenesMostradas = ordenes;
    modeloTabla.setRowCount(0);
    for (OrdenTrabajo orden : ordenes) {
        String clienteNombre = orden.getEquipo() != null && orden.getEquipo().getCliente() != null
                ? orden.getEquipo().getCliente().getNombreCompleto()
                : "Sin cliente";
        String equipoTexto = orden.getEquipo() != null
                ? orden.getEquipo().getMarca() + " / " + orden.getEquipo().getModelo() + " - " + orden.getEquipo().getNumeroSerie()
                : "Sin equipo";
        modeloTabla.addRow(new Object[]{orden.getIdOrden(), orden.getEstado(), clienteNombre, equipoTexto, "$" + String.format("%.2f", orden.getPresupuesto())});
    }
}
}
