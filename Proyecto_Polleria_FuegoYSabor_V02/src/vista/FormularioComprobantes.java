package vista;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.*;

import gestor.SistemaPolleria;
import modelo.Comprobante;
import modelo.MetodoPago;
import modelo.Pedido;

public class FormularioComprobantes extends JFrame {
    private final SistemaPolleria sistema;

    private final JTextField txtNumeroComp = new JTextField(15);
    private final JComboBox<String> cmbTipo = new JComboBox<>(new String[] { "BOLETA", "FACTURA" });
    private final JComboBox<Pedido> cmbPedido = new JComboBox<>();
    private final JComboBox<MetodoPago> cmbMetodo = new JComboBox<>();
    private final JTextArea areaResultados = new JTextArea();

    public FormularioComprobantes(SistemaPolleria sistema) {
        this.sistema = sistema;

        setTitle("Caja y Comprobantes - Pollería Fuego y Sabor");
        setSize(760, 580);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JLabel titulo = new JLabel("EMISIÓN DE COMPROBANTES Y MÉTODOS DE PAGO", SwingConstants.CENTER);
        titulo.setFont(new Font("SansSerif", Font.BOLD, 18));
        titulo.setBorder(BorderFactory.createEmptyBorder(10, 10, 5, 10));
        add(titulo, BorderLayout.NORTH);

        configurarCombos();
        cargarPedidosPendientes();
        sugerirNumeroComprobante();

        JPanel panelCampos = new JPanel(new GridLayout(4, 2, 8, 8));
        panelCampos.setBorder(BorderFactory.createTitledBorder("Datos de cobro"));
        panelCampos.add(new JLabel("N° Comprobante:"));
        panelCampos.add(txtNumeroComp);
        panelCampos.add(new JLabel("Tipo de comprobante:"));
        panelCampos.add(cmbTipo);
        panelCampos.add(new JLabel("Pedido a cobrar:"));
        panelCampos.add(cmbPedido);
        panelCampos.add(new JLabel("Método de pago:"));
        panelCampos.add(cmbMetodo);

        JButton btnEmitir = new JButton("Emitir Comprobante");
        JButton btnListarComp = new JButton("Arqueo / Comprobantes");
        JButton btnVerMetodos = new JButton("Ver Métodos de Pago");
        JButton btnLimpiar = new JButton("Limpiar");
        JButton btnVolver = new JButton("← Volver al menú");

        JPanel panelBotones = new JPanel(new GridLayout(2, 3, 8, 8));
        panelBotones.setBorder(BorderFactory.createEmptyBorder(5, 0, 5, 0));
        panelBotones.add(btnEmitir);
        panelBotones.add(btnListarComp);
        panelBotones.add(btnVerMetodos);
        panelBotones.add(btnLimpiar);
        panelBotones.add(btnVolver);

        JPanel panelSuperior = new JPanel(new BorderLayout(8, 8));
        panelSuperior.setBorder(BorderFactory.createEmptyBorder(0, 15, 0, 15));
        panelSuperior.add(panelCampos, BorderLayout.CENTER);
        panelSuperior.add(panelBotones, BorderLayout.SOUTH);

        areaResultados.setEditable(false);
        areaResultados.setFont(new Font("Monospaced", Font.PLAIN, 13));
        areaResultados.setLineWrap(true);
        areaResultados.setWrapStyleWord(true);
        JScrollPane scroll = new JScrollPane(areaResultados);
        scroll.setBorder(BorderFactory.createTitledBorder("Ticket emitido / Reporte de caja"));
        scroll.setPreferredSize(new Dimension(720, 220));

        add(panelSuperior, BorderLayout.CENTER);
        add(scroll, BorderLayout.SOUTH);

        btnEmitir.addActionListener(e -> emitirComprobante());
        btnListarComp.addActionListener(e -> listarComprobantes());
        btnVerMetodos.addActionListener(e -> listarMetodosPago());
        btnLimpiar.addActionListener(e -> limpiar());
        btnVolver.addActionListener(e -> dispose());

        // Al cambiar el tipo, se sugiere el prefijo correspondiente (B001 / F001)
        cmbTipo.addActionListener(e -> sugerirNumeroComprobante());

        // Al volver a esta ventana, se actualiza la lista de pedidos pendientes
        addWindowFocusListener(new WindowAdapter() {
            @Override
            public void windowGainedFocus(WindowEvent e) {
                cargarPedidosPendientes();
            }
        });
    }

