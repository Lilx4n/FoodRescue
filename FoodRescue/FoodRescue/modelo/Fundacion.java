package modelo;

/**
 * Representa una fundación beneficiaria que recibe las donaciones de alimentos.
 * Cada fundación tiene una capacidad máxima de recepción diaria (en kg).
 */
public class Fundacion {

    private String id;
    private String nombre;
    private String direccion;
    private String telefono;
    private double capacidadMaxKgDiarios;
    private double kgRecibidosHoy;

    //Constructor de Fundación.

    public Fundacion(String id, String nombre, String direccion, String telefono, double capacidadMaxKgDiarios) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("El ID de la fundación no puede estar vacío.");
        }
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre de la fundación no puede estar vacío.");
        }
        if (direccion == null || direccion.trim().isEmpty()) {
            throw new IllegalArgumentException("La dirección no puede estar vacía.");
        }
        if (capacidadMaxKgDiarios <= 0) {
            throw new IllegalArgumentException("La capacidad máxima debe ser mayor a 0.");
        }
        this.id = id.trim();
        this.nombre = nombre.trim();
        this.direccion = direccion.trim();
        this.telefono = (telefono != null) ? telefono.trim() : "N/A";
        this.capacidadMaxKgDiarios = capacidadMaxKgDiarios;
        this.kgRecibidosHoy = 0;
    }

    //Verifica si la fundación puede recibir una cantidad adicional de kg.

    public boolean puedeRecibir(double kg) {
        return (kgRecibidosHoy + kg) <= capacidadMaxKgDiarios;
    }

    //Registra la recepción de kilogramos si hay capacidad disponible.
    public boolean recibirKg(double kg) {
        if (!puedeRecibir(kg)) {
            return false;
        }
        kgRecibidosHoy += kg;
        return true;
    }

    //Reinicia el contador diario de kilogramos recibidos.

    public void reiniciarContadorDiario() {
        kgRecibidosHoy = 0;
    }

    // ===================== Getters y Setters =====================

    public String getId() { return id; }

    public String getNombre() { return nombre; }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) throw new IllegalArgumentException("Nombre inválido.");
        this.nombre = nombre.trim();
    }

    public String getDireccion() { return direccion; }

    public void setDireccion(String direccion) {
        if (direccion == null || direccion.trim().isEmpty()) throw new IllegalArgumentException("Dirección inválida.");
        this.direccion = direccion.trim();
    }

    public String getTelefono() { return telefono; }

    public void setTelefono(String telefono) { this.telefono = telefono; }

    public double getCapacidadMaxKgDiarios() { return capacidadMaxKgDiarios; }

    public double getKgRecibidosHoy() { return kgRecibidosHoy; }

    public double getCapacidadDisponible() {
        return capacidadMaxKgDiarios - kgRecibidosHoy;
    }

    @Override
    public String toString() {
        return String.format("Fundación [%s] %s | Dir: %s | Tel: %s | Capacidad: %.1f kg | Recibidos hoy: %.1f kg",
                id, nombre, direccion, telefono, capacidadMaxKgDiarios, kgRecibidosHoy);
    }
}
