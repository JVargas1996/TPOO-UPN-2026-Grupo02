package gestor;

import java.util.ArrayList;
import java.util.List;
import modelo.*;

import modelo.Afiliado;
import modelo.Categoria;
import modelo.Comprobante;
import modelo.Mesa;
import modelo.Mesero;
import modelo.MetodoPago;
import modelo.Pedido;
import modelo.Producto;
import modelo.Proveedor;

public class SistemaPolleria {
    private final List<Categoria> categorias = new ArrayList<>();
    private final List<Proveedor> proveedores = new ArrayList<>();
    private final List<Producto> productos = new ArrayList<>();
    private final List<Mesa> mesas = new ArrayList<>();
    private final List<Mesero> meseros = new ArrayList<>();
    private final List<Afiliado> afiliados = new ArrayList<>();
    private final List<MetodoPago> metodosPago = new ArrayList<>();
    private final List<Pedido> pedidos = new ArrayList<>();
    private final List<Comprobante> comprobantes = new ArrayList<>();

    public SistemaPolleria() {
        cargarDatosIniciales();
    }

    private void cargarDatosIniciales() {
        Categoria c1 = new Categoria("C01", "Pollos", "Pollos a la brasa y combos");
        Categoria c2 = new Categoria("C02", "Bebidas", "Gaseosas y chicha morada");
        Categoria c3 = new Categoria("C03", "Guarniciones", "Papas, ensaladas y cremas");
        categorias.add(c1);
        categorias.add(c2);
        categorias.add(c3);

        Proveedor pr1 = new Proveedor("20123456789", "Avícola San Fernando S.A.", "987654321");
        Proveedor pr2 = new Proveedor("20987654321", "Distribuidora Bebidas Perú", "912345678");
        proveedores.add(pr1);
        proveedores.add(pr2);

        productos.add(new Producto("P01", "1/4 Pollo a la Brasa", 22.00, 30, c1, pr1));
        productos.add(new Producto("P02", "1/2 Pollo a la Brasa", 40.00, 20, c1, pr1));
        productos.add(new Producto("P03", "Pollo Entero Familiar", 75.00, 15, c1, pr1));
        productos.add(new Producto("P04", "Chicha Morada 1L", 14.00, 25, c2, pr2));
        productos.add(new Producto("P05", "Porción de Papas Fritas", 12.00, 18, c3, pr1));

        for (int i = 1; i <= 5; i++) {
            mesas.add(new Mesa(i, 4));
        }

        meseros.add(new Mesero("M01", "Luis Zapata", "Mañana"));
        meseros.add(new Mesero("M02", "Victor Ramos", "Noche"));

        afiliados.add(new Afiliado("12345678", "Geronimo Carhuapoma", "999888777", 10.0));
        afiliados.add(new Afiliado("87654321", "Ana García", "988777666", 10.0));

        metodosPago.add(new MetodoPago("MP01", "Efectivo"));
        metodosPago.add(new MetodoPago("MP02", "Yape"));
        metodosPago.add(new MetodoPago("MP03", "Plin"));
        metodosPago.add(new MetodoPago("MP04", "Tarjeta"));
    }
    
    public int generarNumeroMesa() {
        int max = 0;
        for (Mesa m : mesas) {
            max = Math.max(max, m.getNumero());
        }
        return max + 1;
    }
    
    public String generarCodigoPedido() {
        int max = 0;
        for (Pedido p : pedidos) {
            try {
                max = Math.max(max, Integer.parseInt(p.getCodigo().replaceAll("\\D", "")));
            } catch (NumberFormatException ignored) {}
        }
        return String.format("PED-%02d", max + 1);
    }

    // --- PRODUCTOS ---
    public boolean registrarProducto(Producto p) {
        if (buscarProducto(p.getCodigo()) != null) return false;
        productos.add(p);
        return true;
    }

    public Producto buscarProducto(String codigo) {
        for (Producto p : productos) {
            if (p.getCodigo().equalsIgnoreCase(codigo)) return p;
        }
        return null;
    }

    public List<Producto> listarProductos() { return new ArrayList<>(productos); }

    // --- CATEGORÍAS ---
    public Categoria buscarCategoria(String codigo) {
        for (Categoria c : categorias) {
            if (c.getCodigo().equalsIgnoreCase(codigo)) return c;
        }
        return null;
    }

    public List<Categoria> listarCategorias() { return new ArrayList<>(categorias); }

    // --- MESAS ---
    public boolean registrarMesa(Mesa m) {
        if (buscarMesa(m.getNumero()) != null) return false;
        mesas.add(m);
        return true;
    }

    public Mesa buscarMesa(int numero) {
        for (Mesa m : mesas) {
            if (m.getNumero() == numero) return m;
        }
        return null;
    }

    public List<Mesa> listarMesas() { return new ArrayList<>(mesas); }

    // --- MESEROS ---
    public Mesero buscarMesero(String codigo) {
        for (Mesero m : meseros) {
            if (m.getCodigo().equalsIgnoreCase(codigo)) return m;
        }
        return null;
    }

    public List<Mesero> listarMeseros() { return new ArrayList<>(meseros); }

    // --- AFILIADOS ---
    public boolean registrarAfiliado(Afiliado a) {
        if (buscarAfiliado(a.getDni()) != null) return false;
        afiliados.add(a);
        return true;
    }

    public Afiliado buscarAfiliado(String dni) {
        for (Afiliado a : afiliados) {
            if (a.getDni().equalsIgnoreCase(dni)) return a;
        }
        return null;
    }

    public List<Afiliado> listarAfiliados() { return new ArrayList<>(afiliados); }

    // --- MÉTODOS DE PAGO ---
    public boolean registrarMetodoPago(MetodoPago mp) {
        if (buscarMetodoPago(mp.getCodigo()) != null) return false;
        metodosPago.add(mp);
        return true;
    }

    public MetodoPago buscarMetodoPago(String codigo) {
        for (MetodoPago mp : metodosPago) {
            if (mp.getCodigo().equalsIgnoreCase(codigo)) return mp;
        }
        return null;
    }

    public List<MetodoPago> listarMetodosPago() { return new ArrayList<>(metodosPago); }

    // --- PEDIDOS ---
    public boolean registrarPedido(Pedido p) {
        if (buscarPedido(p.getCodigo()) != null) return false;
        pedidos.add(p);
        return true;
    }

    public Pedido buscarPedido(String codigo) {
        for (Pedido p : pedidos) {
            if (p.getCodigo().equalsIgnoreCase(codigo)) return p;
        }
        return null;
    }

    public List<Pedido> listarPedidos() { return new ArrayList<>(pedidos); }

    // --- COMPROBANTES ---
    public boolean registrarComprobante(Comprobante c) {
        comprobantes.add(c);
        return true;
    }

    public List<Comprobante> listarComprobantes() { return new ArrayList<>(comprobantes); }

 // --- POLIMORFISMO (Persona: Meseros y Afiliados) ---
    public List<Persona> listarPersonas() {
        List<Persona> personas = new ArrayList<>();
        personas.addAll(meseros);
        personas.addAll(afiliados);
        return personas;
    }
}