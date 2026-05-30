package modelo;

/**
 * Representa a una persona encargada de recoger las donaciones de alimentos
 * y transportarlas hasta la fundación beneficiaria.
 */
public class Recolector {

    private String id;
    private String nombre;
    private String telefono;
    private boolean disponible;
    private int donacionesRealizadas;

    //Constructor de Recolector.

    public Recolector(String id, String nombre, String telefono) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("El ID del recolector no puede estar vacío.");
        }
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del recolector no puede estar vacío.");
        }
        if (telefono == null || telefono.trim().isEmpty()) {
            throw new IllegalArgumentException("El teléfono del recolector no puede estar vacío.");
        }
        this.id = id.trim();
        this.nombre = nombre.trim();
        this.telefono = telefono.trim();
        this.disponible = true;
        this.donacionesRealizadas = 0;
    }

    // ===================== Getters y Setters =====================

    public String getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre no puede estar vacío.");
        }
        this.nombre = nombre.trim();
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        if (telefono == null || telefono.trim().isEmpty()) {
            throw new IllegalArgumentException("El teléfono no puede estar vacío.");
        }
        this.telefono = telefono.trim();
    }

    public boolean isDisponible() {
        return disponible;
    }

    public void setDisponible(boolean disponible) {
        this.disponible = disponible;
    }

    public int getDonacionesRealizadas() {
        return donacionesRealizadas;
    }

    //Incrementa el contador de donaciones entregadas exitosamente.

    public void incrementarDonaciones() {
        this.donacionesRealizadas++;
    }

    @Override
    public String toString() {
        return String.format("Recolector [%s] %s | Tel: %s | Disponible: %s | Entregas: %d",
                id, nombre, telefono, disponible ? "Sí" : "No", donacionesRealizadas);
    }
}
