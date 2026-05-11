package util;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.text.NumberFormat;
import java.util.Locale;
import model.TipoTransaccion;

/**
 * Clase utilitaria para formatear e imprimir los logs de las operaciones.
 * Utiliza StringBuilder según los requisitos (11).
 * Se dirige a la consola para mantener un registro auditable del sistema.
 */
public class LoggerAuditoria {

    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    
    public static void registrarOperacion(TipoTransaccion tipo, double monto, BigDecimal saldoResultante) {
        // Uso de StringBuilder para construcción de mensajes de log
        StringBuilder sb = new StringBuilder();
        
        // Formato requerido: [2024-01-15 14:30:25] EXTRACCIÓN: $500.00 | Saldo: $2,450.00
        sb.append("[")
          .append(LocalDateTime.now().format(formatter))
          .append("] ")
          .append(tipo.name())
          .append(":");
          
        if (tipo != TipoTransaccion.CONSULTA) {
            sb.append(" ").append(formatearMoneda(monto))
              .append(" |");
        } else {
            sb.append(" |");
        }
        
        sb.append(" Saldo: ").append(formatearMoneda(saldoResultante.doubleValue()));
        
        System.out.println(sb.toString());
    }

    public static String formatearMoneda(double monto) {
        // Formato de moneda: $XXX,XXX.00
        NumberFormat nf = NumberFormat.getCurrencyInstance(Locale.US);
        return nf.format(monto);
    }
}
