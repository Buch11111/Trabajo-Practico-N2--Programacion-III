package exception;

/**
 * Excepción Protege contra operaciones no autorizadas.
 */
public class CuentaInactivaException extends Exception {

    public CuentaInactivaException(String mensaje) {
        super(mensaje);
    }
}
