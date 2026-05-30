package modelo;

import java.time.LocalTime;

/**
 * Representa un alimento de tipo vegetal (verduras, frutas, hojas, etc.).
 * Hereda de Alimento y define su propia vida útil de 6 horas.
 */
public class Vegetal extends Alimento {

    private static final int HORAS_VIDA_UTIL = 6;

    private boolean requiereRefrigeracion;

    //Constructor completo de Vegetal.

    public Vegetal(String nombre, double cantidadKg, LocalTime horaRegistro, boolean requiereRefrigeracion) {
        super(nombre, cantidadKg, horaRegistro);
        this.requiereRefrigeracion = requiereRefrigeracion;
    }

    //Constructor sin dato de refrigeración (por defecto: false).

    public Vegetal(String nombre, double cantidadKg, LocalTime horaRegistro) {
        this(nombre, cantidadKg, horaRegistro, false);
    }

    @Override
    public int getHorasVidaUtil() {
        return HORAS_VIDA_UTIL;
    }

    @Override
    public String getTipo() {
        return "Vegetal";
    }

    public boolean isRequiereRefrigeracion() {
        return requiereRefrigeracion;
    }

    public void setRequiereRefrigeracion(boolean requiereRefrigeracion) {
        this.requiereRefrigeracion = requiereRefrigeracion;
    }

    @Override
    public String toString() {
        return super.toString() + " | Refrigeración: " + (requiereRefrigeracion ? "Sí" : "No");
    }
}
