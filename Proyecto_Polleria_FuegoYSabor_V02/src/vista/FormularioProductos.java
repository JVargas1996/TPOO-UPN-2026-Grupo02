package vista;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.*;

import gestor.SistemaPolleria;
import modelo.Categoria;
import modelo.Producto;

public class FormularioProductos extends JFrame {
    private final SistemaPolleria sistema;

    private final JTextField txtCodigo = new JTextField(15);
    private final JTextField txtNombre = new JTextField(15);
    private final JTextField txtPrecio = new JTextField(15);
    private final JTextField txtStock = new JTextField(15);
    private final JComboBox<Categoria> cmbCategoria = new JComboBox<>();
    private final JTextArea areaResultados = new JTextArea();

    public FormularioProductos(SistemaPolleria sistema) {
        this.sistema = sistema;

        setTitle("Gestión de Productos - Pollería Fuego y Sabor");
        setSize(760, 580);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JLabel titulo = new JLabel("GESTIÓN DE CARTA Y PRODUCTOS", SwingConstants.CENTER);
        titulo.setFont(new Font("SansSerif", Font.BOLD, 18));
        titulo.setBorder(BorderFactory.createEmptyBorder(10, 10, 5, 10));
        add(titulo, BorderLayout.NORTH);

        for (Categoria c : sistema.listarCategorias()) {
            cmbCategoria.addItem(c);
        }
        cmbCategoria.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Categoria) {
                    setText(((Categoria) value).getNombre());
                }
                return this;
            }
        });

        JPanel panelCampos = new JPanel(new GridLayout(5, 2, 8, 8));
        panelCampos.setBorder(BorderFactory.createTitledBorder("Datos del producto"));
        panelCampos.add(new JLabel("Código (ej. P06):"));
        panelCampos.add(txtCodigo);
        panelCampos.add(new JLabel("Nombre:"));
        panelCampos.add(txtNombre);
        panelCampos.add(new JLabel("Precio (S/):"));
        panelCampos.add(txtPrecio);
        panelCampos.add(new JLabel("Stock inicial:"));
        panelCampos.add(txtStock);
        panelCampos.add(new JLabel("Categoría:"));
        panelCampos.add(cmbCategoria);

        JButton btnRegistrar = new JButton("Registrar");
        JButton btnBuscar = new JButton("Buscar");
        JButton btnListar = new JButton("Listar Carta");
        JButton btnDarBaja = new JButton("Dar de Baja");
        JButton btnLimpiar = new JButton("Limpiar");
        JButton btnVolver = new JButton("← Volver al menú");

        JPanel panelBotones = new JPanel(new GridLayout(2, 3, 8, 8));
        panelBotones.setBorder(BorderFactory.createEmptyBorder(5, 0, 5, 0));
        panelBotones.add(btnRegistrar);
        panelBotones.add(btnBuscar);
        panelBotones.add(btnListar);
        panelBotones.add(btnDarBaja);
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
        scroll.setBorder(BorderFactory.createTitledBorder("Carta de productos"));
        scroll.setPreferredSize(new Dimension(720, 200));

        add(panelSuperior, BorderLayout.CENTER);
        add(scroll, BorderLayout.SOUTH);

        btnRegistrar.addActionListener(e -> registrar());
        btnBuscar.addActionListener(e -> buscar());
        btnListar.addActionListener(e -> listar());
        btnDarBaja.addActionListener(e -> darDeBaja());
        btnLimpiar.addActionListener(e -> limpiar());
        btnVolver.addActionListener(e -> dispose());

        listar();
    }

    private void errorBD(RuntimeException ex) {
        JOptionPane.showMessageDialog(this,
                "Error al guardar en la base de datos:\n" + ex.getMessage()
                + "\nReinicie el sistema para recargar el estado real.");
        ex.printStackTrace();
    }

    private void registrar() {
        try {
            String codigo = txtCodigo.getText().trim().toUpperCase();
            String nombre = txtNombre.getText().trim();

            if (!codigo.matches("P\\d{2,}")) {
                JOptionPane.showMessageDialog(this,
                        "Código inválido. Debe tener el formato P seguido de números (ej. P06).");
                txtCodigo.requestFocusInWindow();
                return;
            }
            if (nombre.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Ingrese el nombre del producto.");
                return;
            }

            double precio = Double.parseDouble(txtPrecio.getText().trim());
            int stock = Integer.parseInt(txtStock.getText().trim());

            if (precio <= 0) {
                JOptionPane.showMessageDialog(this, "El precio debe ser mayor que 0.");
                return;
            }
            if (stock < 0) {
                JOptionPane.showMessageDialog(this, "El stock no puede ser negativo.");
                return;
            }

            Categoria cat = (Categoria) cmbCategoria.getSelectedItem();
            if (cat == null) {
                JOptionPane.showMessageDialog(this, "No hay categorías disponibles.");
                return;
            }

            Producto nuevo = new Producto(codigo, nombre, precio, stock, cat, null);
            if (sistema.registrarProducto(nuevo)) {
                areaResultados.setText("Producto registrado:\n" + nuevo);
                limpiarCampos();
            } else {
                JOptionPane.showMessageDialog(this, "Ya existe un producto con el código " + codigo);
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Precio y Stock deben ser valores numéricos válidos.");
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        } catch (RuntimeException ex) {
            errorBD(ex);
        }
    }

    private void buscar() {
        String codigo = txtCodigo.getText().trim();
        if (codigo.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Ingrese el código del producto a buscar.");
            return;
        }
        Producto p = sistema.buscarProducto(codigo);
        if (p == null) {
            areaResultados.setText("No se encontró el producto con código: " + codigo);
        } else {
            txtNombre.setText(p.getNombre());
            txtPrecio.setText(String.valueOf(p.getPrecio()));
            txtStock.setText(String.valueOf(p.getStock()));
            cmbCategoria.setSelectedItem(p.getCategoria());
            areaResultados.setText("Producto encontrado:\n" + p);
        }
    }

    private void listar() {
        List<Producto> lista = sistema.listarProductos();
        StringBuilder sb = new StringBuilder();
        sb.append("CÓDIGO | NOMBRE | CATEGORÍA | PRECIO | STOCK | ESTADO\n");
        sb.append("----------------------------------------------------------------------\n");
        for (Producto p : lista) {
            sb.append(p).append("\n");
        }
        areaResultados.setText(sb.toString());
    }

    private void darDeBaja() {
        try {
            String codigo = txtCodigo.getText().trim();
            Producto p = sistema.buscarProducto(codigo);
            if (p == null) {
                JOptionPane.showMessageDialog(this, "Producto no encontrado.");
                return;
            }
            p.darDeBaja();
            sistema.guardarProducto(p);   // persiste el cambio en MySQL
            areaResultados.setText("Producto dado de baja:\n" + p);
        } catch (RuntimeException ex) {
            errorBD(ex);
        }
    }

    private void limpiarCampos() {
        txtCodigo.setText("");
        txtNombre.setText("");
        txtPrecio.setText("");
        txtStock.setText("");
        if (cmbCategoria.getItemCount() > 0) cmbCategoria.setSelectedIndex(0);
        txtCodigo.requestFocusInWindow();
    }

    private void limpiar() {
        limpiarCampos();
        areaResultados.setText("");
    }
}