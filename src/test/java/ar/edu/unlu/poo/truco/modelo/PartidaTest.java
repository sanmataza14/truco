package ar.edu.unlu.poo.truco.modelo;

import ar.edu.unlu.poo.truco.observer.IObservable;
import ar.edu.unlu.poo.truco.observer.IObservador;
import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class PartidaTest {

    /** Observador "espía": solo anota los eventos que recibe, para poder verificarlos. */
    private static class ObservadorEspia implements IObservador {
        private final List<Object> eventos = new ArrayList<>();

        @Override
        public void actualizar(IObservable fuente, Object evento) {
            this.eventos.add(evento);
        }
    }

    private Partida partidaDeDos(int puntos) {
        Partida partida = new Partida(new ConfiguracionPartida(2, puntos, false));
        partida.agregarJugador("Ana");
        partida.agregarJugador("Beto");
        return partida;
    }

    @Test
    void laConfiguracionNoAceptaTresJugadores() {
        assertThrows(IllegalArgumentException.class, () -> new ConfiguracionPartida(3, 30, false));
    }

    @Test
    void laConfiguracionNoAceptaJugarA20() {
        assertThrows(IllegalArgumentException.class, () -> new ConfiguracionPartida(2, 20, false));
    }

    @Test
    void noSePuedeIniciarSiFaltanJugadores() {
        Partida partida = new Partida(new ConfiguracionPartida(4, 30, true));
        partida.agregarJugador("Ana");
        partida.agregarJugador("Beto");
        assertThrows(IllegalStateException.class, partida::iniciar);
    }

    @Test
    void noSePuedenAgregarMasJugadoresQueLosConfigurados() {
        Partida partida = partidaDeDos(30);
        assertThrows(IllegalStateException.class, () -> partida.agregarJugador("Caro"));
    }

    @Test
    void deACuatroLosEquiposQuedanAlternados() {
        Partida partida = new Partida(new ConfiguracionPartida(4, 30, false));
        IJugador ana = partida.agregarJugador("Ana");
        IJugador beto = partida.agregarJugador("Beto");
        IJugador caro = partida.agregarJugador("Caro");
        IJugador dani = partida.agregarJugador("Dani");

        assertEquals(partida.getEquipoDe(ana.getId()), partida.getEquipoDe(caro.getId()));
        assertEquals(partida.getEquipoDe(beto.getId()), partida.getEquipoDe(dani.getId()));
        assertNotEquals(partida.getEquipoDe(ana.getId()), partida.getEquipoDe(beto.getId()));
    }

    @Test
    void alIniciarSeRepartenTresCartasYSeAvisaALosObservadores() {
        Partida partida = partidaDeDos(30);
        ObservadorEspia espia = new ObservadorEspia();
        partida.agregarObservador(espia);

        partida.iniciar();

        for (IJugador jugador : partida.getJugadores()) {
            assertEquals(3, jugador.getCartasEnMano().size());
        }
        assertEquals(List.of(Evento.NUEVA_RONDA), espia.eventos);
    }

    @Test
    void alTerminarUnaRondaEmpiezaOtraYCambiaElMano() {
        Partida partida = partidaDeDos(30);
        partida.iniciar();
        IJugador manoAnterior = partida.getMano();

        partida.irseAlMazo(manoAnterior.getId());

        assertNotEquals(manoAnterior, partida.getMano());
        assertEquals(1, partida.getEquipos().get(1).getPuntos());
    }

    @Test
    void laPartidaTerminaCuandoUnEquipoLlegaALosPuntos() {
        Partida partida = partidaDeDos(15);
        ObservadorEspia espia = new ObservadorEspia();
        partida.agregarObservador(espia);
        partida.iniciar();
        IJugador beto = partida.getJugadores().get(1);

        for (int i = 0; i < 15; i++) {
            partida.irseAlMazo(beto.getId());       // cada vez, "Nosotros" suma 1
        }

        assertTrue(partida.estaTerminada());
        assertEquals("Nosotros", partida.getGanador().orElseThrow().getNombre());
        assertTrue(espia.eventos.contains(Evento.PARTIDA_TERMINADA));
        assertThrows(IllegalStateException.class, () -> partida.irseAlMazo(beto.getId()));
    }

    @Test
    void siCantanTrucoTieneQueResponderElOtroEquipo() {
        Partida partida = partidaDeDos(30);
        partida.iniciar();
        IJugador mano = partida.getJugadorActivo();

        partida.cantarTruco(mano.getId());

        assertNotEquals(mano, partida.getJugadorActivo());
        assertEquals(NivelTruco.TRUCO, partida.getTrucoPendiente().orElseThrow());
    }
}