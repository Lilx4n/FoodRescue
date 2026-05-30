package modelo;

import java.time.LocalTime;

/**
 * Clase abstracta base que representa un alimento donado.
 * Aplica encapsulamiento y sirve como raíz de la jerarquía de herencia.
 * Las subclases deben definir su tiempo máximo de vida (horas hasta expirar).
 */
public abstract class Alimento {

    private String nombre;
    private double cantidadKg;
    private LocalTime horaRegistro;

    //Constructor de Alimento.

    public Alimento(String nombre, double cantidadKg, LocalTime horaRegistro) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del alimento no puede estar vacío.");
        }
        if (cantidadKg <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor a 0 kg.");
        }
        if (horaRegistro == null) {
            throw new IllegalArgumentException("La hora de registro no puede ser nula.");
        }
        this.nombre = nombre.trim();
        this.cantidadKg = cantidadKg;
        this.horaRegistro = horaRegistro;
    }

    /**
     * Retorna las horas máximas que este tipo de alimento puede durar antes de expirar.
     * Cada subclase define su propio valor. */
    public abstract int getHorasVidaUtil();

    //Retorna el tipo de alimento como cadena (ej: "Proteína", "Vegetal").

    public abstract String getTipo();

    // ===================== Getters y Setters =====================

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre no puede estar vacío.");
        }
        this.nombre = nombre.trim();
    }

    public double getCantidadKg() {
        return cantidadKg;
    }

    public void setCantidadKg(double cantidadKg) {
        if (cantidadKg <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor a 0 kg.");
        }
        this.cantidadKg = cantidadKg;
    }

    public LocalTime getHoraRegistro() {
        return horaRegistro;
    }

    public void setHoraRegistro(LocalTime horaRegistro) {
        if (horaRegistro == null) {
            throw new IllegalArgumentException("La hora de registro no puede ser nula.");
        }
        this.horaRegistro = horaRegistro;
    }

    @Override
    public String toString() {
        return String.format("[%s] %s | %.2f kg | Registrado a las %s | Vida útil: %d h",
                getTipo(), nombre, cantidadKg, horaRegistro.toString(), getHorasVidaUtil());
    }
}
