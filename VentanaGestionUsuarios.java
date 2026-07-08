import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.util.List;

public class VentanaGestionUsuarios extends JFrame {
    private JTable tablaUsuarios;
    private DefaultTableModel modeloTabla;
    private JComboBox<String> comboRol;
    private JButton btnGuardarRol;
    private JButton btnCambiarActivo;
    private List<Usuario> usuariosMostrados;
    private Usuario usuarioActual;

    public VentanaGestionUsuarios(Usuario usuarioActual) {
        this.usuarioActual = usuarioActual;
        setTitle("Gestión de usuarios (Administrador)");
        setSize(560, 480);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel panelPrincipal = EstiloSwing.crearPanelPrincipal();
        panelPrincipal.setLayout(new BoxLayout(panelPrincipal, BoxLayout.Y_AXIS));

        JLabel titulo = EstiloSwing.crearTitulo("Usuarios del sistema");
        JLabel ayuda = EstiloSwing.crearEtiqueta("Seleccione un usuario para cambiar su rol o darlo de alta/baja.");

        modeloTabla = new DefaultTableModel(new Object[]{"ID", "Usuario", "Rol", "Activo"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tablaUsuarios = new JTable(modeloTabla);
        tablaUsuarios.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tablaUsuarios.setRowHeight(24);
        tablaUsuarios.getAccessibleContext().setAccessibleName("Tabla de usuarios");
        JScrollPane scroll = new JScrollPane(tablaUsuarios);
        scroll.setPreferredSize(new Dimension(500, 260));

        JPanel panelAcciones = new JPanel();
        panelAcciones.setOpaque(false);
        panelAcciones.setLayout(new FlowLayout(FlowLayout.LEFT, 8, 6));
        JLabel lblRol = EstiloSwing.crearEtiqueta("Rol:");
        comboRol = new JComboBox<>(new String[]{"Administrador", "Tecnico", "Pendiente"});
        comboRol.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        comboRol.getAccessibleContext().setAccessibleName("Rol del usuario seleccionado");
        btnGuardarRol = EstiloSwing.crearBoton("Guardar rol");
        EstiloSwing.configurarBotonAccesible(btnGuardarRol, "Guardar rol", KeyEvent.VK_G, "Aplica el rol elegido al usuario seleccionado");
        btnCambiarActivo = EstiloSwing.crearBoton("Activar / Dar de baja");
        EstiloSwing.configurarBotonAccesible(btnCambiarActivo, "Activar o dar de baja", KeyEvent.VK_D, "Alterna el estado activo del usuario seleccionado, sin borrar sus datos");
        panelAcciones.add(lblRol);
        panelAcciones.add(comboRol);
        panelAcciones.add(btnGuardarRol);
        panelAcciones.add(btnCambiarActivo);

        panelPrincipal.add(titulo);
        panelPrincipal.add(ayuda);
        panelPrincipal.add(Box.createVerticalStrut(10));
        panelPrincipal.add(scroll);
        panelPrincipal.add(Box.createVerticalStrut(10));
        panelPrincipal.add(panelAcciones);
        panelPrincipal.add(Box.createVerticalGlue());

        add(panelPrincipal, BorderLayout.CENTER);
        EstiloSwing.aplicarTemaVentana(this);
        cargarUsuarios();

        tablaUsuarios.getSelectionModel().addListSelectionListener(e -> {
            int fila = tablaUsuarios.getSelectedRow();
            if (!e.getValueIsAdjusting() && fila >= 0 && fila < usuariosMostrados.size()) {
                comboRol.setSelectedItem(usuariosMostrados.get(fila).getRol());
            }
        });

        btnGuardarRol.addActionListener(e -> {
            Usuario seleccionado = obtenerSeleccionado();
            if (seleccionado == null) {
                JOptionPane.showMessageDialog(this, "Seleccione un usuario primero.", "Ningún usuario seleccionado", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String nuevoRol = (String) comboRol.getSelectedItem();
            boolean ok = SistemaSoporte.actualizarRolUsuario(seleccionado.getIdUsuario(), nuevoRol);
            if (ok) {
                JOptionPane.showMessageDialog(this, "Rol actualizado a " + nuevoRol + ".", "Rol actualizado", JOptionPane.INFORMATION_MESSAGE);
                cargarUsuarios();
            } else {
                JOptionPane.showMessageDialog(this, "No se pudo actualizar el rol.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnCambiarActivo.addActionListener(e -> {
            Usuario seleccionado = obtenerSeleccionado();
            if (seleccionado == null) {
                JOptionPane.showMessageDialog(this, "Seleccione un usuario primero.", "Ningún usuario seleccionado", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (this.usuarioActual != null && seleccionado.getIdUsuario() == this.usuarioActual.getIdUsuario()) {
                JOptionPane.showMessageDialog(this, "No puede activar o dar de baja su propia cuenta mientras la tiene iniciada.", "Operación no permitida", JOptionPane.WARNING_MESSAGE);
                return;
            }
            boolean nuevoEstado = !seleccionado.isActivo();
            boolean ok = SistemaSoporte.cambiarActivoUsuario(seleccionado.getIdUsuario(), nuevoEstado);
            if (ok) {
                JOptionPane.showMessageDialog(this, nuevoEstado ? "Usuario activado." : "Usuario dado de baja (baja lógica, sus datos no se eliminan).", "Estado actualizado", JOptionPane.INFORMATION_MESSAGE);
                cargarUsuarios();
            } else {
                JOptionPane.showMessageDialog(this, "No se pudo cambiar el estado del usuario.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
    }

    private Usuario obtenerSeleccionado() {
        int fila = tablaUsuarios.getSelectedRow();
        if (fila < 0 || fila >= usuariosMostrados.size()) {
            return null;
        }
        return usuariosMostrados.get(fila);
    }

    private void cargarUsuarios() {
        usuariosMostrados = SistemaSoporte.obtenerUsuarios();
        modeloTabla.setRowCount(0);
        for (Usuario u : usuariosMostrados) {
            modeloTabla.addRow(new Object[]{u.getIdUsuario(), u.getNombreUsuario(), u.getRol(), u.isActivo() ? "Sí" : "No"});
        }
    }
}
