package vista;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.*;

import gestor.SistemaPolleria;
import modelo.*;

public class FormularioMesas extends JFrame {
    private final SistemaPolleria sistema;

    private final JTextField txtNumero = new JTextField(15);
    private final JTextField txtCapacidad = new JTextField(15);
    private final JTextArea areaResultados = new JTextArea();

    public FormularioMesas(SistemaPolleria sistema) {
        this.sistema = sistema;

        setTitle("Gestión de Mesas y Salón - Pollería Fuego y Sabor");
        setSize(720, 520);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JLabel titulo = new JLabel("CONTROL DE MESAS Y MESEROS", SwingConstants.CENTER);
        titulo.setFont(new Font("SansSerif", Font.BOLD, 18));
        titulo.setBorder(BorderFactory.createEmptyBorder(10, 10, 5, 10));
        add(titulo, BorderLayout.NORTH);

        txtNumero.setEditable(false);
        txtNumero.setText(String.valueOf(sistema.generarNumeroMesa()));

        JPanel panelCampos = new JPanel(new GridLayout(2, 2, 8, 8));
        panelCampos.setBorder(BorderFactory.createTitledBorder("Registrar nueva mesa"));
        panelCampos.add(new JLabel("Número de mesa (automático):"));
        panelCampos.add(txtNumero);
        panelCampos.add(new JLabel("Capacidad (comensales):"));
        panelCampos.add(txtCapacidad);

        JButton btnRegistrar = new JButton("Registrar Mesa");
        JButton btnListarMesas = new JButton("Ver Mesas");
        JButton btnListarMeseros = new JButton("Ver Meseros");
        JButton btnPolimorfismo = new JButton("Ver Personas (Polimorfismo)");
        JButton btnLimpiar = new JButton("Limpiar");
        JButton btnVolver = new JButton("← Volver al menú");

        JPanel panelBotones = new JPanel(new GridLayout(2, 3, 8, 8));
        panelBotones.setBorder(BorderFactory.createEmptyBorder(5, 0, 5, 0));
        panelBotones.add(btnRegistrar);
        panelBotones.add(btnListarMesas);
        panelBotones.add(btnListarMeseros);
        panelBotones.add(btnPolimorfismo);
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
        scroll.setBorder(BorderFactory.createTitledBorder("Estado del salón"));
        scroll.setPreferredSize(new Dimension(680, 190));

        add(panelSuperior, BorderLayout.CENTER);
        add(scroll, BorderLayout.SOUTH);

        btnRegistrar.addActionListener(e -> registrarMesa());
        btnListarMesas.addActionListener(e -> listarMesas());
        btnListarMeseros.addActionListener(e -> listarMeseros());
        btnPolimorfismo.addActionListener(e -> listarPersonasPolimorfismo());
        btnLimpiar.addActionListener(e -> limpiar());
        btnVolver.addActionListener(e -> dispose());

        listarMesas();
    }

    private void registrarMesa() {
        try {
            int numero = sistema.generarNumeroMesa();
            int capacidad = Integer.parseInt(txtCapacidad.getText().trim());

            if (capacidad < 1 || capacidad > 20) {
                JOptionPane.showMessageDialog(this, "La capacidad debe estar entre 1 y 20 comensales.");
                txtCapacidad.requestFocusInWindow();
                return;
            }

            Mesa nueva = new Mesa(numero, capacidad);
            if (sistema.registrarMesa(nueva)) {
                areaResultados.setText("Mesa registrada correctamente:\n" + nueva);
                txtNumero.setText(String.valueOf(sistema.generarNumeroMesa()));
                txtCapacidad.setText("");
                txtCapacidad.requestFocusInWindow();
            } else {
                JOptionPane.showMessageDialog(this, "Ya existe la Mesa #" + numero);
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Ingrese un número entero válido para la capacidad.");
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this,
                    "Error al guardar en la base de datos:\n" + ex.getMessage()
                    + "\nReinicie el sistema para recargar el estado real.");
            ex.printStackTrace();
        }
    }

    private void limpiar() {
        txtNumero.setText(String.valueOf(sistema.generarNumeroMesa()));
        txtCapacidad.setText("");
        areaResultados.setText("");
    }

    private void listarMesas() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== ESTADO ACTUAL DE MESAS ===\n");
        for (Mesa m : sistema.listarMesas()) {
            sb.append(m).append("\n");
        }
        areaResultados.setText(sb.toString());
    }

    private void listarMeseros() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== PERSONAL DE SALÓN (MESEROS) ===\n");
        for (Mesero m : sistema.listarMeseros()) {
            sb.append(m).append("\n");
        }
        areaResultados.setText(sb.toString());
    }

    private void listarPersonasPolimorfismo() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== DIRECTORIO DE PERSONAS (POLIMORFISMO) ===\n");
        for (Persona p : sistema.listarPersonas()) {
            sb.append(p.getNombre()).append(" -> ").append(p.obtenerRol()).append("\n");
        }
        areaResultados.setText(sb.toString());
    }
}