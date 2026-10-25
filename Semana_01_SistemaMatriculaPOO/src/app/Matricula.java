package app;

import java.util.ArrayList;

public class Matricula {
    Estudiante estudiante;
    ArrayList<Curso> cursos;

    // Constructor
    public Matricula(Estudiante estudiante) {
        this.estudiante = estudiante;
        this.cursos = new ArrayList<>();
    }

    // RF2, RF3 & Reto: Agregar curso validando no duplicados y límite de 22 créditos
    public boolean agregarCurso(Curso curso) {
        // Validación 1: Evitar duplicados
        for (Curso c : cursos) {
            if (c.codigo.equalsIgnoreCase(curso.codigo)) {
                System.out.println("(!) Aviso: El curso [" + curso.codigo + " - " + curso.nombre + "] ya está matriculado.");
                return false;
            }
        }

        // Validación 2 (Reto): Impedir superar el límite de 22 créditos
        if (calcularTotalCreditos() + curso.creditos > 22) {
            System.out.println("(!) Alerta: No se puede matricular el curso [" + curso.nombre + "].");
            System.out.println("    Superaría el límite máximo de 22 créditos (Créditos actuales: " 
                               + calcularTotalCreditos() + " + Curso: " + curso.creditos + " = " 
                               + (calcularTotalCreditos() + curso.creditos) + ").");
            return false;
        }

        cursos.add(curso);
        System.out.println("(+) Curso matriculado con éxito: " + curso.nombre);
        return true;
    }

    // RF4: Retirar curso por código
    public boolean retirarCurso(String codigoCurso) {
        for (int i = 0; i < cursos.size(); i++) {
            if (cursos.get(i).codigo.equalsIgnoreCase(codigoCurso)) {
                System.out.println("(-) Curso retirado con éxito: " + cursos.get(i).nombre);
                cursos.remove(i);
                return true;
            }
        }
        System.out.println("(!) No se encontró el curso con código '" + codigoCurso + "' en la matrícula actual.");
        return false;
    }

    // RF5: Calcular el total de créditos acumulados
    public int calcularTotalCreditos() {
        int total = 0;
        for (Curso c : cursos) {
            total += c.creditos;
        }
        return total;
    }

    // Reto: Cantidad de cursos matriculados
    public int getCantidadCursos() {
        return cursos.size();
    }

    // RF5: Mostrar resumen completo de la matrícula
    public void mostrarMatricula() {
        System.out.println("\n========================================================");
        System.out.println("                 RESUMEN DE MATRÍCULA                  ");
        System.out.println("========================================================");
        if (estudiante != null) {
            estudiante.mostrarDatos();
        }
        System.out.println("--------------------------------------------------------");
        System.out.println("Cursos Matriculados (" + cursos.size() + "):");
        if (cursos.isEmpty()) {
            System.out.println("  [Sin cursos registrados aún]");
        } else {
            for (Curso c : cursos) {
                System.out.println("  * [" + c.codigo + "] " + c.nombre + " | Créditos: " + c.creditos);
            }
        }
        System.out.println("--------------------------------------------------------");
        System.out.println("Total Cursos Matriculados: " + getCantidadCursos());
        System.out.println("Total Créditos Acumulados: " + calcularTotalCreditos() + " / 22 máx.");
        System.out.println("========================================================\n");
    }
}
