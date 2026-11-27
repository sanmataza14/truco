package ar.edu.unlu.poo.truco.modelo;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class JugadorTest {

    private Jugador jugadorCon(Carta c1, Carta c2, Carta c3) {
        Jugador j = new Jugador("Santi");
        j.recibirCarta(c1);
        j.recibirCarta(c2);
        j.recibirCarta(c3);
        return j;
    }

    @Test
    void envidoConDosCartasDelMismoPalo() {
        Jugador j = jugadorCon(new Carta(7, Palo.ORO), new Carta(6, Palo.ORO), new Carta(1, Palo.ESPADA));
        assertEquals(33, j.calcularEnvido());
    }

    @Test
    void dosFigurasDelMismoPaloSuman20() {
        Jugador j = jugadorCon(new Carta(12, Palo.ORO), new Carta(10, Palo.ORO), new Carta(1, Palo.ESPADA));
        assertEquals(20, j.calcularEnvido());
    }

    @Test
    void sinCartasDelMismoPaloValeLaMasAlta() {
        Jugador j = jugadorCon(new Carta(4, Palo.ORO), new Carta(7, Palo.COPA), new Carta(12, Palo.ESPADA));
        assertEquals(7, j.calcularEnvido());
    }

    @Test
    void tresDelMismoPaloEsFlor() {
        Jugador j = jugadorCon(new Carta(7, Palo.ORO), new Carta(5, Palo.ORO), new Carta(6, Palo.ORO));
        assertTrue(j.tieneFlor());
        assertEquals(38, j.calcularFlor());
    }

    @Test
    void elEnvidoNoCambiaDespuesDeJugarUnaCarta() {
        Jugador j = jugadorCon(new Carta(7, Palo.ORO), new Carta(6, Palo.ORO), new Carta(1, Palo.ESPADA));
        j.jugarCarta(new Carta(7, Palo.ORO));
        assertEquals(33, j.calcularEnvido());
        assertEquals(2, j.getCartasEnMano().size());
    }

    @Test
    void noPuedeJugarUnaCartaQueNoTiene() {
        Jugador j = jugadorCon(new Carta(7, Palo.ORO), new Carta(6, Palo.ORO), new Carta(1, Palo.ESPADA));
        assertThrows(IllegalArgumentException.class, () -> j.jugarCarta(new Carta(3, Palo.COPA)));
    }
}