package ar.edu.unlu.poo.truco.vista;

import ar.edu.unlu.poo.truco.controlador.Controlador;
import ar.edu.unlu.poo.truco.modelo.IJugador;

public interface IVista {
    void setControlador(Controlador controlador);
    void iniciar();
    void mostrarTurno(IJugador jugador);
    void mostrarMensaje(String mensaje);
    void mostrarError(String mensaje);
    void mostrarFinDeRonda(String resumen);
    void mostrarFinDePartida(String ganador);
}