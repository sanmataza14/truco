package ar.edu.unlu.poo.truco.modelo;

import java.io.Serializable;

public final class ResultadoEnvido implements Serializable {
    private final IJugador mejorDelEquipo1;
    private final int envidoEquipo1;
    private final IJugador mejorDelEquipo2;
    private final int envidoEquipo2;
    private final IEquipo ganador;
    private final int puntos;

    public ResultadoEnvido(IJugador mejorDelEquipo1, int envidoEquipo1,
                           IJugador mejorDelEquipo2, int envidoEquipo2,
                           IEquipo ganador, int puntos) {
        this.mejorDelEquipo1 = mejorDelEquipo1;
        this.envidoEquipo1 = envidoEquipo1;
        this.mejorDelEquipo2 = mejorDelEquipo2;
        this.envidoEquipo2 = envidoEquipo2;
        this.ganador = ganador;
        this.puntos = puntos;
    }

    public IEquipo getGanador() {
        return this.ganador;
    }

    public int getPuntos() {
        return this.puntos;
    }

    public int getEnvidoEquipo1() {
        return this.envidoEquipo1;
    }

    public int getEnvidoEquipo2() {
        return this.envidoEquipo2;
    }

    public String describir() {
        return this.mejorDelEquipo1.getNombre() + " tiene " + this.envidoEquipo1 + ", "
                + this.mejorDelEquipo2.getNombre() + " tiene " + this.envidoEquipo2
                + ". Gana el envido " + this.ganador.getNombre() + " (+" + this.puntos + ")";
    }
}