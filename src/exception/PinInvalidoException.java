package exception;

/**
 * Excepción lanzada cuando el PIN ingresado no coincide con el de la cuenta.
 */
public class PinInvalidoException extends Exception {
    public PinInvalidoException(String mensaje) {
        super(mensaje);
    }
}
