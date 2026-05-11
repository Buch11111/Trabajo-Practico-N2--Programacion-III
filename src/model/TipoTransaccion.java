package model;

/**
 * Enum que representa los distintos tipos de transacciones que pueden realizarse en el cajero.
 * Se dirige a la clase Transaccion para categorizar cada movimiento.
 */
public enum TipoTransaccion {
    DEPOSITO,
    EXTRACCION,
    TRANSFERENCIA,
    CONSULTA
}
