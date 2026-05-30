package interfaz;

import modelo.*;
import negocio.*;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.*;

/**
 * Interfaz de usuario en modo consola para el sistema FoodRescue.
 * Maneja toda la interacción con el usuario: entrada, validación y presentación.
 * Delega toda la lógica de negocio a los gestores del paquete negocio.
 */
public class MenuConsola {

    private Scanner scanner;
    private GestorDonaciones gestorDonaciones;
    private GestorReportes gestorReportes;
    private GestorRutas gestorRutas;

    public MenuConsola() {
        this.scanner = new Scanner(System.in);
        this.gestorDonaciones = new GestorDonaciones();
        this.gestorReportes = new GestorReportes(gestorDonaciones);
        this.gestorRutas = new GestorRutas(gestorDonaciones.getGestorExpiracion());
        cargarDatosDemostracion();
    }

    //Inicia el ciclo principal del menú.

    public void iniciar() {
        mostrarBienvenida();
        int opcion = -1;
        do {
            mostrarMenuPrincipal();
            opcion = leerEnteroSeguro("Seleccione una opción: ", 1, 6);
            procesarOpcion(opcion);
        } while (opcion != 6);
    }

    // ===================== MENÚ PRINCIPAL =====================

    private void mostrarBienvenida() {
        System.out.println("\n╔══════════════════════════════════════════════╗");
        System.out.println("║                                              ║");
        System.out.println("║        🍎  F O O D  R E S C U E  🥦         ║");
        System.out.println("║    Sistema de Gestión de Donaciones          ║");
        System.out.println("║    de Alimentos en Buen Estado               ║");
        System.out.println("║                                              ║");
        System.out.println("╚══════════════════════════════════════════════╝");
        System.out.println("  Salvando alimentos. Alimentando esperanza.\n");
    }

    private void mostrarMenuPrincipal() {
        System.out.println("\n┌─────────────────────────────────────┐");
        System.out.println("│          MENÚ PRINCIPAL              │");
        System.out.println("├─────────────────────────────────────┤");
        System.out.println("│  1. Registrar donación               │");
        System.out.println("│  2. Ver donaciones                   │");
        System.out.println("│  3. Asignar recolector               │");
        System.out.println("│  4. Cambiar estado de donación       │");
        System.out.println("│  5. Ver reporte                      │");
        System.out.println("│  6. Salir                            │");
        System.out.println("└─────────────────────────────────────┘");
    }

    private void procesarOpcion(int opcion) {
        switch (opcion) {
            case 1: menuRegistrarDonacion();    break;
            case 2: menuVerDonaciones();        break;
            case 3: menuAsignarRecolector();    break;
            case 4: menuCambiarEstado();        break;
            case 5: menuReportes();             break;
            case 6: mostrarDespedida();         break;
            default: System.out.println("  Opción no válida."); break;
        }
    }

    // ===================== OPCIÓN 1: REGISTRAR DONACIÓN =====================

