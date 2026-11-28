package ar.edu.unlu.poo.truco.modelo;

public enum TipoEnvido {
    ENVIDO(2),
    REAL_ENVIDO(3),
    FALTA_ENVIDO(0);     // vale lo que le falta al que va ganando: lo calcula la ronda

    private final int puntos;

    TipoEnvido(int puntos) {
        this.puntos = puntos;
    }

    public int getPuntos() {
        return this.puntos;
    }
}