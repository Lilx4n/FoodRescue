package modelo;

import java.time.LocalTime;

/**
 * Representa una donación de alimentos realizada por un restaurante u hotel.
 * Asocia un alimento, un posible recolector asignado y una fundación destino.
 * Contiene el estado actual del proceso de recolección.
 */
public class Donacion {

    private static int contadorGlobal = 1;

    private String id;
    private String donante;
    private Alimento alimento;
    private Recolector recolector;
    private Fundacion fundacion;
    private EstadoDonacion estado;
    private LocalTime horaRegistro;
    private String observaciones;

    //Constructor principal de Donación.

    public Donacion(String donante, Alimento alimento, Fundacion fundacion) {
        if (donante == null || donante.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del donante no puede estar vacío.");
        }
        if (alimento == null) {
            throw new IllegalArgumentException("El alimento no puede ser nulo.");
        }
        if (fundacion == null) {
            throw new IllegalArgumentException("La fundación no puede ser nula.");
        }
        this.id = "DON-" + String.format("%03d", contadorGlobal++);
        this.donante = donante.trim();
        this.alimento = alimento;
        this.fundacion = fundacion;
        this.estado = EstadoDonacion.PENDIENTE;
        this.horaRegistro = alimento.getHoraRegistro();
        this.observaciones = "";
        this.recolector = null;
    }

    // ===================== Getters y Setters =====================

    public String getId() { return id; }

    public String getDonante() { return donante; }

    public void setDonante(String donante) {
        if (donante == null || donante.trim().isEmpty())
            throw new IllegalArgumentException("El donante no puede estar vacío.");
        this.donante = donante.trim();
    }

    public Alimento getAlimento() { return alimento; }

    public Recolector getRecolector() { return recolector; }

    //Asigna un recolector a la donación y actualiza el estado a EN_PROCESO.

    public void setRecolector(Recolector recolector) {
        if (recolector == null) {
            throw new IllegalArgumentException("El recolector no puede ser nulo.");
        }
        this.recolector = recolector;
        if (this.estado == EstadoDonacion.PENDIENTE) {
            this.estado = EstadoDonacion.EN_PROCESO;
        }
    }

    public Fundacion getFundacion() { return fundacion; }

    public EstadoDonacion getEstado() { return estado; }

    //Cambia el estado de la donación. Aplica reglas de transición válidas.

    public void setEstado(EstadoDonacion nuevoEstado) {
        if (nuevoEstado == null) {
            throw new IllegalArgumentException("El estado no puede ser nulo.");
        }
        // Validar transiciones lógicas
        if (this.estado == EstadoDonacion.ENTREGADA || this.estado == EstadoDonacion.CANCELADA) {
            throw new IllegalStateException(
                "No se puede cambiar el estado de una donación ya " + this.estado.getDescripcion().toLowerCase() + ".");
        }
        this.estado = nuevoEstado;
    }

    public LocalTime getHoraRegistro() { return horaRegistro; }

    public String getObservaciones() { return observaciones; }

    public void setObservaciones(String observaciones) {
        this.observaciones = (observaciones != null) ? observaciones.trim() : "";
    }

    //Reinicia el contador global (útil para pruebas o reinicio del sistema).

    public static void reiniciarContador() {
        contadorGlobal = 1;
    }

    @Override
    public String toString() {
        String recolectorInfo = (recolector != null) ? recolector.getNombre() : "Sin asignar";
        return String.format(
            "=== Donación %s ===\n" +
            "  Donante    : %s\n" +
            "  Alimento   : %s\n" +
            "  Fundación  : %s\n" +
            "  Recolector : %s\n" +
            "  Estado     : %s\n" +
            "  Registrada : %s\n" +
            "  Notas      : %s",
            id, donante, alimento.toString(),
            fundacion.getNombre(), recolectorInfo,
            estado.getDescripcion(), horaRegistro.toString(),
            observaciones.isEmpty() ? "Ninguna" : observaciones
        );
    }
}
