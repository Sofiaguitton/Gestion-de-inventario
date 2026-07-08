import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;

public class VentanaUsuario extends JFrame {
private JLabel lblTituloLogin;
private JLabel lblUsuarioLogin;
private JTextField txtUsuarioLogin;
private JLabel lblPassLogin;
private JPasswordField txtPassLogin;
private JButton btnIngresar;
private JLabel lblTituloRegistro;
private JLabel lblUsuarioReg;
private JTextField txtUsuarioReg;
private JLabel lblPassReg;
private JPasswordField txtPassReg;
private JLabel lblInvitacion;
private JTextField txtInvitacion;
private JButton btnRegistrar;

public VentanaUsuario() {
setTitle("Acceso al Sistema de Gestion - Taller");
setSize(380, 660);
setLayout(new BorderLayout());
setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
setLocationRelativeTo(null);

JPanel panelPrincipal = EstiloSwing.crearPanelPrincipal();
panelPrincipal.setLayout(new BoxLayout(panelPrincipal, BoxLayout.Y_AXIS));

JPanel panelEncabezadoLogin = EstiloSwing.crearEncabezadoConLogo("Iniciar sesión");
lblUsuarioLogin = EstiloSwing.crearEtiqueta("Nombre de usuario:");
txtUsuarioLogin = EstiloSwing.crearCampoTexto();
EstiloSwing.aplicarAccesibilidadBasica(txtUsuarioLogin, "Nombre de usuario", "Ingrese su nombre de usuario para iniciar sesión");
EstiloSwing.enlazarEtiqueta(lblUsuarioLogin, txtUsuarioLogin, KeyEvent.VK_U);
lblPassLogin = EstiloSwing.crearEtiqueta("Contraseña:");
txtPassLogin = EstiloSwing.crearCampoPassword();
EstiloSwing.aplicarAccesibilidadBasica(txtPassLogin, "Contraseña", "Ingrese su contraseña para iniciar sesión");
EstiloSwing.enlazarEtiqueta(lblPassLogin, txtPassLogin, KeyEvent.VK_C);
btnIngresar = EstiloSwing.crearBoton("Ingresar al sistema");
EstiloSwing.configurarBotonAccesible(btnIngresar, "Ingresar al sistema", KeyEvent.VK_I, "Inicia sesión con el usuario y la contraseña");

lblTituloRegistro = EstiloSwing.crearTitulo("Registrar nuevo empleado");
lblUsuarioReg = EstiloSwing.crearEtiqueta("Nuevo usuario:");
txtUsuarioReg = EstiloSwing.crearCampoTexto();
EstiloSwing.aplicarAccesibilidadBasica(txtUsuarioReg, "Nuevo usuario", "Ingrese el nombre de usuario del nuevo empleado");
EstiloSwing.enlazarEtiqueta(lblUsuarioReg, txtUsuarioReg, KeyEvent.VK_N);
lblPassReg = EstiloSwing.crearEtiqueta("Nueva contraseña:");
txtPassReg = EstiloSwing.crearCampoPassword();
EstiloSwing.aplicarAccesibilidadBasica(txtPassReg, "Nueva contraseña", "Ingrese la contraseña del nuevo empleado");
EstiloSwing.enlazarEtiqueta(lblPassReg, txtPassReg, KeyEvent.VK_P);
lblInvitacion = EstiloSwing.crearEtiqueta("Clave de invitación:");
txtInvitacion = EstiloSwing.crearCampoTexto();
EstiloSwing.aplicarAccesibilidadBasica(txtInvitacion, "Clave de invitación", "Ingrese la clave de invitación para crear la cuenta");
EstiloSwing.enlazarEtiqueta(lblInvitacion, txtInvitacion, KeyEvent.VK_L);
btnRegistrar = EstiloSwing.crearBoton("Crear cuenta");
EstiloSwing.configurarBotonAccesible(btnRegistrar, "Crear cuenta", KeyEvent.VK_R, "Registra una nueva cuenta de empleado");

panelPrincipal.add(panelEncabezadoLogin);
panelPrincipal.add(Box.createVerticalStrut(10));
panelPrincipal.add(lblUsuarioLogin);
panelPrincipal.add(txtUsuarioLogin);
panelPrincipal.add(Box.createVerticalStrut(8));
panelPrincipal.add(lblPassLogin);
panelPrincipal.add(txtPassLogin);
panelPrincipal.add(Box.createVerticalStrut(12));
panelPrincipal.add(btnIngresar);
panelPrincipal.add(Box.createVerticalStrut(18));
panelPrincipal.add(lblTituloRegistro);
panelPrincipal.add(Box.createVerticalStrut(6));
panelPrincipal.add(lblUsuarioReg);
panelPrincipal.add(txtUsuarioReg);
panelPrincipal.add(Box.createVerticalStrut(8));
panelPrincipal.add(lblPassReg);
panelPrincipal.add(txtPassReg);
panelPrincipal.add(Box.createVerticalStrut(8));
panelPrincipal.add(lblInvitacion);
panelPrincipal.add(txtInvitacion);
panelPrincipal.add(Box.createVerticalStrut(12));
panelPrincipal.add(btnRegistrar);
panelPrincipal.add(Box.createVerticalGlue());

add(panelPrincipal, BorderLayout.CENTER);
EstiloSwing.aplicarTemaVentana(this);
getRootPane().setDefaultButton(btnIngresar);
txtUsuarioLogin.requestFocusInWindow();
txtPassLogin.addActionListener(e -> btnIngresar.doClick());
txtInvitacion.addActionListener(e -> btnRegistrar.doClick());

btnIngresar.addActionListener(new ActionListener() {
@Override
public void actionPerformed(ActionEvent e) {
    String usuarioTipeado = txtUsuarioLogin.getText().trim();
    String passwordTipeada = new String(txtPassLogin.getPassword());
    Usuario usuario = SistemaSoporte.autenticarUsuario(usuarioTipeado, passwordTipeada);
    if (usuario != null) {
        System.out.println("[LOGIN]: Acceso concedido a " + usuario.getNombreUsuario() + " (" + usuario.getRol() + ")");
        VentanaSistemaSoporte panel = new VentanaSistemaSoporte(usuario);
        panel.setVisible(true);
        dispose();
    } else {
        JOptionPane.showMessageDialog(VentanaUsuario.this, "Usuario o contraseña incorrectos", "Error de login", JOptionPane.ERROR_MESSAGE);
    }
}
});
btnRegistrar.addActionListener(new ActionListener() {
@Override
public void actionPerformed(ActionEvent e) {
    String nuevoUsuario = txtUsuarioReg.getText().trim();
    String nuevaPassword = new String(txtPassReg.getPassword());
    String claveToken = txtInvitacion.getText().trim();
    if (nuevoUsuario.isEmpty() || nuevaPassword.isEmpty() || claveToken.isEmpty()) {
        JOptionPane.showMessageDialog(VentanaUsuario.this, "Complete todos los campos de registro", "Registro incompleto", JOptionPane.WARNING_MESSAGE);
        return;
    }
    Usuario temporal = new Usuario(0, nuevoUsuario, nuevaPassword, claveToken);
    boolean registrado = SistemaSoporte.registrarUsuario(temporal);
    if (!registrado) {
        JOptionPane.showMessageDialog(VentanaUsuario.this, "Ya existe un usuario con ese nombre. Elija otro nombre de usuario.", "No se pudo registrar", JOptionPane.ERROR_MESSAGE);
        return;
    }
    if (!temporal.isActivo()) {
        JOptionPane.showMessageDialog(VentanaUsuario.this, "Usuario creado, pero la clave de invitación no es válida. La cuenta quedó pendiente de activación por un administrador.", "Registro pendiente", JOptionPane.WARNING_MESSAGE);
    } else {
        JOptionPane.showMessageDialog(VentanaUsuario.this, "Usuario registrado. Inicie sesión con sus credenciales.", "Registro exitoso", JOptionPane.INFORMATION_MESSAGE);
    }
    txtUsuarioReg.setText("");
    txtPassReg.setText("");
    txtInvitacion.setText("");
}
});
}
}