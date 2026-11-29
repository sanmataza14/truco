package ar.edu.unlu.poo.truco.vista;

import ar.edu.unlu.poo.truco.controlador.Controlador;
import ar.edu.unlu.poo.truco.modelo.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class VistaConsola implements IVista {
    private static final int MENSAJES_EN_PANTALLA = 6;

    private final Scanner entrada;
    private final List<String> historial;
    private Controlador controlador;

    public VistaConsola() {
        this.entrada = new Scanner(System.in);
        this.historial = new ArrayList<>();
    }

    @Override
    public void setControlador(Controlador controlador) {
        this.controlador = controlador;
    }

    // ---------- Inicio: configuración y nombres ----------

    @Override
    public void iniciar() {
        this.limpiarPantalla();
        System.out.println("=================================");
        System.out.println("            T R U C O            ");
        System.out.println("=================================");
        int cantidad = this.leerOpcion("¿Cuántos jugadores? (2 o 4): ", 2, 4);
        int puntos = this.leerOpcion("¿A cuántos puntos? (15 o 30): ", 15, 30);
        boolean conFlor = this.leerSiNo("¿Se juega con flor? (s/n): ");

        List<String> nombres = new ArrayList<>();
        for (int i = 1; i <= cantidad; i++) {
            String equipo = (i % 2 == 1) ? "Nosotros" : "Ellos";
            nombres.add(this.leerTexto("Nombre del jugador " + i + " (equipo " + equipo + "): "));
        }
        this.controlador.crearPartida(cantidad, puntos, conFlor, nombres);
        this.controlador.jugar();
    }

    // ---------- Turno de un jugador ----------

    @Override
    public void mostrarTurno(IJugador jugador) {
        this.limpiarPantalla();
        System.out.println(">>> Turno de " + jugador.getNombre().toUpperCase()
                + ". Pasale la compu y presioná Enter...");
        this.entrada.nextLine();

        boolean accionValida = false;
        while (!accionValida) {
            this.limpiarPantalla();
            this.mostrarEstado(jugador);
            String opcion = this.leerTexto("Tu jugada: ").trim().toUpperCase();
            accionValida = this.procesarOpcion(opcion);
        }
    }

    private void mostrarEstado(IJugador jugador) {
        // Marcador
        System.out.println("=================================");
        for (IEquipo equipo : this.controlador.getEquipos()) {
            System.out.println("  " + equipo.getNombre() + ": " + equipo.getPuntos()
                    + " / " + this.controlador.getConfiguracion().getPuntosParaGanar());
        }
        System.out.println("=================================");

        // Últimas acciones
        System.out.println("Últimas jugadas:");
        int desde = Math.max(0, this.historial.size() - MENSAJES_EN_PANTALLA);
        for (String mensaje : this.historial.subList(desde, this.historial.size())) {
            System.out.println("  · " + mensaje);
        }

        // Mesa
        System.out.println();
        System.out.println("Mesa (es mano " + this.controlador.getMano().getNombre() + "):");
        List<List<Jugada>> bazas = this.controlador.getJugadasPorBaza();
        for (int i = 0; i < bazas.size(); i++) {
            StringBuilder linea = new StringBuilder("  Baza " + (i + 1) + ": ");
            for (Jugada jugada : bazas.get(i)) {
                linea.append(jugada.getJugador().getNombre()).append(" [").append(jugada.getCarta()).append("]  ");
            }
            System.out.println(linea);
        }

        // Estado de los cantos
        System.out.println();
        System.out.println("Truco: " + this.controlador.getNivelTruco());
        if (this.controlador.hayEnvidoPendiente()) {
            System.out.println("¡Te cantaron " + this.controlador.getCantosEnvido() + "! Respondé.");
        } else if (this.controlador.getTrucoPendiente().isPresent()) {
            System.out.println("¡Te cantaron " + this.controlador.getTrucoPendiente().get() + "! Respondé.");
        }

        // Cartas del jugador
        System.out.println();
        System.out.println(jugador.getNombre() + " (" + this.controlador.getEquipoDe(jugador).getNombre() + "), tus cartas:");
        List<Carta> cartas = jugador.getCartasEnMano();
        for (int i = 0; i < cartas.size(); i++) {
            System.out.println("  " + (i + 1) + ") " + cartas.get(i));
        }

        // Opciones
        System.out.println();
        System.out.println("Opciones: [número] tirar carta · T truco/subir · E envido · R real envido · F falta envido");
        String flor = this.controlador.getConfiguracion().isConFlor() ? " · FL flor" : "";
        System.out.println("          Q quiero · N no quiero · M irse al mazo" + flor);
    }

    private boolean procesarOpcion(String opcion) {
        return switch (opcion) {
            case "T" -> this.controlador.cantarTruco();
            case "E" -> this.controlador.cantarEnvido(TipoEnvido.ENVIDO);
            case "R" -> this.controlador.cantarEnvido(TipoEnvido.REAL_ENVIDO);
            case "F" -> this.controlador.cantarEnvido(TipoEnvido.FALTA_ENVIDO);
            case "FL" -> this.controlador.cantarFlor();
            case "Q" -> this.controlador.quiero();
            case "N" -> this.controlador.noQuiero();
            case "M" -> this.controlador.irseAlMazo();
            default -> this.tirarCarta(opcion);
        };
    }

    private boolean tirarCarta(String opcion) {
        try {
            return this.controlador.jugarCarta(Integer.parseInt(opcion));
        } catch (NumberFormatException e) {
            this.mostrarError("Opción inválida: " + opcion);
            return false;
        }
    }

    // ---------- Mensajes que llegan desde el controlador ----------

    @Override
    public void mostrarMensaje(String mensaje) {
        this.historial.add(mensaje);
    }

    @Override
    public void mostrarError(String mensaje) {
        System.out.println("  ¡No se puede! " + mensaje);
        System.out.print("  Presioná Enter para seguir...");
        this.entrada.nextLine();
    }

    @Override
    public void mostrarFinDeRonda(String resumen) {
        this.historial.add(resumen);
        this.limpiarPantalla();
        System.out.println("*** " + resumen + " ***");
        for (IEquipo equipo : this.controlador.getEquipos()) {
            System.out.println("  " + equipo.getNombre() + ": " + equipo.getPuntos());
        }
        System.out.print("Presioná Enter para repartir de nuevo...");
        this.entrada.nextLine();
    }

    @Override
    public void mostrarFinDePartida(String ganador) {
        this.limpiarPantalla();
        System.out.println("=================================");
        System.out.println("   ¡GANÓ " + ganador.toUpperCase() + "!");
        System.out.println("=================================");
        for (IEquipo equipo : this.controlador.getEquipos()) {
            System.out.println("  " + equipo.getNombre() + ": " + equipo.getPuntos());
        }
    }

    // ---------- Utilidades de entrada ----------

    private int leerOpcion(String pregunta, int opcion1, int opcion2) {
        while (true) {
            String texto = this.leerTexto(pregunta).trim();
            if (texto.equals(String.valueOf(opcion1)) || texto.equals(String.valueOf(opcion2))) {
                return Integer.parseInt(texto);
            }
            System.out.println("  Respondé " + opcion1 + " o " + opcion2 + ".");
        }
    }

    private boolean leerSiNo(String pregunta) {
        while (true) {
            String texto = this.leerTexto(pregunta).trim().toLowerCase();
            if (texto.equals("s")) return true;
            if (texto.equals("n")) return false;
            System.out.println("  Respondé s o n.");
        }
    }

    private String leerTexto(String pregunta) {
        String texto = "";
        while (texto.isBlank()) {
            System.out.print(pregunta);
            texto = this.entrada.nextLine();
        }
        return texto;
    }

    private void limpiarPantalla() {
        for (int i = 0; i < 40; i++) {
            System.out.println();
        }
    }
}