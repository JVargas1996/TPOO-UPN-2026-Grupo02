package modelo;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Comprobante implements Reportable {
    private String numero;
    private String tipo;
    private LocalDateTime fechaEmision;
    private Pedido pedido;
    private MetodoPago metodoPago;
    private double subtotal;
    private double descuento;
    private double igv;
    private double total;

    private static int contadorComprobantes = 0;

    // ===== Constructor normal: emite un comprobante nuevo (el que usa el formulario) =====
    public Comprobante(String numero, String tipo, Pedido pedido, MetodoPago metodoPago) {
        if (numero == null || numero.isBlank()) {
            throw new IllegalArgumentException("El número de comprobante no puede estar vacío.");
        }
        if (pedido == null || pedido.getDetalles().isEmpty()) {
            throw new IllegalArgumentException("El pedido debe tener al menos un producto.");
        }
        if (metodoPago == null || !metodoPago.isActivo()) {
            throw new IllegalArgumentException("El método de pago debe estar activo.");
        }
        this.numero = numero.trim();
        this.tipo = tipo.trim().toUpperCase();
        this.fechaEmision = LocalDateTime.now();
        this.pedido = pedido;
        this.metodoPago = metodoPago;
        calcularMontos();
        this.pedido.marcarComoPagado();
        contadorComprobantes++;
    }

    // ===== Constructor de restauración desde BD (no recalcula ni toca pedido/mesa) =====
    private Comprobante(String numero, String tipo, LocalDateTime fecha, Pedido pedido,
                        MetodoPago metodoPago, double subtotal, double descuento,
                        double igv, double total) {
        this.numero = numero;
        this.tipo = tipo;
        this.fechaEmision = fecha;
        this.pedido = pedido;
        this.metodoPago = metodoPago;
        this.subtotal = subtotal;
        this.descuento = descuento;
        this.igv = igv;
        this.total = total;
        contadorComprobantes++;
    }

    public static Comprobante restaurar(String numero, String tipo, LocalDateTime fecha,
                                        Pedido pedido, MetodoPago metodoPago, double subtotal,
                                        double descuento, double igv, double total) {
        return new Comprobante(numero, tipo, fecha, pedido, metodoPago, subtotal, descuento, igv, total);
    }

    public static int getContadorComprobantes() {
        return contadorComprobantes;
    }

    private void calcularMontos() {
        this.subtotal = pedido.calcularSubtotal();
        this.descuento = pedido.calcularDescuento();
        this.total = pedido.calcularTotal();
        this.igv = total - (total / (1.0 + Configuracion.IGV));
    }

    public String getNumero() { return numero; }
    public String getTipo() { return tipo; }
    public Pedido getPedido() { return pedido; }
    public MetodoPago getMetodoPago() { return metodoPago; }
    public double getTotal() { return total; }
    public LocalDateTime getFechaEmision() { return fechaEmision; }
    public double getSubtotal() { return subtotal; }
    public double getDescuento() { return descuento; }
    public double getIgv() { return igv; }

    public String generarTextoComprobante() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        StringBuilder sb = new StringBuilder();
        sb.append("====== POLLERÍA FUEGO Y SABOR ======\n");
        sb.append(tipo).append(" N°: ").append(numero).append("\n");
        sb.append("Fecha: ").append(fechaEmision.format(fmt)).append("\n");
        sb.append("Pedido: ").append(pedido.getCodigo())
          .append(" | Mesa #").append(pedido.getMesa().getNumero()).append("\n");
        sb.append("Método de Pago: ").append(metodoPago.getNombre()).append("\n");
        sb.append("------------------------------------\n");
        for (DetallePedido d : pedido.getDetalles()) {
            sb.append(d).append("\n");
        }
        sb.append("------------------------------------\n");
        sb.append(String.format("Subtotal : S/ %.2f\n", subtotal));
        sb.append(String.format("Descuento: S/ %.2f\n", descuento));
        sb.append(String.format("IGV (18%%): S/ %.2f\n", igv));
        sb.append(String.format("TOTAL    : S/ %.2f\n", total));
        sb.append("====================================");
        return sb.toString();
    }

    @Override
    public String toString() {
        return String.format("%s (%s) | Pedido: %s | Pago: %s | Total: S/ %.2f",
                numero, tipo, pedido.getCodigo(), metodoPago.getNombre(), total);
    }

    @Override
    public String generarReporte() {
        return generarTextoComprobante();
    }
}