package com.mycompany.javafx;

import com.mycompany.model.entities.Marca;
import com.mycompany.model.entities.Modelo;
import com.mycompany.model.entities.Propietario;
import com.mycompany.model.entities.VehiculoEntity;
import com.mycompany.service.FloraVehicularService;

import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

public class DialogoNuevoVehiculoSimple extends Stage {
    private final FloraVehicularService servicio;

    public DialogoNuevoVehiculoSimple(FloraVehicularService servicio) {
        this.servicio = servicio;
        initUI();
    }

    private void initUI() {
        setTitle("Nuevo Vehículo (Simple)");
        GridPane g = new GridPane();
        g.setPadding(new Insets(12));
        g.setHgap(8);
        g.setVgap(8);

        Label lPlaca = new Label("Placa:");
        TextField tPlaca = new TextField();
        g.add(lPlaca, 0, 0);
        g.add(tPlaca, 1, 0);

        Label lMarca = new Label("Marca:");
        TextField tMarca = new TextField();
        g.add(lMarca, 0, 1);
        g.add(tMarca, 1, 1);

        Label lModelo = new Label("Modelo:");
        TextField tModelo = new TextField();
        g.add(lModelo, 0, 2);
        g.add(tModelo, 1, 2);

        Label lAnio = new Label("Año:");
        Spinner<Integer> spAnio = new Spinner<>(1900, 2100, 2024);
        g.add(lAnio, 0, 3);
        g.add(spAnio, 1, 3);

        HBox hb = new HBox(8);
        Button bGuardar = new Button("Guardar");
        Button bCancelar = new Button("Cancelar");
        hb.getChildren().addAll(bGuardar, bCancelar);
        g.add(hb, 0, 4, 2, 1);

        bGuardar.setOnAction(e -> {
            try {
                String placa = tPlaca.getText().trim();
                if (placa.isEmpty()) {
                    mostrarError("Placa requerida");
                    return;
                }
                Marca m = new Marca();
                m.setNombre(tMarca.getText().trim());
                Modelo mo = new Modelo();
                mo.setNombre(tModelo.getText().trim());
                Propietario p = new Propietario();
                VehiculoEntity v = new VehiculoEntity(placa, m, mo, spAnio.getValue(), "", "Particular", p);
                servicio.registrarVehiculo(v);
                mostrarExito("Vehículo registrado: " + placa);
                close();
            } catch (Exception ex) {
                mostrarError(ex.getMessage());
            }
        });

        bCancelar.setOnAction(e -> close());

        Scene s = new Scene(g, 420, 240);
        ThemeManager.applyToScene(s);
        setScene(s);
    }

    private void mostrarExito(String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle("Éxito");
        a.setContentText(msg);
        a.getDialogPane().getStylesheets().add(ThemeManager.getCssPath());
        a.showAndWait();
    }

    private void mostrarError(String msg) {
        Alert a = new Alert(Alert.AlertType.ERROR);
        a.setTitle("Error");
        a.setContentText(msg);
        a.getDialogPane().getStylesheets().add(ThemeManager.getCssPath());
        a.showAndWait();
    }
}
