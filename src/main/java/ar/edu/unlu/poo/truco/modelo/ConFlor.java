package ar.edu.unlu.poo.truco.modelo;

public class ConFlor implements ReglaFlor {
    @Override
    public boolean puedeCantarFlor(Jugador jugador) {
        return jugador.tieneFlor();
    }
}