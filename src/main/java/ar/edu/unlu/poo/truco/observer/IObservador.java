package ar.edu.unlu.poo.truco.observer;

public interface IObservador {
    void actualizar(IObservable fuente, Object evento);
}