    private void menuRegistrarDonacion() {
        System.out.println("\n── REGISTRAR NUEVA DONACIÓN ──────────────────");

        // Datos del donante
        String donante = leerTextoNoVacio("Nombre del restaurante/hotel: ");

        // Tipo de alimento
        System.out.println("\nTipo de alimento:");
        System.out.println("  1. Proteína (vence en 4h)");
        System.out.println("  2. Vegetal  (vence en 6h)");
        System.out.println("  3. Carbohidrato (vence en 8h)");
        int tipoOpcion = leerEnteroSeguro("Seleccione tipo: ", 1, 3);

        String nombreAlimento = leerTextoNoVacio("Nombre del alimento: ");
        double cantidadKg = leerDoublePositivo("Cantidad en kg: ");
        LocalTime hora = leerHoraFormato("Hora de registro (HH:mm): ");

        // Seleccionar fundación
        List<Fundacion> fundaciones = gestorDonaciones.listarFundaciones();
        if (fundaciones.isEmpty()) {
            System.out.println("  ✗ No hay fundaciones registradas. Contacte al administrador.");
            return;
        }
        System.out.println("\nFundaciones disponibles:");
        for (int i = 0; i < fundaciones.size(); i++) {
            Fundacion f = fundaciones.get(i);
            System.out.printf("  %d. %s (disponible: %.1f kg)%n",
                i + 1, f.getNombre(), f.getCapacidadDisponible());
        }
        int idxFundacion = leerEnteroSeguro("Seleccione fundación: ", 1, fundaciones.size()) - 1;
        Fundacion fundacion = fundaciones.get(idxFundacion);

        // Construir alimento según tipo
        Alimento alimento;
        try {
            switch (tipoOpcion) {
                case 1:
                    String origen = leerTextoNoVacio("Origen de la proteína (ej: animal, lácteo): ");
                    alimento = new Proteina(nombreAlimento, cantidadKg, hora, origen);
                    break;
                case 2:
                    boolean refrigeracion = leerSiNo("¿Requiere refrigeración? (s/n): ");
                    alimento = new Vegetal(nombreAlimento, cantidadKg, hora, refrigeracion);
                    break;
                case 3:
                    boolean cocido = leerSiNo("¿Está cocido? (s/n): ");
                    alimento = new Carbohidrato(nombreAlimento, cantidadKg, hora, cocido);
                    break;
                default:
                    System.out.println("  ✗ Tipo no reconocido.");
                    return;
            }

            Donacion donacion = new Donacion(donante, alimento, fundacion);

            String obs = leerTextoOpcional("Observaciones (Enter para omitir): ");
            if (!obs.isEmpty()) donacion.setObservaciones(obs);

            gestorDonaciones.registrarDonacion(donacion);
            System.out.println("\n" + donacion);

            // Mostrar nivel de urgencia inmediato
            GestorExpiracion ge = gestorDonaciones.getGestorExpiracion();
            System.out.println("  " + ge.describir(donacion));

        } catch (IllegalArgumentException e) {
            System.out.println("  ✗ Error de validación: " + e.getMessage());
        }
    }

    // ===================== OPCIÓN 2: VER DONACIONES =====================

    private void menuVerDonaciones() {
        System.out.println("\n── VER DONACIONES ──────────────────────────");
        System.out.println("  1. Todas las donaciones");
        System.out.println("  2. Filtrar por estado");
        System.out.println("  3. Buscar por ID");
        int sub = leerEnteroSeguro("Opción: ", 1, 3);

        switch (sub) {
            case 1:
                List<Donacion> todas = gestorDonaciones.listarTodas();
                if (todas.isEmpty()) {
                    System.out.println("  No hay donaciones registradas.");
                } else {
                    GestorExpiracion ge = gestorDonaciones.getGestorExpiracion();
                    for (Donacion d : todas) {
                        System.out.println(d);
                        System.out.println("  " + ge.describir(d));
                        System.out.println();
                    }
                }
                break;

            case 2:
                System.out.println("  Estados:");
                EstadoDonacion[] estados = EstadoDonacion.values();
                for (int i = 0; i < estados.length; i++) {
                    System.out.printf("    %d. %s%n", i + 1, estados[i].getDescripcion());
                }
                int idx = leerEnteroSeguro("Seleccione estado: ", 1, estados.length) - 1;
                List<Donacion> filtradas = gestorDonaciones.filtrarPorEstado(estados[idx]);
                if (filtradas.isEmpty()) {
                    System.out.println("  No hay donaciones en ese estado.");
                } else {
                    for (Donacion d : filtradas) System.out.println(d);
                }
                break;

            case 3:
                String id = leerTextoNoVacio("Ingrese ID de donación (ej: DON-001): ");
                Donacion encontrada = gestorDonaciones.buscarPorId(id);
                if (encontrada == null) {
                    System.out.println("  ✗ No se encontró la donación con ID: " + id);
                } else {
                    System.out.println(encontrada);
                    System.out.println("  " + gestorDonaciones.getGestorExpiracion().describir(encontrada));
                }
                break;
        }
    }

    // ===================== OPCIÓN 3: ASIGNAR RECOLECTOR =====================

