package ar.edu.unlu.poo.truco.modelo;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class RondaTest {
    private Jugador ana, beto;
    private Equipo nosotros, ellos;

    @BeforeEach
    void setUp() {
        ana = new Jugador("Ana");
        beto = new Jugador("Beto");
        nosotros = new Equipo("Nosotros");
        ellos = new Equipo("Ellos");
        nosotros.agregarJugador(ana);
        ellos.agregarJugador(beto);
    }

    private void darCartas(Jugador jugador, Carta... cartas) {
        for (Carta carta : cartas) {
            jugador.recibirCarta(carta);
        }
    }

    private Ronda crearRonda(int indiceMano, ReglaFlor reglaFlor) {
        return new Ronda(List.of(ana, beto), nosotros, ellos, indiceMano, reglaFlor, 30);
    }

    private Ronda rondaConAnaMano() {
        return crearRonda(0, new SinFlor());
    }

    // ---------- Bazas y ganador ----------

    @Test
    void ganaElEquipoQueGanaDosBazas() {
        darCartas(ana, new Carta(1, Palo.ESPADA), new Carta(1, Palo.BASTO), new Carta(4, Palo.ORO));
        darCartas(beto, new Carta(4, Palo.COPA), new Carta(5, Palo.COPA), new Carta(6, Palo.COPA));
        Ronda ronda = rondaConAnaMano();

        ronda.jugarCarta(ana, new Carta(1, Palo.ESPADA));
        ronda.jugarCarta(beto, new Carta(4, Palo.COPA));
        ronda.jugarCarta(ana, new Carta(1, Palo.BASTO));
        ronda.jugarCarta(beto, new Carta(5, Palo.COPA));

        assertTrue(ronda.estaTerminada());
        assertEquals(nosotros, ronda.getGanador().orElseThrow());
        assertEquals(1, nosotros.getPuntos());
    }

    @Test
    void siLaPrimeraEsPardaGanaElQueGanaLaSegunda() {
        darCartas(ana, new Carta(3, Palo.ESPADA), new Carta(4, Palo.ESPADA), new Carta(5, Palo.ESPADA));
        darCartas(beto, new Carta(3, Palo.BASTO), new Carta(1, Palo.ESPADA), new Carta(6, Palo.BASTO));
        Ronda ronda = rondaConAnaMano();

        ronda.jugarCarta(ana, new Carta(3, Palo.ESPADA));
        ronda.jugarCarta(beto, new Carta(3, Palo.BASTO));     // parda
        ronda.jugarCarta(ana, new Carta(4, Palo.ESPADA));     // después de parda empieza el mano
        ronda.jugarCarta(beto, new Carta(1, Palo.ESPADA));

        assertEquals(ellos, ronda.getGanador().orElseThrow());
    }

    @Test
    void siLaSegundaEsPardaGanaElQueGanoLaPrimera() {
        darCartas(ana, new Carta(1, Palo.ESPADA), new Carta(3, Palo.ESPADA), new Carta(5, Palo.ESPADA));
        darCartas(beto, new Carta(4, Palo.BASTO), new Carta(3, Palo.BASTO), new Carta(6, Palo.BASTO));
        Ronda ronda = rondaConAnaMano();

        ronda.jugarCarta(ana, new Carta(1, Palo.ESPADA));
        ronda.jugarCarta(beto, new Carta(4, Palo.BASTO));
        ronda.jugarCarta(ana, new Carta(3, Palo.ESPADA));
        ronda.jugarCarta(beto, new Carta(3, Palo.BASTO));     // parda

        assertEquals(nosotros, ronda.getGanador().orElseThrow());
    }

    @Test
    void siLasTresSonPardasGanaElMano() {
        darCartas(ana, new Carta(3, Palo.ESPADA), new Carta(2, Palo.ESPADA), new Carta(4, Palo.ESPADA));
        darCartas(beto, new Carta(3, Palo.BASTO), new Carta(2, Palo.BASTO), new Carta(4, Palo.BASTO));
        Ronda ronda = crearRonda(1, new SinFlor());           // Beto es mano

        ronda.jugarCarta(beto, new Carta(3, Palo.BASTO));
        ronda.jugarCarta(ana, new Carta(3, Palo.ESPADA));
        ronda.jugarCarta(beto, new Carta(2, Palo.BASTO));
        ronda.jugarCarta(ana, new Carta(2, Palo.ESPADA));
        ronda.jugarCarta(beto, new Carta(4, Palo.BASTO));
        ronda.jugarCarta(ana, new Carta(4, Palo.ESPADA));

        assertEquals(ellos, ronda.getGanador().orElseThrow());
    }

    @Test
    void elGanadorDeUnaBazaEmpiezaLaSiguiente() {
        darCartas(ana, new Carta(4, Palo.ESPADA), new Carta(5, Palo.ESPADA), new Carta(6, Palo.ESPADA));
        darCartas(beto, new Carta(1, Palo.BASTO), new Carta(4, Palo.BASTO), new Carta(6, Palo.BASTO));
        Ronda ronda = rondaConAnaMano();

        ronda.jugarCarta(ana, new Carta(4, Palo.ESPADA));
        ronda.jugarCarta(beto, new Carta(1, Palo.BASTO));

        assertEquals(beto, ronda.getJugadorDeTurno());
    }

    @Test
    void noSePuedeJugarFueraDeTurno() {
        darCartas(beto, new Carta(4, Palo.BASTO), new Carta(5, Palo.BASTO), new Carta(6, Palo.BASTO));
        Ronda ronda = rondaConAnaMano();

        assertThrows(IllegalStateException.class, () -> ronda.jugarCarta(beto, new Carta(4, Palo.BASTO)));
    }

    @Test
    void siUnoSeVaAlMazoGanaElOtroEquipo() {
        Ronda ronda = rondaConAnaMano();
        ronda.irseAlMazo(ana);
        assertEquals(ellos, ronda.getGanador().orElseThrow());
    }

    @Test
    void alRepartirDeACuatroCadaUnoRecibeTresCartas() {
        Jugador caro = new Jugador("Caro");
        Jugador dani = new Jugador("Dani");
        nosotros.agregarJugador(caro);
        ellos.agregarJugador(dani);
        Ronda ronda = new Ronda(List.of(ana, beto, caro, dani), nosotros, ellos, 0, new SinFlor(), 30);

        ronda.repartir(new Mazo());

        for (Jugador jugador : List.of(ana, beto, caro, dani)) {
            assertEquals(3, jugador.getCartasEnMano().size());
        }
    }

    // ---------- Truco ----------

    @Test
    void conUnTrucoSinResponderNoSePuedeTirarCarta() {
        darCartas(ana, new Carta(1, Palo.ESPADA), new Carta(4, Palo.ESPADA), new Carta(5, Palo.ESPADA));
        Ronda ronda = rondaConAnaMano();
        ronda.cantarTruco(ana);
        assertThrows(IllegalStateException.class, () -> ronda.jugarCarta(ana, new Carta(1, Palo.ESPADA)));
    }

    @Test
    void siNoQuierenElTrucoGanaElQueCantoUnPunto() {
        Ronda ronda = rondaConAnaMano();
        ronda.cantarTruco(ana);
        ronda.noQuererTruco(beto);
        assertEquals(nosotros, ronda.getGanador().orElseThrow());
        assertEquals(1, nosotros.getPuntos());
    }

    // ---------- Envido ----------

    @Test
    void envidoQueridoLoGanaElDeMasPuntos() {
        darCartas(ana, new Carta(7, Palo.ORO), new Carta(6, Palo.ORO), new Carta(1, Palo.ESPADA));    // 33
        darCartas(beto, new Carta(5, Palo.BASTO), new Carta(4, Palo.BASTO), new Carta(3, Palo.COPA)); // 29
        Ronda ronda = rondaConAnaMano();

        ronda.cantarEnvido(ana, TipoEnvido.ENVIDO);
        ronda.quererEnvido(beto);

        assertEquals(2, nosotros.getPuntos());
        assertEquals(0, ellos.getPuntos());
    }

    @Test
    void enEmpateDeEnvidoGanaElMano() {
        darCartas(ana, new Carta(7, Palo.ORO), new Carta(6, Palo.ORO), new Carta(1, Palo.ESPADA));    // 33
        darCartas(beto, new Carta(7, Palo.BASTO), new Carta(6, Palo.BASTO), new Carta(3, Palo.COPA)); // 33
        Ronda ronda = crearRonda(1, new SinFlor());                                                      // Beto es mano

        ronda.cantarEnvido(beto, TipoEnvido.ENVIDO);
        ronda.quererEnvido(ana);

        assertEquals(2, ellos.getPuntos());
    }

    @Test
    void elEnvidoVaPrimeroQueElTruco() {
        darCartas(ana, new Carta(7, Palo.ORO), new Carta(6, Palo.ORO), new Carta(1, Palo.ESPADA));
        darCartas(beto, new Carta(5, Palo.BASTO), new Carta(4, Palo.BASTO), new Carta(3, Palo.COPA));
        Ronda ronda = rondaConAnaMano();

        ronda.cantarTruco(ana);
        ronda.cantarEnvido(beto, TipoEnvido.ENVIDO);   // Beto responde al truco con envido
        ronda.quererEnvido(ana);

        assertTrue(ronda.getTruco().hayCantoPendiente());   // el truco sigue esperando respuesta
    }

    @Test
    void conEnvidoSinResponderNoSePuedeTirarCarta() {
        darCartas(ana, new Carta(7, Palo.ORO), new Carta(6, Palo.ORO), new Carta(1, Palo.ESPADA));
        Ronda ronda = rondaConAnaMano();
        ronda.cantarEnvido(ana, TipoEnvido.ENVIDO);
        assertThrows(IllegalStateException.class, () -> ronda.jugarCarta(ana, new Carta(7, Palo.ORO)));
    }

    // ---------- Flor ----------

    @Test
    void conFlorActivadaLaFlorSumaTres() {
        darCartas(ana, new Carta(7, Palo.ORO), new Carta(5, Palo.ORO), new Carta(6, Palo.ORO));
        darCartas(beto, new Carta(5, Palo.BASTO), new Carta(4, Palo.BASTO), new Carta(3, Palo.COPA));
        Ronda ronda = crearRonda(0, new ConFlor());

        ronda.cantarFlor(ana);

        assertEquals(3, nosotros.getPuntos());
    }

    @Test
    void florContraFlorGanaLaMejorYSuma6() {
        darCartas(ana, new Carta(7, Palo.ORO), new Carta(5, Palo.ORO), new Carta(6, Palo.ORO));       // 38
        darCartas(beto, new Carta(1, Palo.BASTO), new Carta(2, Palo.BASTO), new Carta(3, Palo.BASTO)); // 26
        Ronda ronda = crearRonda(0, new ConFlor());

        ronda.cantarFlor(ana);

        assertEquals(6, nosotros.getPuntos());
    }

    @Test
    void sinFlorActivadaNoSePuedeCantarFlor() {
        darCartas(ana, new Carta(7, Palo.ORO), new Carta(5, Palo.ORO), new Carta(6, Palo.ORO));
        Ronda ronda = crearRonda(0, new SinFlor());
        assertThrows(IllegalStateException.class, () -> ronda.cantarFlor(ana));
    }

    @Test
    void conFlorQuienTieneFlorNoPuedeCantarEnvido() {
        darCartas(ana, new Carta(7, Palo.ORO), new Carta(5, Palo.ORO), new Carta(6, Palo.ORO));
        Ronda ronda = crearRonda(0, new ConFlor());
        assertThrows(IllegalStateException.class, () -> ronda.cantarEnvido(ana, TipoEnvido.ENVIDO));
    }
}