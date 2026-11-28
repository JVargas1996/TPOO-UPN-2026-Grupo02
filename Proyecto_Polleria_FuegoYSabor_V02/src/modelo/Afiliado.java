package modelo;

public class Afiliado extends Persona {
    private String dni;
    private String telefono;
    private double porcentajeDescuento;

    public Afiliado(String dni, String nombre, String telefono, double porcentajeDescuento) {
        super(nombre);
        if (dni == null || !dni.trim().matches("\\d{8}")) {
            throw new IllegalArgumentException("El DNI debe tener exactamente 8 dígitos numéricos.");
        }
        this.dni = dni.trim();
        setTelefono(telefono);
        setPorcentajeDescuento(porcentajeDescuento);
    }

    public String getDni() { return dni; }
    public String getTelefono() { return telefono; }
    public double getPorcentajeDescuento() { return porcentajeDescuento; }

    public void setTelefono(String telefono) {
        if (telefono == null || telefono.isBlank()) {
            throw new IllegalArgumentException("El teléfono no puede estar vacío.");
        }
        this.telefono = telefono.trim();
    }

    public void setPorcentajeDescuento(double porcentaje) {
        if (porcentaje < 0 || porcentaje > 100) {
            throw new IllegalArgumentException("El porcentaje de descuento debe estar entre 0 y 100.");
        }
        this.porcentajeDescuento = porcentaje;
    }

    public double calcularDescuento(double subtotal) {
        return subtotal * (porcentajeDescuento / 100.0);
    }

    @Override
    public String obtenerRol() {
        return "Cliente Afiliado (Desc: " + porcentajeDescuento + "%)";
    }

    @Override
    public String toString() {
        return "DNI: " + dni + " | " + nombre + " | Tel: " + telefono + " | " + obtenerRol();
    }
}