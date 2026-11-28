package ar.edu.unlu.poo.truco.modelo;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class EstadoTrucoTest {
    private Equipo nosotros, ellos;
    private EstadoTruco truco;

    @BeforeEach
    void setUp() {
        nosotros = new Equipo("Nosotros");
        ellos = new Equipo("Ellos");
        truco = new EstadoTruco();
    }

    @Test
    void sinCantarLaRondaVale1() {
        assertEquals(1, truco.getPuntosEnJuego());
    }

    @Test
    void trucoQueridoVale2() {
        truco.cantar(nosotros);
        truco.querer(ellos);
        assertEquals(2, truco.getPuntosEnJuego());
    }

    @Test
    void trucoNoQueridoDa1() {
        truco.cantar(nosotros);
        assertEquals(1, truco.noQuerer(ellos));
    }

    @Test
    void retrucoNoQueridoDa2() {
        truco.cantar(nosotros);
        truco.querer(ellos);
        truco.cantar(ellos);
        assertEquals(2, truco.noQuerer(nosotros));
    }

    @Test
    void soloSubeElQueTieneElQuiero() {
        truco.cantar(nosotros);
        truco.querer(ellos);
        assertThrows(IllegalStateException.class, () -> truco.cantar(nosotros));
    }

    @Test
    void responderConRetrucoAceptaElTruco() {
        truco.cantar(nosotros);
        truco.cantar(ellos);
        assertEquals(NivelTruco.TRUCO, truco.getNivelAceptado());
        assertEquals(NivelTruco.RETRUCO, truco.getCantoPendiente());
    }

    @Test
    void noSePuedeSubirMasDeValeCuatro() {
        truco.cantar(nosotros);
        truco.cantar(ellos);
        truco.cantar(nosotros);
        truco.querer(ellos);
        assertEquals(4, truco.getPuntosEnJuego());
        assertThrows(IllegalStateException.class, () -> truco.cantar(ellos));
    }
}