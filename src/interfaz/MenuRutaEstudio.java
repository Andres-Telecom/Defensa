package interfaz;

import modelo.Ejercicio;
import modelo.Estudiante;
import modelo.EvaluacionDiagnostico;
import modelo.Materia;
import modelo.RutaCritica;
import negocio.GestorRutas;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Interfaz de consola para el modulo de evaluacion diagnostica y
 * generacion de ruta de estudio. Equivale a PanelRutaEstudio en la
 * version con interfaz grafica.
 */
public class MenuRutaEstudio {

    private final Scanner sc;
    private final GestorRutas gestorRutas;

    public MenuRutaEstudio(Scanner sc, GestorRutas gestorRutas) {
        this.sc = sc;
        this.gestorRutas = gestorRutas;
    }

    /**
     * Aplica la evaluacion diagnostica al estudiante: presenta las
     * preguntas y recopila las respuestas en orden.
     */
    public EvaluacionDiagnostico aplicarDiagnostico(Estudiante estudiante,
                                                    List<Ejercicio> banco,
                                                    int cantidadPreguntas) {
        System.out.println("\n========== EVALUACION DIAGNOSTICA ==========");
        if (banco == null || banco.isEmpty()) {
            System.out.println("[X] No hay ejercicios disponibles en el banco.");
            return null;
        }

        // Generar primero las preguntas para mostrarlas en orden
        EvaluacionDiagnostico ev = new EvaluacionDiagnostico(1, estudiante);
        ev.generarPreguntasAleatorias(banco, cantidadPreguntas);

        List<String> respuestas = new ArrayList<>();
        int n = 1;
        for (Ejercicio e : ev.getPreguntas()) {
            System.out.println("\nPregunta " + n + " [" + e.getNivelDificultad() + "]");
            System.out.println("Tema: " + e.getTema());
            System.out.println("Enunciado: " + e.getEnunciado());
            System.out.print("Su respuesta: ");
            String resp = sc.nextLine().trim();
            respuestas.add(resp);
            n++;
        }

        ev.evaluarConocimientos(respuestas);
        System.out.println("\n[#] Puntaje global: " +
                String.format("%.1f", ev.getPuntajeGlobal()) + "/100");
        return ev;
    }

    /**
     * Genera y muestra la ruta critica de estudio personalizada.
     */
    public RutaCritica mostrarRuta(Estudiante estudiante,
                                   EvaluacionDiagnostico ev,
                                   Materia materiaPrincipal) {
        System.out.println("\n========== RUTA DE ESTUDIO PERSONALIZADA ==========");
        RutaCritica ruta = gestorRutas.generarRuta(estudiante, ev, materiaPrincipal);
        if (ruta.getSecuencia().isEmpty()) {
            System.out.println("[!] La ruta esta vacia. Verifique que la evaluacion tenga preguntas.");
            return ruta;
        }

        System.out.println("Materia principal: " + materiaPrincipal.getNombre());
        System.out.println("Puntaje base: " +
                String.format("%.1f", ev.getPuntajeGlobal()) + "%");
        System.out.println("Total de pasos: " + ruta.getSecuencia().size());
        System.out.println("\nSecuencia recomendada:");

        int idx = 1;
        for (Ejercicio e : ruta.getSecuencia()) {
            String prefijo = e.getTema().startsWith("Refuerzo:") ? "(*)" : "(>)";
            System.out.println("  " + prefijo + " Paso " + idx + " - [" +
                    e.getNivelDificultad() + "] " + e.getTema());
            idx++;
        }
        return ruta;
    }
}
