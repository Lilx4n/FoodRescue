package modelo;

import java.time.LocalTime;

/**
 * Representa un alimento de tipo proteína (carnes, huevos, lácteos, etc.).
 * Hereda de Alimento y define su propia vida útil de 4 horas.
 * Es el tipo más perecedero del sistema.
 */
public class Proteina extends Alimento {

    private static final int HORAS_VIDA_UTIL = 4;

    private String origen; // Ej: "animal", "vegetal", "lácteo"

    //Constructor completo de Proteína.

    public Proteina(String nombre, double cantidadKg, LocalTime horaRegistro, String origen) {
        super(nombre, cantidadKg, horaRegistro);
        if (origen == null || origen.trim().isEmpty()) {
            throw new IllegalArgumentException("El origen de la proteína no puede estar vacío.");
        }
        this.origen = origen.trim();
    }

    //Constructor sin origen (se asigna "no especificado").

    public Proteina(String nombre, double cantidadKg, LocalTime horaRegistro) {
        this(nombre, cantidadKg, horaRegistro, "no especificado");
    }

    @Override
    public int getHorasVidaUtil() {
        return HORAS_VIDA_UTIL;
    }

    @Override
    public String getTipo() {
        return "Proteína";
    }

    public String getOrigen() {
        return origen;
    }

    public void setOrigen(String origen) {
        if (origen == null || origen.trim().isEmpty()) {
            throw new IllegalArgumentException("El origen no puede estar vacío.");
        }
        this.origen = origen.trim();
    }

    @Override
    public String toString() {
        return super.toString() + " | Origen: " + origen;
    }
}
