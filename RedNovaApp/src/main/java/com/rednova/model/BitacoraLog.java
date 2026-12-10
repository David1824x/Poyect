package com.rednova.model;

public class BitacoraLog {
    private int idLog;
    private String accion;
    private String tablaAfectada;
    private String descripcionDetallada;
    private String fechaHora;

    public BitacoraLog(int idLog, String accion, String tablaAfectada, String descripcionDetallada, String fechaHora) {
        this.idLog = idLog;
        this.accion = accion;
        this.tablaAfectada = tablaAfectada;
        this.descripcionDetallada = descripcionDetallada;
        this.fechaHora = fechaHora;
    }

    public int getIdLog() { return idLog; }
    public String getAccion() { return accion; }
    public String getTablaAfectada() { return tablaAfectada; }
    public String getDescripcionDetallada() { return descripcionDetallada; }
    public String getFechaHora() { return fechaHora; }
}