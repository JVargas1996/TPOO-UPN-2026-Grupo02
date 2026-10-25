package app;

public class Estudiante {
    String codigo;
    String nombre;
    String carrera;

    // Constructor
    public Estudiante(String codigo, String nombre, String carrera) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.carrera = carrera;
    }

    // Método para mostrar datos
    public void mostrarDatos() {
        System.out.println("Código: " + codigo);
        System.out.println("Nombre: " + nombre);
        System.out.println("Carrera: " + carrera);
    }
}
