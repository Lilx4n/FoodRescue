package negocio;

import modelo.*;
import java.util.*;

/**
 * Genera reportes estadísticos sobre las donaciones del sistema.
 * Proporciona resúmenes por estado, tipo de alimento, recolector y fundación.
 */
public class GestorReportes {

    private GestorDonaciones gestorDonaciones;
    private GestorExpiracion gestorExpiracion;

    public GestorReportes(GestorDonaciones gestorDonaciones) {
        if (gestorDonaciones == null) {
            throw new IllegalArgumentException("GestorDonaciones no puede ser nulo.");
        }
        this.gestorDonaciones = gestorDonaciones;
        this.gestorExpiracion = gestorDonaciones.getGestorExpiracion();
    }


    public String generarReporteGeneral() {
        List<Donacion> todas = gestorDonaciones.listarTodas();
        if (todas.isEmpty()) {
            return "No hay donaciones registradas en el sistema.";
        }

        StringBuilder sb = new StringBuilder();
        sb.append("\n╔══════════════════════════════════════════╗\n");
        sb.append(  "║         REPORTE GENERAL - FOODRESCUE     ║\n");
        sb.append(  "╚══════════════════════════════════════════╝\n\n");

        sb.append("── RESUMEN POR ESTADO ──────────────────────\n");
        for (EstadoDonacion estado : EstadoDonacion.values()) {
            long cantidad = todas.stream()
                .filter(d -> d.getEstado() == estado).count();
            sb.append(String.format("  %-15s : %d donaciones%n", estado.getDescripcion(), cantidad));
        }

        sb.append("\n── RESUMEN POR TIPO DE ALIMENTO ────────────\n");
        Map<String, Long> porTipo = new LinkedHashMap<>();
        for (Donacion d : todas) {
            String tipo = d.getAlimento().getTipo();
            porTipo.put(tipo, porTipo.getOrDefault(tipo, 0L) + 1);
        }
        for (Map.Entry<String, Long> e : porTipo.entrySet()) {
            sb.append(String.format("  %-15s : %d donaciones%n", e.getKey(), e.getValue()));
        }

        sb.append("\n── URGENCIA ACTUAL (donaciones activas) ────\n");
        int prioritarias = 0, normales = 0, vencidas = 0;
        for (Donacion d : todas) {
            if (d.getEstado() == EstadoDonacion.PENDIENTE ||
                d.getEstado() == EstadoDonacion.EN_PROCESO) {
                GestorExpiracion.NivelUrgencia u = gestorExpiracion.determinarUrgencia(d);
                if (u == GestorExpiracion.NivelUrgencia.PRIORITARIA) prioritarias++;
                else if (u == GestorExpiracion.NivelUrgencia.NORMAL) normales++;
                else vencidas++;
            }
        }
        sb.append(String.format("  Prioritarias : %d%n", prioritarias));
        sb.append(String.format("  Normales     : %d%n", normales));
        sb.append(String.format("  Vencidas     : %d%n", vencidas));

        sb.append("\n── RECOLECTORES ────────────────────────────\n");
        for (Recolector r : gestorDonaciones.listarRecolectores()) {
            sb.append(String.format("  %-20s | Entregas: %d | %s%n",
                r.getNombre(), r.getDonacionesRealizadas(),
                r.isDisponible() ? "Disponible" : "Ocupado"));
        }

        sb.append("\n── FUNDACIONES ─────────────────────────────\n");
        for (Fundacion f : gestorDonaciones.listarFundaciones()) {
            sb.append(String.format("  %-25s | Recibido hoy: %.1f kg / %.1f kg%n",
                f.getNombre(), f.getKgRecibidosHoy(), f.getCapacidadMaxKgDiarios()));
        }

        sb.append("\n  Total donaciones registradas: ").append(todas.size()).append("\n");
        return sb.toString();
    }


    public String generarReporteDetallado() {
        List<Donacion> todas = gestorDonaciones.listarTodas();
        if (todas.isEmpty()) return "No hay donaciones registradas.";

        StringBuilder sb = new StringBuilder();
        sb.append("\n╔══════════════════════════════════════════╗\n");
        sb.append(  "║       DETALLE DE DONACIONES              ║\n");
        sb.append(  "╚══════════════════════════════════════════╝\n\n");

        for (Donacion d : todas) {
            sb.append(d.toString()).append("\n");
            sb.append("  ").append(gestorExpiracion.describir(d)).append("\n");
            sb.append("────────────────────────────────────────────\n");
        }
        return sb.toString();
    }


    public String generarReporteAlertas() {
        List<Donacion> activas = new ArrayList<>();
        for (Donacion d : gestorDonaciones.listarTodas()) {
            if (d.getEstado() == EstadoDonacion.PENDIENTE ||
                d.getEstado() == EstadoDonacion.EN_PROCESO) {
                activas.add(d);
            }
        }

        List<Donacion> vencidas = gestorExpiracion.obtenerVencidas(activas);
        List<Donacion> prioritarias = gestorExpiracion.obtenerPrioritarias(activas);

        StringBuilder sb = new StringBuilder();
        sb.append("\n╔══════════════════════════════════════════╗\n");
        sb.append(  "║           ALERTAS DE URGENCIA            ║\n");
        sb.append(  "╚══════════════════════════════════════════╝\n\n");

        sb.append("⛔ DONACIONES VENCIDAS (").append(vencidas.size()).append("):\n");
        if (vencidas.isEmpty()) {
            sb.append("  Ninguna.\n");
        } else {
            for (Donacion d : vencidas) {
                sb.append(String.format("  [%s] %s - %s%n", d.getId(), d.getDonante(), d.getAlimento().getNombre()));
            }
        }

        sb.append("\n⚠  DONACIONES PRIORITARIAS (").append(prioritarias.size()).append("):\n");
        if (prioritarias.isEmpty()) {
            sb.append("  Ninguna.\n");
        } else {
            for (Donacion d : prioritarias) {
                sb.append(String.format("  [%s] %s - %s | %.1fh restantes%n",
                    d.getId(), d.getDonante(), d.getAlimento().getNombre(),
                    gestorExpiracion.calcularHorasRestantes(d)));
            }
        }

        return sb.toString();
    }
}
