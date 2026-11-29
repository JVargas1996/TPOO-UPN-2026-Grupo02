package vista;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.function.Function;
import javax.swing.*;

import gestor.SistemaPolleria;
import modelo.Afiliado;
import modelo.Mesa;
import modelo.Mesero;
import modelo.Pedido;
import modelo.Producto;

public class FormularioPedidos extends JFrame {
    private final SistemaPolleria sistema;

    private final JComboBox<Mesa> cmbMesa = new JComboBox<>();
    private final JComboBox<Mesero> cmbMesero = new JComboBox<>();
    private final JTextField txtDniAfiliado = new JTextField(12);
    private final JComboBox<Pedido> cmbPedido = new JComboBox<>();
    private final JComboBox<Producto> cmbProducto = new JComboBox<>();
    private final JTextField txtCantidad = new JTextField("1", 12);
    private final JTextArea areaResultados = new JTextArea();

    public FormularioPedidos(SistemaPolleria sistema) {
        this.sistema = sistema;

        setTitle("Gestión de Pedidos y Comandas - Pollería Fuego y Sabor");
        setSize(800, 620);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JLabel titulo = new JLabel("REGISTRO DE PEDIDOS Y COMANDAS", SwingConstants.CENTER);
        titulo.setFont(new Font("SansSerif", Font.BOLD, 18));
        titulo.setBorder(BorderFactory.createEmptyBorder(10, 10, 5, 10));
        add(titulo, BorderLayout.NORTH);

        configurarCombos();

        JPanel panelCampos = new JPanel(new GridLayout(6, 2, 8, 8));
        panelCampos.setBorder(BorderFactory.createTitledBorder("Datos del pedido y detalle"));
        panelCampos.add(new JLabel("Mesa (para pedido nuevo):"));
        panelCampos.add(cmbMesa);
        panelCampos.add(new JLabel("Mesero (para pedido nuevo):"));
        panelCampos.add(cmbMesero);
        panelCampos.add(new JLabel("DNI Afiliado (opcional, 8 dígitos):"));
        panelCampos.add(txtDniAfiliado);
        panelCampos.add(new JLabel("Pedido activo:"));
        panelCampos.add(cmbPedido);
        panelCampos.add(new JLabel("Producto:"));
        panelCampos.add(cmbProducto);
        panelCampos.add(new JLabel("Cantidad:"));
        panelCampos.add(txtCantidad);

        JButton btnCrear = new JButton("Crear Pedido");
        JButton btnAgregarProd = new JButton("Agregar Producto");
        JButton btnQuitarProd = new JButton("Quitar Producto");
        JButton btnVerComanda = new JButton("Ver Comanda");
        JButton btnCancelar = new JButton("Cancelar Pedido");
        JButton btnListar = new JButton("Listar Pedidos");
        JButton btnVolver = new JButton("← Volver al menú");

        JPanel panelBotones = new JPanel(new GridLayout(2, 4, 8, 8));
        panelBotones.setBorder(BorderFactory.createEmptyBorder(5, 0, 5, 0));
        panelBotones.add(btnCrear);
        panelBotones.add(btnAgregarProd);
        panelBotones.add(btnQuitarProd);
        panelBotones.add(btnVerComanda);
        panelBotones.add(btnCancelar);
        panelBotones.add(btnListar);
        panelBotones.add(btnVolver);

        JPanel panelSuperior = new JPanel(new BorderLayout(8, 8));
        panelSuperior.setBorder(BorderFactory.createEmptyBorder(0, 15, 0, 15));
        panelSuperior.add(panelCampos, BorderLayout.CENTER);
        panelSuperior.add(panelBotones, BorderLayout.SOUTH);

        areaResultados.setEditable(false);
        areaResultados.setLineWrap(true);
        areaResultados.setWrapStyleWord(true);
        JScrollPane scroll = new JScrollPane(areaResultados);
        scroll.setBorder(BorderFactory.createTitledBorder("Comanda y listado de pedidos"));
        scroll.setPreferredSize(new Dimension(760, 200));

        add(panelSuperior, BorderLayout.CENTER);
        add(scroll, BorderLayout.SOUTH);

        btnCrear.addActionListener(e -> crearPedido());
        btnAgregarProd.addActionListener(e -> agregarProducto());
        btnQuitarProd.addActionListener(e -> quitarProducto());
        btnVerComanda.addActionListener(e -> verComanda());
        btnCancelar.addActionListener(e -> cancelarPedido());
        btnListar.addActionListener(e -> listarPedidos());
        btnVolver.addActionListener(e -> dispose());
    }

    // ===== COMBOS =====

