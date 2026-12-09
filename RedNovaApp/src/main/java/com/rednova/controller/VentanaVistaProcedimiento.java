package com.rednova.controller;

import com.rednova.dao.VistaProcedimientoDAO;
import com.rednova.model.ClienteCompraRelevante;
import com.rednova.model.TicketVenta;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import java.util.List;

public class VentanaVistaProcedimiento {

    private final VistaProcedimientoDAO dao = new VistaProcedimientoDAO();
    private final TableView<ClienteCompraRelevante> tablaVista = new TableView<>();
    private final TableView<TicketVenta> tablaTickets = new TableView<>();

    private final Label lblClienteSeleccionado = new Label("Cliente seleccionado: Todos (haz clic en una fila de la vista)");
    private final TextField txtIdVenta = new TextField();
    private final TextField txtIdProducto = new TextField();
    private final TextField txtCantidad = new TextField();
    private final TextArea txtResultadoSp = new TextArea();

    private String filtroClienteActual = null;

    public void mostrar() {
        Stage stage = new Stage();
        stage.setTitle("Vista Clientes Relevantes + Procedimiento sp_AgregarProductoVenta");

        VBox root = new VBox(15);
        root.setPadding(new Insets(15));
        root.setStyle("-fx-background-color: #1A1A1D;");

        // --- SECCIÓN SUPERIOR: VISTA (vistaClientesComprasRelevantes) ---
        HBox barraVista = new HBox(15);
        Label lblVista = new Label("1. VISTA: vistaClientesComprasRelevantes (Compras > $40.00)");
        lblVista.setStyle("-fx-text-fill: #C3073F; -fx-font-size: 16px; -fx-font-weight: bold;");

        Button btnVerTodos = new Button("Mostrar Todos los Tickets");
        btnVerTodos.setStyle("-fx-background-color: #2F3136; -fx-text-fill: white; -fx-border-color: #C3073F; -fx-cursor: hand;");
        btnVerTodos.setOnAction(e -> {
            filtroClienteActual = null;
            tablaVista.getSelectionModel().clearSelection();
            lblClienteSeleccionado.setText("Cliente seleccionado: Todos");
            cargarTickets(null);
        });

        barraVista.getChildren().addAll(lblVista, btnVerTodos);

        configurarTablaVista();
        tablaVista.setPrefHeight(200);

        // --- SECCIÓN INFERIOR: PROCEDIMIENTO ALMACENADO CONECTADO ---
        HBox seccionInferior = new HBox(15);
        VBox.setVgrow(seccionInferior, Priority.ALWAYS);

        // Izquierda: Parámetros y ejecución de sp_AgregarProductoVenta
        VBox panelSp = new VBox(8);
        panelSp.setPrefWidth(360);
        panelSp.setPadding(new Insets(12));
        panelSp.setStyle("-fx-background-color: #2F3136; -fx-background-radius: 8;");

        Label lblSp = new Label("2. PROCEDIMIENTO: sp_AgregarProductoVenta");
        lblSp.setStyle("-fx-text-fill: #F39C12; -fx-font-size: 14px; -fx-font-weight: bold;");

        lblClienteSeleccionado.setStyle("-fx-text-fill: #CCCCCC; -fx-font-size: 12px;");

        txtIdVenta.setPromptText("@idVenta (se llena al elegir cliente/ticket)");
        txtIdProducto.setPromptText("@idProducto (ej. 1=Bebida, 2=Papas, 5=Agua)");
        txtCantidad.setPromptText("@cantidad (ej. 2)");

        Button btnEjecutarSp = new Button("Ejecutar Procedimiento Almacenado");
        btnEjecutarSp.setMaxWidth(Double.MAX_VALUE);
        btnEjecutarSp.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand;");
        btnEjecutarSp.setOnAction(e -> ejecutarProcedimiento());

        Label lblSalida = new Label("Respuesta de SQL Server:");
        lblSalida.setStyle("-fx-text-fill: #DDDDDD; -fx-font-size: 12px;");

        txtResultadoSp.setEditable(false);
        txtResultadoSp.setWrapText(true);
        txtResultadoSp.setPrefHeight(95);
        txtResultadoSp.setPromptText("Aquí aparecerá el mensaje devuelto por sp_AgregarProductoVenta...");

        panelSp.getChildren().addAll(
                lblSp, lblClienteSeleccionado,
                etiqueta("Parámetro @idVenta:"), txtIdVenta,
                etiqueta("Parámetro @idProducto:"), txtIdProducto,
                etiqueta("Parámetro @cantidad:"), txtCantidad,
                btnEjecutarSp, lblSalida, txtResultadoSp
        );

        // Derecha: Tickets del cliente (evidencia del cambio en Venta tras ejecutar el SP)
        VBox panelTickets = new VBox(8);
        HBox.setHgrow(panelTickets, Priority.ALWAYS);

        Label lblTickets = new Label("Tickets en Tabla Venta (clic para seleccionar @idVenta):");
        lblTickets.setStyle("-fx-text-fill: white; -fx-font-weight: bold;");

        configurarTablaTickets();
        VBox.setVgrow(tablaTickets, Priority.ALWAYS);

        panelTickets.getChildren().addAll(lblTickets, tablaTickets);

        seccionInferior.getChildren().addAll(panelSp, panelTickets);
        root.getChildren().addAll(barraVista, tablaVista, seccionInferior);

        cargarVista();
        cargarTickets(null);

        stage.setScene(new Scene(root, 1020, 620));
        stage.show();
    }

