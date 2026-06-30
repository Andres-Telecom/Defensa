package interfaz;

import modelo.Estudiante;
import modelo.Materia;
import negocio.GestorPerfil;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Interfaz de consola para el registro de nuevos estudiantes y
 * calculo del indice de carga academica. Equivale a VentanaRegistro
 * en la version con interfaz grafica.
 */
public class MenuRegistro {

    private final Scanner sc;
    private final GestorPerfil gestorPerfil;
    private static int contadorId = 100;

    public MenuRegistro(Scanner sc, GestorPerfil gestorPerfil) {
        this.sc = sc;
        this.gestorPerfil = gestorPerfil;
    }

    /**
     * Solicita los datos del nuevo estudiante con validacion campo a campo.
     *
     * @return estudiante registrado o null si los datos son invalidos
     */
    public Estudiante registrar() {
        System.out.println("\n========== REGISTRO DE ESTUDIANTE ==========");

        System.out.print("Cedula (10 digitos): ");
        String cedula = sc.nextLine().trim();
        if (cedula.length() != 10 || !cedula.matches("\\d{10}")) {
            System.out.println("[X] La cedula debe tener exactamente 10 digitos numericos.");
            return null;
        }

        System.out.print("Nombres completos: ");
        String nombres = sc.nextLine().trim();
        if (nombres.isEmpty()) {
            System.out.println("[X] El nombre no puede estar vacio.");
            return null;
        }

        System.out.print("Correo UDLA: ");
        String correo = sc.nextLine().trim();
        if (!correo.contains("@udla.edu.ec")) {
            System.out.println("[X] El correo debe ser institucional (@udla.edu.ec).");
            return null;
        }

        System.out.print("Contrasena (min. 4 caracteres): ");
        String clave = sc.nextLine().trim();
        if (clave.length() < 4) {
            System.out.println("[X] La contrasena debe tener al menos 4 caracteres.");
            return null;
        }

        System.out.print("Semestre actual (1-4, etapa de ciencias basicas): ");
        int semestre;
        try {
            semestre = Integer.parseInt(sc.nextLine().trim());
        } catch (NumberFormatException ex) {
            System.out.println("[X] El semestre debe ser un numero entero.");
            return null;
        }
        if (semestre < Estudiante.SEMESTRE_MINIMO || semestre > Estudiante.SEMESTRE_MAXIMO) {
            System.out.println("[X] El semestre debe estar entre " + Estudiante.SEMESTRE_MINIMO +
                    " y " + Estudiante.SEMESTRE_MAXIMO + " (etapa de ciencias basicas).");
            return null;
        }

        Estudiante e = new Estudiante(contadorId++, correo, clave, cedula, nombres, semestre);

        if (!gestorPerfil.registrar(e)) {
            System.out.println("[X] No se pudo registrar al estudiante. " +
                    "Verifique que la cedula no este duplicada y los datos sean validos.");
            return null;
        }

        System.out.println("[OK] Estudiante registrado exitosamente con ID: " + e.getIdUsuario());
        return e;
    }

    /**
     * Calcula y muestra el indice de carga academica del estudiante
     * a partir de las materias seleccionadas.
     */
    public void calcularCarga(Estudiante e, List<Materia> catalogo) {
        System.out.println("\n========== CALCULO DE CARGA ACADEMICA ==========");
        System.out.println("Materias disponibles:");
        for (int i = 0; i < catalogo.size(); i++) {
            System.out.println("  [" + (i + 1) + "] " + catalogo.get(i));
        }
        System.out.print("Ingrese los numeros de las materias inscritas separados por coma: ");
        String entrada = sc.nextLine().trim();
        if (entrada.isEmpty()) {
            System.out.println("[X] Debe seleccionar al menos una materia.");
            return;
        }

        List<Materia> seleccion = new ArrayList<>();
        for (String parte : entrada.split(",")) {
            try {
                int idx = Integer.parseInt(parte.trim()) - 1;
                if (idx >= 0 && idx < catalogo.size()) {
                    seleccion.add(catalogo.get(idx));
                }
            } catch (NumberFormatException ex) {
                // ignora tokens no numericos
            }
        }

        if (seleccion.isEmpty()) {
            System.out.println("[X] Ninguna materia valida seleccionada.");
            return;
        }

        for (Materia m : seleccion) {
            e.agregarMateria(m);
        }

        int indice = gestorPerfil.calcularCarga(e, seleccion);
        System.out.println("\n[#] Indice de carga academica: " + indice + "/10");
        if (indice >= 8) {
            System.out.println("[!] Carga alta. Se reducira la cantidad de temas semanales recomendados.");
        } else if (indice >= 5) {
            System.out.println("[i] Carga media. Cantidad estandar de temas recomendados.");
        } else {
            System.out.println("[OK] Carga baja. Puede asumir temas adicionales.");
        }
    }
}
