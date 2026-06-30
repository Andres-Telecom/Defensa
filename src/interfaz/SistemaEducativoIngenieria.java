package interfaz;

import modelo.Ejercicio;
import modelo.Estudiante;
import modelo.EvaluacionDiagnostico;
import modelo.Materia;
import modelo.ReporteProgreso;
import modelo.RutaCritica;
import negocio.GestorDashboard;
import negocio.GestorEjercicios;
import negocio.GestorPerfil;
import negocio.GestorRutas;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Clase principal del Sistema Educativo de Ingenieria UDLA.
 * Orquesta los cuatro modulos del sistema (Perfil, Rutas, Ejercicios,
 * Dashboard) a traves de un menu de consola.
 *
 * Alcance del sistema: estudiantes de ingenieria entre el 1er y 4to
 * semestre (etapa de ciencias basicas) de la UDLA.
 *
 * Version: Entregable N°2 - Modo Consola.
 * En el entregable final, esta clase sera reemplazada por una
 * VentanaPrincipal con interfaz grafica que invoque a los mismos
 * Gestores (separacion clara entre capa de presentacion y de negocio).
 */
public class SistemaEducativoIngenieria {

    private final Scanner sc;
    private final GestorPerfil gestorPerfil;
    private final GestorRutas gestorRutas;
    private final GestorEjercicios gestorEjercicios;
    private final GestorDashboard gestorDashboard;

    private final List<Materia> catalogoMaterias;
    private Estudiante usuarioActivo;
    private ReporteProgreso reporteActivo;
    private EvaluacionDiagnostico ultimaEvaluacion;

    public SistemaEducativoIngenieria() {
        this.sc = new Scanner(System.in);
        this.gestorPerfil = new GestorPerfil();
        this.gestorRutas = new GestorRutas();
        this.gestorEjercicios = new GestorEjercicios();
        this.gestorDashboard = new GestorDashboard();
        this.catalogoMaterias = new ArrayList<>();
        cargarDatosIniciales();
    }

    public static void main(String[] args) {
        new SistemaEducativoIngenieria().ejecutar();
    }

    private void ejecutar() {
        System.out.println("+======================================================+");
        System.out.println("|  SISTEMA EDUCATIVO DE INGENIERIA - UDLA              |");
        System.out.println("|  Ruta Critica Adaptativa en Ciencias Basicas (1-4)   |");
        System.out.println("+======================================================+");

        boolean salir = false;
        while (!salir) {
            if (usuarioActivo == null) {
                salir = !menuInicial();
            } else {
                salir = !menuPrincipal();
            }
        }
        System.out.println("\nGracias por usar el sistema. Hasta pronto!");
    }

    private boolean menuInicial() {
        System.out.println("\n----- MENU INICIAL -----");
        System.out.println("1. Iniciar sesion");
        System.out.println("2. Registrarse");
        System.out.println("0. Salir");
        System.out.print("Opcion: ");
        String op = sc.nextLine().trim();
        switch (op) {
            case "1":
                MenuLogin login = new MenuLogin(sc, gestorPerfil);
                usuarioActivo = login.iniciar();
                if (usuarioActivo != null) {
                    reporteActivo = gestorDashboard.crearReporte(usuarioActivo);
                }
                return true;
            case "2":
                MenuRegistro reg = new MenuRegistro(sc, gestorPerfil);
                Estudiante nuevo = reg.registrar();
                if (nuevo != null) {
                    System.out.println("Ahora puede iniciar sesion con sus credenciales.");
                }
                return true;
            case "0":
                return false;
            default:
                System.out.println("Opcion invalida.");
                return true;
        }
    }

