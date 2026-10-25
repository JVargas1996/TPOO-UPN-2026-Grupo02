package app;

/**
 * Clase Persona - Implementación según Diapositiva 29 (Semana 2 TPOO)
 * Demuestra Abstracción, Encapsulamiento con métodos Get y Set.
 */
public class Persona {
    private String nombre;
    private int edad;
    private String genero;
    private String intereses;

    public Persona() {
    }

    public Persona(String nombre, int edad, String genero, String intereses) {
        this.nombre = nombre;
        setEdad(edad);
        this.genero = genero;
        this.intereses = intereses;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public int getEdad() {
        return edad;
    }

    public void setEdad(int edad) {
        if (edad < 0) {
            this.edad = 0;
        } else {
            this.edad = edad;
        }
    }

    public String getGenero() {
        return genero;
    }

    public void setGenero(String genero) {
        this.genero = genero;
    }

    public String getIntereses() {
        return intereses;
    }

    public void setIntereses(String intereses) {
        this.intereses = intereses;
    }

    public void imprimirDatos() {
        System.out.println("----------------------------------------");
        System.out.println("DATOS DE LA PERSONA:");
        System.out.println("Nombre    : " + nombre);
        System.out.println("Edad      : " + edad + " años");
        System.out.println("Género    : " + genero);
        System.out.println("Intereses : " + intereses);
        System.out.println("----------------------------------------");
    }

    @Override
    public String toString() {
        return "Persona [nombre=" + nombre + ", edad=" + edad + ", genero=" + genero + ", intereses=" + intereses + "]";
    }
}
