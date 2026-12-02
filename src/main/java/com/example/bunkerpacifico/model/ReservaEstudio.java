package com.example.bunkerpacifico.model;

import java.time.LocalDate;

public abstract class ReservaEstudio implements Comprobable {
    private String codigoReserva;
    private LocalDate fecha;
    private int duracionHoras;
    private int cantidadMusicos;
    private String estado;
    private Cliente cliente;

    // Constructor para crear reservas nuevas desde el formulario (valida fecha >= hoy y fija estado inicial "Agendada")
    public ReservaEstudio(String codigoReserva, LocalDate fecha, int duracionHoras, int cantidadMusicos, Cliente cliente) {
        if (fecha == null || fecha.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("La fecha no puede ser anterior a hoy.");
        }
        setCodigoReserva(codigoReserva);
        setFecha(fecha);
        setDuracionHoras(duracionHoras);
        setCantidadMusicos(cantidadMusicos);
        setCliente(cliente);
        this.estado = "Agendada";
    }
    // Constructor sobrecargado para reconstruir reservas desde la base de datos
    public ReservaEstudio(String codigoReserva, LocalDate fecha, int duracionHoras, int cantidadMusicos, String estado, Cliente cliente) {
        setCodigoReserva(codigoReserva);
        setFecha(fecha);
        setDuracionHoras(duracionHoras);
        setCantidadMusicos(cantidadMusicos);
        setEstado(estado);
        setCliente(cliente);
    }
    public abstract int calcularCostoTotal();

    public int calcularCostoTotal(boolean aplicaDescuentoCliente) {
        int costo = calcularCostoTotal();
        return aplicaDescuentoCliente ? (int) Math.round(costo * 0.90) : costo;
    }

    public String getCodigoReserva() {
        return codigoReserva;
    }

    private void setCodigoReserva(String codigoReserva) {
        if (codigoReserva == null || !codigoReserva.matches("^RES-\\d{3}$")) {
            throw new IllegalArgumentException("El código debe tener el formato RES-### (ej. RES-001).");
        }
        this.codigoReserva = codigoReserva;
    }

    public LocalDate getFecha() {
        return fecha;
    }
    //Se verifica que la fecha no sea nula
    public void setFecha(LocalDate fecha) {
        if (fecha == null) {
            throw new IllegalArgumentException("La fecha no puede ser nula.");
        }
        this.fecha = fecha;
    }

    public int getDuracionHoras() {
        return duracionHoras;
    }

    public void setDuracionHoras(int duracionHoras) {
        if (duracionHoras < 1 || duracionHoras > 12) {
            throw new IllegalArgumentException("La duración debe estar entre 1 y 12 horas.");
        }
        this.duracionHoras = duracionHoras;
    }

    public int getCantidadMusicos() {
        return cantidadMusicos;
    }

    public void setCantidadMusicos(int cantidadMusicos) {
        if (cantidadMusicos < 1 || cantidadMusicos > 15) {
            throw new IllegalArgumentException("La cantidad de músicos debe estar entre 1 y 15.");
        }
        this.cantidadMusicos = cantidadMusicos;
    }

    public String getEstado() {
        return estado;
    }

    private void setEstado(String estado) {
        if (estado == null || (!estado.equals("Agendada") && !estado.equals("En curso") &&
                !estado.equals("Por pagar") && !estado.equals("Finalizada"))) {
            throw new IllegalArgumentException("Estado no válido. Debe ser: Agendada, En curso, Por pagar o Finalizada.");
        }
        this.estado = estado;
    }

    // Método auxiliar para avanzar en el orden estricto (C6 / Variante R1)
    public void avanzarEstado() {
        switch (this.estado) {
            case "Agendada":
                this.estado = "En curso";
                break;
            case "En curso":
                this.estado = "Por pagar";
                break;
            case "Por pagar":
                this.estado = "Finalizada";
                break;
            case "Finalizada":
                throw new IllegalStateException("Una reserva finalizada no admite modificaciones.");
            default:
                throw new IllegalStateException("Estado actual desconocido: " + this.estado);
        }
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("La reserva debe estar asociada a un cliente.");
        }
        this.cliente = cliente;
    }
    //RF2 pide una columna de tipo en la tabla
    public abstract String getTipo();

}