    private void menuAsignarRecolector() {
        System.out.println("\n── ASIGNAR RECOLECTOR ──────────────────────");

        // Mostrar recolectores disponibles
        List<Recolector> disponibles = gestorDonaciones.listarRecolectoresDisponibles();
        if (disponibles.isEmpty()) {
            System.out.println("  ✗ No hay recolectores disponibles en este momento.");
            return;
        }
        System.out.println("Recolectores disponibles:");
        for (Recolector r : disponibles) {
            System.out.println("  " + r);
        }

        // Mostrar donaciones pendientes
        List<Donacion> pendientes = gestorDonaciones.filtrarPorEstado(EstadoDonacion.PENDIENTE);
        if (pendientes.isEmpty()) {
            System.out.println("  ✗ No hay donaciones pendientes de asignación.");
            return;
        }
        System.out.println("\nDonaciones pendientes:");
        GestorExpiracion ge = gestorDonaciones.getGestorExpiracion();
        for (Donacion d : pendientes) {
            System.out.printf("  [%s] %s → %s | %s%n",
                d.getId(), d.getDonante(),
                d.getFundacion().getNombre(),
                ge.determinarUrgencia(d).getEtiqueta());
        }

        // Obtener sugerencia de ruta
        Recolector sugerido = gestorRutas.sugerirRecolector(disponibles);
        if (sugerido != null) {
            System.out.println("\n  💡 Recolector sugerido: " + sugerido.getNombre()
                + " (" + sugerido.getDonacionesRealizadas() + " entregas)");
        }

        String idDonacion  = leerTextoNoVacio("\nID de la donación a asignar: ");
        String idRecolector = leerTextoNoVacio("ID del recolector: ");

        try {
            gestorDonaciones.asignarRecolector(idDonacion, idRecolector);
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("  ✗ Error: " + e.getMessage());
        }
    }

    // ===================== OPCIÓN 4: CAMBIAR ESTADO =====================

    private void menuCambiarEstado() {
        System.out.println("\n── CAMBIAR ESTADO DE DONACIÓN ──────────────");

        String id = leerTextoNoVacio("ID de la donación: ");
        Donacion donacion = gestorDonaciones.buscarPorId(id);
        if (donacion == null) {
            System.out.println("  ✗ No se encontró la donación con ID: " + id);
            return;
        }

        System.out.println("  Estado actual: " + donacion.getEstado().getDescripcion());
        System.out.println("\n  Nuevos estados disponibles:");
        EstadoDonacion[] estados = EstadoDonacion.values();
        for (int i = 0; i < estados.length; i++) {
            System.out.printf("    %d. %s%n", i + 1, estados[i].getDescripcion());
        }

        int idx = leerEnteroSeguro("Seleccione nuevo estado: ", 1, estados.length) - 1;
        EstadoDonacion nuevoEstado = estados[idx];

        try {
            gestorDonaciones.cambiarEstado(id, nuevoEstado);
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("  ✗ Error: " + e.getMessage());
        }
    }

    // ===================== OPCIÓN 5: REPORTES =====================

    private void menuReportes() {
        System.out.println("\n── REPORTES ────────────────────────────────");
        System.out.println("  1. Reporte general");
        System.out.println("  2. Reporte detallado");
        System.out.println("  3. Alertas de urgencia");
        System.out.println("  4. Ruta de recolección sugerida");
        int sub = leerEnteroSeguro("Opción: ", 1, 4);

        switch (sub) {
            case 1:
                System.out.println(gestorReportes.generarReporteGeneral());
                break;
            case 2:
                System.out.println(gestorReportes.generarReporteDetallado());
                break;
            case 3:
                System.out.println(gestorReportes.generarReporteAlertas());
                break;
            case 4:
                List<Recolector> disponibles = gestorDonaciones.listarRecolectoresDisponibles();
                Recolector sugerido = gestorRutas.sugerirRecolector(disponibles);
                if (sugerido == null) {
                    System.out.println("  ✗ No hay recolectores disponibles.");
                } else {
                    List<Donacion> activas = new ArrayList<>();
                    activas.addAll(gestorDonaciones.filtrarPorEstado(EstadoDonacion.PENDIENTE));
                    activas.addAll(gestorDonaciones.filtrarPorEstado(EstadoDonacion.EN_PROCESO));
                    System.out.println(gestorRutas.generarResumenRuta(sugerido, activas));
                }
                break;
        }
    }

    private void mostrarDespedida() {
        System.out.println("\n╔══════════════════════════════════════╗");
        System.out.println("║  Gracias por usar FoodRescue.        ║");
        System.out.println("║  ¡Juntos reducimos el desperdicio!   ║");
        System.out.println("╚══════════════════════════════════════╝\n");
    }