    private boolean menuPrincipal() {
        System.out.println("\n----- MENU PRINCIPAL (" + usuarioActivo.getNombres() + ") -----");
        System.out.println("1. [M1] Calcular indice de carga academica");
        System.out.println("2. [M2] Realizar evaluacion diagnostica y generar ruta");
        System.out.println("3. [M3] Practicar ejercicios (adaptativo)");
        System.out.println("4. [M4] Ver dashboard de progreso");
        System.out.println("5. [M4] Registrar avance manualmente");
        System.out.println("6. [M4] Simular dias sin practicar (pruebas)");
        System.out.println("9. Cerrar sesion");
        System.out.println("0. Salir");
        System.out.print("Opcion: ");
        String op = sc.nextLine().trim();

        switch (op) {
            case "1":
                new MenuRegistro(sc, gestorPerfil).calcularCarga(usuarioActivo, catalogoMaterias);
                return true;
            case "2":
                MenuRutaEstudio rt = new MenuRutaEstudio(sc, gestorRutas);
                ultimaEvaluacion = rt.aplicarDiagnostico(usuarioActivo,
                        gestorEjercicios.getBanco(), 5);
                if (ultimaEvaluacion != null && !catalogoMaterias.isEmpty()) {
                    Materia principal = seleccionarMateria("Seleccione la materia principal de la ruta:");
                    if (principal != null) {
                        rt.mostrarRuta(usuarioActivo, ultimaEvaluacion, principal);
                        if (reporteActivo != null) {
                            // Registrar el puntaje del diagnostico como avance inicial
                            gestorDashboard.registrarAvance(reporteActivo, principal,
                                    ultimaEvaluacion.getPuntajeGlobal());
                        }
                    }
                }
                return true;
            case "3":
                MenuResolucionEjercicios mre = new MenuResolucionEjercicios(sc, gestorEjercicios);
                Materia matPractica = seleccionarMateria("Seleccione materia a practicar:");
                if (matPractica != null) {
                    mre.iniciarSesionPractica(matPractica, Ejercicio.DIFICULTAD_BAJO, 5);
                    if (reporteActivo != null) {
                        gestorDashboard.registrarAvance(reporteActivo, matPractica,
                                gestorEjercicios.getPorcentajeAciertos());
                    }
                }
                return true;
            case "4":
                new MenuDashboard(sc, gestorDashboard).mostrarDashboard(reporteActivo);
                return true;
            case "5":
                new MenuDashboard(sc, gestorDashboard).registrarAvanceManual(reporteActivo, catalogoMaterias);
                return true;
            case "6":
                new MenuDashboard(sc, gestorDashboard).simularInactividad(reporteActivo);
                return true;
            case "9":
                gestorPerfil.cerrarSesion();
                usuarioActivo = null;
                reporteActivo = null;
                return true;
            case "0":
                return false;
            default:
                System.out.println("Opcion invalida.");
                return true;
        }
    }

    private Materia seleccionarMateria(String mensaje) {
        System.out.println("\n" + mensaje);
        for (int i = 0; i < catalogoMaterias.size(); i++) {
            System.out.println("  [" + (i + 1) + "] " + catalogoMaterias.get(i));
        }
        System.out.print("Opcion: ");
        try {
            int idx = Integer.parseInt(sc.nextLine().trim()) - 1;
            if (idx >= 0 && idx < catalogoMaterias.size()) {
                return catalogoMaterias.get(idx);
            }
        } catch (NumberFormatException ex) {
            // ignorar
        }
        System.out.println("Seleccion invalida.");
        return null;
    }

