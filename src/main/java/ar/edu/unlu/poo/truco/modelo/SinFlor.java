package ar.edu.unlu.poo.truco.modelo;

public class SinFlor implements ReglaFlor {
    @Override
    public boolean puedeCantarFlor(Jugador jugador) {
        return false;
    }
}