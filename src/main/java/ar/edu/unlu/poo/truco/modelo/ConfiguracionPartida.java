package ar.edu.unlu.poo.truco.modelo;

import java.io.Serializable;

public final class ConfiguracionPartida implements Serializable {
    private final int cantidadJugadores;
    private final int puntosParaGanar;
    private final boolean conFlor;

    public ConfiguracionPartida(int cantidadJugadores, int puntosParaGanar, boolean conFlor) {
        if (cantidadJugadores != 2 && cantidadJugadores != 4) {
            throw new IllegalArgumentException("Solo se puede jugar de 2 o de 4");
        }
        if (puntosParaGanar != 15 && puntosParaGanar != 30) {
            throw new IllegalArgumentException("Se juega a 15 o a 30 puntos");
        }
        this.cantidadJugadores = cantidadJugadores;
        this.puntosParaGanar = puntosParaGanar;
        this.conFlor = conFlor;
    }

    public ReglaFlor crearReglaFlor() {
        return this.conFlor ? new ConFlor() : new SinFlor();
    }

    public int getCantidadJugadores() {
        return this.cantidadJugadores;
    }

    public int getPuntosParaGanar() {
        return this.puntosParaGanar;
    }

    public boolean isConFlor() {
        return this.conFlor;
    }
}