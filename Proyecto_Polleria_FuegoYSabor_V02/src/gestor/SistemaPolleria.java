package gestor;

import java.util.ArrayList;
import java.util.List;

import modelo.Afiliado;
import modelo.Categoria;
import modelo.Comprobante;
import modelo.Mesa;
import modelo.Mesero;
import modelo.MetodoPago;
import modelo.Pedido;
import modelo.Persona;
import modelo.Producto;
import modelo.Proveedor;
import mysql.AfiliadoDAO;
import mysql.CategoriaDAO;
import mysql.ComprobanteDAO;
import mysql.MesaDAO;
import mysql.MeseroDAO;
import mysql.MetodoPagoDAO;
import mysql.PedidoDAO;
import mysql.ProductoDAO;
import mysql.ProveedorDAO;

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

    private final CategoriaDAO categoriaDAO = new CategoriaDAO();
    private final ProveedorDAO proveedorDAO = new ProveedorDAO();
    private final ProductoDAO productoDAO = new ProductoDAO();
    private final MesaDAO mesaDAO = new MesaDAO();
    private final MeseroDAO meseroDAO = new MeseroDAO();
    private final AfiliadoDAO afiliadoDAO = new AfiliadoDAO();
    private final MetodoPagoDAO metodoPagoDAO = new MetodoPagoDAO();
    private final PedidoDAO pedidoDAO = new PedidoDAO();
    private final ComprobanteDAO comprobanteDAO = new ComprobanteDAO();

    public SistemaPolleria() {
        categorias.addAll(categoriaDAO.listar());
        if (categorias.isEmpty()) {
            cargarDatosIniciales();   // primera ejecución: siembra la BD
        } else {
            // Orden importa: primero lo que no depende de nada, luego lo dependiente
            proveedores.addAll(proveedorDAO.listar());
            productos.addAll(productoDAO.listar(categorias, proveedores));
            mesas.addAll(mesaDAO.listar());
            meseros.addAll(meseroDAO.listar());
            afiliados.addAll(afiliadoDAO.listar());
            metodosPago.addAll(metodoPagoDAO.listar());
            pedidos.addAll(pedidoDAO.listar(mesas, meseros, afiliados, productos));
            comprobantes.addAll(comprobanteDAO.listar(pedidos, metodosPago));
        }
    }

    private void cargarDatosIniciales() {
        Categoria c1 = new Categoria("C01", "Pollos", "Pollos a la brasa y combos");
        Categoria c2 = new Categoria("C02", "Bebidas", "Gaseosas y chicha morada");
        Categoria c3 = new Categoria("C03", "Guarniciones", "Papas, ensaladas y cremas");
        for (Categoria c : new Categoria[] { c1, c2, c3 }) { categoriaDAO.insertar(c); categorias.add(c); }

        Proveedor pr1 = new Proveedor("20123456789", "Avícola San Fernando S.A.", "987654321");
        Proveedor pr2 = new Proveedor("20987654321", "Distribuidora Bebidas Perú", "912345678");
        for (Proveedor p : new Proveedor[] { pr1, pr2 }) { proveedorDAO.insertar(p); proveedores.add(p); }

        Producto[] prods = {
            new Producto("P01", "1/4 Pollo a la Brasa", 22.00, 30, c1, pr1),
            new Producto("P02", "1/2 Pollo a la Brasa", 40.00, 20, c1, pr1),
            new Producto("P03", "Pollo Entero Familiar", 75.00, 15, c1, pr1),
            new Producto("P04", "Chicha Morada 1L", 14.00, 25, c2, pr2),
            new Producto("P05", "Porción de Papas Fritas", 12.00, 18, c3, pr1)
        };
        for (Producto p : prods) { productoDAO.insertar(p); productos.add(p); }

        for (int i = 1; i <= 5; i++) { Mesa m = new Mesa(i, 4); mesaDAO.insertar(m); mesas.add(m); }

        Mesero[] ms = { new Mesero("M01", "Luis Zapata", "Mañana"), new Mesero("M02", "Victor Ramos", "Noche") };
        for (Mesero m : ms) { meseroDAO.insertar(m); meseros.add(m); }

        Afiliado[] afs = {
            new Afiliado("12345678", "Geronimo Carhuapoma", "999888777", 10.0),
            new Afiliado("87654321", "Ana García", "988777666", 10.0)
        };
        for (Afiliado a : afs) { afiliadoDAO.insertar(a); afiliados.add(a); }

        MetodoPago[] mps = {
            new MetodoPago("MP01", "Efectivo"), new MetodoPago("MP02", "Yape"),
            new MetodoPago("MP03", "Plin"), new MetodoPago("MP04", "Tarjeta")
        };
        for (MetodoPago mp : mps) { metodoPagoDAO.insertar(mp); metodosPago.add(mp); }
    }

    // --- GENERADORES ---
    public int generarNumeroMesa() {
        int max = 0;
        for (Mesa m : mesas) max = Math.max(max, m.getNumero());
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
        productoDAO.insertar(p);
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

    // Para cambios hechos directamente sobre el objeto (ej. dar de baja)
    public void guardarProducto(Producto p) { productoDAO.actualizar(p); }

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
        mesaDAO.insertar(m);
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
        afiliadoDAO.insertar(a);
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
        metodoPagoDAO.insertar(mp);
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
        pedidoDAO.guardar(p, productos);
        pedidos.add(p);
        return true;
    }

    // Llamar después de agregarDetalle / eliminarDetalle / cancelar
    public void guardarPedido(Pedido p) { pedidoDAO.guardar(p, productos); }

    public Pedido buscarPedido(String codigo) {
        for (Pedido p : pedidos) {
            if (p.getCodigo().equalsIgnoreCase(codigo)) return p;
        }
        return null;
    }

    public List<Pedido> listarPedidos() { return new ArrayList<>(pedidos); }

    // --- COMPROBANTES ---
    public boolean registrarComprobante(Comprobante c) {
        pedidoDAO.guardar(c.getPedido(), productos);   // pedido PAGADO + mesa LIBRE
        comprobanteDAO.insertar(c);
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