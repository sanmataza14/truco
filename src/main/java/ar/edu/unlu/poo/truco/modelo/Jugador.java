package ar.edu.unlu.poo.truco.modelo;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Jugador implements IJugador, Serializable {
    private static int siguienteId = 1;

    private final int id;
    private final String nombre;
    private final List<Carta> cartasRecibidas;
    private final List<Carta> cartasEnMano;

    public Jugador(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El jugador debe tener nombre");
        }
        this.id = siguienteId++;
        this.nombre = nombre;
        this.cartasRecibidas = new ArrayList<>();
        this.cartasEnMano = new ArrayList<>();
    }

    @Override
    public int getId() {
        return this.id;
    }

    @Override
    public String getNombre() {
        return this.nombre;
    }

    public void recibirCarta(Carta carta) {
        if (this.cartasRecibidas.size() == 3) {
            throw new IllegalStateException("Un jugador no puede tener más de 3 cartas");
        }
        this.cartasRecibidas.add(carta);
        this.cartasEnMano.add(carta);
    }

    public Carta jugarCarta(Carta carta) {
        if (!this.cartasEnMano.remove(carta)) {
            throw new IllegalArgumentException(this.nombre + " no tiene el " + carta);
        }
        return carta;
    }

    @Override
    public List<Carta> getCartasEnMano() {
        return List.copyOf(this.cartasEnMano);
    }

    public void devolverCartas() {
        this.cartasRecibidas.clear();
        this.cartasEnMano.clear();
    }

    public int calcularEnvido() {
        int mejor = 0;
        for (Palo palo : Palo.values()) {
            List<Integer> valores = new ArrayList<>();
            for (Carta carta : this.cartasRecibidas) {
                if (carta.getPalo() == palo) {
                    valores.add(carta.getValorEnvido());
                }
            }
            valores.sort((a, b) -> b - a);          // de mayor a menor
            int puntos;
            if (valores.size() >= 2) {
                puntos = 20 + valores.get(0) + valores.get(1);
            } else if (valores.size() == 1) {
                puntos = valores.get(0);
            } else {
                puntos = 0;
            }
            mejor = Math.max(mejor, puntos);
        }
        return mejor;
    }

    public boolean tieneFlor() {
        if (this.cartasRecibidas.size() < 3) {
            return false;
        }
        Palo palo = this.cartasRecibidas.get(0).getPalo();
        for (Carta carta : this.cartasRecibidas) {
            if (carta.getPalo() != palo) {
                return false;
            }
        }
        return true;
    }

    public int calcularFlor() {
        if (!this.tieneFlor()) {
            return 0;
        }
        int puntos = 20;
        for (Carta carta : this.cartasRecibidas) {
            puntos += carta.getValorEnvido();
        }
        return puntos;
    }

    @Override
    public String toString() {
        return this.nombre;
    }
}