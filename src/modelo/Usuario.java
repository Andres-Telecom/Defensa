package modelo;

/**
 * Superclase que representa a un usuario genérico del sistema.
 * Define las credenciales institucionales y los métodos básicos de
 * autenticación. Las clases concretas (Estudiante) heredan de aquí.
 *
 * Principios POO aplicados: Encapsulamiento (atributos privados con
 * accesores) y base de Herencia.
 */
public class Usuario {

    private int idUsuario;
    private String correoUdla;
    private String contrasena;

    public Usuario() {
    }

    public Usuario(int idUsuario, String correoUdla, String contrasena) {
        this.idUsuario = idUsuario;
        this.correoUdla = correoUdla;
        this.contrasena = contrasena;
    }

    /**
     * Verifica las credenciales contra los datos almacenados del usuario.
     *
     * @param correo correo institucional ingresado
     * @param clave  contraseña ingresada
     * @return true si las credenciales coinciden
     */
    public boolean iniciarSesion(String correo, String clave) {
        if (correo == null || clave == null) {
            return false;
        }
        return correo.equalsIgnoreCase(this.correoUdla) && clave.equals(this.contrasena);
    }

    /**
     * Cierra la sesión del usuario. En la versión consola imprime una
     * confirmación; en la versión GUI cerrará la ventana activa.
     */
    public void cerrarSesion() {
        System.out.println("Sesion cerrada para el usuario: " + this.correoUdla);
    }

    // Getters y setters
    public int getIdUsuario() { return idUsuario; }
    public void setIdUsuario(int idUsuario) { this.idUsuario = idUsuario; }

    public String getCorreoUdla() { return correoUdla; }
    public void setCorreoUdla(String correoUdla) { this.correoUdla = correoUdla; }

    public String getContrasena() { return contrasena; }
    public void setContrasena(String contrasena) { this.contrasena = contrasena; }
}
