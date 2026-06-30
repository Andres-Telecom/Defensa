package interfaz;

import modelo.Estudiante;
import modelo.Materia;
import modelo.ReporteProgreso;
import negocio.GestorDashboard;

import java.util.List;
import java.util.Scanner;

/**
 * Interfaz de consola para el panel de progreso y reportes.
 * Equivale a DashboardProgreso en la version con interfaz grafica.
 */
public class MenuDashboard {

    private final Scanner sc;
    private final GestorDashboard gestorDashboard;

    public MenuDashboard(Scanner sc, GestorDashboard gestorDashboard) {
        this.sc = sc;
        this.gestorDashboard = gestorDashboard;
    }

    /**
     * Crea el reporte inicial vinculado al estudiante (composicion).
     */
    public ReporteProgreso crearReporte(Estudiante estudiante) {
        ReporteProgreso r = gestorDashboard.crearReporte(estudiante);
        System.out.println("[OK] Reporte creado para " + estudiante.getNombres());
        return r;
    }

    /**
     * Solicita al estudiante registrar manualmente su avance por materia.
     * En produccion este dato vendria del modulo de ejercicios.
     */
    public void registrarAvanceManual(ReporteProgreso reporte, List<Materia> materias) {
        if (reporte == null) {
            System.out.println("[X] No hay reporte activo.");
            return;
        }
        System.out.println("\n========== REGISTRO DE AVANCE ==========");
        for (int i = 0; i < materias.size(); i++) {
            System.out.println("  [" + (i + 1) + "] " + materias.get(i).getNombre());
        }
        System.out.print("Seleccione materia: ");
        int idx;
        try {
            idx = Integer.parseInt(sc.nextLine().trim()) - 1;
        } catch (NumberFormatException ex) {
            System.out.println("[X] Seleccion invalida.");
            return;
        }
        if (idx < 0 || idx >= materias.size()) {
            System.out.println("[X] Materia fuera de rango.");
            return;
        }

        System.out.print("Porcentaje de avance (0-100): ");
        double porc;
        try {
            porc = Double.parseDouble(sc.nextLine().trim());
        } catch (NumberFormatException ex) {
            System.out.println("[X] Porcentaje invalido.");
            return;
        }
        if (porc < 0 || porc > 100) {
            System.out.println("[X] El porcentaje debe estar entre 0 y 100.");
            return;
        }

        gestorDashboard.registrarAvance(reporte, materias.get(idx), porc);
        System.out.println("[OK] Avance registrado.");
    }

    /**
     * Muestra en consola el dashboard de progreso completo.
     */
    public void mostrarDashboard(ReporteProgreso reporte) {
        if (reporte == null) {
            System.out.println("[X] No hay reporte activo.");
            return;
        }
        System.out.println("\n========== DASHBOARD DE PROGRESO ==========");
        System.out.println(gestorDashboard.generarResumen(reporte));

        System.out.println("\n--- Progreso por materia ---");
        if (reporte.getAvancePorMateria().isEmpty()) {
            System.out.println("(Sin avances registrados aun)");
        } else {
            for (Materia m : reporte.getAvancePorMateria().keySet()) {
                reporte.visualizarProgresoMateria(m);
            }
        }

        if (gestorDashboard.estaEnRiesgo(reporte)) {
            System.out.println("\n[!!!] ALERTA: Estudiante en riesgo academico.");
        }
    }

    /**
     * Permite simular dias de inactividad para probar las alertas.
     */
    public void simularInactividad(ReporteProgreso reporte) {
        System.out.print("Dias sin practicar a simular: ");
        try {
            int dias = Integer.parseInt(sc.nextLine().trim());
            gestorDashboard.actualizarInactividad(reporte, dias);
            System.out.println("[OK] Inactividad actualizada: " + dias + " dias.");
        } catch (NumberFormatException ex) {
            System.out.println("[X] Valor invalido.");
        }
    }
}