    private void configurarCombos() {
        for (MetodoPago mp : sistema.listarMetodosPago()) {
            cmbMetodo.addItem(mp);
        }
        cmbMetodo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof MetodoPago) {
                    setText(((MetodoPago) value).getNombre());
                }
                return this;
            }
        });

        cmbPedido.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Pedido) {
                    Pedido p = (Pedido) value;
                    setText(p.getCodigo() + " - Mesa #" + p.getMesa().getNumero());
                } else if (value == null) {
                    setText("(no hay pedidos pendientes)");
                }
                return this;
            }
        });
    }

    // Carga solo los pedidos PENDIENTES y conserva la selección si sigue vigente
    private void cargarPedidosPendientes() {
        Pedido seleccionado = (Pedido) cmbPedido.getSelectedItem();
        cmbPedido.removeAllItems();
        for (Pedido p : sistema.listarPedidos()) {
            if ("PENDIENTE".equals(p.getEstado())) {
                cmbPedido.addItem(p);
            }
        }
        if (seleccionado != null) {
            cmbPedido.setSelectedItem(seleccionado);
        }
    }

    // Propone el siguiente número: B001-0001, F001-0002, etc.
    private void sugerirNumeroComprobante() {
        String prefijo = "BOLETA".equals(cmbTipo.getSelectedItem()) ? "B001" : "F001";
        int siguiente = sistema.listarComprobantes().size() + 1;
        txtNumeroComp.setText(String.format("%s-%04d", prefijo, siguiente));
    }

    private void emitirComprobante() {
        try {
            String numero = txtNumeroComp.getText().trim();
            String tipo = (String) cmbTipo.getSelectedItem();
            Pedido pedido = (Pedido) cmbPedido.getSelectedItem();
            MetodoPago metodo = (MetodoPago) cmbMetodo.getSelectedItem();

            if (numero.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Ingrese el número de comprobante.");
                return;
            }
            if (pedido == null) {
                JOptionPane.showMessageDialog(this, "No hay un pedido pendiente seleccionado.");
                return;
            }
            if (metodo == null) {
                JOptionPane.showMessageDialog(this, "No hay métodos de pago disponibles.");
                return;
            }
            if (!"PENDIENTE".equals(pedido.getEstado())) {
                JOptionPane.showMessageDialog(this, "El pedido ya fue PAGADO o CANCELADO.");
                cargarPedidosPendientes();
                return;
            }

            Comprobante comp = new Comprobante(numero, tipo, pedido, metodo);
            sistema.registrarComprobante(comp);

            areaResultados.setText(comp.generarReporte()
                    + "\n\n[INFO] Pedido marcado como PAGADO y Mesa #"
                    + pedido.getMesa().getNumero() + " liberada.");

            cargarPedidosPendientes();
            sugerirNumeroComprobante();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this,
                    "Error al guardar en la base de datos:\n" + ex.getMessage()
                    + "\nReinicie el sistema para recargar el estado real.");
            ex.printStackTrace();
        }
    }

    private void listarComprobantes() {
        if (sistema.listarComprobantes().isEmpty()) {
            areaResultados.setText("No hay comprobantes emitidos en esta jornada.");
            return;
        }
        StringBuilder sb = new StringBuilder();
        double totalCaja = 0;
        sb.append("=== ARQUEO DE CAJA (COMPROBANTES EMITIDOS) ===\n");
        for (Comprobante c : sistema.listarComprobantes()) {
            sb.append(c).append("\n");
            totalCaja += c.getTotal();
        }
        sb.append(String.format("\nTOTAL RECAUDADO EN JORNADA: S/ %.2f", totalCaja));
        sb.append("\nCOMPROBANTES EMITIDOS (static): ").append(Comprobante.getContadorComprobantes());
        areaResultados.setText(sb.toString());
    }

    private void listarMetodosPago() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== MÉTODOS DE PAGO HABILITADOS ===\n");
        for (MetodoPago mp : sistema.listarMetodosPago()) {
            sb.append(mp).append("\n");
        }
        areaResultados.setText(sb.toString());
    }

    private void limpiar() {
        areaResultados.setText("");
        cmbTipo.setSelectedIndex(0);
        if (cmbMetodo.getItemCount() > 0) cmbMetodo.setSelectedIndex(0);
        cargarPedidosPendientes();
        sugerirNumeroComprobante();
    }
}