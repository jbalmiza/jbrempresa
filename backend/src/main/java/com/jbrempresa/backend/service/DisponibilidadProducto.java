package com.jbrempresa.backend.service;

import java.time.LocalDate;
import java.time.ZoneId;
import com.jbrempresa.backend.entity.Producto;

/** Disponibilidad semanal compartida por publicación y confirmación de pedidos. */
public final class DisponibilidadProducto {
    private static final ZoneId ZONA = ZoneId.of("Europe/Madrid");
    private DisponibilidadProducto() {}

    public static boolean hoy(Producto producto) {
        return enFecha(producto, LocalDate.now(ZONA));
    }

    public static boolean enFecha(Producto producto, LocalDate fecha) {
        Boolean disponible = switch (fecha.getDayOfWeek()) {
            case MONDAY -> producto.getProDisLun();
            case TUESDAY -> producto.getProDisMar();
            case WEDNESDAY -> producto.getProDisMie();
            case THURSDAY -> producto.getProDisJue();
            case FRIDAY -> producto.getProDisVie();
            case SATURDAY -> producto.getProDisSab();
            case SUNDAY -> producto.getProDisDom();
        };
        return !Boolean.FALSE.equals(disponible);
    }
}
