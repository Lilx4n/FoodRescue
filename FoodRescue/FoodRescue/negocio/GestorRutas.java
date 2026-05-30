package negocio;

import modelo.Donacion;
import modelo.Recolector;
import modelo.EstadoDonacion;
import java.util.*;

/**
 * Gestiona la asignación óptima de rutas para los recolectores.
 * Ordena las donaciones pendientes por urgencia (PRIORITARIA primero)
 * y sugiere el orden de recolección más eficiente.
 */
public class GestorRutas {

    private GestorExpiracion gestorExpiracion;

    public GestorRutas(GestorExpiracion gestorExpiracion) {
        if (gestorExpiracion == null) {
            throw new IllegalArgumentException("GestorExpiracion no puede ser nulo.");
        }
        this.gestorExpiracion = gestorExpiracion;
    }

    public List<Donacion> ordenarPorUrgencia(List<Donacion> donaciones) {
        List<Donacion> pendientes = new ArrayList<>();

        // Solo incluir las que están en proceso o pendientes
        for (Donacion d : donaciones) {
            if (d.getEstado() == EstadoDonacion.PENDIENTE ||
                d.getEstado() == EstadoDonacion.EN_PROCESO) {
                pendientes.add(d);
            }
        }

        // Ordenar: primero vencidas, luego prioritarias, luego normales
        pendientes.sort((a, b) -> {
            int pesoA = calcularPesoUrgencia(gestorExpiracion.determinarUrgencia(a));
            int pesoB = calcularPesoUrgencia(gestorExpiracion.determinarUrgencia(b));
            return Integer.compare(pesoB, pesoA); // Descendente
        });

        return pendientes;
    }

    public Recolector sugerirRecolector(List<Recolector> recolectoresDisponibles) {
        if (recolectoresDisponibles == null || recolectoresDisponibles.isEmpty()) {
            return null;
        }
        Recolector mejor = recolectoresDisponibles.get(0);
        for (Recolector r : recolectoresDisponibles) {
            if (r.getDonacionesRealizadas() > mejor.getDonacionesRealizadas()) {
                mejor = r;
            }
        }
        return mejor;
    }

    public String generarResumenRuta(Recolector recolector, List<Donacion> donaciones) {
        if (recolector == null || donaciones == null || donaciones.isEmpty()) {
            return "No hay ruta disponible.";
        }

        List<Donacion> ordenadas = ordenarPorUrgencia(donaciones);
        StringBuilder sb = new StringBuilder();
        sb.append("=== RUTA PARA: ").append(recolector.getNombre()).append(" ===\n");

        int orden = 1;
        for (Donacion d : ordenadas) {
            GestorExpiracion.NivelUrgencia urgencia = gestorExpiracion.determinarUrgencia(d);
            sb.append(String.format("  %d. [%s] %s → %s (%.1fh restantes)\n",
                orden++,
                urgencia.getEtiqueta(),
                d.getDonante(),
                d.getFundacion().getNombre(),
                gestorExpiracion.calcularHorasRestantes(d)
            ));
        }

        return sb.toString();
    }

    //Asigna un peso numérico al nivel de urgencia para poder ordenar.

    private int calcularPesoUrgencia(GestorExpiracion.NivelUrgencia urgencia) {
        switch (urgencia) {
            case VENCIDA:     return 3;
            case PRIORITARIA: return 2;
            case NORMAL:      return 1;
            default:          return 0;
        }
    }
}
