package com.rednova.model;

public class TicketVenta {
    private int idVenta;
    private String numeroControlCliente;
    private String fechaVenta;
    private double subtotal;
    private double total;
    private String metodoPago;

    public TicketVenta(int idVenta, String numeroControlCliente, String fechaVenta,
                       double subtotal, double total, String metodoPago) {
        this.idVenta = idVenta;
        this.numeroControlCliente = numeroControlCliente;
        this.fechaVenta = fechaVenta;
        this.subtotal = subtotal;
        this.total = total;
        this.metodoPago = metodoPago;
    }

    public int getIdVenta() { return idVenta; }
    public String getNumeroControlCliente() { return numeroControlCliente; }
    public String getFechaVenta() { return fechaVenta; }
    public double getSubtotal() { return subtotal; }
    public double getTotal() { return total; }
    public String getMetodoPago() { return metodoPago; }
}