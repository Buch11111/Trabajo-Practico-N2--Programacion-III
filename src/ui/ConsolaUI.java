package ui;

import exception.*;
import java.util.InputMismatchException;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import model.CuentaBancaria;
import model.Transaccion;
import service.CajeroService;
import util.LoggerAuditoria;

/**
 * Interfaz de usuario por consola. Permite interactuar con el cajero usando un
 * bucle principal y switch expression. Se dirige al usuario para leer datos y
 * al servicio para procesarlos.
 */
public class ConsolaUI {

    private final CajeroService cajeroService;
    private final Map<String, CuentaBancaria> baseDatosCuentas;
    private final Scanner scanner;

    public ConsolaUI(CajeroService cajeroService, Map<String, CuentaBancaria> baseDatosCuentas) {
        this.cajeroService = cajeroService;
        this.baseDatosCuentas = baseDatosCuentas;
        this.scanner = new Scanner(System.in);
    }

    public void iniciar() {
        System.out.println("    BIENVENIDO AL CAJERO AUTOMÁTICO      ");

        CuentaBancaria cuentaActual = autenticarUsuario();
        if (cuentaActual == null) {
            System.out.println("Saliendo del sistema...");
            return;
        }

        boolean salir = false;
        while (!salir) {
            mostrarMenu();
            int opcion = leerEntero("Seleccione una opción: ");

            try {
                // Menú interactivo usando switch expression (Java 14+)
                salir = switch (opcion) {
                    case 1 -> {
                        cajeroService.consultarSaldo(cuentaActual);
                        yield false;
                    }
                    case 2 -> {
                        double monto = leerDouble("Ingrese monto a extraer: ");
                        cajeroService.extraer(cuentaActual, monto);
                        yield false;
                    }
                    case 3 -> {
                        double monto = leerDouble("Ingrese monto a depositar: ");
                        cajeroService.depositar(cuentaActual, monto);
                        yield false;
                    }
                    case 4 -> {
                        System.out.print("Ingrese número de cuenta destino: ");
                        String numDestino = scanner.next();
                        CuentaBancaria destino = baseDatosCuentas.get(numDestino);
                        if (destino == null) {
                            System.out.println("Cuenta destino no encontrada.");
                        } else {
                            double monto = leerDouble("Ingrese monto a transferir: ");
                            cajeroService.transferir(cuentaActual, destino, monto);
                        }
                        yield false;
                    }
                    case 5 -> {
                        List<Transaccion> historial = cajeroService.obtenerHistorial(cuentaActual);
                        System.out.println("\n--- ÚLTIMOS MOVIMIENTOS ---");
                        for (Transaccion t : historial) {
                            System.out.printf("[%s] %s - %s - Monto: %s\n",
                                    t.getFechaHora(), t.getTipo(), t.getDescripcion(), LoggerAuditoria.formatearMoneda(t.getMonto()));
                        }
                        System.out.println("---------------------------");
                        yield false;
                    }
                    case 6 -> {
                        System.out.println("Gracias por utilizar nuestro cajero. ¡Hasta luego!");
                        yield true;
                    }
                    default -> {
                        System.out.println("Opción no válida. Intente nuevamente.");
                        yield false;
                    }
                };
            } catch (SaldoInsuficienteException | LimiteExtraccionExcedidoException | CuentaInactivaException e) {
                System.out.println("[ERROR] " + e.getMessage());
            } catch (IllegalArgumentException e) {
                System.out.println("[ERROR DE VALIDACIÓN] " + e.getMessage());
            } catch (Exception e) {
                System.out.println("[ERROR INESPERADO] " + e.getMessage());
            }
        }
    }

    private CuentaBancaria autenticarUsuario() {
        System.out.print("Ingrese su número de cuenta: ");
        String numCuenta = scanner.next();

        CuentaBancaria cuenta = baseDatosCuentas.get(numCuenta);
        if (cuenta == null) {
            System.out.println("La cuenta no existe.");
            return null;
        }

        System.out.print("Ingrese su PIN: ");
        String pin = scanner.next();

        try {
            cajeroService.validarAcceso(cuenta, pin);
            System.out.println("Autenticación exitosa. ¡Hola, " + cuenta.getTitular() + "!");
            return cuenta;
        } catch (PinInvalidoException | CuentaInactivaException e) {
            System.out.println("[ACCESO DENEGADO] " + e.getMessage());
            return null;
        }
    }

    private int leerEntero(String mensaje) {
        while (true) {
            try {
                System.out.print(mensaje);
                return scanner.nextInt();
            } catch (InputMismatchException e) {
                System.out.println("[ERROR] Debe ingresar un número entero válido.");
                scanner.next(); // limpiar buffer
            }
        }
    }

    private double leerDouble(String mensaje) {
        while (true) {
            try {
                System.out.print(mensaje);
                String val = scanner.next(); // read as string
                // we replace comma with dot in case of locales
                val = val.replace(",", ".");
                return Double.parseDouble(val);
            } catch (NumberFormatException e) {
                System.out.println("[ERROR] Debe ingresar un monto numérico válido.");
            }
        }
    }

    private void mostrarMenu() {
        System.out.println("\n--- MENÚ PRINCIPAL ---");
        System.out.println("1. Consultar Saldo");
        System.out.println("2. Extraer Efectivo");
        System.out.println("3. Depositar Efectivo");
        System.out.println("4. Transferir a otra cuenta");
        System.out.println("5. Ver Historial de Movimientos");
        System.out.println("6. Salir");
    }
}
