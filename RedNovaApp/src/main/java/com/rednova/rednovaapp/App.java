package com.rednova.rednovaapp;

import com.rednova.controller.VentanaDetalleVenta;
import com.rednova.controller.VentanaVistaProcedimiento;
import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class App extends Application {

    private final String styleFondo = "-fx-background-color: #1A1A1D;";
    private final String styleBtn = "-fx-background-color: #2F3136; -fx-text-fill: white; "
            + "-fx-border-color: #C3073F; -fx-border-width: 2; -fx-border-radius: 10; "
            + "-fx-background-radius: 10; -fx-font-size: 14px; -fx-font-weight: bold; -fx-cursor: hand;";

    @Override
    public void start(Stage stage) {
        VBox root = new VBox(25);
        root.setStyle(styleFondo);
        root.setAlignment(Pos.CENTER);

        Label lblTitulo = new Label("REDNOVA - SISTEMA DE BASE DE DATOS");
        lblTitulo.setStyle("-fx-text-fill: #C3073F; -fx-font-size: 24px; -fx-font-weight: bold;");

        Label lblSub = new Label("Selecciona el módulo a evaluar");
        lblSub.setStyle("-fx-text-fill: #CCCCCC; -fx-font-size: 14px;");

        HBox botones = new HBox(25);
        botones.setAlignment(Pos.CENTER);

        Button btnCrud = crearBtn("📋 CRUD DetalleVenta\n(Trigger Inventario)",
                e -> new VentanaDetalleVenta().mostrar());

        Button btnVistaSp = crearBtn("📊 Vista Clientes &\nProcedimiento Venta",
                e -> new VentanaVistaProcedimiento().mostrar());

        botones.getChildren().addAll(btnCrud, btnVistaSp);
        root.getChildren().addAll(lblTitulo, lblSub, botones);

        stage.setTitle("RedNova - SQL Server");
        stage.setScene(new Scene(root, 720, 380));
        stage.show();
    }

    private Button crearBtn(String texto, javafx.event.EventHandler<javafx.event.ActionEvent> ev) {
        Button b = new Button(texto);
        b.setPrefSize(270, 120);
        b.setStyle(styleBtn);
        b.setOnAction(ev);
        return b;
    }

    public static void main(String[] args) {
        launch(args);
    }
}