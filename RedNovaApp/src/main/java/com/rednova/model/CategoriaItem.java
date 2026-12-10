package com.rednova.model;

public class CategoriaItem {
    private int idCategoria;
    private String nombreCategoria;

    public CategoriaItem(int idCategoria, String nombreCategoria) {
        this.idCategoria = idCategoria;
        this.nombreCategoria = nombreCategoria;
    }

    public int getIdCategoria() { return idCategoria; }
    public String getNombreCategoria() { return nombreCategoria; }

    @Override
    public String toString() {
        return idCategoria + " - " + nombreCategoria;
    }
}