package ar.edu.unlu.poo.truco.modelo;

public enum NivelTruco {
    SIN_CANTAR(1),
    TRUCO(2),
    RETRUCO(3),
    VALE_CUATRO(4);

    private final int puntos;

    NivelTruco(int puntos) {
        this.puntos = puntos;
    }

    public int getPuntos() {
        return this.puntos;
    }

    public NivelTruco siguiente() {
        if (this == VALE_CUATRO) {
            throw new IllegalStateException("No se puede subir más que vale cuatro");
        }
        return values()[this.ordinal() + 1];
    }
}