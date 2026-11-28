package modelo;

public class MetodoPago {
    private String codigo;
    private String nombre;
    private boolean activo;

    public MetodoPago(String codigo, String nombre) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("El código del método de pago no puede estar vacío.");
        }
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre del método de pago no puede estar vacío.");
        }
        this.codigo = codigo.trim();
        this.nombre = nombre.trim();
        this.activo = true;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    @Override
    public String toString() {
        String estado = activo ? "ACTIVO" : "INACTIVO";
        return codigo + " | " + nombre + " | " + estado;
    }
}