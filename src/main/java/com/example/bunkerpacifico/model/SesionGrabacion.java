package com.example.bunkerpacifico.model;

import java.time.LocalDate;

public class SesionGrabacion extends ReservaEstudio {
    private int cantidadPistas;    // Rango cerrado: 4 a 32 pistas
    private boolean conIngeniero;  // Equivale a "si" o "no"

    private static final int TARIFA_HORA = 20000;
    private static final int TARIFA_PISTA = 1500;
    private static final int RECARGO_INGENIERO = 18000;

    // Constructor para crear desde el formulario (estado inicial "Agendada")
    public SesionGrabacion(String codigoReserva, LocalDate fecha, int duracionHoras,
                           int cantidadMusicos, Cliente cliente, int cantidadPistas, boolean conIngeniero) {
        super(codigoReserva, fecha, duracionHoras, cantidadMusicos, cliente);
        setCantidadPistas(cantidadPistas);
        this.conIngeniero = conIngeniero;
    }

    // Constructor sobrecargado para reconstruir desde la base de datos
    public SesionGrabacion(String codigoReserva, LocalDate fecha, int duracionHoras,
                           int cantidadMusicos, String estado, Cliente cliente, int cantidadPistas, boolean conIngeniero) {
        super(codigoReserva, fecha, duracionHoras, cantidadMusicos, estado, cliente);
        setCantidadPistas(cantidadPistas);
        this.conIngeniero = conIngeniero;
    }

    public int getCantidadPistas() {
        return cantidadPistas;
    }

    public void setCantidadPistas(int cantidadPistas) {
        if (cantidadPistas < 4 || cantidadPistas > 32) {
            throw new IllegalArgumentException("La cantidad de pistas debe estar entre 4 y 32.");
        }
        this.cantidadPistas = cantidadPistas;
    }

    public boolean isConIngeniero() {
        return conIngeniero;
    }

    public void setConIngeniero(boolean conIngeniero) {
        this.conIngeniero = conIngeniero;
    }

    public void setConIngeniero(String ingenieroTexto) {
        if (ingenieroTexto == null ||
                (!ingenieroTexto.equalsIgnoreCase("si") && !ingenieroTexto.equalsIgnoreCase("sí") && !ingenieroTexto.equalsIgnoreCase("no"))) {
            throw new IllegalArgumentException("El campo ingeniero debe ser 'si' o 'no'.");
        }
        this.conIngeniero = ingenieroTexto.equalsIgnoreCase("si") || ingenieroTexto.equalsIgnoreCase("sí");
    }

    @Override
    public int calcularCostoTotal() {
        int total = (getDuracionHoras() * TARIFA_HORA) + (cantidadPistas * TARIFA_PISTA);
        if (conIngeniero) {
            total += RECARGO_INGENIERO;
        }
        return total;
    }

    @Override
    public String generarComprobante() {
        return "COMPROBANTE SESIÓN GRABACIÓN | Código: " + getCodigoReserva() +
                " | Cliente: " + getCliente().getNombreCompleto() +
                " | Fecha: " + getFecha() +
                " | Pistas: " + cantidadPistas +
                " | Ingeniero: " + (conIngeniero ? "si" : "no") +
                " | Total: $" + calcularCostoTotal();
    }
}
