package model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Clase principal que representa la cuenta de un usuario en el banco.
 * Tiene el estado (saldo, activa) y la inmutabilidad en el número de cuenta.
 * Se dirige a los servicios para realizar las operaciones transaccionales.
 */
public class CuentaBancaria {
    // 0. numeroCuenta: String (final, inmutable según requisitos)
    private final String numeroCuenta;
    
    // 1. Saldo: BigDecimal recomendado para precisión en dinero
    private BigDecimal saldo;
    
    // 2. titular: String
    private String titular;
    
    // 3. activa: boolean
    private boolean activa;
    
    // 4. historialTransacciones: ArrayList
    private final ArrayList<Transaccion> historialTransacciones;

    // PIN para el acceso (Opcional según requisitos pero útil para la UI)
    private final String pin;

    public CuentaBancaria(String numeroCuenta, String titular, BigDecimal saldoInicial, String pin) {
        this.numeroCuenta = numeroCuenta;
        this.titular = titular;
        this.saldo = saldoInicial != null ? saldoInicial : BigDecimal.ZERO;
        this.activa = true;
        this.historialTransacciones = new ArrayList<>();
        this.pin = pin;
    }

    public String getNumeroCuenta() {
        return numeroCuenta;
    }

    public BigDecimal getSaldo() {
        return saldo;
    }

    public void setSaldo(BigDecimal saldo) {
        this.saldo = saldo;
    }

    public String getTitular() {
        return titular;
    }

    public boolean isActiva() {
        return activa;
    }

    public void setActiva(boolean activa) {
        this.activa = activa;
    }

    public String getPin() {
        return pin;
    }

    public List<Transaccion> getHistorialTransacciones() {
        // Devolvemos una lista inmodificable para proteger el encapsulamiento
        // y evitar que se modifique desde fuera.
        return Collections.unmodifiableList(historialTransacciones);
    }

    public void agregarTransaccion(Transaccion transaccion) {
        this.historialTransacciones.add(transaccion);
    }
}
