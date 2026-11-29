package ar.edu.unlu.poo.truco;

import ar.edu.unlu.poo.truco.controlador.Controlador;
import ar.edu.unlu.poo.truco.vista.IVista;
import ar.edu.unlu.poo.truco.vista.VistaConsola;

public class App {
    public static void main(String[] args) {
        IVista vista = new VistaConsola();
        new Controlador(vista);
        vista.iniciar();
    }
}