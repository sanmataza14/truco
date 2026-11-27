package ar.edu.unlu.poo.truco.modelo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Mazo {
    private static final int[] NUMEROS = {1, 2, 3, 4, 5, 6, 7, 10, 11, 12};
    private final List<Carta> cartas;

    public Mazo() {
        this.cartas = new ArrayList<>();
        for (Palo palo : Palo.values()) {
            for (int numero : NUMEROS) {
                this.cartas.add(new Carta(numero, palo));
            }
        }
        this.mezclar();
    }

    public void mezclar() {
        Collections.shuffle(this.cartas);
    }

    public Carta sacarCarta() {
        if (this.cartas.isEmpty()) {
            throw new IllegalStateException("No quedan cartas en el mazo");
        }
        return this.cartas.remove(this.cartas.size() - 1);
    }

    public int cantidadDeCartas() {
        return this.cartas.size();
    }
}