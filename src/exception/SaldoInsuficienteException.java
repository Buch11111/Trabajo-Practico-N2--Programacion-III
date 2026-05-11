package exception;

/**
 * Excepción lanzada cuando se intenta extraer o transferir más dinero del disponible.
 * Se dirige al servicio para abortar la operación y a la UI para mostrar el error al usuario.
 */
public class SaldoInsuficienteException extends Exception {
    public SaldoInsuficienteException(String mensaje) {
        super(mensaje);
    }
}
