package ar.edu.unlu.poo.truco.observer;

public interface IObservable {
    void agregarObservador(IObservador observador);
    void removerObservador(IObservador observador);
    void notificarObservadores(Object evento);
}