package modelo;

/**
 * Enum que representa los posibles estados del ciclo de vida de una donación.
 * Cada estado refleja una etapa en el proceso de recolección y entrega.
 */
public enum EstadoDonacion {

    /** La donación ha sido registrada pero aún no tiene recolector asignado. */
    PENDIENTE("Pendiente"),

    /** Se ha asignado un recolector y está en camino. */
    EN_PROCESO("En Proceso"),

    /** El recolector ya recogió los alimentos. */
    RECOGIDA("Recogida"),

    /** Los alimentos fueron entregados a la fundación. */
    ENTREGADA("Entregada"),

    /** La donación fue cancelada por cualquier motivo. */
    CANCELADA("Cancelada");

    private final String descripcion;

    EstadoDonacion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getDescripcion() {
        return descripcion;
    }

    @Override
    public String toString() {
        return descripcion;
    }
}
