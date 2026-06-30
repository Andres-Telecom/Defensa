package negocio;

import modelo.Ejercicio;
import modelo.Materia;

import java.util.ArrayList;
import java.util.List;

/**
 * Modulo 3 - Banco Adaptativo de Ejercicios (Mateo Garzon).
 * Administra el banco de ejercicios, valida las respuestas en tiempo
 * real y ajusta dinamicamente la dificultad del siguiente ejercicio
 * en funcion del desempeno consecutivo del estudiante.
 */
public class GestorEjercicios {

    private List<Ejercicio> banco;
    private int aciertosConsecutivos;
    private int fallosConsecutivos;
    private int totalRespuestas;
    private int totalAciertos;

    public GestorEjercicios() {
        this.banco = new ArrayList<>();
        this.aciertosConsecutivos = 0;
        this.fallosConsecutivos = 0;
        this.totalRespuestas = 0;
        this.totalAciertos = 0;
    }

    /**
     * Registra un nuevo ejercicio en el banco validando que los campos
     * obligatorios esten presentes.
     *
     * @param e ejercicio a registrar
     * @return true si el registro fue exitoso
     */
    public boolean registrarEjercicio(Ejercicio e) {
        if (e == null) return false;
        if (e.getEnunciado() == null || e.getEnunciado().trim().isEmpty()) return false;
        if (e.getSolucionCorrecta() == null || e.getSolucionCorrecta().trim().isEmpty()) return false;
        if (e.getTema() == null || e.getTema().trim().isEmpty()) return false;
        this.banco.add(e);
        return true;
    }

    /**
     * Evalua la respuesta del estudiante y actualiza los contadores
     * consecutivos de aciertos/fallos que alimentan el ajuste adaptativo.
     *
     * @param e         ejercicio actual
     * @param respuesta respuesta del estudiante
     * @return true si la respuesta fue correcta
     */
    public boolean evaluarRespuesta(Ejercicio e, String respuesta) {
        if (e == null) return false;
        totalRespuestas++;
        boolean correcta = e.verificarRespuesta(respuesta);
        if (correcta) {
            aciertosConsecutivos++;
            fallosConsecutivos = 0;
            totalAciertos++;
        } else {
            fallosConsecutivos++;
            aciertosConsecutivos = 0;
        }
        return correcta;
    }

    /**
     * Determina el nivel de dificultad recomendado para el proximo
     * ejercicio aplicando la regla adaptativa:
     *   - 3 aciertos consecutivos -> subir nivel
     *   - 2 fallos consecutivos -> bajar nivel
     *
     * @param nivelActual nivel del ejercicio actual
     * @return nivel sugerido para el siguiente
     */
    public String calcularSiguienteDificultad(String nivelActual) {
        if (aciertosConsecutivos >= 3) {
            aciertosConsecutivos = 0;
            if (Ejercicio.DIFICULTAD_BAJO.equalsIgnoreCase(nivelActual)) return Ejercicio.DIFICULTAD_MEDIO;
            if (Ejercicio.DIFICULTAD_MEDIO.equalsIgnoreCase(nivelActual)) return Ejercicio.DIFICULTAD_ALTO;
        }
        if (fallosConsecutivos >= 2) {
            fallosConsecutivos = 0;
            if (Ejercicio.DIFICULTAD_ALTO.equalsIgnoreCase(nivelActual)) return Ejercicio.DIFICULTAD_MEDIO;
            if (Ejercicio.DIFICULTAD_MEDIO.equalsIgnoreCase(nivelActual)) return Ejercicio.DIFICULTAD_BAJO;
        }
        return nivelActual;
    }

    /**
     * Filtra el banco para devolver unicamente los ejercicios que
     * coinciden con la materia y nivel proporcionados. Ambos
     * parametros son opcionales.
     */
    public List<Ejercicio> filtrar(Materia m, String nivel) {
        List<Ejercicio> resultado = new ArrayList<>();
        for (Ejercicio e : banco) {
            boolean coincideMateria = (m == null) || (e.getMateria() != null && e.getMateria().equals(m));
            boolean coincideNivel = (nivel == null) || nivel.equalsIgnoreCase(e.getNivelDificultad());
            if (coincideMateria && coincideNivel) {
                resultado.add(e);
            }
        }
        return resultado;
    }

    public List<Ejercicio> getBanco() { return banco; }
    public int getTotalRespuestas() { return totalRespuestas; }
    public int getTotalAciertos() { return totalAciertos; }

    public double getPorcentajeAciertos() {
        if (totalRespuestas == 0) return 0.0;
        return (totalAciertos * 100.0) / totalRespuestas;
    }
}