    private void configurarTablaVista() {
        TableColumn<ClienteCompraRelevante, String> colControl = new TableColumn<>("No. Control");
        colControl.setCellValueFactory(new PropertyValueFactory<>("numeroControl"));

        TableColumn<ClienteCompraRelevante, String> colNombre = new TableColumn<>("Cliente");
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombreCompleto"));

        TableColumn<ClienteCompraRelevante, String> colTipo = new TableColumn<>("Tipo Usuario");
        colTipo.setCellValueFactory(new PropertyValueFactory<>("tipoUsuario"));

        TableColumn<ClienteCompraRelevante, Integer> colVisitas = new TableColumn<>("Total Ventas");
        colVisitas.setCellValueFactory(new PropertyValueFactory<>("totalVisitasOVentas"));

        TableColumn<ClienteCompraRelevante, Double> colGastado = new TableColumn<>("Dinero Total Gastado ($)");
        colGastado.setCellValueFactory(new PropertyValueFactory<>("dineroTotalGastado"));

        tablaVista.getColumns().addAll(colControl, colNombre, colTipo, colVisitas, colGastado);
        tablaVista.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        // Conexión Vista -> Procedimiento: al elegir un cliente en la vista, carga sus tickets y prepara @idVenta
        tablaVista.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, sel) -> {
            if (sel != null) {
                filtroClienteActual = sel.getNumeroControl();
                lblClienteSeleccionado.setText("Cliente: " + sel.getNombreCompleto() + " (" + filtroClienteActual + ")");
                cargarTickets(filtroClienteActual);
            }
        });
    }

    private void configurarTablaTickets() {
        TableColumn<TicketVenta, Integer> colId = new TableColumn<>("ID Venta");
        colId.setCellValueFactory(new PropertyValueFactory<>("idVenta"));

        TableColumn<TicketVenta, String> colCliente = new TableColumn<>("Cliente");
        colCliente.setCellValueFactory(new PropertyValueFactory<>("numeroControlCliente"));

        TableColumn<TicketVenta, String> colFecha = new TableColumn<>("Fecha");
        colFecha.setCellValueFactory(new PropertyValueFactory<>("fechaVenta"));

        TableColumn<TicketVenta, Double> colSub = new TableColumn<>("Subtotal ($)");
        colSub.setCellValueFactory(new PropertyValueFactory<>("subtotal"));

        TableColumn<TicketVenta, Double> colTotal = new TableColumn<>("Total ($)");
        colTotal.setCellValueFactory(new PropertyValueFactory<>("total"));

        TableColumn<TicketVenta, String> colMetodo = new TableColumn<>("Método Pago");
        colMetodo.setCellValueFactory(new PropertyValueFactory<>("metodoPago"));

        tablaTickets.getColumns().addAll(colId, colCliente, colFecha, colSub, colTotal, colMetodo);
        tablaTickets.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        tablaTickets.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, sel) -> {
            if (sel != null) {
                txtIdVenta.setText(String.valueOf(sel.getIdVenta()));
            }
        });
    }

    private void cargarVista() {
        try {
            tablaVista.setItems(FXCollections.observableArrayList(dao.consultarVistaClientes()));
        } catch (Exception ex) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error en Vista", ex.getMessage());
        }
    }

    private void cargarTickets(String numeroControl) {
        try {
            List<TicketVenta> tickets = dao.listarTickets(numeroControl);
            tablaTickets.setItems(FXCollections.observableArrayList(tickets));
            if (!tickets.isEmpty()) {
                txtIdVenta.setText(String.valueOf(tickets.get(0).getIdVenta()));
            }
        } catch (Exception ex) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al cargar tickets", ex.getMessage());
        }
    }

    private void ejecutarProcedimiento() {
        try {
            int idVenta = Integer.parseInt(txtIdVenta.getText().trim());
            int idProducto = Integer.parseInt(txtIdProducto.getText().trim());
            int cantidad = Integer.parseInt(txtCantidad.getText().trim());

            String respuestaSql = dao.ejecutarAgregarProductoVenta(idVenta, idProducto, cantidad);
            txtResultadoSp.setText(respuestaSql);

            // Refrescamos tanto la vista superior como los tickets para ver el impacto inmediato
            cargarVista();
            cargarTickets(filtroClienteActual);
            txtIdVenta.setText(String.valueOf(idVenta));

            mostrarAlerta(Alert.AlertType.INFORMATION, "Resultado del Procedimiento", respuestaSql);
        } catch (NumberFormatException nfe) {
            mostrarAlerta(Alert.AlertType.WARNING, "Datos inválidos", "Ingresa valores numéricos enteros en @idVenta, @idProducto y @cantidad.");
        } catch (Exception ex) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error en SQL Server", ex.getMessage());
        }
    }

    private Label etiqueta(String texto) {
        Label l = new Label(texto);
        l.setStyle("-fx-text-fill: #DDDDDD; -fx-font-size: 12px;");
        return l;
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}