    private static <T> void configurarRenderer(JComboBox<T> combo, Function<T, String> texto, String vacio) {
        combo.setRenderer(new DefaultListCellRenderer() {
            @Override
            @SuppressWarnings("unchecked")
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                setText(value == null ? vacio : texto.apply((T) value));
                return this;
            }
        });
    }

    private void configurarCombos() {
        for (Mesa m : sistema.listarMesas()) cmbMesa.addItem(m);
        for (Mesero m : sistema.listarMeseros()) cmbMesero.addItem(m);
        for (Producto p : sistema.listarProductos()) cmbProducto.addItem(p);
        recargarPedidos(null);

        configurarRenderer(cmbMesa, m -> "Mesa #" + m.getNumero(), "(sin mesas)");
        configurarRenderer(cmbMesero, m -> m.getNombre(), "(sin meseros)");
        configurarRenderer(cmbProducto,
                p -> p.getNombre() + " - S/ " + String.format("%.2f", p.getPrecio()), "(sin productos)");
        configurarRenderer(cmbPedido,
                p -> p.getCodigo() + " - Mesa #" + p.getMesa().getNumero() + " (" + p.getEstado() + ")",
                "(no hay pedidos)");
    }

    // Recarga los pedidos y deja seleccionado el indicado (si existe)
    private void recargarPedidos(Pedido seleccionar) {
        cmbPedido.removeAllItems();
        for (Pedido p : sistema.listarPedidos()) cmbPedido.addItem(p);
        if (seleccionar != null) cmbPedido.setSelectedItem(seleccionar);
    }

    private void errorBD(RuntimeException ex) {
        JOptionPane.showMessageDialog(this,
                "Error al guardar en la base de datos:\n" + ex.getMessage()
                + "\nReinicie el sistema para recargar el estado real.");
        ex.printStackTrace();
    }

    // ===== ACCIONES =====

    private void crearPedido() {
        try {
            Mesa mesa = (Mesa) cmbMesa.getSelectedItem();
            Mesero mesero = (Mesero) cmbMesero.getSelectedItem();
            String dni = txtDniAfiliado.getText().trim();

            if (mesa == null || mesero == null) {
                JOptionPane.showMessageDialog(this, "Seleccione una mesa y un mesero.");
                return;
            }

            Afiliado af = null;
            if (!dni.isEmpty()) {
                if (!dni.matches("\\d{8}")) {
                    JOptionPane.showMessageDialog(this, "El DNI debe tener exactamente 8 dígitos.");
                    txtDniAfiliado.requestFocusInWindow();
                    return;
                }
                af = sistema.buscarAfiliado(dni);
                if (af == null) {
                    JOptionPane.showMessageDialog(this, "DNI de afiliado no encontrado. Se creará sin afiliado.");
                }
            }

            String codigo = sistema.generarCodigoPedido();
            Pedido nuevo = new Pedido(codigo, mesa, mesero);
            if (af != null) nuevo.setAfiliado(af);

            sistema.registrarPedido(nuevo);
            recargarPedidos(nuevo);
            txtDniAfiliado.setText("");
            areaResultados.setText("Pedido " + codigo + " creado (Mesa #" + mesa.getNumero()
                    + " ahora OCUPADA):\n\n" + nuevo.obtenerComanda());
        } catch (IllegalArgumentException | IllegalStateException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        } catch (RuntimeException ex) {
            errorBD(ex);
        }
    }

    private void agregarProducto() {
        try {
            Pedido pedido = (Pedido) cmbPedido.getSelectedItem();
            Producto prod = (Producto) cmbProducto.getSelectedItem();
            int cantidad = Integer.parseInt(txtCantidad.getText().trim());

            if (pedido == null) {
                JOptionPane.showMessageDialog(this, "Primero cree o seleccione un pedido.");
                return;
            }
            if (prod == null) {
                JOptionPane.showMessageDialog(this, "Seleccione un producto.");
                return;
            }
            if (cantidad < 1) {
                JOptionPane.showMessageDialog(this, "La cantidad debe ser al menos 1.");
                return;
            }

            pedido.agregarDetalle(prod, cantidad);
            sistema.guardarPedido(pedido);   // persiste detalle, stock y mesa
            areaResultados.setText("Producto agregado correctamente:\n\n" + pedido.obtenerComanda());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "La cantidad debe ser un número entero.");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        } catch (RuntimeException ex) {
            errorBD(ex);
        }
    }

    private void quitarProducto() {
        try {
            Pedido pedido = (Pedido) cmbPedido.getSelectedItem();
            Producto prod = (Producto) cmbProducto.getSelectedItem();

            if (pedido == null || prod == null) {
                JOptionPane.showMessageDialog(this, "Seleccione un pedido y un producto.");
                return;
            }
            if (pedido.eliminarDetalle(prod.getCodigo())) {
                sistema.guardarPedido(pedido);   // persiste el detalle quitado y el stock repuesto
                areaResultados.setText("Producto retirado y stock repuesto:\n\n" + pedido.obtenerComanda());
            } else {
                JOptionPane.showMessageDialog(this,
                        "No se pudo retirar el producto (no está en el pedido o el pedido ya no está pendiente).");
            }
        } catch (RuntimeException ex) {
            errorBD(ex);
        }
    }

    private void verComanda() {
        Pedido pedido = (Pedido) cmbPedido.getSelectedItem();
        if (pedido == null) {
            areaResultados.setText("No hay un pedido seleccionado.");
        } else {
            areaResultados.setText(pedido.obtenerComanda());
        }
    }

    private void cancelarPedido() {
        try {
            Pedido pedido = (Pedido) cmbPedido.getSelectedItem();
            if (pedido == null) {
                JOptionPane.showMessageDialog(this, "No hay un pedido seleccionado.");
                return;
            }
            pedido.cancelar();
            sistema.guardarPedido(pedido);   // persiste estado CANCELADO, stock y mesa libre
            recargarPedidos(pedido);
            areaResultados.setText("Pedido CANCELADO. Stock repuesto y Mesa #"
                    + pedido.getMesa().getNumero() + " liberada.");
        } catch (IllegalStateException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        } catch (RuntimeException ex) {
            errorBD(ex);
        }
    }

    private void listarPedidos() {
        if (sistema.listarPedidos().isEmpty()) {
            areaResultados.setText("No hay pedidos registrados aún.");
            return;
        }
        StringBuilder sb = new StringBuilder();
        sb.append("=== LISTADO DE PEDIDOS ===\n");
        for (Pedido p : sistema.listarPedidos()) {
            sb.append(p).append("\n");
        }
        areaResultados.setText(sb.toString());
    }
}