package ar.edu.unlu.poo.truco.modelo;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class Ronda implements Serializable {
    private final List<Jugador> jugadores;          // en orden de la mesa
    private final Equipo equipo1;
    private final Equipo equipo2;
    private final int indiceMano;
    private final List<Baza> bazas;
    private final List<Optional<Equipo>> resultados;
    private final EstadoTruco truco;
    private final EstadoEnvido envido;
    private final ReglaFlor reglaFlor;
    private final int puntosParaGanar;
    private boolean seCantoFlor;
    private int indiceTurno;
    private Equipo ganador;                         // null mientras no termine
    private int puntosParaElGanador;

    public Ronda(List<Jugador> jugadores, Equipo equipo1, Equipo equipo2, int indiceMano,
                 ReglaFlor reglaFlor, int puntosParaGanar) {
        this.jugadores = List.copyOf(jugadores);
        this.equipo1 = equipo1;
        this.equipo2 = equipo2;
        this.indiceMano = indiceMano;
        this.indiceTurno = indiceMano;
        this.bazas = new ArrayList<>();
        this.resultados = new ArrayList<>();
        this.bazas.add(new Baza(this.jugadores.size()));
        this.truco = new EstadoTruco();
        this.envido = new EstadoEnvido();
        this.reglaFlor = reglaFlor;
        this.puntosParaGanar = puntosParaGanar;
    }

    public void repartir(Mazo mazo) {
        for (Jugador jugador : this.jugadores) {
            jugador.devolverCartas();
        }
        for (int vuelta = 0; vuelta < 3; vuelta++) {
            for (int i = 0; i < this.jugadores.size(); i++) {
                Jugador jugador = this.jugadores.get((this.indiceMano + i) % this.jugadores.size());
                jugador.recibirCarta(mazo.sacarCarta());
            }
        }
    }

    public void jugarCarta(Jugador jugador, Carta carta) {
        this.validarQueNoTermino();
        if (!jugador.equals(this.getJugadorDeTurno())) {
            throw new IllegalStateException("No es el turno de " + jugador);
        }
        this.validarQueNoHayCantosPendientes();
        jugador.jugarCarta(carta);
        Baza bazaActual = this.getBazaActual();
        bazaActual.agregarJugada(jugador, carta);

        if (bazaActual.estaCompleta()) {
            this.cerrarBaza(bazaActual);
        } else {
            this.pasarTurno();
        }
    }

    public void irseAlMazo(Jugador jugador) {
        this.validarQueNoTermino();
        this.terminar(this.equipoContrario(jugador), this.truco.getPuntosEnJuego());
    }

    public void cantarTruco(Jugador jugador) {
        this.validarQueNoTermino();
        if (this.envido.hayCantoPendiente()) {
            throw new IllegalStateException("Primero hay que responder el envido");
        }
        if (!this.truco.hayCantoPendiente() && !jugador.equals(this.getJugadorDeTurno())) {
            throw new IllegalStateException("Solo se puede cantar en tu turno");
        }
        this.truco.cantar(this.equipoDe(jugador));
    }

    public void quererTruco(Jugador jugador) {
        this.validarQueNoTermino();
        this.truco.querer(this.equipoDe(jugador));
    }

    public void noQuererTruco(Jugador jugador) {
        this.validarQueNoTermino();
        int puntos = this.truco.noQuerer(this.equipoDe(jugador));
        this.terminar(this.equipoContrario(jugador), puntos);
    }

    public void cantarEnvido(Jugador jugador, TipoEnvido tipo) {
        this.validarQueNoTermino();
        if (this.bazas.size() > 1) {
            throw new IllegalStateException("El envido solo se canta en la primera baza");
        }
        if (this.seCantoFlor) {
            throw new IllegalStateException("Ya se cantó flor: no hay envido");
        }
        if (this.reglaFlor.puedeCantarFlor(jugador)) {
            throw new IllegalStateException("Tenés flor: tenés que cantar flor");
        }
        if (this.truco.getNivelAceptado() != NivelTruco.SIN_CANTAR) {
            throw new IllegalStateException("Ya se aceptó el truco: no se puede cantar envido");
        }
        boolean respondeAlEnvido = this.envido.hayCantoPendiente();
        boolean envidoVaPrimero = this.truco.hayCantoPendiente()
                && this.truco.getEquipoQueCanto() != this.equipoDe(jugador);
        if (!respondeAlEnvido && !envidoVaPrimero && !jugador.equals(this.getJugadorDeTurno())) {
            throw new IllegalStateException("Solo se puede cantar en tu turno");
        }
        this.envido.cantar(this.equipoDe(jugador), tipo);
    }

    public ResultadoEnvido quererEnvido(Jugador jugador) {
        this.validarQueNoTermino();
        this.envido.querer(this.equipoDe(jugador));
        Jugador mejor1 = this.jugadorConMejorEnvido(this.equipo1);
        Jugador mejor2 = this.jugadorConMejorEnvido(this.equipo2);
        int envido1 = mejor1.calcularEnvido();
        int envido2 = mejor2.calcularEnvido();
        Equipo ganadorEnvido;
        if (envido1 == envido2) {
            ganadorEnvido = this.getEquipoMano();          // empate: gana el mano
        } else {
            ganadorEnvido = envido1 > envido2 ? this.equipo1 : this.equipo2;
        }
        int puntos = this.envido.getPuntosSiSeQuiere(this.calcularPuntosDeLaFalta());
        ganadorEnvido.sumarPuntos(puntos);
        return new ResultadoEnvido(mejor1, envido1, mejor2, envido2, ganadorEnvido, puntos);
    }

    /** Devuelve los puntos que gana el equipo que cantó. */
    public int noQuererEnvido(Jugador jugador) {
        this.validarQueNoTermino();
        int puntos = this.envido.noQuerer(this.equipoDe(jugador));
        this.equipoContrario(jugador).sumarPuntos(puntos);
        return puntos;
    }

    public void cantarFlor(Jugador jugador) {
        this.validarQueNoTermino();
        if (this.bazas.size() > 1 || this.seCantoFlor) {
            throw new IllegalStateException("La flor solo se canta una vez, en la primera baza");
        }
        if (!this.reglaFlor.puedeCantarFlor(jugador)) {
            throw new IllegalStateException("No podés cantar flor");
        }
        this.seCantoFlor = true;
        this.envido.anular();
        Equipo equipo = this.equipoDe(jugador);
        Equipo rival = this.equipoContrario(jugador);
        int florRival = this.mejorFlor(rival);
        if (florRival == 0) {
            equipo.sumarPuntos(3);
            return;
        }
        // Flor contra flor: gana la mejor (empate: el mano) y se lleva 6 puntos
        int florPropia = this.mejorFlor(equipo);
        Equipo ganadorFlor;
        if (florPropia == florRival) {
            ganadorFlor = this.getEquipoMano();
        } else {
            ganadorFlor = florPropia > florRival ? equipo : rival;
        }
        ganadorFlor.sumarPuntos(6);
    }

    private Jugador jugadorConMejorEnvido(Equipo equipo) {
        Jugador mejor = null;
        for (Jugador jugador : equipo.getJugadores()) {
            if (mejor == null || jugador.calcularEnvido() > mejor.calcularEnvido()) {
                mejor = jugador;
            }
        }
        return mejor;
    }

    private int mejorFlor(Equipo equipo) {
        int mejor = 0;
        for (Jugador jugador : equipo.getJugadores()) {
            if (this.reglaFlor.puedeCantarFlor(jugador)) {
                mejor = Math.max(mejor, jugador.calcularFlor());
            }
        }
        return mejor;
    }

    private int calcularPuntosDeLaFalta() {
        int puntosDelQueVaGanando = Math.max(this.equipo1.getPuntos(), this.equipo2.getPuntos());
        return this.puntosParaGanar - puntosDelQueVaGanando;
    }

    private void validarQueNoHayCantosPendientes() {
        if (this.envido.hayCantoPendiente()) {
            throw new IllegalStateException("Primero hay que responder el envido");
        }
        if (this.truco.hayCantoPendiente()) {
            throw new IllegalStateException("Primero hay que responder el " + this.truco.getCantoPendiente());
        }
    }

    private void terminar(Equipo ganador, int puntos) {
        this.ganador = ganador;
        this.puntosParaElGanador = puntos;
        ganador.sumarPuntos(puntos);
    }

    private void validarQueNoTermino() {
        if (this.estaTerminada()) {
            throw new IllegalStateException("La ronda ya terminó");
        }
    }

    private Equipo equipoDe(Jugador jugador) {
        return this.equipo1.contiene(jugador) ? this.equipo1 : this.equipo2;
    }

    private Equipo equipoContrario(Jugador jugador) {
        return this.equipo1.contiene(jugador) ? this.equipo2 : this.equipo1;
    }

    private void cerrarBaza(Baza baza) {
        Optional<Equipo> resultado = baza.getEquipoGanador(this.equipo1, this.equipo2);
        this.resultados.add(resultado);

        Optional<Equipo> ganadorRonda = this.determinarGanador();
        if (ganadorRonda.isPresent()) {
            this.terminar(ganadorRonda.get(), this.truco.getPuntosEnJuego());
            return;
        }
        // La próxima baza la empieza el que tiró la carta ganadora; si fue parda, el mano.
        if (resultado.isPresent()) {
            IJugador quienEmpieza = baza.getJugadoresGanadores().get(0);
            this.indiceTurno = this.jugadores.indexOf(quienEmpieza);
        } else {
            this.indiceTurno = this.indiceMano;
        }
        this.bazas.add(new Baza(this.jugadores.size()));
    }

    private Optional<Equipo> determinarGanador() {
        int ganadasEquipo1 = 0;
        int ganadasEquipo2 = 0;
        for (Optional<Equipo> resultado : this.resultados) {
            if (resultado.isPresent() && resultado.get() == this.equipo1) ganadasEquipo1++;
            if (resultado.isPresent() && resultado.get() == this.equipo2) ganadasEquipo2++;
        }
        if (ganadasEquipo1 == 2) return Optional.of(this.equipo1);
        if (ganadasEquipo2 == 2) return Optional.of(this.equipo2);

        int jugadas = this.resultados.size();
        if (jugadas >= 2) {
            Optional<Equipo> primera = this.resultados.get(0);
            Optional<Equipo> segunda = this.resultados.get(1);
            if (primera.isEmpty() && segunda.isPresent()) return segunda;   // parda y gana el de la segunda
            if (primera.isPresent() && segunda.isEmpty()) return primera;   // gana el de la primera
            if (jugadas == 3) {
                Optional<Equipo> tercera = this.resultados.get(2);
                if (primera.isEmpty()) {                                    // parda, parda, ...
                    return tercera.isPresent() ? tercera : Optional.of(this.getEquipoMano());
                }
                return primera;                                             // A, B, parda
            }
        }
        return Optional.empty();
    }

    private void pasarTurno() {
        this.indiceTurno = (this.indiceTurno + 1) % this.jugadores.size();
    }

    /** Quien tiene que actuar ahora: el que debe responder un canto, o si no hay, el de turno. */
    public Jugador getJugadorQueResponde() {
        Equipo equipoQueCanto = null;
        if (this.envido.hayCantoPendiente()) {
            equipoQueCanto = this.envido.getEquipoQueCanto();
        } else if (this.truco.hayCantoPendiente()) {
            equipoQueCanto = this.truco.getEquipoQueCanto();
        }
        if (equipoQueCanto == null) {
            return this.getJugadorDeTurno();
        }
        for (int i = 0; i < this.jugadores.size(); i++) {
            Jugador candidato = this.jugadores.get((this.indiceTurno + i) % this.jugadores.size());
            if (!equipoQueCanto.contiene(candidato)) {
                return candidato;
            }
        }
        throw new IllegalStateException("No hay quién responda");
    }

    public Jugador getJugadorDeTurno() {
        return this.jugadores.get(this.indiceTurno);
    }

    public Jugador getMano() {
        return this.jugadores.get(this.indiceMano);
    }

    public Equipo getEquipoMano() {
        return this.equipoDe(this.getMano());
    }

    public Baza getBazaActual() {
        return this.bazas.get(this.bazas.size() - 1);
    }

    public List<Baza> getBazas() {
        return List.copyOf(this.bazas);
    }

    public boolean estaTerminada() {
        return this.ganador != null;
    }

    public Optional<Equipo> getGanador() {
        return Optional.ofNullable(this.ganador);
    }

    public int getPuntosParaElGanador() {
        return this.puntosParaElGanador;
    }

    public EstadoTruco getTruco() {
        return this.truco;
    }

    public EstadoEnvido getEnvido() {
        return this.envido;
    }

    public List<Jugador> getJugadores() {
        return this.jugadores;
    }
}