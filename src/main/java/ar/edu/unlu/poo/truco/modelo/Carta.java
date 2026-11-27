package ar.edu.unlu.poo.truco.modelo;

import java.io.Serializable;
import java.util.Objects;

public final class Carta implements Serializable {
    private final int numero;
    private final Palo palo;

    public Carta(int numero, Palo palo) {
        if (numero < 1 || numero > 12 || numero == 8 || numero == 9) {
            throw new IllegalArgumentException("Número de carta inválido: " + numero);
        }
        if (palo == null) {
            throw new IllegalArgumentException("La carta debe tener un palo");
        }
        this.numero = numero;
        this.palo = palo;
    }

    public int getNumero() {
        return this.numero;
    }

    public Palo getPalo() {
        return this.palo;
    }

    public int getValorTruco() {
        return switch (this.numero) {
            case 1 -> switch (this.palo) {
                case ESPADA -> 14;
                case BASTO -> 13;
                default -> 8;
            };
            case 7 -> switch (this.palo) {
                case ESPADA -> 12;
                case ORO -> 11;
                default -> 4;
            };
            case 3 -> 10;
            case 2 -> 9;
            case 12 -> 7;
            case 11 -> 6;
            case 10 -> 5;
            case 6 -> 3;
            case 5 -> 2;
            case 4 -> 1;
            default -> throw new IllegalStateException("Carta inválida");
        };
    }

    public boolean leGanaA(Carta otra) {
        return this.getValorTruco() > otra.getValorTruco();
    }

    public boolean empataCon(Carta otra) {
        return this.getValorTruco() == otra.getValorTruco();
    }

    public int getValorEnvido() {
        return this.numero >= 10 ? 0 : this.numero;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Carta otra)) return false;
        return this.numero == otra.numero && this.palo == otra.palo;
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.numero, this.palo);
    }

    @Override
    public String toString() {
        return this.numero + " de " + this.palo.name().toLowerCase();
    }
}