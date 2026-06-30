package interfaz;

import modelo.Ejercicio;
import modelo.Materia;
import negocio.GestorEjercicios;

import java.util.List;
import java.util.Scanner;

/**
 * Interfaz de consola para la resolucion de ejercicios con ajuste
 * dinamico de dificultad. Equivale a VentanaResolucion en la version
 * con interfaz grafica.
 */
public class MenuResolucionEjercicios {

    private final Scanner sc;
    private final GestorEjercicios gestorEjercicios;

    public MenuResolucionEjercicios(Scanner sc, GestorEjercicios gestorEjercicios) {
        this.sc = sc;
        this.gestorEjercicios = gestorEjercicios;
    }

    /**
     * Inicia una sesion interactiva de practica: presenta ejercicios
     * filtrados por materia y nivel, ajustando la dificultad segun el
     * desempeno del estudiante.
     */
    public void iniciarSesionPractica(Materia materia, String nivelInicial, int cantidad) {
        System.out.println("\n========== SESION DE PRACTICA ADAPTATIVA ==========");
        if (materia == null) {
            System.out.println("[X] Debe seleccionar una materia.");
            return;
        }

        String nivelActual = nivelInicial != null ? nivelInicial : Ejercicio.DIFICULTAD_BAJO;
        int resueltos = 0;

        while (resueltos < cantidad) {
            List<Ejercicio> disponibles = gestorEjercicios.filtrar(materia, nivelActual);
            if (disponibles.isEmpty()) {
                // Fallback: cualquier ejercicio de la materia si no hay del nivel
                disponibles = gestorEjercicios.filtrar(materia, null);
            }
            if (disponibles.isEmpty()) {
                System.out.println("[!] No hay ejercicios disponibles para " +
                        materia.getNombre() + ".");
                break;
            }

            Ejercicio e = disponibles.get(resueltos % disponibles.size());
            System.out.println("\n--- Ejercicio " + (resueltos + 1) + "/" + cantidad +
                    " [" + e.getNivelDificultad() + "] ---");
            System.out.println("Tema: " + e.getTema());
            System.out.println(e.getEnunciado());
            System.out.print("Su respuesta: ");
            String resp = sc.nextLine().trim();

            boolean correcta = gestorEjercicios.evaluarRespuesta(e, resp);
            if (correcta) {
                System.out.println("[OK] Correcto!");
            } else {
                System.out.println("[X] Incorrecto. Respuesta correcta: " + e.getSolucionCorrecta());
            }

            String nuevoNivel = gestorEjercicios.calcularSiguienteDificultad(nivelActual);
            if (!nuevoNivel.equalsIgnoreCase(nivelActual)) {
                System.out.println("(=) Nivel ajustado: " + nivelActual + " -> " + nuevoNivel);
                nivelActual = nuevoNivel;
            }
            resueltos++;
        }

        System.out.println("\n=== Resumen de la sesion ===");
        System.out.println("Total respondidos: " + gestorEjercicios.getTotalRespuestas());
        System.out.println("Aciertos: " + gestorEjercicios.getTotalAciertos());
        System.out.println("Porcentaje: " +
                String.format("%.1f", gestorEjercicios.getPorcentajeAciertos()) + "%");
    }
}
