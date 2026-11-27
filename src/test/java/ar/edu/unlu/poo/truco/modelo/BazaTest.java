package ar.edu.unlu.poo.truco.modelo;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class BazaTest {
    private Jugador ana, beto, caro, dani;
    private Equipo nosotros, ellos;

    @BeforeEach
    void setUp() {
        ana = new Jugador("Ana");
        beto = new Jugador("Beto");
        caro = new Jugador("Caro");
        dani = new Jugador("Dani");
        nosotros = new Equipo("Nosotros");
        ellos = new Equipo("Ellos");
        nosotros.agregarJugador(ana);
        nosotros.agregarJugador(caro);
        ellos.agregarJugador(beto);
        ellos.agregarJugador(dani);
    }

    @Test
    void ganaElEquipoDeLaCartaMasAlta() {
        Baza baza = new Baza(2);
        baza.agregarJugada(ana, new Carta(1, Palo.ESPADA));
        baza.agregarJugada(beto, new Carta(3, Palo.ORO));
        assertEquals(nosotros, baza.getEquipoGanador(nosotros, ellos).orElseThrow());
    }

    @Test
    void dosCartasIgualesDeEquiposDistintosEsParda() {
        Baza baza = new Baza(2);
        baza.agregarJugada(ana, new Carta(3, Palo.COPA));
        baza.agregarJugada(beto, new Carta(3, Palo.ORO));
        assertTrue(baza.getEquipoGanador(nosotros, ellos).isEmpty());
    }

    @Test
    void siEmpatanDosCompanerosGanaSuEquipo() {
        Baza baza = new Baza(4);
        baza.agregarJugada(ana, new Carta(3, Palo.COPA));
        baza.agregarJugada(beto, new Carta(4, Palo.ORO));
        baza.agregarJugada(caro, new Carta(3, Palo.ORO));
        baza.agregarJugada(dani, new Carta(5, Palo.ORO));
        assertEquals(nosotros, baza.getEquipoGanador(nosotros, ellos).orElseThrow());
    }

    @Test
    void unJugadorNoPuedeTirarDosVecesEnLaMismaBaza() {
        Baza baza = new Baza(2);
        baza.agregarJugada(ana, new Carta(4, Palo.COPA));
        assertThrows(IllegalStateException.class, () -> baza.agregarJugada(ana, new Carta(5, Palo.COPA)));
    }
}