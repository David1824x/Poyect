package com.rednova.model;

public class ProductoStock {
    private int claveProducto;
    private String nombreProducto;
    private double precioUnitario;
    private int stockActual;
    private int stockMinimo;

    public ProductoStock(int claveProducto, String nombreProducto, double precioUnitario, int stockActual, int stockMinimo) {
        this.claveProducto = claveProducto;
        this.nombreProducto = nombreProducto;
        this.precioUnitario = precioUnitario;
        this.stockActual = stockActual;
        this.stockMinimo = stockMinimo;
    }

    public int getClaveProducto() { return claveProducto; }
    public String getNombreProducto() { return nombreProducto; }
    public double getPrecioUnitario() { return precioUnitario; }
    public int getStockActual() { return stockActual; }
    public int getStockMinimo() { return stockMinimo; }
}