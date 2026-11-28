package pe.edu.ulima.is2.viajes.reportes;

import pe.edu.ulima.is2.viajes.modelo.CategoriaCliente;
import pe.edu.ulima.is2.viajes.modelo.EstadoReserva;
import pe.edu.ulima.is2.viajes.modelo.Reserva;
import pe.edu.ulima.is2.viajes.modelo.TipoDestino;

import java.time.LocalDate;
import java.util.Locale;

/**
 * Genera el texto del comprobante de pago (boleta o factura) de una reserva.
 */
public class GeneradorComprobante {
    private static final double UMBRAL_DOCUMENTO_BOLETA = 700;
    private static final double FACTOR_IGV = 1.18;

    private int correlativoBoleta = 1;  // correlativo de boletas
    private int correlativoFactura = 1; // correlativo de facturas

    // Genera el comprobante
    public String generar(Reserva reserva, String tipo, String ruc, String razonSocial, String direccion,
                          boolean detalle, LocalDate fecha) {
        String comprobante = "";
        // obtener el total
        double montoTotal = reserva.getMontoTotal().doubleValue();
        if (reserva.getEstado() == EstadoReserva.CANCELADA) {
            throw new IllegalStateException("No se emite comprobante de una reserva cancelada");
        }
        if (tipo.equals("BOLETA")) {
            // cabecera
            comprobante += "========================================\n";
            comprobante += "       AGENCIA DE VIAJES ULIMA TOURS\n";
            comprobante += "            RUC 20123456789\n";
            comprobante += "========================================\n";
            comprobante += "BOLETA DE VENTA ELECTRONICA B001-" + String.format("%06d", correlativoBoleta) + "\n";
            correlativoBoleta++;
            comprobante += "Fecha de emision: " + (fecha.getDayOfMonth() < 10 ? "0" : "") + fecha.getDayOfMonth() + "/"
                    + (fecha.getMonthValue() < 10 ? "0" : "") + fecha.getMonthValue() + "/" + fecha.getYear() + "\n";
            comprobante += "Cliente: " + reserva.getCliente().getNombres() + "\n";
            // si el monto supera 700 se debe mostrar el documento del cliente
            if (montoTotal > UMBRAL_DOCUMENTO_BOLETA) {
                comprobante += "Documento: " + reserva.getCliente().getTipoDocumento() + " "
                        + reserva.getCliente().getNumeroDocumento() + "\n";
            }
            comprobante += "----------------------------------------\n";
            if (detalle) {
                // detalle del paquete
                comprobante += "Paquete: " + reserva.getPaquete().getCodigo() + " - " + reserva.getPaquete().getDestino() + "\n";
                comprobante += "Salida: " + (reserva.getPaquete().getFechaSalida().getDayOfMonth() < 10 ? "0" : "")
                        + reserva.getPaquete().getFechaSalida().getDayOfMonth() + "/"
                        + (reserva.getPaquete().getFechaSalida().getMonthValue() < 10 ? "0" : "")
                        + reserva.getPaquete().getFechaSalida().getMonthValue() + "/"
                        + reserva.getPaquete().getFechaSalida().getYear() + " (" + reserva.getPaquete().getDuracionDias()
                        + " dias)\n";
                comprobante += "Pasajeros: " + reserva.getPasajeros() + " x S/ "
                        + String.format(Locale.US, "%.2f", reserva.getPaquete().getPrecioPorPersona().doubleValue()) + "\n";
                if (reserva.isSeguroCancelacion()) {
                    comprobante += "Incluye seguro de cancelacion\n";
                }
                comprobante += "----------------------------------------\n";
            }
            comprobante += "TOTAL: S/ " + String.format(Locale.US, "%.2f", montoTotal) + "\n";
        } else if (tipo.equals("FACTURA")) {
            // validar ruc
            if (ruc == null || ruc.length() != 11 || !(ruc.startsWith("10") || ruc.startsWith("20"))) {
                throw new IllegalArgumentException("RUC invalido");
            }
            if (razonSocial == null || razonSocial.trim().isEmpty()) {
                throw new IllegalArgumentException("La razon social es obligatoria");
            }
            // cabecera
            comprobante += "========================================\n";
            comprobante += "       AGENCIA DE VIAJES ULIMA TOURS\n";
            comprobante += "            RUC 20123456789\n";
            comprobante += "========================================\n";
            comprobante += "FACTURA ELECTRONICA F001-" + String.format("%06d", correlativoFactura) + "\n";
            correlativoFactura++;
            comprobante += "Fecha de emision: " + (fecha.getDayOfMonth() < 10 ? "0" : "") + fecha.getDayOfMonth() + "/"
                    + (fecha.getMonthValue() < 10 ? "0" : "") + fecha.getMonthValue() + "/" + fecha.getYear() + "\n";
            comprobante += "Senor(es): " + razonSocial.trim() + "\n";
            comprobante += "RUC: " + ruc + "\n";
            if (direccion != null && !direccion.trim().isEmpty()) {
                comprobante += "Direccion: " + direccion.trim() + "\n";
            }
            comprobante += "----------------------------------------\n";
            if (detalle) {
                // detalle del paquete
                comprobante += "Paquete: " + reserva.getPaquete().getCodigo() + " - " + reserva.getPaquete().getDestino() + "\n";
                comprobante += "Salida: " + (reserva.getPaquete().getFechaSalida().getDayOfMonth() < 10 ? "0" : "")
                        + reserva.getPaquete().getFechaSalida().getDayOfMonth() + "/"
                        + (reserva.getPaquete().getFechaSalida().getMonthValue() < 10 ? "0" : "")
                        + reserva.getPaquete().getFechaSalida().getMonthValue() + "/"
                        + reserva.getPaquete().getFechaSalida().getYear() + " (" + reserva.getPaquete().getDuracionDias()
                        + " dias)\n";
                comprobante += "Pasajeros: " + reserva.getPasajeros() + " x S/ "
                        + String.format(Locale.US, "%.2f", reserva.getPaquete().getPrecioPorPersona().doubleValue()) + "\n";
                if (reserva.isSeguroCancelacion()) {
                    comprobante += "Incluye seguro de cancelacion\n";
                }
                comprobante += "----------------------------------------\n";
            }
            // los paquetes internacionales son exportacion de servicios y no pagan IGV
            if (reserva.getPaquete().getTipoDestino() == TipoDestino.INTERNACIONAL) {
                comprobante += "OP. EXONERADA: S/ " + String.format(Locale.US, "%.2f", montoTotal) + "\n";
                comprobante += "IGV (18%): S/ " + String.format(Locale.US, "%.2f", 0.0) + "\n";
            } else {
                double baseGravada = montoTotal / FACTOR_IGV;
                double impuesto = montoTotal - baseGravada;
                comprobante += "OP. GRAVADA: S/ " + String.format(Locale.US, "%.2f", baseGravada) + "\n";
                comprobante += "IGV (18%): S/ " + String.format(Locale.US, "%.2f", impuesto) + "\n";
            }
            comprobante += "TOTAL: S/ " + String.format(Locale.US, "%.2f", montoTotal) + "\n";
        } else {
            throw new IllegalArgumentException("Tipo de comprobante desconocido: " + tipo);
        }
        // pie
        comprobante += "========================================\n";
        if (reserva.getCliente().getCategoria() == CategoriaCliente.VIP) {
            comprobante += "Gracias por ser cliente VIP!\n";
        } else if (reserva.getCliente().getCategoria() == CategoriaCliente.FRECUENTE) {
            comprobante += "Gracias por viajar nuevamente con nosotros\n";
        } else {
            comprobante += "Gracias por su preferencia\n";
        }
        return comprobante;
    }

    // formato antiguo de comprobante (ya no se usa, pero lo dejamos por si acaso)
    private String formatoAntiguo(Reserva reserva) {
        String comprobante = "COMPROBANTE\n";
        comprobante += reserva.getCliente().getNombres() + "\n";
        comprobante += "S/ " + reserva.getMontoTotal() + "\n";
        return comprobante;
    }
}
