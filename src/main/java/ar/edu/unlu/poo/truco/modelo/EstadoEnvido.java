package ar.edu.unlu.poo.truco.modelo;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class EstadoEnvido implements Serializable {
    private final List<TipoEnvido> cantos;
    private Equipo equipoQueCanto;
    private boolean pendiente;
    private boolean resuelto;

    public EstadoEnvido() {
        this.cantos = new ArrayList<>();
    }

    public void cantar(Equipo equipo, TipoEnvido tipo) {
        if (this.resuelto) {
            throw new IllegalStateException("El envido ya se jugó en esta ronda");
        }
        if (this.pendiente && equipo == this.equipoQueCanto) {
            throw new IllegalStateException("Hay que esperar la respuesta del otro equipo");
        }
        if (!this.sePuedeCantar(tipo)) {
            throw new IllegalStateException("No se puede cantar " + tipo + " ahora");
        }
        this.cantos.add(tipo);
        this.equipoQueCanto = equipo;
        this.pendiente = true;
    }

    private boolean sePuedeCantar(TipoEnvido tipo) {
        if (this.cantos.isEmpty()) {
            return true;
        }
        TipoEnvido ultimo = this.cantos.get(this.cantos.size() - 1);
        return switch (tipo) {
            case ENVIDO -> ultimo == TipoEnvido.ENVIDO && this.cantos.size() == 1;   // "envido, envido"
            case REAL_ENVIDO -> ultimo == TipoEnvido.ENVIDO;
            case FALTA_ENVIDO -> ultimo != TipoEnvido.FALTA_ENVIDO;
        };
    }

    public void querer(Equipo equipo) {
        this.validarRespuesta(equipo);
        this.pendiente = false;
        this.resuelto = true;
    }

    /** Devuelve los puntos que gana el equipo que cantó. */
    public int noQuerer(Equipo equipo) {
        this.validarRespuesta(equipo);
        this.pendiente = false;
        this.resuelto = true;
        int puntos = 0;
        for (int i = 0; i < this.cantos.size() - 1; i++) {     // todos menos el último
            puntos += this.cantos.get(i).getPuntos();
        }
        return Math.max(1, puntos);
    }

    public int getPuntosSiSeQuiere(int puntosDeLaFalta) {
        if (this.cantos.contains(TipoEnvido.FALTA_ENVIDO)) {
            return puntosDeLaFalta;
        }
        int puntos = 0;
        for (TipoEnvido canto : this.cantos) {
            puntos += canto.getPuntos();
        }
        return puntos;
    }

    private void validarRespuesta(Equipo equipo) {
        if (!this.pendiente) {
            throw new IllegalStateException("No hay ningún envido para responder");
        }
        if (equipo == this.equipoQueCanto) {
            throw new IllegalStateException("No podés responder tu propio canto");
        }
    }

    /** Se usa cuando alguien canta flor: el envido queda anulado. */
    public void anular() {
        this.pendiente = false;
        this.resuelto = true;
    }

    public boolean hayCantoPendiente() {
        return this.pendiente;
    }

    public boolean estaResuelto() {
        return this.resuelto;
    }

    public Equipo getEquipoQueCanto() {
        return this.equipoQueCanto;
    }

    public List<TipoEnvido> getCantos() {
        return List.copyOf(this.cantos);
    }
}