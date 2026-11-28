package ar.edu.unlu.poo.truco.modelo;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Equipo implements IEquipo, Serializable {
    private final String nombre;
    private final List<Jugador> jugadores;
    private int puntos;

    public Equipo(String nombre) {
        this.nombre = nombre;
        this.jugadores = new ArrayList<>();
        this.puntos = 0;
    }

    public void agregarJugador(Jugador jugador) {
        if (this.jugadores.size() == 2) {
            throw new IllegalStateException("Un equipo tiene como máximo 2 jugadores");
        }
        this.jugadores.add(jugador);
    }

    public boolean contiene(IJugador jugador) {
        return this.jugadores.contains(jugador);
    }

    public void sumarPuntos(int cantidad) {
        if (cantidad < 0) {
            throw new IllegalArgumentException("No se pueden sumar puntos negativos");
        }
        this.puntos += cantidad;
    }

    @Override
    public int getPuntos() {
        return this.puntos;
    }

    @Override
    public String getNombre() {
        return this.nombre;
    }

    public List<Jugador> getJugadores() {
        return List.copyOf(this.jugadores);
    }

    @Override
    public String toString() {
        return this.nombre;
    }
}