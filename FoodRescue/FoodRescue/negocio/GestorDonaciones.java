package negocio;

import modelo.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Gestor principal de donaciones. Centraliza el registro, consulta,
 * asignación de recolectores y cambios de estado de las donaciones.
 * Contiene la lógica de negocio principal del sistema FoodRescue.
 */
public class GestorDonaciones {

    private List<Donacion> donaciones;
    private List<Recolector> recolectores;
    private List<Fundacion> fundaciones;
    private GestorExpiracion gestorExpiracion;

    public GestorDonaciones() {
        this.donaciones = new ArrayList<>();
        this.recolectores = new ArrayList<>();
        this.fundaciones = new ArrayList<>();
        this.gestorExpiracion = new GestorExpiracion();
    }

    // ===================== GESTIÓN DE DONACIONES =====================

    /**
     * Registra una nueva donación en el sistema.
     * Verifica que la fundación tenga capacidad disponible.
     */
    public void registrarDonacion(Donacion donacion) {
        if (donacion == null) {
            throw new IllegalArgumentException("La donación no puede ser nula.");
        }
        Fundacion fundacion = donacion.getFundacion();
        double kg = donacion.getAlimento().getCantidadKg();
        if (!fundacion.puedeRecibir(kg)) {
            throw new IllegalArgumentException(
                "La fundación '" + fundacion.getNombre() +
                "' no tiene capacidad suficiente. Disponible: " +
                fundacion.getCapacidadDisponible() + " kg."
            );
        }
        donaciones.add(donacion);
        System.out.println("✔ Donación registrada exitosamente: " + donacion.getId());
    }

    //Busca una donación por su ID.

    public Donacion buscarPorId(String id) {
        if (id == null || id.trim().isEmpty()) return null;
        for (Donacion d : donaciones) {
            if (d.getId().equalsIgnoreCase(id.trim())) {
                return d;
            }
        }
        return null;
    }

    //Retorna todas las donaciones registradas.

    public List<Donacion> listarTodas() {
        return new ArrayList<>(donaciones);
    }

    //Retorna donaciones filtradas por estado.

    public List<Donacion> filtrarPorEstado(EstadoDonacion estado) {
        List<Donacion> resultado = new ArrayList<>();
        for (Donacion d : donaciones) {
            if (d.getEstado() == estado) {
                resultado.add(d);
            }
        }
        return resultado;
    }

    // ===================== ASIGNACIÓN DE RECOLECTORES =====================

    //Asigna un recolector disponible a una donación pendiente.

    public void asignarRecolector(String idDonacion, String idRecolector) {
        Donacion donacion = buscarPorId(idDonacion);
        if (donacion == null) {
            throw new IllegalArgumentException("No se encontró la donación con ID: " + idDonacion);
        }
        if (donacion.getEstado() == EstadoDonacion.ENTREGADA ||
            donacion.getEstado() == EstadoDonacion.CANCELADA) {
            throw new IllegalStateException(
                "No se puede asignar recolector a una donación en estado: " + donacion.getEstado());
        }

        Recolector recolector = buscarRecolectorPorId(idRecolector);
        if (recolector == null) {
            throw new IllegalArgumentException("No se encontró el recolector con ID: " + idRecolector);
        }
        if (!recolector.isDisponible()) {
            throw new IllegalStateException("El recolector '" + recolector.getNombre() + "' no está disponible.");
        }

        donacion.setRecolector(recolector);
        recolector.setDisponible(false);
        System.out.println("✔ Recolector '" + recolector.getNombre() + "' asignado a donación " + idDonacion);
    }

    /**
     * Cambia el estado de una donación. Si se marca como ENTREGADA,
     * libera el recolector y actualiza los contadores de la fundación.
     */
    public void cambiarEstado(String idDonacion, EstadoDonacion nuevoEstado) {
        Donacion donacion = buscarPorId(idDonacion);
        if (donacion == null) {
            throw new IllegalArgumentException("No se encontró la donación con ID: " + idDonacion);
        }

        EstadoDonacion estadoAnterior = donacion.getEstado();
        donacion.setEstado(nuevoEstado);

        // Lógica post-cambio
        if (nuevoEstado == EstadoDonacion.ENTREGADA) {
            // Registrar kg en la fundación
            donacion.getFundacion().recibirKg(donacion.getAlimento().getCantidadKg());
            // Liberar recolector
            if (donacion.getRecolector() != null) {
                donacion.getRecolector().setDisponible(true);
                donacion.getRecolector().incrementarDonaciones();
            }
        } else if (nuevoEstado == EstadoDonacion.CANCELADA) {
            // Liberar recolector si lo tenía
            if (donacion.getRecolector() != null) {
                donacion.getRecolector().setDisponible(true);
            }
        }

        System.out.printf("✔ Donación %s: %s → %s%n",
            idDonacion, estadoAnterior.getDescripcion(), nuevoEstado.getDescripcion());
    }

    // ===================== GESTIÓN DE RECOLECTORES =====================

    public void agregarRecolector(Recolector r) {
        if (r == null) throw new IllegalArgumentException("Recolector nulo.");
        for (Recolector existente : recolectores) {
            if (existente.getId().equals(r.getId())) {
                throw new IllegalArgumentException("Ya existe un recolector con ID: " + r.getId());
            }
        }
        recolectores.add(r);
    }

    public Recolector buscarRecolectorPorId(String id) {
        if (id == null) return null;
        for (Recolector r : recolectores) {
            if (r.getId().equalsIgnoreCase(id.trim())) return r;
        }
        return null;
    }

    public List<Recolector> listarRecolectores() {
        return new ArrayList<>(recolectores);
    }

    public List<Recolector> listarRecolectoresDisponibles() {
        List<Recolector> disponibles = new ArrayList<>();
        for (Recolector r : recolectores) {
            if (r.isDisponible()) disponibles.add(r);
        }
        return disponibles;
    }

    // ===================== GESTIÓN DE FUNDACIONES =====================

    public void agregarFundacion(Fundacion f) {
        if (f == null) throw new IllegalArgumentException("Fundación nula.");
        for (Fundacion existente : fundaciones) {
            if (existente.getId().equals(f.getId())) {
                throw new IllegalArgumentException("Ya existe una fundación con ID: " + f.getId());
            }
        }
        fundaciones.add(f);
    }

    public Fundacion buscarFundacionPorId(String id) {
        if (id == null) return null;
        for (Fundacion f : fundaciones) {
            if (f.getId().equalsIgnoreCase(id.trim())) return f;
        }
        return null;
    }

    public List<Fundacion> listarFundaciones() {
        return new ArrayList<>(fundaciones);
    }

    // ===================== ACCESO AL GESTOR DE EXPIRACIÓN =====================

    public GestorExpiracion getGestorExpiracion() {
        return gestorExpiracion;
    }
}
