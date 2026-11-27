package ar.edu.unlu.poo.truco.modelo;

import org.junit.jupiter.api.Test;
import java.util.HashSet;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;

class MazoTest {

    @Test
    void unMazoNuevoTiene40CartasDistintas() {
        Mazo mazo = new Mazo();
        Set<Carta> cartas = new HashSet<>();
        while (mazo.cantidadDeCartas() > 0) {
            cartas.add(mazo.sacarCarta());
        }
        assertEquals(40, cartas.size());
    }

    @Test
    void noSePuedeSacarDeUnMazoVacio() {
        Mazo mazo = new Mazo();
        for (int i = 0; i < 40; i++) {
            mazo.sacarCarta();
        }
        assertThrows(IllegalStateException.class, mazo::sacarCarta);
    }
}