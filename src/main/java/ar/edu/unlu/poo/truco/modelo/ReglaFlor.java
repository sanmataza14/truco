package ar.edu.unlu.poo.truco.modelo;

import java.io.Serializable;

public interface ReglaFlor extends Serializable {
    boolean puedeCantarFlor(Jugador jugador);
}