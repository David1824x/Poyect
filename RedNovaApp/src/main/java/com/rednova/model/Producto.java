package com.rednova.model;

public class Producto {
    private int claveProducto;
    private String nombreProducto;
    private int idCategoria;
    private String nombreCategoria;
    private double precioUnitario;
    private double costoUnitario;
    private int stockMinimo;
    private int stockActual;

    public Producto(int claveProducto, String nombreProducto, int idCategoria, String nombreCategoria,
                    double precioUnitario, double costoUnitario, int stockMinimo, int stockActual) {
        this.claveProducto = claveProducto;
        this.nombreProducto = nombreProducto;
        this.idCategoria = idCategoria;
        this.nombreCategoria = nombreCategoria;
        this.precioUnitario = precioUnitario;
        this.costoUnitario = costoUnitario;
        this.stockMinimo = stockMinimo;
        this.stockActual = stockActual;
    }

    public int getClaveProducto() { return claveProducto; }
    public String getNombreProducto() { return nombreProducto; }
    public int getIdCategoria() { return idCategoria; }
    public String getNombreCategoria() { return nombreCategoria; }
    public double getPrecioUnitario() { return precioUnitario; }
    public double getCostoUnitario() { return costoUnitario; }
    public int getStockMinimo() { return stockMinimo; }
    public int getStockActual() { return stockActual; }
}