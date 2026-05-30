package negocio;

import modelo.Alimento;
import modelo.Donacion;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.ArrayList;

/**
 * Gestiona la lógica de expiración de donaciones.
 * Calcula dinámicamente el tiempo transcurrido y clasifica el estado
 * de urgencia de cada donación según el tipo de alimento.
 */
public class GestorExpiracion {


    private static final double UMBRAL_PRIORITARIA = 0.30;

    //Enum interno para clasificar la urgencia de una donación.

    public enum NivelUrgencia {
        PRIORITARIA("⚠ PRIORITARIA"),
        NORMAL("✓ Normal"),
        VENCIDA("✗ VENCIDA");

        private final String etiqueta;

        NivelUrgencia(String etiqueta) {
            this.etiqueta = etiqueta;
        }

        public String getEtiqueta() {
            return etiqueta;
        }

        @Override
        public String toString() {
            return etiqueta;
        }
    }

    /**
     * Calcula cuántas horas han transcurrido desde el registro del alimento
     * hasta la hora actual del sistema.*/
    public double calcularHorasTranscurridas(Alimento alimento) {
        LocalTime ahora = LocalTime.now();
        LocalTime registro = alimento.getHoraRegistro();
        long minutosTranscurridos = ChronoUnit.MINUTES.between(registro, ahora);

        // Manejo de medianoche: si es negativo, se sumó un día completo
        if (minutosTranscurridos < 0) {
            minutosTranscurridos += 24 * 60;
        }
        return minutosTranscurridos / 60.0;
    }

    //Determina el nivel de urgencia de una donación en tiempo real.

    public NivelUrgencia determinarUrgencia(Donacion donacion) {
        Alimento alimento = donacion.getAlimento();
        double horasTranscurridas = calcularHorasTranscurridas(alimento);
        int horasMaximas = alimento.getHorasVidaUtil();

        if (horasTranscurridas >= horasMaximas) {
            return NivelUrgencia.VENCIDA;
        }

        double horasRestantes = horasMaximas - horasTranscurridas;
        double porcentajeRestante = horasRestantes / horasMaximas;

        if (porcentajeRestante <= UMBRAL_PRIORITARIA) {
            return NivelUrgencia.PRIORITARIA;
        }

        return NivelUrgencia.NORMAL;
    }

    //Calcula las horas restantes antes de que el alimento expire.

    public double calcularHorasRestantes(Donacion donacion) {
        Alimento alimento = donacion.getAlimento();
        double horasTranscurridas = calcularHorasTranscurridas(alimento);
        double restantes = alimento.getHorasVidaUtil() - horasTranscurridas;
        return Math.max(0, restantes);
    }

    //Filtra y retorna únicamente las donaciones vencidas de una lista.

    public List<Donacion> obtenerVencidas(List<Donacion> donaciones) {
        List<Donacion> vencidas = new ArrayList<>();
        for (Donacion d : donaciones) {
            if (determinarUrgencia(d) == NivelUrgencia.VENCIDA) {
                vencidas.add(d);
            }
        }
        return vencidas;
    }

    //Filtra y retorna únicamente las donaciones prioritarias de una lista.

    public List<Donacion> obtenerPrioritarias(List<Donacion> donaciones) {
        List<Donacion> prioritarias = new ArrayList<>();
        for (Donacion d : donaciones) {
            if (determinarUrgencia(d) == NivelUrgencia.PRIORITARIA) {
                prioritarias.add(d);
            }
        }
        return prioritarias;
    }

    //Genera una descripción textual detallada del estado de expiración.

    public String describir(Donacion donacion) {
        NivelUrgencia urgencia = determinarUrgencia(donacion);
        double transcurridas = calcularHorasTranscurridas(donacion.getAlimento());
        double restantes = calcularHorasRestantes(donacion);
        int maximas = donacion.getAlimento().getHorasVidaUtil();

        return String.format(
            "Expiración [%s] | Tipo: %s | Tiempo: %.1fh / %dh máx | Restante: %.1fh",
            urgencia.getEtiqueta(),
            donacion.getAlimento().getTipo(),
            transcurridas,
            maximas,
            restantes
        );
    }
}
