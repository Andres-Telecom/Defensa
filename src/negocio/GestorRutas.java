package negocio;

import modelo.Ejercicio;
import modelo.Estudiante;
import modelo.EvaluacionDiagnostico;
import modelo.Materia;
import modelo.RutaCritica;

import java.util.List;

/**
 * Modulo 2 - Motor de Evaluacion Diagnostica y Generacion de Rutas
 * (Andres Ugsha). Coordina la aplicacion de la evaluacion diagnostica
 * y la construccion de la RutaCritica personalizada. Inserta refuerzos
 * de prerrequisitos automaticamente cuando el puntaje del estudiante
 * cae bajo el umbral definido.
 */
public class GestorRutas {

    /**
     * Umbral de puntaje bajo el cual el sistema inserta automaticamente
     * refuerzos de prerrequisitos en la ruta generada.
     */
    private static final double UMBRAL_REFUERZO = 60.0;

    /**
     * Aplica la evaluacion diagnostica al estudiante: selecciona un
     * subconjunto aleatorio de ejercicios y califica las respuestas.
     *
     * @param estudiante       estudiante evaluado
     * @param bancoEjercicios  banco completo de ejercicios disponibles
     * @param respuestas       respuestas del estudiante en orden
     * @param cantidad         cantidad de preguntas a aplicar
     * @return objeto EvaluacionDiagnostico con el resultado calculado
     */
    public EvaluacionDiagnostico aplicarDiagnostico(Estudiante estudiante,
                                                    List<Ejercicio> bancoEjercicios,
                                                    List<String> respuestas,
                                                    int cantidad) {
        EvaluacionDiagnostico ev = new EvaluacionDiagnostico(1, estudiante);
        ev.generarPreguntasAleatorias(bancoEjercicios, cantidad);
        ev.evaluarConocimientos(respuestas);
        return ev;
    }

    /**
     * Genera la ruta critica personalizada en funcion del resultado del
     * diagnostico. Si el puntaje global es bajo, inserta automaticamente
     * refuerzos de prerrequisitos al inicio de la ruta.
     *
     * @param estudiante       estudiante objetivo
     * @param evaluacion       evaluacion previamente calificada
     * @param materiaPrincipal materia sobre la que se construye la ruta
     * @return ruta critica generada
     */
    public RutaCritica generarRuta(Estudiante estudiante,
                                   EvaluacionDiagnostico evaluacion,
                                   Materia materiaPrincipal) {
        RutaCritica ruta = new RutaCritica(1, estudiante);
        ruta.generarSecuencia(evaluacion);

        if (evaluacion.getPuntajeGlobal() < UMBRAL_REFUERZO && materiaPrincipal != null) {
            ruta.insertarRefuerzoPrerrequisito(materiaPrincipal);
        }
        return ruta;
    }
}
