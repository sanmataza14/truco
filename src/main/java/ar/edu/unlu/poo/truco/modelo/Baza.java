package ar.edu.unlu.poo.truco.modelo;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class Baza implements Serializable {
    private final int cantidadJugadores;
    private final List<Jugada> jugadas;

    public Baza(int cantidadJugadores) {
        this.cantidadJugadores = cantidadJugadores;
        this.jugadas = new ArrayList<>();
    }

    public void agregarJugada(Jugador jugador, Carta carta) {
        if (this.estaCompleta()) {
            throw new IllegalStateException("La baza ya está completa");
        }
        for (Jugada jugada : this.jugadas) {
            if (jugada.getJugador().equals(jugador)) {
                throw new IllegalStateException(jugador + " ya jugó en esta baza");
            }
        }
        this.jugadas.add(new Jugada(jugador, carta));
    }

    public boolean estaCompleta() {
        return this.jugadas.size() == this.cantidadJugadores;
    }

    public List<Jugada> getJugadas() {
        return List.copyOf(this.jugadas);
    }

    public List<IJugador> getJugadoresGanadores() {
        int mejorValor = 0;
        for (Jugada jugada : this.jugadas) {
            mejorValor = Math.max(mejorValor, jugada.getCarta().getValorTruco());
        }
        List<IJugador> ganadores = new ArrayList<>();
        for (Jugada jugada : this.jugadas) {
            if (jugada.getCarta().getValorTruco() == mejorValor) {
                ganadores.add(jugada.getJugador());
            }
        }
        return ganadores;
    }

    /** Devuelve el equipo ganador, o vacío si la baza fue parda. */
    public Optional<Equipo> getEquipoGanador(Equipo equipo1, Equipo equipo2) {
        if (!this.estaCompleta()) {
            throw new IllegalStateException("La baza todavía no terminó");
        }
        boolean ganaEquipo1 = false;
        boolean ganaEquipo2 = false;
        for (IJugador ganador : this.getJugadoresGanadores()) {
            if (equipo1.contiene(ganador)) {
                ganaEquipo1 = true;
            } else if (equipo2.contiene(ganador)) {
                ganaEquipo2 = true;
            }
        }
        if (ganaEquipo1 && !ganaEquipo2) {
            return Optional.of(equipo1);
        }
        if (ganaEquipo2 && !ganaEquipo1) {
            return Optional.of(equipo2);
        }
        return Optional.empty();   // parda
    }
}