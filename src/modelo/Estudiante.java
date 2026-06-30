package modelo;

import java.util.ArrayList;
import java.util.List;

/**
 * Representa a un estudiante de Ingenieria cursando entre el 1er y 4to
 * semestre (etapa de ciencias basicas). Hereda credenciales y metodos
 * de autenticacion de Usuario, y agrega los atributos academicos del
 * dominio (cedula, semestre, indice de carga de ciencias basicas y
 * materias cursadas).
 *
 * Principio POO aplicado: Herencia y reutilizacion de codigo desde
 * la superclase Usuario.
 */
public class Estudiante extends Usuario {

    /** Semestre minimo aceptado (inicio de ciencias basicas). */
    public static final int SEMESTRE_MINIMO = 1;
    /** Semestre maximo aceptado (cierre de la etapa de ciencias basicas). */
    public static final int SEMESTRE_MAXIMO = 4;

    private String cedula;
    private String nombres;
    private int semestreActual;
    private int indiceCargaCiencias;
    private List<Materia> materiasCursadas;

    public Estudiante() {
        super();
        this.materiasCursadas = new ArrayList<>();
    }

    public Estudiante(int idUsuario, String correoUdla, String contrasena,
                      String cedula, String nombres, int semestreActual) {
        super(idUsuario, correoUdla, contrasena);
        this.cedula = cedula;
        this.nombres = nombres;
        this.semestreActual = semestreActual;
        this.indiceCargaCiencias = 0;
        this.materiasCursadas = new ArrayList<>();
    }

    /**
     * Valida los datos basicos del estudiante para su registro.
     * Reglas:
     *   - Cedula con exactamente 10 digitos (formato ecuatoriano).
     *   - Nombres no vacios.
     *   - Correo institucional (@udla.edu.ec).
     *   - Semestre entre 1 y 4 (alcance del sistema: ciencias basicas).
     *
     * @return true si todos los datos son validos
     */
    public boolean registrarEstudiante() {
        if (cedula == null || !cedula.matches("\\d{10}")) return false;
        if (nombres == null || nombres.trim().isEmpty()) return false;
        if (getCorreoUdla() == null || !getCorreoUdla().contains("@udla.edu.ec")) return false;
        if (semestreActual < SEMESTRE_MINIMO || semestreActual > SEMESTRE_MAXIMO) return false;
        return true;
    }

    /**
     * Calcula el indice de carga academica en escala 1-10 a partir de
     * las materias inscritas. Las materias filtro suman peso adicional
     * porque historicamente concentran los indices mas altos de
     * reprobacion en ciencias basicas.
     *
     * @param materias lista de materias inscritas en el semestre
     * @return indice de carga en escala 1-10
     */
    public int calcularIndiceCarga(List<Materia> materias) {
        if (materias == null || materias.isEmpty()) {
            this.indiceCargaCiencias = 0;
            return 0;
        }
        int suma = 0;
        for (Materia m : materias) {
            int peso = m.getNivelSemestre();
            if (m.isEsMateriaFiltro()) {
                peso += 2; // las materias filtro elevan la carga percibida
            }
            suma += peso;
        }
        // Normalizacion a escala 1-10 (hasta 6 materias por semestre tipico)
        int indice = Math.min(10, suma / Math.max(1, materias.size()) + materias.size());
        this.indiceCargaCiencias = indice;
        return indice;
    }

    public void agregarMateria(Materia m) {
        if (m != null && !this.materiasCursadas.contains(m)) {
            this.materiasCursadas.add(m);
        }
    }

    // Getters y setters
    public String getCedula() { return cedula; }
    public void setCedula(String cedula) { this.cedula = cedula; }

    public String getNombres() { return nombres; }
    public void setNombres(String nombres) { this.nombres = nombres; }

    public int getSemestreActual() { return semestreActual; }
    public void setSemestreActual(int semestreActual) { this.semestreActual = semestreActual; }

    public int getIndiceCargaCiencias() { return indiceCargaCiencias; }
    public void setIndiceCargaCiencias(int indiceCargaCiencias) { this.indiceCargaCiencias = indiceCargaCiencias; }

    public List<Materia> getMateriasCursadas() { return materiasCursadas; }
    public void setMateriasCursadas(List<Materia> materiasCursadas) { this.materiasCursadas = materiasCursadas; }
}
