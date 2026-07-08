import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.io.File;
import java.net.URL;

public class EstiloSwing {
    public static final Color COLOR_FONDO = new Color(240, 247, 246);
    public static final Color COLOR_PANEL = new Color(255, 255, 255);
    public static final Color COLOR_PRIMARIO = new Color(34, 140, 125);
    public static final Color COLOR_PRIMARIO_OSCURO = new Color(22, 95, 95);
    public static final Color COLOR_TEXTO = new Color(55, 71, 79);
    public static final Color COLOR_BORDE = new Color(180, 214, 209);

    public static final Color DARK_FONDO = new Color(18, 24, 29);
    public static final Color DARK_PANEL = new Color(31, 39, 45);
    public static final Color DARK_ACCENT = new Color(68, 170, 151);
    public static final Color DARK_ACCENT_DARK = new Color(42, 122, 114);
    public static final Color DARK_TEXTO = new Color(230, 240, 245);
    public static final Color DARK_BORDE = new Color(78, 94, 104);

    private static boolean temaOscuro = false;

    public static boolean isTemaOscuro() {
        return temaOscuro;
    }

    public static void setTemaOscuro(boolean oscuro) {
        temaOscuro = oscuro;
    }

    public static Color getFondoColor() {
        return temaOscuro ? DARK_FONDO : COLOR_FONDO;
    }

    public static Color getPanelColor() {
        return temaOscuro ? DARK_PANEL : COLOR_PANEL;
    }

    public static Color getTextoColor() {
        return temaOscuro ? DARK_TEXTO : COLOR_TEXTO;
    }

    public static Color getBordeColor() {
        return temaOscuro ? DARK_BORDE : COLOR_BORDE;
    }

    public static Color getAccentoColor() {
        return temaOscuro ? DARK_ACCENT : COLOR_PRIMARIO;
    }

    public static Color getAccentoOscuro() {
        return temaOscuro ? DARK_ACCENT_DARK : COLOR_PRIMARIO_OSCURO;
    }

    public static ImageIcon cargarIcono(String rutaRelativa, int ancho, int alto) {
        File archivo = new File(rutaRelativa);
        if (archivo.exists()) {
            ImageIcon icono = new ImageIcon(archivo.getAbsolutePath());
            return new ImageIcon(icono.getImage().getScaledInstance(ancho, alto, Image.SCALE_SMOOTH));
        }

        URL recurso = EstiloSwing.class.getClassLoader().getResource(rutaRelativa);
        if (recurso != null) {
            ImageIcon icono = new ImageIcon(recurso);
            return new ImageIcon(icono.getImage().getScaledInstance(ancho, alto, Image.SCALE_SMOOTH));
        }

        return null;
    }

