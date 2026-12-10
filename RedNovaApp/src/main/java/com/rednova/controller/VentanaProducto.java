package com.rednova.controller;

import com.rednova.dao.ProductoDAO;
import com.rednova.model.BitacoraLog;
import com.rednova.model.CategoriaItem;
import com.rednova.model.Producto;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class VentanaProducto {

    private enum EstadoFormulario {
        NUEVO,
        VISUALIZACION,
        EDICION
    }

    private final ProductoDAO dao = new ProductoDAO();
    private final TableView<Producto> tablaProductos = new TableView<>();
    private final TableView<BitacoraLog> tablaBitacora = new TableView<>();

    private final Label lblEstadoModo = new Label();
    private final TextField txtClaveProducto = new TextField();
    private final TextField txtNombreProducto = new TextField();
    private final ComboBox<CategoriaItem> cmbCategoria = new ComboBox<>();
    private final TextField txtPrecioUnitario = new TextField();
    private final TextField txtCostoUnitario = new TextField();
    private final TextField txtStockMinimo = new TextField();
    private final TextField txtStockActual = new TextField();

    private final Button btnInsertar = crearBoton("Insertar Producto", "#27ae60");
    private final Button btnActualizar = crearBoton("🔓 Habilitar Edición", "#2980b9");
    private final Button btnEliminar = crearBoton("Eliminar Seleccionado", "#c0392b");
    private final Button btnLimpiar = crearBoton("Limpiar Campos", "#7f8c8d");

    private EstadoFormulario estadoActual = EstadoFormulario.NUEVO;

    public void mostrar() {
        Stage stage = new Stage();
        stage.setTitle("CRUD Producto - Trigger tr_AuditoriaMovimientosProducto");

        BorderPane root = new BorderPane();
        root.setPadding(new Insets(15));
        root.setStyle("-fx-background-color: #1A1A1D;");

        // --- PANEL IZQUIERDO: FORMULARIO CRUD PRODUCTO ---
        VBox panelForm = new VBox(8);
        panelForm.setPrefWidth(300);
        panelForm.setPadding(new Insets(12));
        panelForm.setStyle("-fx-background-color: #2F3136; -fx-background-radius: 8;");

        Label lblForm = new Label("GESTIÓN DE PRODUCTOS");
        lblForm.setStyle("-fx-text-fill: #C3073F; -fx-font-size: 16px; -fx-font-weight: bold;");

        lblEstadoModo.setMaxWidth(Double.MAX_VALUE);
        lblEstadoModo.setPadding(new Insets(4, 8, 4, 8));

        txtClaveProducto.setPromptText("Automático al insertar");
        txtClaveProducto.setDisable(true); // Nunca editable (IDENTITY)

        txtNombreProducto.setPromptText("Ej. Teclado Mecánico RGB");
        cmbCategoria.setPromptText("Selecciona categoría...");
        cmbCategoria.setMaxWidth(Double.MAX_VALUE);

        txtPrecioUnitario.setPromptText("Ej. 350.00");
        txtCostoUnitario.setPromptText("Ej. 210.00");
        txtStockMinimo.setPromptText("Ej. 5");
        txtStockActual.setPromptText("Ej. 15");

        btnInsertar.setOnAction(e -> insertarProducto());
        btnActualizar.setOnAction(e -> manejarBotonActualizar());
        btnEliminar.setOnAction(e -> eliminarProducto());
        btnLimpiar.setOnAction(e -> cambiarEstado(EstadoFormulario.NUEVO));

        panelForm.getChildren().addAll(
                lblForm,
                lblEstadoModo,
                etiqueta("Clave Producto (PK):"), txtClaveProducto,
                etiqueta("Nombre Producto:"), txtNombreProducto,
                etiqueta("Categoría:"), cmbCategoria,
                etiqueta("Precio Unitario ($):"), txtPrecioUnitario,
                etiqueta("Costo Unitario ($):"), txtCostoUnitario,
                etiqueta("Stock Mínimo:"), txtStockMinimo,
                etiqueta("Stock Actual:"), txtStockActual,
                btnInsertar, btnActualizar, btnEliminar, btnLimpiar
        );

        // --- PANEL CENTRAL/DERECHO: TABLAS EN VIVO ---
        VBox panelTablas = new VBox(12);
        panelTablas.setPadding(new Insets(0, 0, 0, 15));

        Label lblTabla1 = new Label("Catálogo de Productos (clic en una fila para inspeccionar):");
        lblTabla1.setStyle("-fx-text-fill: white; -fx-font-weight: bold;");
        configurarTablaProductos();

        Label lblTabla2 = new Label("BitacoraSistema en vivo (evidencia del Trigger tr_AuditoriaMovimientosProducto):");
        lblTabla2.setStyle("-fx-text-fill: #F39C12; -fx-font-weight: bold;");
        configurarTablaBitacora();
        tablaBitacora.setPrefHeight(190);

        panelTablas.getChildren().addAll(lblTabla1, tablaProductos, lblTabla2, tablaBitacora);
        VBox.setVgrow(tablaProductos, Priority.ALWAYS);

        root.setLeft(panelForm);
        root.setCenter(panelTablas);

        cargarCategorias();
        recargarTablas();
        cambiarEstado(EstadoFormulario.NUEVO);

        stage.setScene(new Scene(root, 1060, 650));
        stage.show();
    }

    private void configurarTablaProductos() {
        TableColumn<Producto, Integer> colClave = new TableColumn<>("Clave");
        colClave.setCellValueFactory(new PropertyValueFactory<>("claveProducto"));

        TableColumn<Producto, String> colNombre = new TableColumn<>("Producto");
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombreProducto"));

        TableColumn<Producto, String> colCat = new TableColumn<>("Categoría");
        colCat.setCellValueFactory(new PropertyValueFactory<>("nombreCategoria"));

        TableColumn<Producto, Double> colPrecio = new TableColumn<>("Precio ($)");
        colPrecio.setCellValueFactory(new PropertyValueFactory<>("precioUnitario"));

        TableColumn<Producto, Double> colCosto = new TableColumn<>("Costo ($)");
        colCosto.setCellValueFactory(new PropertyValueFactory<>("costoUnitario"));

        TableColumn<Producto, Integer> colMin = new TableColumn<>("Stock Mín.");
        colMin.setCellValueFactory(new PropertyValueFactory<>("stockMinimo"));

        TableColumn<Producto, Integer> colActual = new TableColumn<>("Stock Actual");
        colActual.setCellValueFactory(new PropertyValueFactory<>("stockActual"));

        tablaProductos.getColumns().addAll(colClave, colNombre, colCat, colPrecio, colCosto, colMin, colActual);
        tablaProductos.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        tablaProductos.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, sel) -> {
            if (sel != null) {
                cargarDatosEnFormulario(sel);
                cambiarEstado(EstadoFormulario.VISUALIZACION);
            }
        });
    }

    private void configurarTablaBitacora() {
        TableColumn<BitacoraLog, Integer> colId = new TableColumn<>("ID Log");
        colId.setCellValueFactory(new PropertyValueFactory<>("idLog"));
        colId.setMaxWidth(75);

        TableColumn<BitacoraLog, String> colAccion = new TableColumn<>("Acción");
        colAccion.setCellValueFactory(new PropertyValueFactory<>("accion"));
        colAccion.setMaxWidth(95);

        TableColumn<BitacoraLog, String> colFecha = new TableColumn<>("Fecha / Hora");
        colFecha.setCellValueFactory(new PropertyValueFactory<>("fechaHora"));
        colFecha.setMaxWidth(155);

        TableColumn<BitacoraLog, String> colDesc = new TableColumn<>("Descripción Detallada (Trigger)");
        colDesc.setCellValueFactory(new PropertyValueFactory<>("descripcionDetallada"));

        tablaBitacora.getColumns().addAll(colId, colAccion, colFecha, colDesc);
        tablaBitacora.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
    }

    private void cargarDatosEnFormulario(Producto p) {
        txtClaveProducto.setText(String.valueOf(p.getClaveProducto()));
        txtNombreProducto.setText(p.getNombreProducto());

        for (CategoriaItem cat : cmbCategoria.getItems()) {
            if (cat.getIdCategoria() == p.getIdCategoria()) {
                cmbCategoria.setValue(cat);
                break;
            }
        }

        txtPrecioUnitario.setText(String.valueOf(p.getPrecioUnitario()));
        txtCostoUnitario.setText(String.valueOf(p.getCostoUnitario()));
        txtStockMinimo.setText(String.valueOf(p.getStockMinimo()));
        txtStockActual.setText(String.valueOf(p.getStockActual()));
    }

    private void cambiarEstado(EstadoFormulario nuevoEstado) {
        this.estadoActual = nuevoEstado;

        switch (nuevoEstado) {
            case NUEVO:
                lblEstadoModo.setText("MODO: NUEVO PRODUCTO");
                lblEstadoModo.setStyle("-fx-background-color: #1e8449; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 4;");

                limpiarCamposTexto();
                tablaProductos.setDisable(false);
                tablaProductos.getSelectionModel().clearSelection();

                bloquearCamposEditables(false);

                btnInsertar.setDisable(false);
                btnActualizar.setDisable(true);
                btnActualizar.setText("🔓 Habilitar Edición");
                btnActualizar.setStyle("-fx-background-color: #2980b9; -fx-text-fill: white; -fx-font-weight: bold;");
                btnEliminar.setDisable(true);
                btnLimpiar.setText("Limpiar Campos");
                break;

            case VISUALIZACION:
                lblEstadoModo.setText("MODO: SOLO LECTURA (Producto #" + txtClaveProducto.getText() + ")");
                lblEstadoModo.setStyle("-fx-background-color: #2874a6; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 4;");

                tablaProductos.setDisable(false);
                bloquearCamposEditables(true);

                // Bloquea Insertar para impedir duplicar el producto seleccionado
                btnInsertar.setDisable(true);
                btnActualizar.setDisable(false);
                btnActualizar.setText("🔓 Habilitar Edición");
                btnActualizar.setStyle("-fx-background-color: #2980b9; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand;");
                btnEliminar.setDisable(false);
                btnLimpiar.setText("Nuevo Producto (Limpiar)");
                break;

            case EDICION:
                lblEstadoModo.setText("MODO: EDITANDO Producto #" + txtClaveProducto.getText());
                lblEstadoModo.setStyle("-fx-background-color: #d35400; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 4;");

                // Bloquea la tabla mientras se edita para no perder el registro actual
                tablaProductos.setDisable(true);
                bloquearCamposEditables(false);

                btnInsertar.setDisable(true);
                btnActualizar.setDisable(false);
                btnActualizar.setText("💾 Guardar Cambios");
                btnActualizar.setStyle("-fx-background-color: #e67e22; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand;");
                btnEliminar.setDisable(true);
                btnLimpiar.setText("Cancelar Edición");
                break;
        }
    }

    private void manejarBotonActualizar() {
        if (estadoActual == EstadoFormulario.VISUALIZACION) {
            cambiarEstado(EstadoFormulario.EDICION);
        } else if (estadoActual == EstadoFormulario.EDICION) {
            guardarActualizacion();
        }
    }

    private void insertarProducto() {
        try {
            if (estadoActual != EstadoFormulario.NUEVO) {
                mostrarAlerta(Alert.AlertType.WARNING, "Acción no permitida", "Presiona 'Nuevo Producto' antes de insertar un registro nuevo.");
                return;
            }
            Producto p = construirDesdeFormulario(0);
            String msgTrigger = dao.insertar(p);
            recargarTablas();
            cambiarEstado(EstadoFormulario.NUEVO);

            String texto = "Producto registrado correctamente.";
            if (msgTrigger != null && !msgTrigger.isEmpty()) {
                texto += "\n\nMensaje de SQL Server:\n" + msgTrigger;
            }
            mostrarAlerta(Alert.AlertType.INFORMATION, "Inserción Exitosa", texto);
        } catch (NumberFormatException nfe) {
            mostrarAlerta(Alert.AlertType.WARNING, "Datos inválidos", "Verifica que precio, costo y stocks sean valores numéricos válidos.");
        } catch (Exception ex) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al Insertar", ex.getMessage());
        }
    }

    private void guardarActualizacion() {
        try {
            if (txtClaveProducto.getText().isEmpty()) {
                mostrarAlerta(Alert.AlertType.WARNING, "Aviso", "No hay ningún producto seleccionado.");
                return;
            }
            int clave = Integer.parseInt(txtClaveProducto.getText());
            Producto p = construirDesdeFormulario(clave);
            String msgTrigger = dao.actualizar(p);

            recargarTablas();
            for (Producto item : tablaProductos.getItems()) {
                if (item.getClaveProducto() == clave) {
                    tablaProductos.getSelectionModel().select(item);
                    break;
                }
            }
            if (tablaProductos.getSelectionModel().getSelectedItem() == null) {
                cambiarEstado(EstadoFormulario.NUEVO);
            }

            String texto = "Producto #" + clave + " actualizado correctamente.";
            if (msgTrigger != null && !msgTrigger.isEmpty()) {
                texto += "\n\nMensaje de SQL Server:\n" + msgTrigger;
            }
            mostrarAlerta(Alert.AlertType.INFORMATION, "Actualización Exitosa", texto);
        } catch (NumberFormatException nfe) {
            mostrarAlerta(Alert.AlertType.WARNING, "Datos inválidos", "Verifica que precio, costo y stocks sean valores numéricos válidos.");
        } catch (Exception ex) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al Actualizar", ex.getMessage());
        }
    }

    private void eliminarProducto() {
        try {
            if (txtClaveProducto.getText().isEmpty()) {
                mostrarAlerta(Alert.AlertType.WARNING, "Aviso", "Selecciona primero un producto de la tabla.");
                return;
            }
            int clave = Integer.parseInt(txtClaveProducto.getText());

            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                    "¿Eliminar el producto #" + clave + " (" + txtNombreProducto.getText() + ")?",
                    ButtonType.YES, ButtonType.NO);
            confirm.setTitle("Confirmar Eliminación");
            confirm.setHeaderText(null);
            if (confirm.showAndWait().orElse(ButtonType.NO) != ButtonType.YES) {
                return;
            }

            String msgTrigger = dao.eliminar(clave);
            recargarTablas();
            cambiarEstado(EstadoFormulario.NUEVO);

            String texto = "Producto #" + clave + " eliminado.";
            if (msgTrigger != null && !msgTrigger.isEmpty()) {
                texto += "\n\nMensaje de SQL Server:\n" + msgTrigger;
            }
            mostrarAlerta(Alert.AlertType.INFORMATION, "Eliminado", texto);
        } catch (Exception ex) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al Eliminar", ex.getMessage());
        }
    }

    private Producto construirDesdeFormulario(int claveProducto) {
        String nombre = txtNombreProducto.getText().trim();
        if (nombre.isEmpty()) {
            throw new IllegalArgumentException("El nombre del producto es obligatorio.");
        }

        CategoriaItem categoria = cmbCategoria.getValue();
        if (categoria == null) {
            throw new IllegalArgumentException("Selecciona una categoría para el producto.");
        }

        double precio = Double.parseDouble(txtPrecioUnitario.getText().trim());
        double costo = Double.parseDouble(txtCostoUnitario.getText().trim());
        int stockMin = Integer.parseInt(txtStockMinimo.getText().trim());
        int stockAct = Integer.parseInt(txtStockActual.getText().trim());

        if (precio < 0 || costo < 0 || stockMin < 0 || stockAct < 0) {
            throw new IllegalArgumentException("Precio, costo y existencias no pueden ser negativos.");
        }

        return new Producto(
                claveProducto,
                nombre,
                categoria.getIdCategoria(),
                categoria.getNombreCategoria(),
                precio,
                costo,
                stockMin,
                stockAct
        );
    }

    private void bloquearCamposEditables(boolean bloquear) {
        txtNombreProducto.setDisable(bloquear);
        cmbCategoria.setDisable(bloquear);
        txtPrecioUnitario.setDisable(bloquear);
        txtCostoUnitario.setDisable(bloquear);
        txtStockMinimo.setDisable(bloquear);
        txtStockActual.setDisable(bloquear);
    }

    private void limpiarCamposTexto() {
        txtClaveProducto.clear();
        txtNombreProducto.clear();
        if (!cmbCategoria.getItems().isEmpty()) {
            cmbCategoria.getSelectionModel().selectFirst();
        }
        txtPrecioUnitario.clear();
        txtCostoUnitario.clear();
        txtStockMinimo.clear();
        txtStockActual.clear();
    }

    private void cargarCategorias() {
        try {
            cmbCategoria.setItems(FXCollections.observableArrayList(dao.listarCategorias()));
        } catch (Exception ex) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al cargar categorías", ex.getMessage());
        }
    }

    private void recargarTablas() {
        try {
            tablaProductos.setItems(FXCollections.observableArrayList(dao.listarTodos()));
            tablaBitacora.setItems(FXCollections.observableArrayList(dao.listarBitacoraProducto()));
        } catch (Exception ex) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Consulta", ex.getMessage());
        }
    }

    private Label etiqueta(String texto) {
        Label l = new Label(texto);
        l.setStyle("-fx-text-fill: #DDDDDD; -fx-font-size: 12px;");
        return l;
    }

    private Button crearBoton(String texto, String colorHex) {
        Button b = new Button(texto);
        b.setMaxWidth(Double.MAX_VALUE);
        b.setStyle("-fx-background-color: " + colorHex + "; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand;");
        return b;
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.setHeight(700);
        alert.setWidth(700);
        alert.showAndWait();
    }
}