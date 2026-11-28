package modelo;

public class Producto {
    private String codigo;
    private String nombre;
    private double precio;
    private int stock;
    private boolean disponible;
    private Categoria categoria;
    private Proveedor proveedor;

    public Producto(String codigo, String nombre, double precio, int stock, Categoria categoria, Proveedor proveedor) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("El código del producto no puede estar vacío.");
        }
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre del producto no puede estar vacío.");
        }
        if (stock < 0) {
            throw new IllegalArgumentException("El stock inicial no puede ser negativo.");
        }
        if (categoria == null) {
            throw new IllegalArgumentException("El producto debe tener una categoría.");
        }
        this.codigo = codigo.trim();
        this.nombre = nombre.trim();
        setPrecio(precio);
        this.stock = stock;
        this.disponible = true;
        this.categoria = categoria;
        this.proveedor = proveedor;
    }

    public String getCodigo() { return codigo; }
    public String getNombre() { return nombre; }
    public double getPrecio() { return precio; }
    public int getStock() { return stock; }
    public boolean isDisponible() { return disponible; }
    public Categoria getCategoria() { return categoria; }
    public Proveedor getProveedor() { return proveedor; }

    public void setPrecio(double precio) {
        if (precio <= 0) {
            throw new IllegalArgumentException("El precio debe ser mayor a 0.");
        }
        this.precio = precio;
    }

    public void setProveedor(Proveedor proveedor) {
        this.proveedor = proveedor;
    }

    public boolean hayStock(int cantidad) {
        return cantidad > 0 && stock >= cantidad;
    }

    public boolean tieneStockBajo() {
        return stock <= Configuracion.STOCK_MINIMO;
    }
    
    public void descontarStock(int cantidad) {
        if (!hayStock(cantidad)) {
            throw new IllegalArgumentException("Stock insuficiente. Disponible: " + stock);
        }
        this.stock -= cantidad;
    }

    public void reponerStock(int cantidad) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad a reponer debe ser mayor a 0.");
        }
        this.stock += cantidad;
    }

    public void darDeBaja() {
        this.disponible = false;
    }

    @Override
    public String toString() {
        String estado = disponible ? "ACTIVO" : "BAJA";
        String alerta = tieneStockBajo() ? " [STOCK BAJO]" : "";
        return String.format("%s | %s | %s | S/ %.2f | Stock: %d%s | %s",
                codigo, nombre, categoria.getNombre(), precio, stock, alerta, estado);
    }
}