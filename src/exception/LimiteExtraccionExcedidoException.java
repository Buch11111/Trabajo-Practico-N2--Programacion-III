package exception;

/**
 * Excepción lanzada cuando el monto de extracción supera el límite ($10,000 por operación).
 * Se dirige a la UI para que el usuario ingrese un monto menor.
 */
public class LimiteExtraccionExcedidoException extends Exception {
    public LimiteExtraccionExcedidoException(String mensaje) {
        super(mensaje);
    }
}
