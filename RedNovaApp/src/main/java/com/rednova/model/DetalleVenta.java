package com.rednova.model;

public class DetalleVenta {
    private int idDetalle;
    private int cantidad;
    private double precioAplicado;
    private String tipoConcepto;
    private Integer horasRentadas;
    private int idVenta;
    private Integer idProducto;
    private Integer idEspacio;

    public DetalleVenta(int idDetalle, int cantidad, double precioAplicado, String tipoConcepto,
                        Integer horasRentadas, int idVenta, Integer idProducto, Integer idEspacio) {
        this.idDetalle = idDetalle;
        this.cantidad = cantidad;
        this.precioAplicado = precioAplicado;
        this.tipoConcepto = tipoConcepto;
        this.horasRentadas = horasRentadas;
        this.idVenta = idVenta;
        this.idProducto = idProducto;
        this.idEspacio = idEspacio;
    }

    public int getIdDetalle() { return idDetalle; }
    public int getCantidad() { return cantidad; }
    public double getPrecioAplicado() { return precioAplicado; }
    public String getTipoConcepto() { return tipoConcepto; }
    public Integer getHorasRentadas() { return horasRentadas; }
    public int getIdVenta() { return idVenta; }
    public Integer getIdProducto() { return idProducto; }
    public Integer getIdEspacio() { return idEspacio; }
}