    // ===================== HELPERS DE ENTRADA =====================

    /**
     * Lee un entero dentro de un rango válido, mostrando el mensaje dado.
     */
    private int leerEnteroSeguro(String mensaje, int min, int max) {
        int valor = -1;
        while (valor < min || valor > max) {
            System.out.print(mensaje);
            String linea = scanner.nextLine().trim();
            try {
                valor = Integer.parseInt(linea);
                if (valor < min || valor > max) {
                    System.out.printf("  ✗ Ingrese un número entre %d y %d.%n", min, max);
                }
            } catch (NumberFormatException e) {
                System.out.println("  ✗ Entrada inválida. Ingrese un número entero.");
            }
        }
        return valor;
    }

    //Lee un double estrictamente positivo.

    private double leerDoublePositivo(String mensaje) {
        double valor = -1;
        while (valor <= 0) {
            System.out.print(mensaje);
            String linea = scanner.nextLine().trim();
            try {
                valor = Double.parseDouble(linea.replace(",", "."));
                if (valor <= 0) {
                    System.out.println("  ✗ La cantidad debe ser mayor a 0.");
                }
            } catch (NumberFormatException e) {
                System.out.println("  ✗ Ingrese un número válido (ej: 3.5).");
            }
        }
        return valor;
    }

    //Lee y valida una hora en formato HH:mm.

    private LocalTime leerHoraFormato(String mensaje) {
        LocalTime hora = null;
        while (hora == null) {
            System.out.print(mensaje);
            String linea = scanner.nextLine().trim();
            try {
                hora = LocalTime.parse(linea);
            } catch (DateTimeParseException e) {
                System.out.println("  ✗ Formato inválido. Use HH:mm (ej: 14:30).");
            }
        }
        return hora;
    }

    //Lee un texto no vacío.

    private String leerTextoNoVacio(String mensaje) {
        String texto = "";
        while (texto.isEmpty()) {
            System.out.print(mensaje);
            texto = scanner.nextLine().trim();
            if (texto.isEmpty()) {
                System.out.println("  ✗ Este campo no puede estar vacío.");
            }
        }
        return texto;
    }

    //Lee un texto opcional (puede estar vacío).

    private String leerTextoOpcional(String mensaje) {
        System.out.print(mensaje);
        return scanner.nextLine().trim();
    }

    //Lee una respuesta s/n y retorna true si es "s".

    private boolean leerSiNo(String mensaje) {
        String respuesta = "";
        while (!respuesta.equals("s") && !respuesta.equals("n")) {
            System.out.print(mensaje);
            respuesta = scanner.nextLine().trim().toLowerCase();
            if (!respuesta.equals("s") && !respuesta.equals("n")) {
                System.out.println("  ✗ Ingrese 's' para sí o 'n' para no.");
            }
        }
        return respuesta.equals("s");
    }

    // ===================== DATOS DE DEMOSTRACIÓN =====================

    private void cargarDatosDemostracion() {
        // Fundaciones
        Fundacion f1 = new Fundacion("F001", "Fundación Pan y Amor", "Av. Amazonas N12-40", "022-345678", 100.0);
        Fundacion f2 = new Fundacion("F002", "Hogar Esperanza", "Calle Sucre 45-B", "022-987654", 80.0);
        gestorDonaciones.agregarFundacion(f1);
        gestorDonaciones.agregarFundacion(f2);

        // Recolectores
        Recolector r1 = new Recolector("R001", "Carlos Méndez", "0991234567");
        Recolector r2 = new Recolector("R002", "Ana Torres", "0987654321");
        gestorDonaciones.agregarRecolector(r1);
        gestorDonaciones.agregarRecolector(r2);

        // Donacion de ejemplo con hora actual para que se puedan ver
        LocalTime ahora = LocalTime.now();
        Alimento a1 = new Proteina("Pollo asado", 5.0, ahora.minusHours(1), "animal");

        try {
            gestorDonaciones.registrarDonacion(new Donacion("Hotel Quito Grand", a1, f1));
        } catch (Exception e) {
            System.err.println("Aviso (datos demo): " + e.getMessage());
        }

        System.out.println("  [Sistema iniciado con datos de demostración cargados]");
    }
}