    public static JLabel crearLogo(int ancho, int alto) {
        JLabel label = new JLabel();
        ImageIcon icono = cargarIcono("img.jpg/capybara.png", ancho, alto);
        if (icono != null) {
            label.setIcon(icono);
        } else {
            label.setText("Logo");
            label.setFont(new Font("Segoe UI", Font.BOLD, 12));
            label.setForeground(getAccentoOscuro());
        }
        label.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 10));
        return label;
    }

    public static JPanel crearEncabezadoConLogo(String texto) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.X_AXIS));
        panel.setOpaque(false);
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel logo = crearLogo(56, 56);
        JLabel titulo = crearTitulo(texto);
        titulo.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));

        panel.add(logo);
        panel.add(Box.createHorizontalStrut(10));
        panel.add(titulo);
        panel.add(Box.createHorizontalGlue());
        return panel;
    }

    public static void aplicarTemaVentana(JFrame frame) {
        frame.getContentPane().setBackground(getFondoColor());
        frame.setLocationRelativeTo(null);
        frame.setResizable(true);
        ImageIcon icono = cargarIcono("img.jpg/capybara.png", 32, 32);
        if (icono != null) {
            frame.setIconImage(icono.getImage());
        }
        aplicarTemaRecursivo(frame.getContentPane());
    }

    public static void aplicarAccesibilidadBasica(JComponent component, String nombre, String descripcion) {
        component.getAccessibleContext().setAccessibleName(nombre);
        component.getAccessibleContext().setAccessibleDescription(descripcion);
        component.setToolTipText(descripcion);
    }

    public static void enlazarEtiqueta(JLabel label, JComponent field, int mnemonic) {
        label.setLabelFor(field);
        label.setDisplayedMnemonic(mnemonic);
        label.setDisplayedMnemonicIndex(0);
        aplicarAccesibilidadBasica(label, label.getText(), "Etiqueta para " + field.getAccessibleContext().getAccessibleName());
    }

    public static void configurarBotonAccesible(JButton button, String nombre, int mnemonic, String descripcion) {
        button.setText(nombre);
        button.setMnemonic(mnemonic);
        button.setToolTipText(descripcion);
        aplicarAccesibilidadBasica(button, nombre, descripcion);
    }

    private static void aplicarTemaRecursivo(Container container) {
        if (container == null) {
            return;
        }
        for (Component comp : container.getComponents()) {
            if (comp instanceof JPanel panel) {
                panel.setBackground(getPanelColor());
                panel.setForeground(getTextoColor());
            } else if (comp instanceof JLabel label) {
                label.setForeground(getTextoColor());
            } else if (comp instanceof JTextField field) {
                field.setBackground(getPanelColor());
                field.setForeground(getTextoColor());
                field.setBorder(BorderFactory.createCompoundBorder(
                        new LineBorder(getBordeColor(), 1, true),
                        BorderFactory.createEmptyBorder(7, 8, 7, 8)
                ));
            } else if (comp instanceof JPasswordField field) {
                field.setBackground(getPanelColor());
                field.setForeground(getTextoColor());
                field.setBorder(BorderFactory.createCompoundBorder(
                        new LineBorder(getBordeColor(), 1, true),
                        BorderFactory.createEmptyBorder(7, 8, 7, 8)
                ));
            } else if (comp instanceof JTextArea area) {
                area.setBackground(getPanelColor());
                area.setForeground(getTextoColor());
                area.setBorder(BorderFactory.createCompoundBorder(
                        new LineBorder(getBordeColor(), 1, true),
                        BorderFactory.createEmptyBorder(7, 8, 7, 8)
                ));
            } else if (comp instanceof JButton button) {
                button.setBackground(getAccentoColor());
                button.setForeground(Color.WHITE);
                button.setBorder(BorderFactory.createCompoundBorder(
                        new LineBorder(getAccentoOscuro(), 1, true),
                        BorderFactory.createEmptyBorder(8, 14, 8, 14)
                ));
            }
            if (comp instanceof Container child) {
                aplicarTemaRecursivo(child);
            }
        }
    }

    public static JPanel crearPanelPrincipal() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(getFondoColor());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        return panel;
    }

    public static JLabel crearTitulo(String texto) {
        JLabel label = new JLabel(texto);
        label.setFont(new Font("Segoe UI", Font.BOLD, 20));
        label.setForeground(getAccentoOscuro());
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        label.setBorder(BorderFactory.createEmptyBorder(6, 0, 10, 0));
        return label;
    }

    public static JLabel crearEtiqueta(String texto) {
        JLabel label = new JLabel(texto);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        label.setForeground(getTextoColor());
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        label.setBorder(BorderFactory.createEmptyBorder(4, 0, 2, 0));
        return label;
    }

    public static JTextField crearCampoTexto() {
        return crearCampoTexto(20);
    }

    public static JTextField crearCampoTexto(int cols) {
        JTextField field = new JTextField(cols);
        estilizarCampo(field);
        return field;
    }

    public static JPasswordField crearCampoPassword() {
        return crearCampoPassword(20);
    }

    public static JPasswordField crearCampoPassword(int cols) {
        JPasswordField field = new JPasswordField(cols);
        estilizarCampo(field);
        return field;
    }

    public static JTextArea crearAreaTexto(int rows, int cols) {
        JTextArea area = new JTextArea(rows, cols);
        estilizarCampo(area);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        return area;
    }

    public static JButton crearBoton(String texto) {
        JButton button = new JButton(texto);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setBackground(getAccentoColor());
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(getAccentoOscuro(), 1, true),
                BorderFactory.createEmptyBorder(8, 14, 8, 14)
        ));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        return button;
    }

    private static void estilizarCampo(JComponent component) {
        component.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        component.setBackground(getPanelColor());
        component.setForeground(getTextoColor());
        component.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(getBordeColor(), 1, true),
                BorderFactory.createEmptyBorder(7, 8, 7, 8)
        ));
    }
}
