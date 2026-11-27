package ar.edu.unlu.poo.truco.modelo;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CartaTest {

    @Test
    void laJerarquiaDeLasCartasMasAltasEsCorrecta() {
        Carta anchoEspada = new Carta(1, Palo.ESPADA);
        Carta anchoBasto = new Carta(1, Palo.BASTO);
        Carta sieteEspada = new Carta(7, Palo.ESPADA);
        Carta sieteOro = new Carta(7, Palo.ORO);
        Carta tres = new Carta(3, Palo.COPA);

        assertTrue(anchoEspada.leGanaA(anchoBasto));
        assertTrue(anchoBasto.leGanaA(sieteEspada));
        assertTrue(sieteEspada.leGanaA(sieteOro));
        assertTrue(sieteOro.leGanaA(tres));
    }

    @Test
    void losAnchosFalsosEmpatan() {
        assertTrue(new Carta(1, Palo.COPA).empataCon(new Carta(1, Palo.ORO)));
    }

    @Test
    void unTresLeGanaAUnAnchoFalso() {
        assertTrue(new Carta(3, Palo.ORO).leGanaA(new Carta(1, Palo.COPA)));
    }

    @Test
    void elSieteDeCopaLeGanaAlSeis() {
        assertTrue(new Carta(7, Palo.COPA).leGanaA(new Carta(6, Palo.ESPADA)));
    }

    @Test
    void lasFigurasValenCeroParaElEnvido() {
        assertEquals(0, new Carta(12, Palo.ORO).getValorEnvido());
        assertEquals(0, new Carta(10, Palo.BASTO).getValorEnvido());
        assertEquals(7, new Carta(7, Palo.ESPADA).getValorEnvido());
    }

    @Test
    void noSePuedeCrearUnOcho() {
        assertThrows(IllegalArgumentException.class, () -> new Carta(8, Palo.ORO));
    }

    @Test
    void dosCartasConMismoNumeroYPaloSonIguales() {
        assertEquals(new Carta(4, Palo.COPA), new Carta(4, Palo.COPA));
    }
}
