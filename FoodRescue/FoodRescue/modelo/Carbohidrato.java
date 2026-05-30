package modelo;

import java.time.LocalTime;

/**
 * Representa un alimento de tipo carbohidrato (arroz, pan, pasta, etc.).
 * Hereda de Alimento y define su propia vida útil de 8 horas.
 * Es el tipo menos perecedero dentro del sistema.
 */
public class Carbohidrato extends Alimento {

    private static final int HORAS_VIDA_UTIL = 8;

    private boolean esCocido; // Indica si el carbohidrato ya fue cocinado

    //Constructor completo de Carbohidrato.

    public Carbohidrato(String nombre, double cantidadKg, LocalTime horaRegistro, boolean esCocido) {
        super(nombre, cantidadKg, horaRegistro);
        this.esCocido = esCocido;
    }

    //Constructor sin estado de cocción (por defecto: true, ya que viene de restaurante).

    public Carbohidrato(String nombre, double cantidadKg, LocalTime horaRegistro) {
        this(nombre, cantidadKg, horaRegistro, true);
    }

    @Override
    public int getHorasVidaUtil() {
        return HORAS_VIDA_UTIL;
    }

    @Override
    public String getTipo() {
        return "Carbohidrato";
    }

    public boolean isEsCocido() {
        return esCocido;
    }

    public void setEsCocido(boolean esCocido) {
        this.esCocido = esCocido;
    }

    @Override
    public String toString() {
        return super.toString() + " | Estado: " + (esCocido ? "Cocido" : "Crudo");
    }
}
