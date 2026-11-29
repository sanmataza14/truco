package ar.edu.unlu.poo.truco.controlador;

import ar.edu.unlu.poo.truco.modelo.*;
import ar.edu.unlu.poo.truco.observer.IObservable;
import ar.edu.unlu.poo.truco.observer.IObservador;
import ar.edu.unlu.poo.truco.vista.IVista;

import java.util.List;
import java.util.Optional;

public class Controlador implements IObservador {
    private final IVista vista;
    private Partida partida;

    public Controlador(IVista vista) {
        this.vista = vista;
        this.vista.setControlador(this);
    }

    // ---------- Preparación y bucle del juego ----------

    public void crearPartida(int cantidadJugadores, int puntosParaGanar, boolean conFlor, List<String> nombres) {
        ConfiguracionPartida configuracion = new ConfiguracionPartida(cantidadJugadores, puntosParaGanar, conFlor);
        this.partida = new Partida(configuracion);
        this.partida.agregarObservador(this);
        for (String nombre : nombres) {
            this.partida.agregarJugador(nombre);
        }
        this.partida.iniciar();
    }

    public void jugar() {
        while (!this.partida.estaTerminada()) {
            this.vista.mostrarTurno(this.partida.getJugadorActivo());
        }
    }

    // ---------- Acciones (las pide la vista) ----------

    public boolean jugarCarta(int indiceCarta) {
        return this.ejecutar(() -> {
            IJugador activo = this.partida.getJugadorActivo();
            List<Carta> cartas = activo.getCartasEnMano();
            if (indiceCarta < 1 || indiceCarta > cartas.size()) {
                throw new IllegalArgumentException("No tenés la carta número " + indiceCarta);
            }
            this.partida.jugarCarta(activo.getId(), cartas.get(indiceCarta - 1));
        });
    }

    public boolean cantarTruco() {
        return this.ejecutar(() -> this.partida.cantarTruco(this.idActivo()));
    }

    public boolean cantarEnvido(TipoEnvido tipo) {
        return this.ejecutar(() -> this.partida.cantarEnvido(this.idActivo(), tipo));
    }

    public boolean cantarFlor() {
        return this.ejecutar(() -> this.partida.cantarFlor(this.idActivo()));
    }

    public boolean quiero() {
        return this.ejecutar(() -> {
            if (this.partida.hayEnvidoPendiente()) {
                this.partida.quererEnvido(this.idActivo());
            } else {
                this.partida.quererTruco(this.idActivo());
            }
        });
    }

    public boolean noQuiero() {
        return this.ejecutar(() -> {
            if (this.partida.hayEnvidoPendiente()) {
                this.partida.noQuererEnvido(this.idActivo());
            } else {
                this.partida.noQuererTruco(this.idActivo());
            }
        });
    }

    public boolean irseAlMazo() {
        return this.ejecutar(() -> this.partida.irseAlMazo(this.idActivo()));
    }

    private int idActivo() {
        return this.partida.getJugadorActivo().getId();
    }

    /** Ejecuta una acción sobre el modelo; si el modelo la rechaza, muestra el motivo. */
    private boolean ejecutar(Runnable accion) {
        try {
            accion.run();
            return true;
        } catch (IllegalStateException | IllegalArgumentException e) {
            this.vista.mostrarError(e.getMessage());
            return false;
        }
    }

    // ---------- Consultas (para que la vista muestre el estado) ----------

    public List<IEquipo> getEquipos() {
        return this.partida.getEquipos();
    }

    public IEquipo getEquipoDe(IJugador jugador) {
        return this.partida.getEquipoDe(jugador.getId());
    }

    public List<List<Jugada>> getJugadasPorBaza() {
        return this.partida.getJugadasPorBaza();
    }

    public IJugador getMano() {
        return this.partida.getMano();
    }

    public NivelTruco getNivelTruco() {
        return this.partida.getNivelTruco();
    }

    public Optional<NivelTruco> getTrucoPendiente() {
        return this.partida.getTrucoPendiente();
    }

    public boolean hayEnvidoPendiente() {
        return this.partida.hayEnvidoPendiente();
    }

    public List<TipoEnvido> getCantosEnvido() {
        return this.partida.getCantosEnvido();
    }

    public ConfiguracionPartida getConfiguracion() {
        return this.partida.getConfiguracion();
    }

    // ---------- Observer ----------

    @Override
    public void actualizar(IObservable fuente, Object evento) {
        switch ((Evento) evento) {
            case NUEVA_RONDA, CARTA_JUGADA, CANTO, RESPUESTA ->
                    this.vista.mostrarMensaje(this.partida.getUltimaAccion());
            case RONDA_TERMINADA ->
                    this.vista.mostrarFinDeRonda(this.partida.getUltimaAccion());
            case PARTIDA_TERMINADA ->
                    this.vista.mostrarFinDePartida(this.partida.getGanador().orElseThrow().getNombre());
        }
    }
}