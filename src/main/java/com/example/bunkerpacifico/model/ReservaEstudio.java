package com.example.bunkerpacifico.model;

import java.time.LocalDate;

public abstract class ReservaEstudio implements Comprobable {
    private String codigoReserva;
    private LocalDate fecha;
    private int duracionHoras;
    private int cantidadMusicos;
    private String estado;
    private Cliente cliente;

    public ReservaEstudio(String codigoReserva, LocalDate fecha, int duracionHoras, int cantidadMusicos, Cliente cliente) {
        setCodigoReserva(codigoReserva);
        setFecha(fecha);
        setDuracionHoras(duracionHoras);
        setCantidadMusicos(cantidadMusicos);
        setCliente(cliente);
        this.estado = "Agendada";
    }

    public abstract int calcularCostoTotal();

    public String getCodigoReserva() { return codigoReserva; }

    private void setCodigoReserva(String codigoReserva) {
        if (codigoReserva == null || !codigoReserva.matches("^RES-\\d{3}$")) {
            throw new IllegalArgumentException("El código debe tener el formato RES-### (ej. RES-001).");
        }
        this.codigoReserva = codigoReserva;
    }

    public LocalDate getFecha() { return fecha; }

    public void setFecha(LocalDate fecha) {
        if (fecha == null || fecha.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("La fecha no puede ser anterior a hoy.");
        }
        this.fecha = fecha;
    }

    public int getDuracionHoras() { return duracionHoras; }

    public void setDuracionHoras(int duracionHoras) {
        if (duracionHoras < 1 || duracionHoras > 12) {
            throw new IllegalArgumentException("La duración debe estar entre 1 y 12 horas.");
        }
        this.duracionHoras = duracionHoras;
    }

    public int getCantidadMusicos() { return cantidadMusicos; }

    public void setCantidadMusicos(int cantidadMusicos) {
        if (cantidadMusicos < 1 || cantidadMusicos > 15) {
            throw new IllegalArgumentException("La cantidad de músicos debe estar entre 1 y 15.");
        }
        this.cantidadMusicos = cantidadMusicos;
    }

    public String getEstado() { return estado; }

    public void setEstado(String estado) {
        if (!estado.equals("Agendada") && !estado.equals("En curso") &&
                !estado.equals("Por pagar") && !estado.equals("Finalizada")) {
            throw new IllegalArgumentException("Estado no válido.");
        }
        this.estado = estado;
    }

    public Cliente getCliente() { return cliente; }

    public void setCliente(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("La reserva debe estar asociada a un cliente.");
        }
        this.cliente = cliente;
    }
}
