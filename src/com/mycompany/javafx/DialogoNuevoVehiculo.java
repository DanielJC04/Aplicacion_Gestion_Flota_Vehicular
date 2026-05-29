package com.mycompany.javafx;

import java.util.function.UnaryOperator;
import java.util.regex.Pattern;

import com.mycompany.model.entities.Marca;
import com.mycompany.model.entities.Modelo;
import com.mycompany.model.entities.Propietario;
import com.mycompany.model.entities.VehiculoEntity;
import com.mycompany.service.FloraVehicularService;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Spinner;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.stage.Stage;

public class DialogoNuevoVehiculo extends Stage {

    private FloraVehicularService servicio;

    public DialogoNuevoVehiculo(FloraVehicularService servicio) {
        this.servicio = servicio;
        initUI();
    }

    private void initUI() {
        setTitle("Registrar Nuevo Vehículo");

        GridPane grid = new GridPane();
        grid.setPadding(new Insets(20));
        grid.setHgap(10);
        grid.setVgap(10);

        // Marca
        Label lblMarca = new Label("Marca:");
        ComboBox<Marca> cbMarca = new ComboBox<>();
        cbMarca.setItems(FXCollections.observableArrayList(
                servicio.getMarcaRepository().findAll()));
        grid.add(lblMarca, 0, 0);
        grid.add(cbMarca, 1, 0);

        // Modelo
        Label lblModelo = new Label("Modelo:");
        TextField txtModelo = new TextField();
        grid.add(lblModelo, 0, 1);
        grid.add(txtModelo, 1, 1);

        // Año
        Label lblAnio = new Label("Año:");
        Spinner<Integer> spAnio = new Spinner<>(1900, 2100, 2024);
        grid.add(lblAnio, 0, 2);
        grid.add(spAnio, 1, 2);

        // Color
        Label lblColor = new Label("Color:");
        TextField txtColor = new TextField();
        grid.add(lblColor, 0, 3);
        grid.add(txtColor, 1, 3);

        // Placa (dos campos: letras y números)
        Label lblPlaca = new Label("Placa:");
        TextField txtPlacaLet = new TextField();
        txtPlacaLet.setPromptText("ABC");
        txtPlacaLet.setPrefColumnCount(3);

        TextField txtPlacaNum = new TextField();
        txtPlacaNum.setPromptText("123");
        txtPlacaNum.setPrefColumnCount(3);

        // Validadores simples
        Pattern letters = Pattern.compile("[A-Za-z]*");
        UnaryOperator<TextFormatter.Change> lettersFilter = change -> {
            String newText = change.getControlNewText();
            if (newText.length() > 3)
                return null;
            if (!letters.matcher(newText).matches())
                return null;
            change.setText(change.getText().toUpperCase());
            return change;
        };

        Pattern digits = Pattern.compile("\\d*");
        UnaryOperator<TextFormatter.Change> digitsFilter = change -> {
            String newText = change.getControlNewText();
            if (newText.length() > 3)
                return null;
            if (!digits.matcher(newText).matches())
                return null;
            return change;
        };

        txtPlacaLet.setTextFormatter(new TextFormatter<String>(lettersFilter));
        txtPlacaNum.setTextFormatter(new TextFormatter<String>(digitsFilter));

        HBox placaBox = new HBox(5, txtPlacaLet, new Label("-"), txtPlacaNum);
        HBox.setHgrow(txtPlacaLet, Priority.ALWAYS);
        HBox.setHgrow(txtPlacaNum, Priority.ALWAYS);
        grid.add(lblPlaca, 0, 4);
        grid.add(placaBox, 1, 4);

        // Kilometraje inicial
        Label lblKilometraje = new Label("Kilometraje inicial:");
        TextField txtKilometraje = new TextField();
        txtKilometraje.setPromptText("0");
        Pattern kmPattern = Pattern.compile("\\d*(\\.\\d*)?");
        UnaryOperator<TextFormatter.Change> kmFilter = change -> {
            String newText = change.getControlNewText();
            if (newText.isEmpty())
                return change;
            if (!kmPattern.matcher(newText).matches())
                return null;
            return change;
        };
        txtKilometraje.setTextFormatter(new TextFormatter<String>(kmFilter));
        grid.add(lblKilometraje, 0, 5);
        grid.add(txtKilometraje, 1, 5);

        // VIN
        Label lblVin = new Label("VIN:");
        TextField txtVin = new TextField();
        grid.add(lblVin, 0, 6);
        grid.add(txtVin, 1, 6);

        // Tipo
        Label lblTipo = new Label("Tipo:");
        ComboBox<String> cbTipo = new ComboBox<>();
        cbTipo.setItems(FXCollections.observableArrayList("Particular", "Carga", "Transporte"));
        grid.add(lblTipo, 0, 7);
        grid.add(cbTipo, 1, 7);

        // Propietario
        Label lblPropietario = new Label("Propietario:");
        TextField txtPropietario = new TextField();
        grid.add(lblPropietario, 0, 8);
        grid.add(txtPropietario, 1, 8);

        // Cilindrada
        Label lblCilindrada = new Label("Cilindrada (cc):");
        TextField txtCilindrada = new TextField();
        grid.add(lblCilindrada, 0, 9);
        grid.add(txtCilindrada, 1, 9);

        // Combustible
        Label lblCombustible = new Label("Combustible:");
        ComboBox<String> cbCombustible = new ComboBox<>();
        cbCombustible.setItems(FXCollections.observableArrayList("Gasolina", "Diesel", "Híbrido", "Eléctrico"));
        grid.add(lblCombustible, 0, 10);
        grid.add(cbCombustible, 1, 10);

        // Transmisión
        Label lblTransmision = new Label("Transmisión:");
        ComboBox<String> cbTransmision = new ComboBox<>();
        cbTransmision.setItems(FXCollections.observableArrayList("Manual", "Automática"));
        grid.add(lblTransmision, 0, 11);
        grid.add(cbTransmision, 1, 11);

        // Botones
        HBox btnBox = new HBox(10);
        btnBox.setPadding(new Insets(20, 0, 0, 0));

        Button btnGuardar = new Button("Guardar");
        btnGuardar.setPrefWidth(100);
        btnGuardar.setStyle("-fx-font-size: 12;");
        btnGuardar.setOnAction(e -> guardarVehiculo(cbMarca, txtModelo, spAnio, txtColor,
                txtPlacaLet, txtPlacaNum, txtVin, cbTipo, txtPropietario,
                txtCilindrada, cbCombustible, cbTransmision, txtKilometraje));

        Button btnCancelar = new Button("Cancelar");
        btnCancelar.setPrefWidth(100);
        btnCancelar.setStyle("-fx-font-size: 12;");
        btnCancelar.setOnAction(e -> close());

        btnBox.getChildren().addAll(btnGuardar, btnCancelar);
        grid.add(btnBox, 0, 12);

        ScrollPane scroll = new ScrollPane(grid);
        scroll.setFitToWidth(true);

        Scene scene = new Scene(scroll);
        // Aplicar tema actual a este diálogo
        com.mycompany.javafx.ThemeManager.applyToScene(scene);
        setScene(scene);
        // Mostrar el diálogo maximizado (pantalla completa relativa)
        setResizable(true);
        setMaximized(true);
    }

