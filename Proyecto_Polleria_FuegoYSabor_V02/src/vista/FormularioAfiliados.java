package vista;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.*;

import gestor.SistemaPolleria;
import modelo.Afiliado;

public class FormularioAfiliados extends JFrame {
    private final SistemaPolleria sistema;

    private final JTextField txtDni = new JTextField(15);
    private final JTextField txtNombre = new JTextField(15);
    private final JTextField txtTelefono = new JTextField(15);
    private final JTextField txtDescuento = new JTextField("10.0", 15);
    private final JTextArea areaResultados = new JTextArea();

    public FormularioAfiliados(SistemaPolleria sistema) {
        this.sistema = sistema;

        setTitle("Clientes Afiliados - Pollería Fuego y Sabor");
        setSize(720, 540);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JLabel titulo = new JLabel("PROGRAMA DE CLIENTES AFILIADOS", SwingConstants.CENTER);
        titulo.setFont(new Font("SansSerif", Font.BOLD, 18));
        titulo.setBorder(BorderFactory.createEmptyBorder(10, 10, 5, 10));
        add(titulo, BorderLayout.NORTH);

        JPanel panelCampos = new JPanel(new GridLayout(4, 2, 8, 8));
        panelCampos.setBorder(BorderFactory.createTitledBorder("Datos del afiliado"));
        panelCampos.add(new JLabel("DNI (8 dígitos):"));
        panelCampos.add(txtDni);
        panelCampos.add(new JLabel("Nombre completo:"));
        panelCampos.add(txtNombre);
        panelCampos.add(new JLabel("Teléfono:"));
        panelCampos.add(txtTelefono);
        panelCampos.add(new JLabel("Descuento (%):"));
        panelCampos.add(txtDescuento);

        JButton btnRegistrar = new JButton("Registrar");
        JButton btnBuscar = new JButton("Buscar por DNI");
        JButton btnListar = new JButton("Listar Afiliados");
        JButton btnLimpiar = new JButton("Limpiar");
        JButton btnVolver = new JButton("← Volver al menú");

        JPanel panelBotones = new JPanel(new GridLayout(2, 3, 8, 8));
        panelBotones.setBorder(BorderFactory.createEmptyBorder(5, 0, 5, 0));
        panelBotones.add(btnRegistrar);
        panelBotones.add(btnBuscar);
        panelBotones.add(btnListar);
        panelBotones.add(btnLimpiar);
        panelBotones.add(btnVolver);

        JPanel panelSuperior = new JPanel(new BorderLayout(8, 8));
        panelSuperior.setBorder(BorderFactory.createEmptyBorder(0, 15, 0, 15));
        panelSuperior.add(panelCampos, BorderLayout.CENTER);
        panelSuperior.add(panelBotones, BorderLayout.SOUTH);

        areaResultados.setEditable(false);
        areaResultados.setLineWrap(true);
        areaResultados.setWrapStyleWord(true);
        JScrollPane scroll = new JScrollPane(areaResultados);
        scroll.setBorder(BorderFactory.createTitledBorder("Listado de afiliados"));
        scroll.setPreferredSize(new Dimension(680, 190));

        add(panelSuperior, BorderLayout.CENTER);
        add(scroll, BorderLayout.SOUTH);

        btnRegistrar.addActionListener(e -> registrar());
        btnBuscar.addActionListener(e -> buscar());
        btnListar.addActionListener(e -> listar());
        btnLimpiar.addActionListener(e -> {
            txtDni.setText("");
            txtNombre.setText("");
            txtTelefono.setText("");
            txtDescuento.setText("10.0");
            areaResultados.setText("");
        });
        btnVolver.addActionListener(e -> dispose());

        listar();
    }

    private void registrar() {
        try {
            String dni = txtDni.getText().trim();
            String nombre = txtNombre.getText().trim();
            String telefono = txtTelefono.getText().trim();
            double desc = Double.parseDouble(txtDescuento.getText().trim());

            Afiliado nuevo = new Afiliado(dni, nombre, telefono, desc);
            if (sistema.registrarAfiliado(nuevo)) {
                areaResultados.setText("Afiliado registrado:\n" + nuevo);
                txtDni.setText("");
                txtNombre.setText("");
                txtTelefono.setText("");
            } else {
                JOptionPane.showMessageDialog(this, "Ya existe un afiliado con el DNI " + dni);
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "El descuento debe ser un número válido.");
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this,
                    "Error al guardar en la base de datos:\n" + ex.getMessage()
                    + "\nReinicie el sistema para recargar el estado real.");
            ex.printStackTrace();
        }
    }

    private void buscar() {
        String dni = txtDni.getText().trim();
        Afiliado a = sistema.buscarAfiliado(dni);
        if (a == null) {
            areaResultados.setText("No se encontró afiliado con DNI: " + dni);
        } else {
            txtNombre.setText(a.getNombre());
            txtTelefono.setText(a.getTelefono());
            txtDescuento.setText(String.valueOf(a.getPorcentajeDescuento()));
            areaResultados.setText("Afiliado encontrado:\n" + a);
        }
    }

    private void listar() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== CLIENTES AFILIADOS ===\n");
        for (Afiliado a : sistema.listarAfiliados()) {
            sb.append(a).append("\n");
        }
        areaResultados.setText(sb.toString());
    }
}