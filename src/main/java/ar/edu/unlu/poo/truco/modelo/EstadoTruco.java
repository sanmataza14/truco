package ar.edu.unlu.poo.truco.modelo;

import java.io.Serializable;

public class EstadoTruco implements Serializable {
    private NivelTruco nivelAceptado;
    private NivelTruco cantoPendiente;     // null si no hay nada esperando respuesta
    private Equipo equipoQueCanto;
    private Equipo equipoConElQuiero;      // el último que aceptó: solo él puede subir

    public EstadoTruco() {
        this.nivelAceptado = NivelTruco.SIN_CANTAR;
    }

    public void cantar(Equipo equipo) {
        if (this.hayCantoPendiente()) {
            if (equipo == this.equipoQueCanto) {
                throw new IllegalStateException("Hay que esperar la respuesta del otro equipo");
            }
            this.querer(equipo);           // subir la apuesta implica aceptar la anterior
        }
        if (this.equipoConElQuiero != null && this.equipoConElQuiero != equipo) {
            throw new IllegalStateException("Solo puede subir el equipo que tiene el quiero");
        }
        this.cantoPendiente = this.nivelAceptado.siguiente();
        this.equipoQueCanto = equipo;
    }

    public void querer(Equipo equipo) {
        this.validarRespuesta(equipo);
        this.nivelAceptado = this.cantoPendiente;
        this.equipoConElQuiero = equipo;
        this.cantoPendiente = null;
    }

    /** Devuelve los puntos que gana el equipo que cantó. */
    public int noQuerer(Equipo equipo) {
        this.validarRespuesta(equipo);
        this.cantoPendiente = null;
        return this.nivelAceptado.getPuntos();
    }

    private void validarRespuesta(Equipo equipo) {
        if (!this.hayCantoPendiente()) {
            throw new IllegalStateException("No hay ningún truco para responder");
        }
        if (equipo == this.equipoQueCanto) {
            throw new IllegalStateException("No podés responder tu propio canto");
        }
    }

    public boolean hayCantoPendiente() {
        return this.cantoPendiente != null;
    }

    public NivelTruco getNivelAceptado() {
        return this.nivelAceptado;
    }

    public NivelTruco getCantoPendiente() {
        return this.cantoPendiente;
    }

    public Equipo getEquipoQueCanto() {
        return this.equipoQueCanto;
    }

    public int getPuntosEnJuego() {
        return this.nivelAceptado.getPuntos();
    }
}