package app;

import java.util.ArrayList;
import java.util.Scanner;

public class Principal {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        // 1. Catálogo de cursos (4 iniciales + 5 adicionales del Reto = 9 cursos)
        ArrayList<Curso> catalogo = new ArrayList<>();
        catalogo.add(new Curso("BD01", "Base de Datos 1", 4));
        catalogo.add(new Curso("POO02", "Programacion Orientada a Objetos", 5));
        catalogo.add(new Curso("MD03", "Matematica Discreta", 4));
        catalogo.add(new Curso("SO04", "Sistemas Operativos", 3));
        // 5 Cursos adicionales del Reto:
        catalogo.add(new Curso("ED05", "Electronica Digital", 4));
        catalogo.add(new Curso("AA06", "Analisis de Algoritmos", 4));
        catalogo.add(new Curso("COM07", "Comunicacion 3", 4));
        catalogo.add(new Curso("RED08", "Redes y Comunicaciones", 3));
        catalogo.add(new Curso("ARQ09", "Arquitectura de Computadoras", 4));

        // 2. Registro del estudiante y matrícula
        Estudiante estudiante = new Estudiante("N00248892", "Jhonatan Vargas", "Ingenieria de Sistemas Computacionales");
        Matricula matricula = new Matricula(estudiante);

        int opcion = 0;
        do {
            System.out.println("=================================================");
            System.out.println("   SISTEMA DE GESTION DE MATRICULA - UPN 2026   ");
            System.out.println("=================================================");
            System.out.println("1. Ver Catalogo de Cursos Disponibles (" + catalogo.size() + " cursos)");
            System.out.println("2. Matricular Curso por Codigo");
            System.out.println("3. Retirar Curso por Codigo");
            System.out.println("4. Buscar Curso en el Catalogo por Codigo (Reto)");
            System.out.println("5. Mostrar Resumen de Matricula y Creditos");
            System.out.println("6. Salir");
            System.out.print("Seleccione una opcion [1-6]: ");

            try {
                opcion = Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("(!) Error: Ingrese un numero valido.");
                continue;
            }

            switch (opcion) {
                case 1:
                    System.out.println("\n--- CATALOGO DE CURSOS DISPONIBLES ---");
                    for (Curso c : catalogo) {
                        c.mostrarCurso();
                        System.out.println("------------------------------------");
                    }
                    break;

                case 2:
                    System.out.print("\nIngrese el codigo del curso a matricular: ");
                    String codMat = scanner.nextLine().trim();
                    Curso cursoSeleccionado = null;
                    for (Curso c : catalogo) {
                        if (c.codigo.equalsIgnoreCase(codMat)) {
                            cursoSeleccionado = c;
                            break;
                        }
                    }

                    if (cursoSeleccionado != null) {
                        matricula.agregarCurso(cursoSeleccionado);
                    } else {
                        System.out.println("(!) El codigo de curso '" + codMat + "' no existe en el catalogo.");
                    }
                    break;

                case 3:
                    System.out.print("\nIngrese el codigo del curso a retirar: ");
                    String codRet = scanner.nextLine().trim();
                    matricula.retirarCurso(codRet);
                    break;

                case 4:
                    // Reto: Buscar curso en el catálogo por código
                    System.out.print("\nIngrese el codigo del curso a buscar en el catalogo: ");
                    String codBuscar = scanner.nextLine().trim();
                    boolean encontrado = false;
                    for (Curso c : catalogo) {
                        if (c.codigo.equalsIgnoreCase(codBuscar)) {
                            System.out.println("\n(+) Curso encontrado en catalogo:");
                            c.mostrarCurso();
                            encontrado = true;
                            break;
                        }
                    }
                    if (!encontrado) {
                        System.out.println("(!) El curso con codigo '" + codBuscar + "' no existe en el catalogo.");
                    }
                    break;

                case 5:
                    matricula.mostrarMatricula();
                    break;

                case 6:
                    System.out.println("\nSaliendo del sistema de matricula. ¡Sesion finalizada con exito!");
                    break;

                default:
                    System.out.println("(!) Opcion no valida. Elija un numero entre 1 y 6.");
                    break;
            }
            System.out.println();
        } while (opcion != 6);

        scanner.close();
    }
}
