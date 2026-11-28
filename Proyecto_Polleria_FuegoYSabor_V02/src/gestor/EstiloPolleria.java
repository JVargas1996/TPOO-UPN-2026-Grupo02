package gestor;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Image;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.net.URL;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.FontUIResource;

public class EstiloPolleria {


    public static final Color ROJO_FUEGO   = new Color(192, 57, 43);
    public static final Color ROJO_OSCURO  = new Color(146, 43, 33);
    public static final Color NARANJA      = new Color(230, 126, 34);
    public static final Color CREMA        = new Color(253, 245, 230);
    public static final Color MARRON       = new Color(60, 36, 21);
    public static final Color BLANCO       = Color.WHITE;
    public static final Color NEGRO       = Color.BLACK;

    // ===== FUENTES =====
    public static final Font FUENTE_BASE   = new Font("SansSerif", Font.PLAIN, 14);
    public static final Font FUENTE_BOLD   = new Font("SansSerif", Font.BOLD, 14);
    public static final Font FUENTE_TITULO = new Font("SansSerif", Font.BOLD, 20);

    private EstiloPolleria() {}

    public static void aplicar() {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {}

        Border bordeCampo = BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(NARANJA, 1),
                BorderFactory.createEmptyBorder(3, 6, 3, 6));

        UIManager.put("Button.font", new FontUIResource(FUENTE_BOLD));
        UIManager.put("Button.background", new ColorUIResource(ROJO_FUEGO));
        UIManager.put("Button.foreground", new ColorUIResource(NEGRO));
        UIManager.put("Button.select", new ColorUIResource(ROJO_OSCURO));
        UIManager.put("Button.focus", new ColorUIResource(NARANJA));
        UIManager.put("Button.gradient", null); 

        UIManager.put("TextField.font", new FontUIResource(FUENTE_BASE));
        UIManager.put("TextField.background", new ColorUIResource(BLANCO));
        UIManager.put("TextField.foreground", new ColorUIResource(MARRON));
        UIManager.put("TextField.border", bordeCampo);
        UIManager.put("TextField.caretForeground", new ColorUIResource(ROJO_FUEGO));

        UIManager.put("TextArea.font", new FontUIResource(FUENTE_BASE));
        UIManager.put("TextArea.background", new ColorUIResource(BLANCO));
        UIManager.put("TextArea.foreground", new ColorUIResource(MARRON));

        UIManager.put("ComboBox.font", new FontUIResource(FUENTE_BASE));
        UIManager.put("ComboBox.background", new ColorUIResource(BLANCO));
        UIManager.put("ComboBox.foreground", new ColorUIResource(MARRON));
        UIManager.put("ComboBox.selectionBackground", new ColorUIResource(NARANJA));
        UIManager.put("ComboBox.selectionForeground", new ColorUIResource(BLANCO));

        UIManager.put("Label.font", new FontUIResource(FUENTE_BASE));
        UIManager.put("Label.foreground", new ColorUIResource(MARRON));
        UIManager.put("Panel.background", new ColorUIResource(CREMA));
        UIManager.put("TitledBorder.font", new FontUIResource(FUENTE_BOLD));
        UIManager.put("TitledBorder.titleColor", new ColorUIResource(ROJO_OSCURO));

        UIManager.put("ScrollPane.background", new ColorUIResource(CREMA));

        UIManager.put("OptionPane.background", new ColorUIResource(CREMA));
        UIManager.put("OptionPane.messageFont", new FontUIResource(FUENTE_BASE));
        UIManager.put("OptionPane.buttonFont", new FontUIResource(FUENTE_BOLD));
    }


    public static void estilizarBoton(JButton b) {
        final Color normal = b.getBackground();
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { b.setBackground(NARANJA); }
            @Override public void mouseExited(MouseEvent e)  { b.setBackground(normal); }
        });
    }

    public static void estilizarBotonSecundario(JButton b) {
        b.setBackground(MARRON);
        b.setForeground(BLANCO);
        estilizarBoton(b);
    }

    public static class PanelConFondo extends JPanel {
        private final Image imagen;

        public PanelConFondo(String rutaRecurso) {
            super(new BorderLayout());
            URL url = EstiloPolleria.class.getResource(rutaRecurso);
            if (url == null) {
                System.err.println("No se encontró la imagen: " + rutaRecurso);
                this.imagen = null;
            } else {
                this.imagen = new ImageIcon(url).getImage();
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (imagen != null) {
                g.drawImage(imagen, 0, 0, getWidth(), getHeight(), this);
            }
        }
    }
    
    
}