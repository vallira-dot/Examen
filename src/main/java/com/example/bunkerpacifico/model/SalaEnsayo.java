package com.example.bunkerpacifico.model;

import java.time.LocalDate;

public class SalaEnsayo extends ReservaEstudio {
    private String tamanoSala; // Lista cerrada: "mediana" o "grande"
    private boolean backline;  // Equivale a "si" o "no"

    private static final int TARIFA_HORA = 12000;
    private static final int RECARGO_SALA_GRANDE = 4000;
    private static final int RECARGO_BACKLINE = 6000;

    // Constructor para crear desde el formulario (estado inicial "Agendada")
    public SalaEnsayo(String codigoReserva, LocalDate fecha, int duracionHoras,
                      int cantidadMusicos, Cliente cliente, String tamanoSala, boolean backline) {
        super(codigoReserva, fecha, duracionHoras, cantidadMusicos, cliente);
        setTamanoSala(tamanoSala);
        setBackline(backline);

    }

    // Constructor sobrecargado para reconstruir desde la base de datos
    public SalaEnsayo(String codigoReserva, LocalDate fecha, int duracionHoras,
                      int cantidadMusicos, String estado, Cliente cliente, String tamanoSala, boolean backline) {
        super(codigoReserva, fecha, duracionHoras, cantidadMusicos, estado, cliente);
        setTamanoSala(tamanoSala);
        setBackline(backline);

    }

    public String getTamanoSala() {
        return tamanoSala;
    }

    public void setTamanoSala(String tamanoSala) {
        if (tamanoSala == null ||
                (!tamanoSala.equalsIgnoreCase("mediana") && !tamanoSala.equalsIgnoreCase("grande"))) {
            throw new IllegalArgumentException("El tamaño de la sala debe ser 'mediana' o 'grande'.");
        }
        this.tamanoSala = tamanoSala.toLowerCase();
    }

    public boolean isBackline() {
        return backline;
    }

    public void setBackline(boolean backline) {
        this.backline = backline;
    }


    @Override
    public int calcularCostoTotal() {
        int total = getDuracionHoras() * TARIFA_HORA;
        if ("grande".equalsIgnoreCase(tamanoSala)) {
            total += RECARGO_SALA_GRANDE;
        }
        if (backline) {
            total += RECARGO_BACKLINE;
        }
        return total;
    }

    @Override
    public String generarComprobante() {
        return "COMPROBANTE SALA DE ENSAYO | Código: " + getCodigoReserva() +
                " | Cliente: " + getCliente().getNombreCompleto() +
                " | Fecha: " + getFecha() +
                " | Tamaño: " + tamanoSala +
                " | Backline: " + (backline ? "si" : "no") +
                " | Total: $" + calcularCostoTotal();
    }

    //RF2
    @Override
    public String getTipo() {
        return "Sala de ensayo";
    }
}