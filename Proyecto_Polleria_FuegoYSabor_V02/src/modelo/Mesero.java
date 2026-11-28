package modelo;

public class Mesero extends Persona {
    private String codigo;
    private String turno;

    public Mesero(String codigo, String nombre, String turno) {
        super(nombre);
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("El código del mesero no puede estar vacío.");
        }
        this.codigo = codigo.trim();
        setTurno(turno);
    }

    public String getCodigo() { return codigo; }
    public String getTurno() { return turno; }

    public void setTurno(String turno) {
        if (turno == null || turno.isBlank()) {
            throw new IllegalArgumentException("El turno no puede estar vacío.");
        }
        this.turno = turno.trim();
    }

    @Override
    public String obtenerRol() {
        return "Mesero (Turno: " + turno + ")";
    }

    @Override
    public String toString() {
        return codigo + " | " + nombre + " | " + obtenerRol();
    }
}