    /**
     * Carga datos iniciales del catalogo de ciencias basicas (1-4 semestre)
     * de Ingenieria UDLA, banco de ejercicios y un usuario de prueba.
     * Estas materias son las que historicamente concentran los mayores
     * indices de reprobacion y deserciion en carreras de ingenieria.
     */
    private void cargarDatosIniciales() {
        // Materias de ciencias basicas (1-4 semestre) con prerrequisitos
        Materia algebra = new Materia(1, "Algebra Lineal", 1, true);
        Materia calculo1 = new Materia(2, "Calculo Diferencial", 2, true);
        Materia calculo2 = new Materia(3, "Calculo Integral", 3, true);
        Materia fisica1 = new Materia(4, "Fisica I", 2, false);
        Materia ecuaciones = new Materia(5, "Ecuaciones Diferenciales", 4, true);

        calculo1.agregarPrerrequisito(algebra);
        calculo2.agregarPrerrequisito(calculo1);
        fisica1.agregarPrerrequisito(calculo1);
        ecuaciones.agregarPrerrequisito(calculo2);

        catalogoMaterias.add(algebra);
        catalogoMaterias.add(calculo1);
        catalogoMaterias.add(calculo2);
        catalogoMaterias.add(fisica1);
        catalogoMaterias.add(ecuaciones);

        // Banco de ejercicios de prueba (cubre temas y niveles representativos)
        gestorEjercicios.registrarEjercicio(new Ejercicio(1, "Sistemas de ecuaciones",
                Ejercicio.DIFICULTAD_BAJO,
                "Resuelva: x + 2 = 5. Cuanto vale x?", "3", algebra));
        gestorEjercicios.registrarEjercicio(new Ejercicio(2, "Matrices",
                Ejercicio.DIFICULTAD_MEDIO,
                "Determinante de [[1,2],[3,4]] =", "-2", algebra));
        gestorEjercicios.registrarEjercicio(new Ejercicio(3, "Vectores",
                Ejercicio.DIFICULTAD_ALTO,
                "Producto punto de (1,2,3) y (4,5,6) =", "32", algebra));

        gestorEjercicios.registrarEjercicio(new Ejercicio(4, "Limites",
                Ejercicio.DIFICULTAD_BAJO,
                "lim x->2 de (x+3) =", "5", calculo1));
        gestorEjercicios.registrarEjercicio(new Ejercicio(5, "Derivadas",
                Ejercicio.DIFICULTAD_MEDIO,
                "Derivada de x^2 con respecto a x =", "2x", calculo1));
        gestorEjercicios.registrarEjercicio(new Ejercicio(6, "Regla de la cadena",
                Ejercicio.DIFICULTAD_ALTO,
                "Derivada de sin(x^2) (escriba solo cos(x^2)*2x sin espacios)",
                "cos(x^2)*2x", calculo1));

        gestorEjercicios.registrarEjercicio(new Ejercicio(7, "Integrales",
                Ejercicio.DIFICULTAD_BAJO,
                "Integral indefinida de 2 dx (escriba la primitiva sin constante)",
                "2x", calculo2));
        gestorEjercicios.registrarEjercicio(new Ejercicio(8, "Integrales definidas",
                Ejercicio.DIFICULTAD_MEDIO,
                "Integral de 0 a 2 de x dx =", "2", calculo2));

        gestorEjercicios.registrarEjercicio(new Ejercicio(9, "Cinematica",
                Ejercicio.DIFICULTAD_BAJO,
                "Velocidad si recorre 100 m en 10 s (en m/s) =", "10", fisica1));
        gestorEjercicios.registrarEjercicio(new Ejercicio(10, "Dinamica",
                Ejercicio.DIFICULTAD_MEDIO,
                "F=ma, si m=5kg y a=2m/s^2, F en Newtons =", "10", fisica1));

        gestorEjercicios.registrarEjercicio(new Ejercicio(11, "EDOs de primer orden",
                Ejercicio.DIFICULTAD_MEDIO,
                "Solucion general de dy/dx = 0 (escriba 'C' como constante)",
                "C", ecuaciones));

        // Usuario de prueba precargado para facilitar la demostracion
        Estudiante demo = new Estudiante(100, "demo@udla.edu.ec", "1234",
                "1712345678", "Estudiante Demo", 3);
        gestorPerfil.registrar(demo);
        System.out.println("\n[i] Usuario de prueba precargado:");
        System.out.println("    Correo: demo@udla.edu.ec   Contrasena: 1234");
    }
}
