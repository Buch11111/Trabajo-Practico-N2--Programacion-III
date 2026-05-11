package service;

import exception.*;
import model.CuentaBancaria;
import model.TipoTransaccion;
import model.Transaccion;
import util.LoggerAuditoria;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Contiene toda la lógica de negocio para las operaciones del cajero.
 * Se encarga de aplicar las reglas, hacer validaciones robustas y delegar el registro.
 * Se dirige al modelo para actualizar el estado y a la UI para devolver respuestas.
 */
public class CajeroService {

    private static final BigDecimal LIMITE_EXTRACCION_DIARIO = new BigDecimal("10000.00");

    public void validarAcceso(CuentaBancaria cuenta, String pin) throws PinInvalidoException, CuentaInactivaException {
        if (!cuenta.isActiva()) {
            throw new CuentaInactivaException("La cuenta " + cuenta.getNumeroCuenta() + " está inactiva. Comuníquese con administración.");
        }
        if (!cuenta.getPin().equals(pin)) {
            throw new PinInvalidoException("PIN incorrecto para la cuenta " + cuenta.getNumeroCuenta());
        }
    }

    public void depositar(CuentaBancaria cuenta, double montoStr) throws CuentaInactivaException {
        if (!cuenta.isActiva()) throw new CuentaInactivaException("Cuenta inactiva.");
        if (montoStr <= 0) {
            throw new IllegalArgumentException("El monto a depositar debe ser mayor a cero.");
        }
        
        BigDecimal monto = BigDecimal.valueOf(montoStr);
        cuenta.setSaldo(cuenta.getSaldo().add(monto));
        
        Transaccion t = new Transaccion(TipoTransaccion.DEPOSITO, montoStr, "Depósito en cajero");
        cuenta.agregarTransaccion(t);
        
        LoggerAuditoria.registrarOperacion(TipoTransaccion.DEPOSITO, montoStr, cuenta.getSaldo());
    }

    public void extraer(CuentaBancaria cuenta, double montoStr) throws SaldoInsuficienteException, LimiteExtraccionExcedidoException, CuentaInactivaException {
        if (!cuenta.isActiva()) throw new CuentaInactivaException("Cuenta inactiva.");
        if (montoStr <= 0) {
            throw new IllegalArgumentException("El monto a extraer debe ser mayor a cero.");
        }

        BigDecimal monto = BigDecimal.valueOf(montoStr);

        if (monto.compareTo(LIMITE_EXTRACCION_DIARIO) > 0) {
            throw new LimiteExtraccionExcedidoException("El monto solicitado supera el límite por operación de " + LoggerAuditoria.formatearMoneda(LIMITE_EXTRACCION_DIARIO.doubleValue()));
        }

        if (cuenta.getSaldo().compareTo(monto) < 0) {
            throw new SaldoInsuficienteException("Saldo insuficiente para extraer " + LoggerAuditoria.formatearMoneda(montoStr));
        }

        cuenta.setSaldo(cuenta.getSaldo().subtract(monto));
        
        Transaccion t = new Transaccion(TipoTransaccion.EXTRACCION, montoStr, "Extracción en cajero");
        cuenta.agregarTransaccion(t);

        LoggerAuditoria.registrarOperacion(TipoTransaccion.EXTRACCION, montoStr, cuenta.getSaldo());
    }

    public void transferir(CuentaBancaria origen, CuentaBancaria destino, double montoStr) throws SaldoInsuficienteException, LimiteExtraccionExcedidoException, CuentaInactivaException {
        if (!origen.isActiva()) throw new CuentaInactivaException("La cuenta origen está inactiva.");
        if (!destino.isActiva()) throw new CuentaInactivaException("La cuenta destino está inactiva.");
        if (montoStr <= 0) {
            throw new IllegalArgumentException("El monto a transferir debe ser mayor a cero.");
        }

        BigDecimal monto = BigDecimal.valueOf(montoStr);

        if (origen.getSaldo().compareTo(monto) < 0) {
            throw new SaldoInsuficienteException("Saldo insuficiente para transferir " + LoggerAuditoria.formatearMoneda(montoStr));
        }

        // Operación atómica: Restamos de origen y sumamos a destino
        origen.setSaldo(origen.getSaldo().subtract(monto));
        destino.setSaldo(destino.getSaldo().add(monto));

        // Registro origen
        Transaccion tOrigen = new Transaccion(TipoTransaccion.TRANSFERENCIA, montoStr, "Transferencia enviada a " + destino.getNumeroCuenta());
        origen.agregarTransaccion(tOrigen);

        // Registro destino (recibe dinero, para el destino es como un depósito)
        Transaccion tDestino = new Transaccion(TipoTransaccion.TRANSFERENCIA, montoStr, "Transferencia recibida de " + origen.getNumeroCuenta());
        destino.agregarTransaccion(tDestino);

        System.out.println("--- Auditoría de Transferencia ---");
        LoggerAuditoria.registrarOperacion(TipoTransaccion.TRANSFERENCIA, montoStr, origen.getSaldo());
    }

    public void consultarSaldo(CuentaBancaria cuenta) throws CuentaInactivaException {
        if (!cuenta.isActiva()) throw new CuentaInactivaException("Cuenta inactiva.");
        Transaccion t = new Transaccion(TipoTransaccion.CONSULTA, 0.0, "Consulta de saldo");
        cuenta.agregarTransaccion(t);
        LoggerAuditoria.registrarOperacion(TipoTransaccion.CONSULTA, 0.0, cuenta.getSaldo());
    }

    public List<Transaccion> obtenerHistorial(CuentaBancaria cuenta) {
        List<Transaccion> todas = cuenta.getHistorialTransacciones();
        // Últimas 10 transacciones
        return todas.stream()
                .skip(Math.max(0, todas.size() - 10))
                .collect(Collectors.toList());
    }
}
