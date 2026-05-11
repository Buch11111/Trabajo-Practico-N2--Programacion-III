
import exception.CuentaInactivaException;
import exception.LimiteExtraccionExcedidoException;
import exception.PinInvalidoException;
import exception.SaldoInsuficienteException;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import model.CuentaBancaria;
import service.CajeroService;
import ui.ConsolaUI;

/**
 * Clase principal del Trabajo Práctico.
 */
public class Main {

    public static void main(String[] args) {
        // Inicializar base de datos ficticia
        Map<String, CuentaBancaria> db = new HashMap<>();

        // 1. Cuenta Activa con buen saldo
        CuentaBancaria cuenta1 = new CuentaBancaria("1001", "Alice Smith", new BigDecimal("50000.00"), "1234");
        // 2. Cuenta Activa con poco saldo
        CuentaBancaria cuenta2 = new CuentaBancaria("1002", "Bob Johnson", new BigDecimal("500.00"), "4321");
        // 3. Cuenta Inactiva
        CuentaBancaria cuenta3 = new CuentaBancaria("1003", "Charlie Brown", new BigDecimal("10000.00"), "0000");
        cuenta3.setActiva(false);

        db.put(cuenta1.getNumeroCuenta(), cuenta1);
        db.put(cuenta2.getNumeroCuenta(), cuenta2);
        db.put(cuenta3.getNumeroCuenta(), cuenta3);

        CajeroService service = new CajeroService();

        System.out.println("  cajero automatica  ");

        try {
            // Transacciones Variadas (Al menos 15)

            // 1. Consulta exitosa
            service.consultarSaldo(cuenta1);

            // 2. Extracción exitosa
            service.extraer(cuenta1, 5000.0);

            // 3. Depósito exitoso
            service.depositar(cuenta2, 2000.0);

            // 4. Transferencia exitosa
            service.transferir(cuenta1, cuenta2, 1000.0);

            // 5. Consulta exitosa
            service.consultarSaldo(cuenta2);

            // 6. Extracción con error: Saldo Insuficiente (cuenta 2 tiene 500 + 2000 + 1000 = 3500)
            System.out.println("-> Intentando extraer $5000 de cuenta 1002...");
            try {
                service.extraer(cuenta2, 5000.0);
            } catch (SaldoInsuficienteException e) {
                System.out.println("[EXCEPCIÓN CAPTURADA] " + e.getMessage());
            }

            // 7. Extracción con error: Límite Excedido
            System.out.println("-> Intentando extraer $15000 de cuenta 1001...");
            try {
                service.extraer(cuenta1, 15000.0);
            } catch (LimiteExtraccionExcedidoException e) {
                System.out.println("[EXCEPCIÓN CAPTURADA] " + e.getMessage());
            }

            // 8. Operación en cuenta inactiva
            System.out.println("-> consultando saldo de cuenta 1003 (inactiva)...");
            try {
                service.consultarSaldo(cuenta3);
            } catch (CuentaInactivaException e) {
                System.out.println("[EXCEPCIÓN CAPTURADA] " + e.getMessage());
            }

            // 9 a 13. Varias extracciones pequeñas en cuenta 1 para llenar historial
            service.extraer(cuenta1, 100.0);
            service.extraer(cuenta1, 200.0);
            service.extraer(cuenta1, 300.0);
            service.extraer(cuenta1, 400.0);
            service.extraer(cuenta1, 500.0);

            // 14. Depósito en cuenta 1
            service.depositar(cuenta1, 1000.0);

            // 15. Transferencia de cuenta 2 a cuenta 1
            service.transferir(cuenta2, cuenta1, 500.0);

            // 16. Validación de PIN fallida (Test extra)
            System.out.println("-> Intentando validar PIN erróneo en cuenta 1001...");
            try {
                service.validarAcceso(cuenta1, "9999");
            } catch (PinInvalidoException e) {
                System.out.println("[EXCEPCIÓN CAPTURADA] " + e.getMessage());
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        System.out.println("          FIN DE LA SIMULACIÓN AUTOMÁTICA                ");

        System.out.println("¿Desea iniciar la interfaz de usuario interactiva por consola? (S/N)");
        java.util.Scanner s = new java.util.Scanner(System.in);
        String rta = s.next();
        if (rta.equalsIgnoreCase("s")) {
            // Iniciar interfaz interactiva
            ConsolaUI ui = new ConsolaUI(service, db);
            ui.iniciar();
        } else {
            System.out.println("Finalizando programa");
        }
    }
}
