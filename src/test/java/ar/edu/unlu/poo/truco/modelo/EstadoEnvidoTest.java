package ar.edu.unlu.poo.truco.modelo;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class EstadoEnvidoTest {
    private Equipo nosotros, ellos;
    private EstadoEnvido envido;

    @BeforeEach
    void setUp() {
        nosotros = new Equipo("Nosotros");
        ellos = new Equipo("Ellos");
        envido = new EstadoEnvido();
    }

    @Test
    void envidoQueridoVale2() {
        envido.cantar(nosotros, TipoEnvido.ENVIDO);
        envido.querer(ellos);
        assertEquals(2, envido.getPuntosSiSeQuiere(30));
    }

    @Test
    void envidoNoQueridoDa1() {
        envido.cantar(nosotros, TipoEnvido.ENVIDO);
        assertEquals(1, envido.noQuerer(ellos));
    }

    @Test
    void envidoEnvidoRealEnvidoQueridoVale7() {
        envido.cantar(nosotros, TipoEnvido.ENVIDO);
        envido.cantar(ellos, TipoEnvido.ENVIDO);
        envido.cantar(nosotros, TipoEnvido.REAL_ENVIDO);
        envido.querer(ellos);
        assertEquals(7, envido.getPuntosSiSeQuiere(30));
    }

    @Test
    void envidoEnvidoRealEnvidoNoQueridoDa4() {
        envido.cantar(nosotros, TipoEnvido.ENVIDO);
        envido.cantar(ellos, TipoEnvido.ENVIDO);
        envido.cantar(nosotros, TipoEnvido.REAL_ENVIDO);
        assertEquals(4, envido.noQuerer(ellos));
    }

    @Test
    void faltaEnvidoQueridoValeLaFalta() {
        envido.cantar(nosotros, TipoEnvido.ENVIDO);
        envido.cantar(ellos, TipoEnvido.FALTA_ENVIDO);
        envido.querer(nosotros);
        assertEquals(18, envido.getPuntosSiSeQuiere(18));
    }

    @Test
    void noSePuedeCantarTresEnvidos() {
        envido.cantar(nosotros, TipoEnvido.ENVIDO);
        envido.cantar(ellos, TipoEnvido.ENVIDO);
        assertThrows(IllegalStateException.class, () -> envido.cantar(nosotros, TipoEnvido.ENVIDO));
    }

    @Test
    void elEnvidoSeJuegaUnaSolaVez() {
        envido.cantar(nosotros, TipoEnvido.ENVIDO);
        envido.querer(ellos);
        assertThrows(IllegalStateException.class, () -> envido.cantar(ellos, TipoEnvido.ENVIDO));
    }
}