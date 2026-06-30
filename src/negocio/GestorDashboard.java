package negocio;

import modelo.Estudiante;
import modelo.Materia;
import modelo.ReporteProgreso;

/**
 * Modulo 4 - Panel de Progreso y Reportes (David Galarza).
 * Procesa la informacion de avance del estudiante para calcular
 * porcentajes globales y disparar alertas de riesgo academico cuando
 * el rendimiento es bajo o la actividad ha cesado por varios dias.
 */
public class GestorDashboard {

    private static final int DIAS_RIESGO_INACTIVIDAD = 5;
    private static final double UMBRAL_DOMINIO = 80.0;

    /**
     * Crea (o reinicia) el reporte de progreso del estudiante.
     * Aplica el principio de composicion: el reporte se construye
     * vinculado al estudiante.
     */
    public ReporteProgreso crearReporte(Estudiante estudiante) {
        return new ReporteProgreso(1, estudiante);
    }

    /**
     * Registra el avance del estudiante en una materia especifica.
     *
     * @param reporte    reporte del estudiante
     * @param m          materia
     * @param porcentaje porcentaje de avance (0-100)
     */
    public void registrarAvance(ReporteProgreso reporte, Materia m, double porcentaje) {
        if (reporte == null || m == null) return;
        double valor = Math.max(0.0, Math.min(100.0, porcentaje));
        reporte.registrarAvance(m, valor);
    }

    /**
     * Actualiza el contador de dias sin practicar del estudiante.
     */
    public void actualizarInactividad(ReporteProgreso reporte, int dias) {
        if (reporte != null) {
            reporte.setDiasSinPracticar(Math.max(0, dias));
        }
    }

    /**
     * Genera el resumen ejecutivo del reporte con alertas y un
     * indicador textual del estado academico del estudiante.
     */
    public String generarResumen(ReporteProgreso reporte) {
        if (reporte == null) return "Sin datos de progreso.";
        StringBuilder sb = new StringBuilder();
        sb.append("=== Resumen de Progreso ===\n");
        sb.append("Rendimiento global: ")
          .append(String.format("%.1f", reporte.getPorcentajeRendimiento()))
          .append("%\n");
        sb.append("Dias sin practicar: ").append(reporte.getDiasSinPracticar()).append("\n");

        String estado;
        double rendimiento = reporte.getPorcentajeRendimiento();
        if (rendimiento >= UMBRAL_DOMINIO) {
            estado = "DOMINIO";
        } else if (rendimiento >= 60.0) {
            estado = "EN PROGRESO";
        } else {
            estado = "EN RIESGO";
        }
        sb.append("Estado: ").append(estado).append("\n");

        String alerta = reporte.generarAlertaRiesgo();
        if (alerta != null && !alerta.isEmpty()) {
            sb.append("\nAlertas:\n").append(alerta);
        }
        return sb.toString();
    }

    /**
     * Determina si el estudiante esta en riesgo academico.
     */
    public boolean estaEnRiesgo(ReporteProgreso reporte) {
        if (reporte == null) return false;
        if (reporte.getDiasSinPracticar() > DIAS_RIESGO_INACTIVIDAD) return true;
        return reporte.getPorcentajeRendimiento() > 0
                && reporte.getPorcentajeRendimiento() < 60.0;
    }
}
