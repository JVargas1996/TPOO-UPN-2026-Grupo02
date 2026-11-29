package vista;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.*;

import gestor.EstiloPolleria;
import gestor.EstiloPolleria.PanelConFondo;
import gestor.SistemaPolleria;

public class VentanaPrincipal extends JFrame {
    private final SistemaPolleria sistema = new SistemaPolleria();

    public VentanaPrincipal() {
        setTitle("Sistema Integral - Pollería Fuego y Sabor");
        setSize(520, 420);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        PanelConFondo fondo = new PanelConFondo("/img/PolleriaBackground.jpg");
        setContentPane(fondo);

        JLabel titulo = new JLabel("POLLERÍA FUEGO Y SABOR", SwingConstants.CENTER);
        titulo.setFont(new Font("SansSerif", Font.BOLD, 22));
        titulo.setForeground(Color.WHITE);
        titulo.setBorder(BorderFactory.createEmptyBorder(20, 10, 5, 10));
        fondo.add(titulo, BorderLayout.NORTH);

        JPanel panelMenu = new JPanel(new GridLayout(6, 1, 10, 10));
        panelMenu.setOpaque(false);
        panelMenu.setBorder(BorderFactory.createEmptyBorder(10, 40, 20, 40));

        JButton btnProductos = new JButton("1. Gestión de Productos y Carta");
        JButton btnMesas = new JButton("2. Control de Mesas y Meseros");
        JButton btnAfiliados = new JButton("3. Programa de Clientes Afiliados");
        JButton btnPedidos = new JButton("4. Registro de Pedidos y Comandas");
        JButton btnComprobantes = new JButton("5. Caja: Comprobantes y Métodos de Pago");
        JButton btnSalir = new JButton("6. Salir del Sistema");

        panelMenu.add(btnProductos);
        panelMenu.add(btnMesas);
        panelMenu.add(btnAfiliados);
        panelMenu.add(btnPedidos);
        panelMenu.add(btnComprobantes);
        panelMenu.add(btnSalir);

        fondo.add(panelMenu, BorderLayout.CENTER);

        btnProductos.addActionListener(e -> abrir(new FormularioProductos(sistema)));
        btnMesas.addActionListener(e -> abrir(new FormularioMesas(sistema)));
        btnAfiliados.addActionListener(e -> abrir(new FormularioAfiliados(sistema)));
        btnPedidos.addActionListener(e -> abrir(new FormularioPedidos(sistema)));
        btnComprobantes.addActionListener(e -> abrir(new FormularioComprobantes(sistema)));
        btnSalir.addActionListener(e -> System.exit(0));
    }

    private void abrir(JFrame formulario) {
        formulario.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        formulario.setLocationRelativeTo(this);
        formulario.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                setVisible(true);
            }
        });
        setVisible(false);
        formulario.setVisible(true);
    }

    public static void main(String[] args) {
        EstiloPolleria.aplicar(); // antes de crear cualquier ventana
        SwingUtilities.invokeLater(() -> {
            try {
                new VentanaPrincipal().setVisible(true);
            } catch (RuntimeException ex) {
                JOptionPane.showMessageDialog(null,
                        "No se pudo conectar a la base de datos.\n"
                        + "Verifique que MySQL esté encendido y las credenciales.\n\n"
                        + ex.getMessage(),
                        "Error de conexión", JOptionPane.ERROR_MESSAGE);
                ex.printStackTrace();
            }
        });
    }
}