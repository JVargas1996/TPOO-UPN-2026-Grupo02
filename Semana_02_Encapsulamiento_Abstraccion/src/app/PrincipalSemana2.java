package app;

/**
 * Clase Principal de Pruebas - Semana 2 (Encapsulamiento y Abstracción)
 * UPN - Técnicas de Programación Orientada a Objetos
 */
public class PrincipalSemana2 {
    public static void main(String[] args) {
        System.out.println("====================================================");
        System.out.println("   UPN - TÉCNICAS DE PROGRAMACIÓN ORIENTADA A OBJETOS");
        System.out.println("      SEMANA 2: ENCAPSULAMIENTO Y ABSTRACCIÓN");
        System.out.println("====================================================\n");

        // Prueba 1: Clase Circulo (según Diapositiva 22-23)
        System.out.println("--- PRUEBA 1: Clase Circulo ---");
        Circulo cir = new Circulo();
        cir.setRadio(7.2f);
        System.out.println("Radio asignado  : " + cir.getRadio());
        System.out.println("El perimetro es : " + cir.perimetro());
        System.out.println("El area es      : " + cir.area());

        // Validación de regla de negocio (radio negativo corregido a 0)
        System.out.println("\nProbando setter con valor negativo (-5.0f)...");
        cir.setRadio(-5.0f);
        System.out.println("Radio corregido por setter: " + cir.getRadio());
        System.out.println("ToString: " + cir.toString());

        // Prueba 2: Clase Persona (según Diapositiva 29)
        System.out.println("\n--- PRUEBA 2: Clase Persona ---");
        Persona p1 = new Persona("Mauricio García Camacho", 26, "Masculino", "Música, Deporte");
        Persona p2 = new Persona("Angélica Díaz Montesinos", 21, "Femenino", "Series TV, Deporte");

        p1.imprimirDatos();
        p2.imprimirDatos();

        System.out.println("\n>> Casos de prueba ejecutados satisfactoriamente con JDK 21.");
    }
}
