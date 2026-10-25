package app;

public class Curso {
    String codigo;
    String nombre;
    int creditos;

    // Constructor
    public Curso(String codigo, String nombre, int creditos) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.creditos = creditos;
    }

    // Método para mostrar curso
    public void mostrarCurso() {
        System.out.println("Código: " + codigo);
        System.out.println("Nombre: " + nombre);
        System.out.println("Créditos: " + creditos);
    }
}
