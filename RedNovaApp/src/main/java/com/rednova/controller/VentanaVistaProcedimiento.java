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

    private final Label lblClienteSeleccionado = new Label("Filtro de cliente: Todos (haz clic en una fila para filtrar)");
    private final Label lblEstadoTicket = new Label();
    private final TextField txtIdVenta = new TextField();
    private final TextField txtIdProducto = new TextField();
    private final TextField txtCantidad = new TextField();
    private final Button btnEjecutarSp = new Button("Ejecutar Procedimiento Almacenado");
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
        Label lblVista = new Label("VistaClientesComprasRelevantes (Compras > $40.00)");
        lblVista.setStyle("-fx-text-fill: #C3073F; -fx-font-size: 16px; -fx-font-weight: bold;");

        Button btnVerTodos = new Button("Mostrar Todos los Tickets");
        btnVerTodos.setStyle("-fx-background-color: #2F3136; -fx-text-fill: white; -fx-border-color: #C3073F; -fx-cursor: hand;");
        btnVerTodos.setOnAction(e -> {
            filtroClienteActual = null;
            tablaVista.getSelectionModel().clearSelection();
            lblClienteSeleccionado.setText("Filtro de cliente: Todos");
            cargarTickets(null);
            reiniciarFormularioSp();
        });

        barraVista.getChildren().addAll(lblVista, btnVerTodos);

        configurarTablaVista();
        tablaVista.setPrefHeight(195);

        // --- SECCIÓN INFERIOR: PROCEDIMIENTO ALMACENADO ---
        HBox seccionInferior = new HBox(15);
        VBox.setVgrow(seccionInferior, Priority.ALWAYS);

        // Izquierda: Parámetros de sp_AgregarProductoVenta
        VBox panelSp = new VBox(8);
        panelSp.setPrefWidth(380);
        panelSp.setPadding(new Insets(12));
        panelSp.setStyle("-fx-background-color: #2F3136; -fx-background-radius: 8;");

        Label lblSp = new Label("2. PROCEDIMIENTO: sp_AgregarProductoVenta");
        lblSp.setStyle("-fx-text-fill: #F39C12; -fx-font-size: 14px; -fx-font-weight: bold;");

        lblClienteSeleccionado.setStyle("-fx-text-fill: #CCCCCC; -fx-font-size: 12px;");

        lblEstadoTicket.setMaxWidth(Double.MAX_VALUE);
        lblEstadoTicket.setWrapText(true);
        lblEstadoTicket.setPadding(new Insets(5, 8, 5, 8));

        // idVenta nunca se puede editar manualmente
        txtIdVenta.setPromptText("Selecciona el último ticket en la tabla");
        txtIdVenta.setEditable(false);
        txtIdVenta.setDisable(true);

        txtIdProducto.setPromptText("idProducto (ej. 1=Bebida, 2=Papas, 5=Agua)");
        txtCantidad.setPromptText("cantidad (ej. 2)");

        btnEjecutarSp.setMaxWidth(Double.MAX_VALUE);
        btnEjecutarSp.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand;");
        btnEjecutarSp.setOnAction(e -> ejecutarProcedimiento());

        panelSp.getChildren().addAll(
                lblSp,
                lblClienteSeleccionado,
                lblEstadoTicket,
                etiqueta("idVenta (bloqueado):"), txtIdVenta,
                etiqueta("idProducto:"), txtIdProducto,
                etiqueta("cantidad:"), txtCantidad,
                btnEjecutarSp
        );

        // Derecha: Tickets del cliente
        VBox panelTickets = new VBox(8);
        HBox.setHgrow(panelTickets, Priority.ALWAYS);

        Label lblTickets = new Label("Tickets en Tabla Venta (seleccione el ticket actual activo del cliente para habilitar caja):");
        lblTickets.setStyle("-fx-text-fill: white; -fx-font-weight: bold;");

        configurarTablaTickets();
        VBox.setVgrow(tablaTickets, Priority.ALWAYS);

        panelTickets.getChildren().addAll(lblTickets, tablaTickets);

        seccionInferior.getChildren().addAll(panelSp, panelTickets);
        root.getChildren().addAll(barraVista, tablaVista, seccionInferior);

        cargarVista();
        cargarTickets(null);
        reiniciarFormularioSp();

        stage.setScene(new Scene(root, 1050, 640));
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

        // Al seleccionar un cliente en la vista, solo filtra los tickets y deja bloqueado el formulario
        tablaVista.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, sel) -> {
            if (sel != null) {
                filtroClienteActual = sel.getNumeroControl();
                lblClienteSeleccionado.setText("Filtro de cliente: " + sel.getNombreCompleto() + " (" + filtroClienteActual + ")");
                cargarTickets(filtroClienteActual);
                reiniciarFormularioSp();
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

        TableColumn<TicketVenta, String> colEstatus = new TableColumn<>("Estado Caja");
        colEstatus.setCellValueFactory(new PropertyValueFactory<>("estatusTicket"));

        tablaTickets.getColumns().addAll(colId, colCliente, colFecha, colSub, colTotal, colMetodo, colEstatus);
        tablaTickets.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        // CONDICIÓN CLAVE: Solo activa los campos si el ticket seleccionado es el máximo del cliente
        tablaTickets.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, sel) -> {
            if (sel == null) {
                reiniciarFormularioSp();
                return;
            }

            if (sel.esUltimoTicketCliente()) {
                txtIdVenta.setText(String.valueOf(sel.getIdVenta()));
                txtIdProducto.setDisable(false);
                txtCantidad.setDisable(false);
                btnEjecutarSp.setDisable(false);

                lblEstadoTicket.setText("✔ Ticket #" + sel.getIdVenta() + " habilitado (última venta de " + sel.getNumeroControlCliente() + ")");
                lblEstadoTicket.setStyle("-fx-background-color: #1e8449; -fx-text-fill: white; -fx-font-size: 11px; -fx-font-weight: bold; -fx-background-radius: 4;");
            } else {
                txtIdVenta.clear();
                txtIdProducto.clear();
                txtCantidad.clear();
                txtIdProducto.setDisable(true);
                txtCantidad.setDisable(true);
                btnEjecutarSp.setDisable(true);

                lblEstadoTicket.setText("⛔ Ticket #" + sel.getIdVenta() + " bloqueado (histórico). Último de "
                        + sel.getNumeroControlCliente() + ": #" + sel.getMaxIdVentaCliente());
                lblEstadoTicket.setStyle("-fx-background-color: #922b21; -fx-text-fill: white; -fx-font-size: 11px; -fx-font-weight: bold; -fx-background-radius: 4;");
            }
        });
    }

    private void reiniciarFormularioSp() {
        tablaTickets.getSelectionModel().clearSelection();
        txtIdVenta.clear();
        txtIdProducto.clear();
        txtCantidad.clear();

        txtIdVenta.setDisable(true);
        txtIdProducto.setDisable(true);
        txtCantidad.setDisable(true);
        btnEjecutarSp.setDisable(true);

        lblEstadoTicket.setText("Selecciona en la tabla el último ticket(ticket activo) de un cliente para activar los campos.");
        lblEstadoTicket.setStyle("-fx-background-color: #34495e; -fx-text-fill: #ECF0F1; -fx-font-size: 11px; -fx-background-radius: 4;");
    }

    private void cargarVista() {
        try {
            tablaVista.setItems(FXCollections.observableArrayList(dao.consultarVistaClientes()));
            if (filtroClienteActual != null) {
                for (ClienteCompraRelevante c : tablaVista.getItems()) {
                    if (c.getNumeroControl().equals(filtroClienteActual)) {
                        tablaVista.getSelectionModel().select(c);
                        break;
                    }
                }
            }
        } catch (Exception ex) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error en Vista", ex.getMessage());
        }
    }

    private void cargarTickets(String numeroControl) {
        try {
            List<TicketVenta> tickets = dao.listarTickets(numeroControl);
            tablaTickets.setItems(FXCollections.observableArrayList(tickets));
        } catch (Exception ex) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al cargar tickets", ex.getMessage());
        }
    }

    private void ejecutarProcedimiento() {
        try {
            TicketVenta seleccionado = tablaTickets.getSelectionModel().getSelectedItem();
            if (seleccionado == null || !seleccionado.esUltimoTicketCliente()) {
                mostrarAlerta(Alert.AlertType.WARNING, "Ticket no válido",
                        "Debes seleccionar en la tabla el último ticket generado del cliente.");
                return;
            }

            int idVenta = seleccionado.getIdVenta();
            int idProducto = Integer.parseInt(txtIdProducto.getText().trim());
            int cantidad = Integer.parseInt(txtCantidad.getText().trim());

            String respuestaSql = dao.ejecutarAgregarProductoVenta(idVenta, idProducto, cantidad);
            txtResultadoSp.setText(respuestaSql);

            // Refrescamos vista y tickets, y volvemos a seleccionar el ticket activo para ver el nuevo total
            cargarVista();
            cargarTickets(filtroClienteActual);
            for (TicketVenta t : tablaTickets.getItems()) {
                if (t.getIdVenta() == idVenta) {
                    tablaTickets.getSelectionModel().select(t);
                    break;
                }
            }

            if (respuestaSql.startsWith("Error") || respuestaSql.startsWith("Stock insuficiente")) {
                mostrarAlerta(Alert.AlertType.WARNING, "Validación de SQL Server", respuestaSql);
            } else {
                mostrarAlerta(Alert.AlertType.INFORMATION, "Resultado del Procedimiento", respuestaSql);
            }
        } catch (NumberFormatException nfe) {
            mostrarAlerta(Alert.AlertType.WARNING, "Datos inválidos", "Ingresa valores numéricos enteros en idProducto y cantidad.");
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
        alert.setHeight(700);
        alert.setWidth(700);
        alert.showAndWait();
    }
}