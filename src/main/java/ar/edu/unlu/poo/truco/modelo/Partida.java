package ar.edu.unlu.poo.truco.modelo;

import ar.edu.unlu.poo.truco.observer.Observable;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class Partida extends Observable {
    private final ConfiguracionPartida configuracion;
    private final ReglaFlor reglaFlor;
    private final List<Jugador> jugadores;      // en orden de la mesa, equipos alternados
    private final Equipo equipo1;
    private final Equipo equipo2;
    private Ronda rondaActual;
    private int indiceMano;
    private boolean iniciada;
    private Equipo ganador;
    private String ultimaAccion;

    public Partida(ConfiguracionPartida configuracion) {
        this.configuracion = configuracion;
        this.reglaFlor = configuracion.crearReglaFlor();
        this.jugadores = new ArrayList<>();
        this.equipo1 = new Equipo("Nosotros");
        this.equipo2 = new Equipo("Ellos");
        this.ultimaAccion = "";
    }

    // ---------- Preparación ----------

    public IJugador agregarJugador(String nombre) {
        if (this.iniciada) {
            throw new IllegalStateException("La partida ya empezó");
        }
        if (this.jugadores.size() == this.configuracion.getCantidadJugadores()) {
            throw new IllegalStateException("La mesa está completa");
        }
        Jugador jugador = new Jugador(nombre);
        this.jugadores.add(jugador);
        // Se sientan alternados: posiciones pares para un equipo, impares para el otro
        if (this.jugadores.size() % 2 == 1) {
            this.equipo1.agregarJugador(jugador);
        } else {
            this.equipo2.agregarJugador(jugador);
        }
        return jugador;
    }

    public void iniciar() {
        if (this.iniciada) {
            throw new IllegalStateException("La partida ya empezó");
        }
        if (this.jugadores.size() != this.configuracion.getCantidadJugadores()) {
            throw new IllegalStateException("Faltan jugadores");
        }
        this.iniciada = true;
        this.indiceMano = 0;
        this.empezarRonda();
    }

    private void empezarRonda() {
        this.rondaActual = new Ronda(this.jugadores, this.equipo1, this.equipo2, this.indiceMano,
                this.reglaFlor, this.configuracion.getPuntosParaGanar());
        this.rondaActual.repartir(new Mazo());
        this.ultimaAccion = "Nueva ronda. Es mano " + this.rondaActual.getMano();
        this.notificarObservadores(Evento.NUEVA_RONDA);
    }

    // ---------- Acciones de los jugadores ----------

    public void jugarCarta(int idJugador, Carta carta) {
        Jugador jugador = this.validarYBuscar(idJugador);
        this.rondaActual.jugarCarta(jugador, carta);
        this.registrar(jugador + " tiró el " + carta, Evento.CARTA_JUGADA);
    }

    public void cantarTruco(int idJugador) {
        Jugador jugador = this.validarYBuscar(idJugador);
        this.rondaActual.cantarTruco(jugador);
        this.registrar(jugador + " cantó " + this.rondaActual.getTruco().getCantoPendiente(), Evento.CANTO);
    }

    public void quererTruco(int idJugador) {
        Jugador jugador = this.validarYBuscar(idJugador);
        this.rondaActual.quererTruco(jugador);
        this.registrar(jugador + ": ¡Quiero!", Evento.RESPUESTA);
    }

    public void noQuererTruco(int idJugador) {
        Jugador jugador = this.validarYBuscar(idJugador);
        this.rondaActual.noQuererTruco(jugador);
        this.registrar(jugador + ": No quiero", Evento.RESPUESTA);
    }

    public void cantarEnvido(int idJugador, TipoEnvido tipo) {
        Jugador jugador = this.validarYBuscar(idJugador);
        this.rondaActual.cantarEnvido(jugador, tipo);
        this.registrar(jugador + " cantó " + tipo, Evento.CANTO);
    }

    public void quererEnvido(int idJugador) {
        Jugador jugador = this.validarYBuscar(idJugador);
        ResultadoEnvido resultado = this.rondaActual.quererEnvido(jugador);
        this.registrar(jugador + ": ¡Quiero! " + resultado.describir(), Evento.RESPUESTA);
    }

    public void noQuererEnvido(int idJugador) {
        Jugador jugador = this.validarYBuscar(idJugador);
        int puntos = this.rondaActual.noQuererEnvido(jugador);
        IEquipo ganador = this.equipo1.contiene(jugador) ? this.equipo2 : this.equipo1;
        this.registrar(jugador + ": No quiero el envido. " + ganador.getNombre() + " suma " + puntos, Evento.RESPUESTA);
    }

    public void cantarFlor(int idJugador) {
        Jugador jugador = this.validarYBuscar(idJugador);
        this.rondaActual.cantarFlor(jugador);
        this.registrar(jugador + " cantó ¡FLOR!", Evento.CANTO);
    }

    public void irseAlMazo(int idJugador) {
        Jugador jugador = this.validarYBuscar(idJugador);
        this.rondaActual.irseAlMazo(jugador);
        this.registrar(jugador + " se fue al mazo", Evento.RESPUESTA);
    }

    private Jugador validarYBuscar(int idJugador) {
        if (!this.iniciada) {
            throw new IllegalStateException("La partida no empezó");
        }
        if (this.estaTerminada()) {
            throw new IllegalStateException("La partida ya terminó");
        }
        for (Jugador jugador : this.jugadores) {
            if (jugador.getId() == idJugador) {
                return jugador;
            }
        }
        throw new IllegalArgumentException("No existe el jugador " + idJugador);
    }

    /** Después de cada acción: avisa, y revisa si terminó la ronda o la partida. */
    private void registrar(String accion, Evento evento) {
        this.ultimaAccion = accion;
        this.notificarObservadores(evento);

        if (this.hayGanadorDePartida()) {
            this.notificarObservadores(Evento.PARTIDA_TERMINADA);
            return;
        }
        if (this.rondaActual.estaTerminada()) {
            this.ultimaAccion = "Ganó la ronda " + this.rondaActual.getGanador().orElseThrow()
                    + " (+" + this.rondaActual.getPuntosParaElGanador() + ")";
            this.notificarObservadores(Evento.RONDA_TERMINADA);
            this.indiceMano = (this.indiceMano + 1) % this.jugadores.size();
            this.empezarRonda();
        }
    }

    private boolean hayGanadorDePartida() {
        int objetivo = this.configuracion.getPuntosParaGanar();
        if (this.equipo1.getPuntos() >= objetivo) {
            this.ganador = this.equipo1;
        } else if (this.equipo2.getPuntos() >= objetivo) {
            this.ganador = this.equipo2;
        }
        return this.ganador != null;
    }

    // ---------- Consultas (lo que puede ver la vista) ----------

    public ConfiguracionPartida getConfiguracion() {
        return this.configuracion;
    }

    public List<IJugador> getJugadores() {
        return new ArrayList<>(this.jugadores);
    }

    public List<IEquipo> getEquipos() {
        return List.of(this.equipo1, this.equipo2);
    }

    public IEquipo getEquipoDe(int idJugador) {
        Jugador jugador = this.validarYBuscarSinEstado(idJugador);
        return this.equipo1.contiene(jugador) ? this.equipo1 : this.equipo2;
    }

    private Jugador validarYBuscarSinEstado(int idJugador) {
        for (Jugador jugador : this.jugadores) {
            if (jugador.getId() == idJugador) {
                return jugador;
            }
        }
        throw new IllegalArgumentException("No existe el jugador " + idJugador);
    }

    /** El jugador que tiene que actuar ahora (jugar o responder un canto). */
    public IJugador getJugadorActivo() {
        return this.rondaActual.getJugadorQueResponde();
    }

    public IJugador getMano() {
        return this.rondaActual.getMano();
    }

    public List<List<Jugada>> getJugadasPorBaza() {
        List<List<Jugada>> resultado = new ArrayList<>();
        for (Baza baza : this.rondaActual.getBazas()) {
            resultado.add(baza.getJugadas());
        }
        return resultado;
    }

    public NivelTruco getNivelTruco() {
        return this.rondaActual.getTruco().getNivelAceptado();
    }

    public Optional<NivelTruco> getTrucoPendiente() {
        return Optional.ofNullable(this.rondaActual.getTruco().getCantoPendiente());
    }

    public boolean hayEnvidoPendiente() {
        return this.rondaActual.getEnvido().hayCantoPendiente();
    }

    public List<TipoEnvido> getCantosEnvido() {
        return this.rondaActual.getEnvido().getCantos();
    }

    public String getUltimaAccion() {
        return this.ultimaAccion;
    }

    public boolean estaTerminada() {
        return this.ganador != null;
    }

    public Optional<IEquipo> getGanador() {
        return Optional.ofNullable(this.ganador);
    }
}