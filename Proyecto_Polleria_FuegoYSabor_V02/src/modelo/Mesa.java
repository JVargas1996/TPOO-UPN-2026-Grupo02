package modelo;

public class Mesa {
    private int numero;
    private int capacidad;
    private String estado;

    public Mesa(int numero, int capacidad) {
        if (numero <= 0) {
            throw new IllegalArgumentException("El número de mesa debe ser mayor a 0.");
        }
        if (capacidad <= 0) {
            throw new IllegalArgumentException("La capacidad debe ser mayor a 0.");
        }
        this.numero = numero;
        this.capacidad = capacidad;
        this.estado = "LIBRE";
    }

    public int getNumero() {
        return numero;
    }

    public int getCapacidad() {
        return capacidad;
    }

    public String getEstado() {
        return estado;
    }

    public boolean estaLibre() {
        return "LIBRE".equals(estado);
    }

    public void setCapacidad(int capacidad) {
        if (!estaLibre()) {
            throw new IllegalStateException("Solo se puede cambiar la capacidad cuando la mesa está LIBRE.");
        }
        if (capacidad <= 0) {
            throw new IllegalArgumentException("La capacidad debe ser mayor a 0.");
        }
        this.capacidad = capacidad;
    }

    public void ocupar() {
        this.estado = "OCUPADA";
    }

    public void liberar() {
        this.estado = "LIBRE";
    }

    @Override
    public String toString() {
        return "Mesa #" + numero + " | Capacidad: " + capacidad + " | Estado: " + estado;
    }
}