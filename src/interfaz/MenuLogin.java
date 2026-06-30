package interfaz;

import modelo.Estudiante;
import negocio.GestorPerfil;

import java.util.Scanner;

/**
 * Interfaz de consola para la autenticacion de usuarios.
 * Permite reintentar el ingreso en caso de credenciales o formatos incorrectos.
 */
public class MenuLogin {

    private final Scanner sc;
    private final GestorPerfil gestorPerfil;

    public MenuLogin(Scanner sc, GestorPerfil gestorPerfil) {
        this.sc = sc;
        this.gestorPerfil = gestorPerfil;
    }

    /**
     * Solicita credenciales al usuario y retorna el estudiante autenticado.
     * No sale al menú principal hasta que se autentique con éxito o el usuario decida cancelar.
     *
     * @return estudiante autenticado
     */
    public Estudiante iniciar() {
        System.out.println("\n========== INICIO DE SESION ==========");

        while (true) {
            try {
                System.out.print("Correo institucional (@udla.edu.ec): ");
                String correo = sc.nextLine().trim();

                if (correo.isEmpty()) {
                    throw new IllegalArgumentException("El correo no puede estar vacío.");
                }

                // Opcional: Aquí podrías validar si el formato contiene el @udla.edu.ec
                if (!correo.endsWith("@udla.edu.ec")) {
                    throw new IllegalArgumentException("El correo debe pertenecer al dominio @udla.edu.ec.");
                }

                System.out.print("Contraseña: ");
                String clave = sc.nextLine().trim();

                if (clave.isEmpty()) {
                    throw new IllegalArgumentException("La contraseña no puede estar vacía.");
                }

                // Intentar la autenticación con el gestor
                Estudiante e = gestorPerfil.autenticar(correo, clave);
                if (e == null) {
                    throw new SecurityException("Credenciales incorrectas.");
                }

                // Si todo sale bien, salimos del bucle y retornamos el estudiante
                System.out.println("[OK] ¡Bienvenido/a, " + e.getNombres() + "!");
                return e;

            } catch (IllegalArgumentException | SecurityException ex) {
                // Captura los errores de validación y de credenciales incorrectas
                System.out.println("[X] Error: " + ex.getMessage());
                System.out.println("Por favor, inténtelo de nuevo.");

            } finally {
                // Este bloque se ejecuta SIEMPRE, ya sea que haya fallado o que la autenticación fuera exitosa
                System.out.println("--------------------------------------");
            }
        }
    }
}