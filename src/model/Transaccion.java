package model;

import java.time.LocalDateTime;

/**
 * Clase que representa un movimiento en la cuenta bancaria.
 * Se dirige a CuentaBancaria para guardar el historial de cada operación (composición).
 * Inmutable en sus atributos para garantizar la consistencia.
 */
public class Transaccion {
    private final TipoTransaccion tipo;
    private final double monto;
    private final LocalDateTime fechaHora;
    private final String descripcion;

    public Transaccion(TipoTransaccion tipo, double monto, String descripcion) {
        this.tipo = tipo;
        this.monto = monto;
        this.fechaHora = LocalDateTime.now();
        this.descripcion = descripcion;
    }

    public TipoTransaccion getTipo() {
        return tipo;
    }

    public double getMonto() {
        return monto;
    }

    public LocalDateTime getFechaHora() {
        return fechaHora;
    }

    public String getDescripcion() {
        return descripcion;
    }
}
