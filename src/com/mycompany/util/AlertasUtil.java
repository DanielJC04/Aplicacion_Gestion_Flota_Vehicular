package com.mycompany.util;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class AlertasUtil {

    public static boolean requiereMantenimiento(LocalDate proximoMantenimiento, int diasAnticipacion) {
        if (proximoMantenimiento == null)
            return false;
        LocalDate alertaDate = LocalDate.now().plusDays(diasAnticipacion);
        return !proximoMantenimiento.isAfter(alertaDate) && !proximoMantenimiento.isBefore(LocalDate.now());
    }

    public static boolean requiereRenovacionSeguro(LocalDate fechaVencimiento, int diasAnticipacion) {
        if (fechaVencimiento == null)
            return false;
        LocalDate alertaDate = LocalDate.now().plusDays(diasAnticipacion);
        return !fechaVencimiento.isAfter(alertaDate) && !fechaVencimiento.isBefore(LocalDate.now());
    }

    public static long diasRestantes(LocalDate fecha) {
        return ChronoUnit.DAYS.between(LocalDate.now(), fecha);
    }

    public static String obtenerEstadoAlerta(long diasRestantes) {
        if (diasRestantes < 0)
            return "VENCIDO";
        if (diasRestantes <= 7)
            return "CRÍTICO";
        if (diasRestantes <= 15)
            return "PRÓXIMO";
        return "OK";
    }

    public static String obtenerColorEstado(String estado) {
        return switch (estado) {
            case "VENCIDO" -> "#FF0000"; // Rojo
            case "CRÍTICO" -> "#FF6600"; // Naranja
            case "PRÓXIMO" -> "#FFFF00"; // Amarillo
            case "OK" -> "#00CC00"; // Verde
            default -> "#CCCCCC"; // Gris
        };
    }
}
