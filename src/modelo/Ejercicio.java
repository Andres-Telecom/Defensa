package modelo;

/**
 * Representa un ejercicio individual del banco de problemas de
 * ciencias basicas. Cada ejercicio pertenece a una Materia
 * (agregacion) y puede ser incluido en una RutaCritica (agregacion).
 * Es la unidad minima sobre la cual se evalua al estudiante.
 */
public class Ejercicio {

    /** Constantes de nivel de dificultad utilizadas en todo el sistema. */
    public static final String DIFICULTAD_BAJO = "BAJO";
    public static final String DIFICULTAD_MEDIO = "MEDIO";
    public static final String DIFICULTAD_ALTO = "ALTO";

    private int idEjercicio;
    private String tema;
    private String nivelDificultad; // BAJO / MEDIO / ALTO
    private String enunciado;
    private String solucionCorrecta;
    private Materia materia;

    public Ejercicio() {
    }

    public Ejercicio(int idEjercicio, String tema, String nivelDificultad,
                     String enunciado, String solucionCorrecta, Materia materia) {
        this.idEjercicio = idEjercicio;
        this.tema = tema;
        this.nivelDificultad = nivelDificultad;
        this.enunciado = enunciado;
        this.solucionCorrecta = solucionCorrecta;
        this.materia = materia;
    }

    /**
     * Compara la respuesta del estudiante con la solucion correcta.
     * Ignora mayusculas, minusculas y espacios al inicio/final.
     *
     * @param respuesta texto ingresado por el estudiante
     * @return true si la respuesta es correcta
     */
    public boolean verificarRespuesta(String respuesta) {
        if (respuesta == null || solucionCorrecta == null) {
            return false;
        }
        return respuesta.trim().equalsIgnoreCase(solucionCorrecta.trim());
    }

    /**
     * Ajusta dinamicamente el nivel de dificultad del proximo ejercicio
     * en funcion de la racha de aciertos/fallos consecutivos del
     * estudiante.
     *
     * Regla:
     *   - 3 o mas aciertos consecutivos suben el nivel un paso.
     *   - 2 o mas fallos consecutivos lo bajan un paso.
     *
     * @param aciertos racha de aciertos (negativa = fallos consecutivos)
     */
    public void ajustarDificultadDinamica(int aciertos) {
        if (aciertos >= 3) {
            if (DIFICULTAD_BAJO.equalsIgnoreCase(this.nivelDificultad)) {
                this.nivelDificultad = DIFICULTAD_MEDIO;
            } else if (DIFICULTAD_MEDIO.equalsIgnoreCase(this.nivelDificultad)) {
                this.nivelDificultad = DIFICULTAD_ALTO;
            }
        } else if (aciertos <= -2) {
            if (DIFICULTAD_ALTO.equalsIgnoreCase(this.nivelDificultad)) {
                this.nivelDificultad = DIFICULTAD_MEDIO;
            } else if (DIFICULTAD_MEDIO.equalsIgnoreCase(this.nivelDificultad)) {
                this.nivelDificultad = DIFICULTAD_BAJO;
            }
        }
    }

    @Override
    public String toString() {
        return "[" + nivelDificultad + "] " + tema + ": " + enunciado;
    }

    // Getters y setters
    public int getIdEjercicio() { return idEjercicio; }
    public void setIdEjercicio(int idEjercicio) { this.idEjercicio = idEjercicio; }

    public String getTema() { return tema; }
    public void setTema(String tema) { this.tema = tema; }

    public String getNivelDificultad() { return nivelDificultad; }
    public void setNivelDificultad(String nivelDificultad) { this.nivelDificultad = nivelDificultad; }

    public String getEnunciado() { return enunciado; }
    public void setEnunciado(String enunciado) { this.enunciado = enunciado; }

    public String getSolucionCorrecta() { return solucionCorrecta; }
    public void setSolucionCorrecta(String solucionCorrecta) { this.solucionCorrecta = solucionCorrecta; }

    public Materia getMateria() { return materia; }
    public void setMateria(Materia materia) { this.materia = materia; }
}
