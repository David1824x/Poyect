package com.rednova.controller;

import com.rednova.dao.DetalleVentaDAO;
import com.rednova.model.DetalleVenta;
import com.rednova.model.ProductoStock;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class VentanaDetalleVenta {

    private final DetalleVentaDAO dao = new DetalleVentaDAO();
    private final TableView<DetalleVenta> tablaDetalle = new TableView<>();
    private final TableView<ProductoStock> tablaStock = new TableView<>();

    private final TextField txtIdDetalle = new TextField();
    private final ComboBox<String> cmbConcepto = new ComboBox<>();
    private final TextField txtIdVenta = new TextField();
    private final TextField txtIdProducto = new TextField();
    private final TextField txtIdEspacio = new TextField();
    private final TextField txtHoras = new TextField();
    private final TextField txtCantidad = new TextField();
    private final TextField txtPrecio = new TextField();

    public void mostrar() {
        Stage stage = new Stage();
        stage.setTitle("CRUD DetalleVenta - Trigger tr_DescontarInventarioVenta");

        BorderPane root = new BorderPane();
        root.setPadding(new Insets(15));
        root.setStyle("-fx-background-color: #1A1A1D;");

        // --- PANEL IZQUIERDO: FORMULARIO CRUD ---
        VBox panelForm = new VBox(8);
        panelForm.setPrefWidth(290);
        panelForm.setPadding(new Insets(12));
        panelForm.setStyle("-fx-background-color: #2F3136; -fx-background-radius: 8;");

        Label lblForm = new Label("GESTIÓN DETALLE VENTA");
        lblForm.setStyle("-fx-text-fill: #C3073F; -fx-font-size: 16px; -fx-font-weight: bold;");

        txtIdDetalle.setPromptText("ID Detalle (automático al insertar)");
        txtIdDetalle.setEditable(false);

        cmbConcepto.getItems().addAll("Producto", "RentaEspacio");
        cmbConcepto.setValue("Producto");
        cmbConcepto.setMaxWidth(Double.MAX_VALUE);

        txtIdVenta.setPromptText("ID Venta (ej. 1)");
        txtIdProducto.setPromptText("ID Producto (ej. 1..5)");
        txtIdEspacio.setPromptText("ID Espacio (solo RentaEspacio)");
        txtHoras.setPromptText("Horas Rentadas (solo RentaEspacio)");
        txtCantidad.setPromptText("Cantidad");
        txtPrecio.setPromptText("Precio Aplicado");

        actualizarCamposSegunConcepto();
        cmbConcepto.setOnAction(e -> actualizarCamposSegunConcepto());

        Button btnInsertar = crearBoton("Insertar (Dispara Trigger)", "#27ae60");
        Button btnActualizar = crearBoton("Actualizar Seleccionado", "#2980b9");
        Button btnEliminar = crearBoton("Eliminar Seleccionado", "#c0392b");
        Button btnLimpiar = crearBoton("Limpiar Campos", "#7f8c8d");

        btnInsertar.setOnAction(e -> insertarRegistro());
        btnActualizar.setOnAction(e -> actualizarRegistro());
        btnEliminar.setOnAction(e -> eliminarRegistro());
        btnLimpiar.setOnAction(e -> limpiarFormulario());

        panelForm.getChildren().addAll(
                lblForm,
                etiqueta("ID Detalle:"), txtIdDetalle,
                etiqueta("Tipo Concepto:"), cmbConcepto,
                etiqueta("ID Venta:"), txtIdVenta,
                etiqueta("ID Producto:"), txtIdProducto,
                etiqueta("ID Espacio:"), txtIdEspacio,
                etiqueta("Horas Rentadas:"), txtHoras,
                etiqueta("Cantidad:"), txtCantidad,
                etiqueta("Precio Aplicado:"), txtPrecio,
                btnInsertar, btnActualizar, btnEliminar, btnLimpiar
        );

        // --- PANEL CENTRAL/DERECHO: TABLAS EN VIVO ---
        VBox panelTablas = new VBox(12);
        panelTablas.setPadding(new Insets(0, 0, 0, 15));

        Label lblTabla1 = new Label("Registros en DetalleVenta (clic en una fila para editar/eliminar):");
        lblTabla1.setStyle("-fx-text-fill: white; -fx-font-weight: bold;");
        configurarTablaDetalle();

        Label lblTabla2 = new Label("Inventario en vivo (Tabla Producto - evidencia del Trigger):");
        lblTabla2.setStyle("-fx-text-fill: #F39C12; -fx-font-weight: bold;");
        configurarTablaStock();
        tablaStock.setPrefHeight(180);

        panelTablas.getChildren().addAll(lblTabla1, tablaDetalle, lblTabla2, tablaStock);
        VBox.setVgrow(tablaDetalle, Priority.ALWAYS);

        root.setLeft(panelForm);
        root.setCenter(panelTablas);

        recargarTablas();

        stage.setScene(new Scene(root, 1020, 640));
        stage.show();
    }

    private void configurarTablaDetalle() {
        TableColumn<DetalleVenta, Integer> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("idDetalle"));

        TableColumn<DetalleVenta, Integer> colVenta = new TableColumn<>("ID Venta");
        colVenta.setCellValueFactory(new PropertyValueFactory<>("idVenta"));

        TableColumn<DetalleVenta, String> colTipo = new TableColumn<>("Concepto");
        colTipo.setCellValueFactory(new PropertyValueFactory<>("tipoConcepto"));

        TableColumn<DetalleVenta, Integer> colProd = new TableColumn<>("ID Prod");
        colProd.setCellValueFactory(new PropertyValueFactory<>("idProducto"));

        TableColumn<DetalleVenta, Integer> colEsp = new TableColumn<>("ID Espacio");
        colEsp.setCellValueFactory(new PropertyValueFactory<>("idEspacio"));

        TableColumn<DetalleVenta, Integer> colHoras = new TableColumn<>("Horas");
        colHoras.setCellValueFactory(new PropertyValueFactory<>("horasRentadas"));

        TableColumn<DetalleVenta, Integer> colCant = new TableColumn<>("Cant.");
        colCant.setCellValueFactory(new PropertyValueFactory<>("cantidad"));

        TableColumn<DetalleVenta, Double> colPrecio = new TableColumn<>("Precio");
        colPrecio.setCellValueFactory(new PropertyValueFactory<>("precioAplicado"));

        tablaDetalle.getColumns().addAll(colId, colVenta, colTipo, colProd, colEsp, colHoras, colCant, colPrecio);
        tablaDetalle.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        tablaDetalle.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, sel) -> {
            if (sel != null) {
                txtIdDetalle.setText(String.valueOf(sel.getIdDetalle()));
                cmbConcepto.setValue(sel.getTipoConcepto());
                actualizarCamposSegunConcepto();
                txtIdVenta.setText(String.valueOf(sel.getIdVenta()));
                txtIdProducto.setText(sel.getIdProducto() != null ? String.valueOf(sel.getIdProducto()) : "");
                txtIdEspacio.setText(sel.getIdEspacio() != null ? String.valueOf(sel.getIdEspacio()) : "");
                txtHoras.setText(sel.getHorasRentadas() != null ? String.valueOf(sel.getHorasRentadas()) : "");
                txtCantidad.setText(String.valueOf(sel.getCantidad()));
                txtPrecio.setText(String.valueOf(sel.getPrecioAplicado()));
            }
        });
    }

    private void configurarTablaStock() {
        TableColumn<ProductoStock, Integer> colClave = new TableColumn<>("Clave");
        colClave.setCellValueFactory(new PropertyValueFactory<>("claveProducto"));

        TableColumn<ProductoStock, String> colNombre = new TableColumn<>("Producto");
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombreProducto"));

        TableColumn<ProductoStock, Double> colPrecio = new TableColumn<>("Precio Unit.");
        colPrecio.setCellValueFactory(new PropertyValueFactory<>("precioUnitario"));

        TableColumn<ProductoStock, Integer> colStock = new TableColumn<>("Stock Actual");
        colStock.setCellValueFactory(new PropertyValueFactory<>("stockActual"));

        TableColumn<ProductoStock, Integer> colMin = new TableColumn<>("Stock Mínimo");
        colMin.setCellValueFactory(new PropertyValueFactory<>("stockMinimo"));

        tablaStock.getColumns().addAll(colClave, colNombre, colPrecio, colStock, colMin);
        tablaStock.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        // Al hacer clic en un producto del inventario, rellena su ID y precio automáticamente
        tablaStock.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, sel) -> {
            if (sel != null && "Producto".equals(cmbConcepto.getValue())) {
                txtIdProducto.setText(String.valueOf(sel.getClaveProducto()));
                txtPrecio.setText(String.valueOf(sel.getPrecioUnitario()));
            }
        });
    }

    private void insertarRegistro() {
        try {
            DetalleVenta d = construirDesdeFormulario(0);
            String msgTrigger = dao.insertar(d);
            recargarTablas();
            limpiarFormulario();

            String texto = "Detalle insertado correctamente y stock actualizado por tr_DescontarInventarioVenta.";
            if (msgTrigger != null && !msgTrigger.isEmpty()) {
                texto += "\n\nMensaje de SQL Server:\n" + msgTrigger;
            }
            mostrarAlerta(Alert.AlertType.INFORMATION, "Operación Exitosa", texto);
        } catch (Exception ex) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al Insertar", ex.getMessage());
        }
    }

    private void actualizarRegistro() {
        try {
            if (txtIdDetalle.getText().isEmpty()) {
                mostrarAlerta(Alert.AlertType.WARNING, "Aviso", "Selecciona primero un registro de la tabla.");
                return;
            }
            int id = Integer.parseInt(txtIdDetalle.getText());
            DetalleVenta d = construirDesdeFormulario(id);
            dao.actualizar(d);
            recargarTablas();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Actualizado", "Detalle #" + id + " actualizado correctamente.");
        } catch (Exception ex) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al Actualizar", ex.getMessage());
        }
    }

    private void eliminarRegistro() {
        try {
            if (txtIdDetalle.getText().isEmpty()) {
                mostrarAlerta(Alert.AlertType.WARNING, "Aviso", "Selecciona primero un registro de la tabla.");
                return;
            }
            int id = Integer.parseInt(txtIdDetalle.getText());
            String msgTrigger = dao.eliminar(id);
            recargarTablas();
            limpiarFormulario();

            String texto = "Detalle #" + id + " eliminado.";
            if (msgTrigger != null && !msgTrigger.isEmpty()) {
                texto += "\n\nMensaje de SQL Server:\n" + msgTrigger;
            }
            mostrarAlerta(Alert.AlertType.INFORMATION, "Eliminado", texto);
        } catch (Exception ex) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al Eliminar", ex.getMessage());
        }
    }

    private DetalleVenta construirDesdeFormulario(int idDetalle) {
        String concepto = cmbConcepto.getValue();
        int idVenta = Integer.parseInt(txtIdVenta.getText().trim());
        int cantidad = Integer.parseInt(txtCantidad.getText().trim());
        double precio = Double.parseDouble(txtPrecio.getText().trim());

        Integer idProducto = null;
        Integer idEspacio = null;
        Integer horas = null;

        if ("Producto".equals(concepto)) {
            idProducto = Integer.parseInt(txtIdProducto.getText().trim());
        } else {
            idEspacio = Integer.parseInt(txtIdEspacio.getText().trim());
            horas = Integer.parseInt(txtHoras.getText().trim());
        }

        return new DetalleVenta(idDetalle, cantidad, precio, concepto, horas, idVenta, idProducto, idEspacio);
    }

    private void actualizarCamposSegunConcepto() {
        boolean esProducto = "Producto".equals(cmbConcepto.getValue());
        txtIdProducto.setDisable(!esProducto);
        txtIdEspacio.setDisable(esProducto);
        txtHoras.setDisable(esProducto);

        if (esProducto) {
            txtIdEspacio.clear();
            txtHoras.clear();
        } else {
            txtIdProducto.clear();
        }
    }

    private void recargarTablas() {
        try {
            tablaDetalle.setItems(FXCollections.observableArrayList(dao.listarTodos()));
            tablaStock.setItems(FXCollections.observableArrayList(dao.listarStockProductos()));
        } catch (Exception ex) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Consulta", ex.getMessage());
        }
    }

    private void limpiarFormulario() {
        txtIdDetalle.clear();
        txtIdVenta.clear();
        txtIdProducto.clear();
        txtIdEspacio.clear();
        txtHoras.clear();
        txtCantidad.clear();
        txtPrecio.clear();
        tablaDetalle.getSelectionModel().clearSelection();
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
        alert.showAndWait();
    }
}