package modelo;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Pedido implements Reportable{
    private String codigo;
    private LocalDateTime fechaHora;
    private String estado;
    private Mesa mesa;
    private Mesero mesero;
    private Afiliado afiliado;
    private ArrayList<DetallePedido> detalles;

    public Pedido(String codigo, Mesa mesa, Mesero mesero) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("El código del pedido no puede estar vacío.");
        }
        if (mesa == null || !mesa.estaLibre()) {
            throw new IllegalArgumentException("La mesa debe existir y estar LIBRE.");
        }
        if (mesero == null) {
            throw new IllegalArgumentException("Debe asignar un mesero válido.");
        }
        this.codigo = codigo.trim();
        this.fechaHora = LocalDateTime.now();
        this.estado = "PENDIENTE";
        this.mesa = mesa;
        this.mesero = mesero;
        this.detalles = new ArrayList<>();
        this.mesa.ocupar();
    }

    public String getCodigo() { return codigo; }
    public String getEstado() { return estado; }
    public Mesa getMesa() { return mesa; }
    public Mesero getMesero() { return mesero; }
    public Afiliado getAfiliado() { return afiliado; }
    public List<DetallePedido> getDetalles() { return Collections.unmodifiableList(detalles); }

    public void setAfiliado(Afiliado afiliado) {
        this.afiliado = afiliado;
    }

    public void cambiarMesa(Mesa nuevaMesa) {
        if (nuevaMesa == null || !nuevaMesa.estaLibre()) {
            throw new IllegalArgumentException("La nueva mesa debe estar LIBRE.");
        }
        this.mesa.liberar();
        this.mesa = nuevaMesa;
        this.mesa.ocupar();
    }

    public void agregarDetalle(Producto producto, int cantidad) {
        if (!"PENDIENTE".equals(estado)) {
            throw new IllegalStateException("Solo se pueden agregar productos a un pedido PENDIENTE.");
        }
        if (producto == null || !producto.isDisponible()) {
            throw new IllegalArgumentException("Producto no disponible.");
        }
        producto.descontarStock(cantidad);
        for (DetallePedido d : detalles) {
            if (d.getProducto().getCodigo().equalsIgnoreCase(producto.getCodigo())) {
                d.setCantidad(d.getCantidad() + cantidad);
                return;
            }
        }
        detalles.add(new DetallePedido(producto, cantidad));
    }

    // Sobrecarga: agrega 1 unidad
    public void agregarDetalle(Producto producto) {
        agregarDetalle(producto, 1);
    }

    public boolean eliminarDetalle(String codigoProducto) {
        if (!"PENDIENTE".equals(estado)) {
            return false;
        }
        for (int i = 0; i < detalles.size(); i++) {
            DetallePedido d = detalles.get(i);
            if (d.getProducto().getCodigo().equalsIgnoreCase(codigoProducto)) {
                d.getProducto().reponerStock(d.getCantidad());
                detalles.remove(i);
                return true;
            }
        }
        return false;
    }

    public double calcularSubtotal() {
        double suma = 0;
        for (DetallePedido d : detalles) {
            suma += d.calcularSubtotal();
        }
        return suma;
    }

    public double calcularDescuento() {
        if (afiliado == null) return 0.0;
        return afiliado.calcularDescuento(calcularSubtotal());
    }

    public double calcularTotal() {
        return calcularSubtotal() - calcularDescuento();
    }

    public void cancelar() {
        if (!"PENDIENTE".equals(estado)) {
            throw new IllegalStateException("Solo se pueden cancelar pedidos en estado PENDIENTE.");
        }
        for (DetallePedido d : detalles) {
            d.getProducto().reponerStock(d.getCantidad());
        }
        this.estado = "CANCELADO";
        this.mesa.liberar();
    }

    public void marcarComoPagado() {
        this.estado = "PAGADO";
        this.mesa.liberar();
    }

    public String obtenerComanda() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        StringBuilder sb = new StringBuilder();
        sb.append("PEDIDO: ").append(codigo).append(" | Estado: ").append(estado).append("\n");
        sb.append("Fecha: ").append(fechaHora.format(fmt)).append(" | Mesa #").append(mesa.getNumero()).append("\n");
        sb.append("Mesero: ").append(mesero.getNombre());
        if (afiliado != null) {
            sb.append(" | Afiliado: ").append(afiliado.getNombre());
        }
        sb.append("\n--- DETALLE ---\n");
        if (detalles.isEmpty()) {
            sb.append("(Sin productos aún)\n");
        } else {
            for (DetallePedido d : detalles) {
                sb.append("  * ").append(d).append("\n");
            }
        }
        sb.append(String.format("Subtotal: S/ %.2f | Desc: S/ %.2f | TOTAL: S/ %.2f",
                calcularSubtotal(), calcularDescuento(), calcularTotal()));
        return sb.toString();
    }

    @Override
    public String toString() {
        return String.format("%s | Mesa #%d | Mesero: %s | %s | Total: S/ %.2f",
                codigo, mesa.getNumero(), mesero.getNombre(), estado, calcularTotal());
    }
    
    @Override
    public String generarReporte() {
        return obtenerComanda();
    }
    
}