package com.mycompany.javafx;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

import com.mycompany.model.entities.VehiculoEntity;
import com.mycompany.service.FloraVehicularService;

public class DialogoEditarVehiculo extends Stage {

    private FloraVehicularService servicio;
    private VehiculoEntity vehiculo;

    public DialogoEditarVehiculo(FloraVehicularService servicio, VehiculoEntity vehiculo) {
        this.servicio = servicio;
        this.vehiculo = vehiculo;
        initUI();
    }

    private void initUI() {
        setTitle("Editar Vehículo");
        setWidth(500);
        setHeight(400);

        GridPane grid = new GridPane();
        grid.setPadding(new Insets(20));
        grid.setHgap(10);
        grid.setVgap(10);

        // Placa (No editable)
        Label lblPlaca = new Label("Placa:");
        Label lblPlacaValue = new Label(vehiculo.getPlaca());
        grid.add(lblPlaca, 0, 0);
        grid.add(lblPlacaValue, 1, 0);

        // Kilómetros
        Label lblKm = new Label("Kilómetros:");
        Spinner<Double> spKm = new Spinner<>(0, 1000000, vehiculo.getKilometraje(), 1000);
        grid.add(lblKm, 0, 1);
        grid.add(spKm, 1, 1);

        // Color
        Label lblColor = new Label("Color:");
        TextField txtColor = new TextField(vehiculo.getColor());
        grid.add(lblColor, 0, 2);
        grid.add(txtColor, 1, 2);

        // Estado
        Label lblEstado = new Label("Estado:");
        ComboBox<String> cbEstado = new ComboBox<>();
        cbEstado.setItems(FXCollections.observableArrayList("Activo", "Inactivo", "Mantenimiento"));
        cbEstado.setValue(vehiculo.getEstado());
        grid.add(lblEstado, 0, 3);
        grid.add(cbEstado, 1, 3);

        // Botones
        HBox btnBox = new HBox(10);
        btnBox.setPadding(new Insets(20, 0, 0, 0));

        Button btnGuardar = new Button("Guardar");
        btnGuardar.setPrefWidth(100);
        btnGuardar.setOnAction(e -> guardarCambios(spKm, txtColor, cbEstado));

        Button btnCancelar = new Button("Cancelar");
        btnCancelar.setPrefWidth(100);
        btnCancelar.setOnAction(e -> close());

        btnBox.getChildren().addAll(btnGuardar, btnCancelar);
        grid.add(btnBox, 0, 4);

        Scene scene = new Scene(grid);
        ThemeManager.applyToScene(scene);
        setScene(scene);
    }

    private void guardarCambios(Spinner<Double> spKm, TextField txtColor, ComboBox<String> cbEstado) {
        try {
            vehiculo.setKilometraje(spKm.getValue());
            vehiculo.setColor(txtColor.getText());
            vehiculo.setEstado(cbEstado.getValue());

            servicio.actualizarVehiculo(vehiculo);
            mostrarExito("Vehículo actualizado correctamente");
            close();
        } catch (Exception ex) {
            mostrarError("Error: " + ex.getMessage());
        }
    }

    private void mostrarExito(String mensaje) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Éxito");
        alert.setContentText(mensaje);
        alert.getDialogPane().getStylesheets().add(ThemeManager.getCssPath());
        alert.showAndWait();
    }

    private void mostrarError(String mensaje) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setContentText(mensaje);
        alert.getDialogPane().getStylesheets().add(ThemeManager.getCssPath());
        alert.showAndWait();
    }
}
