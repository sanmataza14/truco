package ar.edu.unlu.poo.truco.modelo;

import java.io.Serializable;

public final class Jugada implements Serializable {
    private final Jugador jugador;
    private final Carta carta;

    public Jugada(Jugador jugador, Carta carta) {
        this.jugador = jugador;
        this.carta = carta;
    }

    public IJugador getJugador() {
        return this.jugador;
    }

    public Carta getCarta() {
        return this.carta;
    }
}