    private void guardarVehiculo(ComboBox<Marca> cbMarca, TextField txtModelo, Spinner<Integer> spAnio,
            TextField txtColor, TextField txtPlacaLet, TextField txtPlacaNum, TextField txtVin,
            ComboBox<String> cbTipo, TextField txtPropietario,
            TextField txtCilindrada, ComboBox<String> cbCombustible,
            ComboBox<String> cbTransmision, TextField txtKilometraje) {
        try {
            Marca marca = cbMarca.getValue();
            if (marca == null) {
                mostrarError("Seleccione una marca");
                return;
            }

            String placaLet = txtPlacaLet.getText().trim();
            String placaNum = txtPlacaNum.getText().trim();
            if (placaLet.length() != 3 || placaNum.length() != 3) {
                mostrarError("Placa inválida. Formato requerido: XXX-000");
                return;
            }

            String placa = placaLet.toUpperCase() + "-" + placaNum;

            Modelo modelo = new Modelo(txtModelo.getText(), marca, spAnio.getValue(), spAnio.getValue(), "");

            Propietario propietario = new Propietario(txtPropietario.getText(), "", "", "", "", "", "Física");

            VehiculoEntity vehiculo = new VehiculoEntity(
                    placa,
                    marca,
                    modelo,
                    spAnio.getValue(),
                    txtColor.getText(),
                    cbTipo.getValue() != null ? cbTipo.getValue() : "Particular",
                    propietario);

            vehiculo.setVin(txtVin.getText());

            String cil = txtCilindrada.getText().trim();
            if (!cil.isEmpty()) {
                try {
                    vehiculo.setCilindrada(Double.parseDouble(cil));
                } catch (NumberFormatException nfe) {
                    mostrarError("Cilindrada inválida");
                    return;
                }
            }

            vehiculo.setCombustible(cbCombustible.getValue());
            vehiculo.setTransmision(cbTransmision.getValue());

            // Registrar vehículo
            VehiculoEntity saved = servicio.registrarVehiculo(vehiculo);

            // Registrar kilometraje inicial si se proporcionó
            String kmTxt = txtKilometraje.getText().trim();
            if (!kmTxt.isEmpty()) {
                try {
                    double km = Double.parseDouble(kmTxt);
                    if (km > 0) {
                        servicio.registrarKilometraje(saved, km, "Registro inicial");
                    }
                } catch (NumberFormatException nfe) {
                    // ignorar km inválido pero ya se creó el vehículo
                }
            }

            mostrarExito("Vehículo registrado correctamente");
            close();
        } catch (Exception ex) {
            mostrarError("Error: " + ex.getMessage());
        }
    }

    private void mostrarExito(String mensaje) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Éxito");
        alert.setContentText(mensaje);
        // Aplicar tema al popup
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
