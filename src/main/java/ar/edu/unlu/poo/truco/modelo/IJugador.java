package ar.edu.unlu.poo.truco.modelo;

import java.util.List;

public interface IJugador {
    int getId();
    String getNombre();
    List<Carta> getCartasEnMano();
}