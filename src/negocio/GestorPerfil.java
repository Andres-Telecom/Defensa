package negocio;

import modelo.Estudiante;
import modelo.Materia;

import java.util.ArrayList;
import java.util.List;

/**
 * Modulo 1 - Gestion de Perfil Academico (Maikel Cachimuel).
 * Responsable de la autenticacion, el registro de estudiantes y el
 * calculo del indice de carga academica en ciencias basicas.
 * Mantiene en memoria la lista de estudiantes registrados durante
 * la sesion.
 */
public class GestorPerfil {

    private List<Estudiante> estudiantes;
    private Estudiante sesionActiva;

    public GestorPerfil() {
        this.estudiantes = new ArrayList<>();
        this.sesionActiva = null;
    }

    /**
     * Registra un nuevo estudiante validando los datos y verificando
     * que la cedula no este duplicada.
     *
     * @param e estudiante a registrar
     * @return true si el registro fue exitoso
     */
    public boolean registrar(Estudiante e) {
        if (e == null || !e.registrarEstudiante()) {
            return false;
        }
        if (cedulaYaRegistrada(e.getCedula())) {
            return false;
        }
        this.estudiantes.add(e);
        return true;
    }

    private boolean cedulaYaRegistrada(String cedula) {
        for (Estudiante e : estudiantes) {
            if (e.getCedula().equals(cedula)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Autentica a un estudiante por correo y contrasena.
     *
     * @return el estudiante autenticado o null si las credenciales son incorrectas
     */
    public Estudiante autenticar(String correo, String clave) {
        for (Estudiante e : estudiantes) {
            if (e.iniciarSesion(correo, clave)) {
                this.sesionActiva = e;
                return e;
            }
        }
        return null;
    }

    /**
     * Cierra la sesion activa.
     */
    public void cerrarSesion() {
        if (sesionActiva != null) {
            sesionActiva.cerrarSesion();
            sesionActiva = null;
        }
    }

    /**
     * Calcula y actualiza el indice de carga academica del estudiante.
     *
     * @param e        estudiante objetivo
     * @param materias materias inscritas en el semestre
     * @return indice calculado en escala 1-10
     */
    public int calcularCarga(Estudiante e, List<Materia> materias) {
        if (e == null) return 0;
        return e.calcularIndiceCarga(materias);
    }

    public List<Estudiante> getEstudiantes() { return estudiantes; }
    public Estudiante getSesionActiva() { return sesionActiva; }
}
