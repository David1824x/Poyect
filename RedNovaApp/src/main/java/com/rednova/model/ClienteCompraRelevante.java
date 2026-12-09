package com.rednova.model;

public class ClienteCompraRelevante {
    private String numeroControl;
    private String nombreCompleto;
    private String tipoUsuario;
    private int totalVisitasOVentas;
    private double dineroTotalGastado;

    public ClienteCompraRelevante(String numeroControl, String nombreCompleto, String tipoUsuario,
                                  int totalVisitasOVentas, double dineroTotalGastado) {
        this.numeroControl = numeroControl;
        this.nombreCompleto = nombreCompleto;
        this.tipoUsuario = tipoUsuario;
        this.totalVisitasOVentas = totalVisitasOVentas;
        this.dineroTotalGastado = dineroTotalGastado;
    }

    public String getNumeroControl() { return numeroControl; }
    public String getNombreCompleto() { return nombreCompleto; }
    public String getTipoUsuario() { return tipoUsuario; }
    public int getTotalVisitasOVentas() { return totalVisitasOVentas; }
    public double getDineroTotalGastado() { return dineroTotalGastado; }
}