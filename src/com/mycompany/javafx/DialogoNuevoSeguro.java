package com.mycompany.javafx;

import java.time.LocalDate;

import com.mycompany.model.entities.Seguro;
import com.mycompany.model.entities.VehiculoEntity;
import com.mycompany.service.FloraVehicularService;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.util.StringConverter;
import com.mycompany.model.entities.Marca;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

public class DialogoNuevoSeguro extends Stage {

    private FloraVehicularService servicio;

    public DialogoNuevoSeguro(FloraVehicularService servicio) {
        this.servicio = servicio;
        initUI();
    }

    private void initUI() {
        setTitle("Registrar Seguro");

        GridPane grid = new GridPane();
        grid.setPadding(new Insets(20));
        grid.setHgap(10);
        grid.setVgap(10);

        // Vehículo (editable + filtrable)
        Label lblVehiculo = new Label("Vehículo:");
        ComboBox<VehiculoEntity> cbVehiculo = new ComboBox<>();
        ObservableList<VehiculoEntity> allVehiculos = FXCollections.observableArrayList(servicio.listarVehiculos());
        FilteredList<VehiculoEntity> filteredVehiculos = new FilteredList<>(allVehiculos, v -> true);
        cbVehiculo.setItems(filteredVehiculos);
        cbVehiculo.setEditable(true);
        cbVehiculo.setConverter(new StringConverter<VehiculoEntity>() {
            @Override
            public String toString(VehiculoEntity v) {
                if (v == null)
                    return "";
                String marca = v.getMarca() != null && v.getMarca().getNombre() != null ? v.getMarca().getNombre() : "";
                String modelo = v.getModelo() != null && v.getModelo().getNombre() != null ? v.getModelo().getNombre()
                        : "";
                String label = v.getPlaca() != null ? v.getPlaca() : "";
                if (!marca.isEmpty() || !modelo.isEmpty()) {
                    label += " - " + marca + " " + modelo;
                }
                return label.trim();
            }

            @Override
            public VehiculoEntity fromString(String string) {
                if (string == null || string.isEmpty())
                    return null;
                for (VehiculoEntity vv : allVehiculos) {
                    if (vv.getPlaca() != null && vv.getPlaca().equalsIgnoreCase(string))
                        return vv;
                    String label = toString(vv);
                    if (label.equalsIgnoreCase(string))
                        return vv;
                }
                return null;
            }
        });

        // Marca filter: crear ComboBox de marcas y filtrar por marca + texto
        ObservableList<String> marcaOptions = FXCollections.observableArrayList();
        marcaOptions.add("Todas");
        for (Marca m : servicio.getMarcaRepository().findAll()) {
            if (m.getNombre() != null && !marcaOptions.contains(m.getNombre()))
                marcaOptions.add(m.getNombre());
        }
        ComboBox<String> cbMarca = new ComboBox<>(marcaOptions);
        cbMarca.setValue("Todas");

        Runnable updatePredicate = () -> {
            String text = cbVehiculo.getEditor() != null ? cbVehiculo.getEditor().getText() : "";
            final String filter = text == null ? "" : text.toLowerCase();
            final String marcaSel = cbMarca.getValue();
            filteredVehiculos.setPredicate(v -> {
                if (v == null)
                    return false;
                if (marcaSel != null && !"Todas".equalsIgnoreCase(marcaSel)) {
                    if (v.getMarca() == null || v.getMarca().getNombre() == null)
                        return false;
                    if (!v.getMarca().getNombre().equalsIgnoreCase(marcaSel))
                        return false;
                }
                if (filter.isEmpty())
                    return true;
                if (v.getPlaca() != null && v.getPlaca().toLowerCase().contains(filter))
                    return true;
                if (v.getMarca() != null && v.getMarca().getNombre() != null
                        && v.getMarca().getNombre().toLowerCase().contains(filter))
                    return true;
                if (v.getModelo() != null && v.getModelo().getNombre() != null
                        && v.getModelo().getNombre().toLowerCase().contains(filter))
                    return true;
                return false;
            });
        };

        cbVehiculo.getEditor().textProperty().addListener((obs, oldVal, newVal) -> {
            updatePredicate.run();
            cbVehiculo.show();
        });

        cbMarca.valueProperty().addListener((obs, oldV, newV) -> {
            updatePredicate.run();
            cbVehiculo.show();
        });

        cbVehiculo.valueProperty().addListener((obs, oldV, newV) -> {
            if (newV != null)
                cbVehiculo.getEditor().setText(cbVehiculo.getConverter().toString(newV));
        });

        grid.add(lblVehiculo, 0, 0);
        grid.add(cbVehiculo, 1, 0);
        Label lblMarca = new Label("Marca:");
        grid.add(lblMarca, 2, 0);
        grid.add(cbMarca, 3, 0);

        // Compañía
        Label lblCompania = new Label("Compañía:");
        ComboBox<String> cbCompania = new ComboBox<>();
        cbCompania.setItems(FXCollections.observableArrayList("SURA", "Allianz", "Seguros Bolivar"));
        cbCompania.setPromptText("Seleccione compañía");
        grid.add(lblCompania, 0, 1);
        grid.add(cbCompania, 1, 1);

        // Tipo de Seguro
        Label lblTipo = new Label("Tipo de Seguro:");
        ComboBox<String> cbTipo = new ComboBox<>();
        cbTipo.setItems(FXCollections.observableArrayList(
                "Responsabilidad Civil", "Todo Riesgo", "Terceros"));
        grid.add(lblTipo, 0, 2);
        grid.add(cbTipo, 1, 2);

        // Número de Póliza
        Label lblPoliza = new Label("Número de Póliza:");
        TextField txtPoliza = new TextField();
        grid.add(lblPoliza, 0, 3);
        grid.add(txtPoliza, 1, 3);

        // Prima
        Label lblPrima = new Label("Prima ($):");
        TextField txtPrima = new TextField();
        grid.add(lblPrima, 0, 4);
        grid.add(txtPrima, 1, 4);

        // Fecha Inicio
        Label lblInicio = new Label("Fecha Inicio:");
        DatePicker dpInicio = new DatePicker(LocalDate.now());
        grid.add(lblInicio, 0, 5);
        grid.add(dpInicio, 1, 5);

        // Fecha Vencimiento
        Label lblVencimiento = new Label("Fecha Vencimiento:");
        DatePicker dpVencimiento = new DatePicker(LocalDate.now().plusYears(1));
        grid.add(lblVencimiento, 0, 6);
        grid.add(dpVencimiento, 1, 6);

        // Cobertura
        Label lblCobertura = new Label("Cobertura:");
        TextField txtCobertura = new TextField();
        grid.add(lblCobertura, 0, 7);
        grid.add(txtCobertura, 1, 7);

        // Límite
        Label lblLimite = new Label("Límite ($):");
        TextField txtLimite = new TextField();
        grid.add(lblLimite, 0, 8);
        grid.add(txtLimite, 1, 8);

        // Botones
        HBox btnBox = new HBox(10);
        btnBox.setPadding(new Insets(20, 0, 0, 0));

        Button btnGuardar = new Button("Guardar");
        btnGuardar.setPrefWidth(100);
        btnGuardar.setOnAction(e -> guardarSeguro(cbVehiculo, cbCompania, cbTipo, txtPoliza,
                txtPrima, dpInicio, dpVencimiento, txtCobertura, txtLimite));

        // Cuando cambian compañía o tipo, actualiza prima y límite
        cbCompania.setOnAction(e -> updatePrimaYLimite(cbCompania, cbTipo, txtPrima, txtLimite));
        cbTipo.setOnAction(e -> updatePrimaYLimite(cbCompania, cbTipo, txtPrima, txtLimite));

        Button btnCancelar = new Button("Cancelar");
        btnCancelar.setPrefWidth(100);
        btnCancelar.setOnAction(e -> close());

        btnBox.getChildren().addAll(btnGuardar, btnCancelar);
        grid.add(btnBox, 0, 9);

        ScrollPane scroll = new ScrollPane(grid);
        scroll.setFitToWidth(true);

        Scene scene = new Scene(scroll);
        ThemeManager.applyToScene(scene);
        setScene(scene);
        // Mostrar el diálogo maximizado (pantalla completa relativa)
        setResizable(true);
        setMaximized(true);
    }

    private void guardarSeguro(ComboBox<VehiculoEntity> cbVehiculo, ComboBox<String> cbCompania,
            ComboBox<String> cbTipo, TextField txtPoliza, TextField txtPrima,
            DatePicker dpInicio, DatePicker dpVencimiento, TextField txtCobertura,
            TextField txtLimite) {
        try {
            VehiculoEntity vehiculo = cbVehiculo.getValue();
            if (vehiculo == null) {
                // Intentar mapear por texto escrito en el editor
                String texto = cbVehiculo.getEditor() != null ? cbVehiculo.getEditor().getText() : null;
                if (texto != null && !texto.isEmpty()) {
                    for (VehiculoEntity v : servicio.listarVehiculos()) {
                        if (v.getPlaca() != null && v.getPlaca().equalsIgnoreCase(texto)) {
                            vehiculo = v;
                            break;
                        }
                        String marca = v.getMarca() != null && v.getMarca().getNombre() != null
                                ? v.getMarca().getNombre()
                                : "";
                        String modelo = v.getModelo() != null && v.getModelo().getNombre() != null
                                ? v.getModelo().getNombre()
                                : "";
                        String label = (v.getPlaca() != null ? v.getPlaca() : "");
                        if (!marca.isEmpty() || !modelo.isEmpty())
                            label += " - " + marca + " " + modelo;
                        if (label.equalsIgnoreCase(texto)) {
                            vehiculo = v;
                            break;
                        }
                    }
                }
                if (vehiculo == null) {
                    mostrarError("Seleccione un vehículo");
                    return;
                }
            }

            String compania = cbCompania.getValue();
            if (compania == null || compania.isEmpty()) {
                mostrarError("Seleccione una compañía");
                return;
            }

            double primaVal = parseCurrencyValue(txtPrima.getText());
            double limiteVal = parseCurrencyValue(txtLimite.getText());

            Seguro seguro = new Seguro(vehiculo, compania, txtPoliza.getText(),
                    dpInicio.getValue(), dpVencimiento.getValue(), cbTipo.getValue(),
                    primaVal);

            seguro.setCobertura(txtCobertura.getText());
            seguro.setLimite(limiteVal);

            servicio.registrarSeguro(vehiculo, seguro);
            mostrarExito("Seguro registrado correctamente");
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

    private void updatePrimaYLimite(ComboBox<String> cbCompania, ComboBox<String> cbTipo,
            TextField txtPrima, TextField txtLimite) {
        try {
            String compania = cbCompania.getValue();
            String tipo = cbTipo.getValue();
            if (compania == null || tipo == null)
                return;

            double min = 0, max = 0;
            double limite = 0;

            if ("SURA".equalsIgnoreCase(compania)) {
                if ("Responsabilidad Civil".equalsIgnoreCase(tipo)) {
                    min = 1400000;
                    max = 2200000;
                    limite = 150000000;
                } else if ("Terceros".equalsIgnoreCase(tipo)) {
                    min = 900000;
                    max = 1600000;
                    limite = 100000000;
                } else if ("Todo Riesgo".equalsIgnoreCase(tipo)) {
                    min = 4500000;
                    max = 8000000;
                    limite = 400000000;
                }
            } else if ("Allianz".equalsIgnoreCase(compania)) {
                if ("Responsabilidad Civil".equalsIgnoreCase(tipo)) {
                    min = 1300000;
                    max = 2000000;
                    limite = 140000000;
                } else if ("Terceros".equalsIgnoreCase(tipo)) {
                    min = 850000;
                    max = 1500000;
                    limite = 90000000;
                } else if ("Todo Riesgo".equalsIgnoreCase(tipo)) {
                    min = 4200000;
                    max = 7500000;
                    limite = 380000000;
                }
            } else if ("Seguros Bolivar".equalsIgnoreCase(compania)) {
                if ("Responsabilidad Civil".equalsIgnoreCase(tipo)) {
                    min = 1100000;
                    max = 1800000;
                    limite = 120000000;
                } else if ("Terceros".equalsIgnoreCase(tipo)) {
                    min = 700000;
                    max = 1300000;
                    limite = 80000000;
                } else if ("Todo Riesgo".equalsIgnoreCase(tipo)) {
                    min = 3800000;
                    max = 6800000;
                    limite = 350000000;
                }
            }

            if (min > 0 && max > 0) {
                double mid = Math.round((min + max) / 2.0);
                txtPrima.setText(String.format("%,.0f", mid));
                txtPrima.setTooltip(new Tooltip(String.format("Rango: %,.0f - %,.0f", min, max)));
            }

            if (limite > 0) {
                txtLimite.setText(String.format("%,.0f", limite));
                txtLimite.setTooltip(new Tooltip(String.format("Límite: %,.0f", limite)));
            }
        } catch (Exception ex) {
            // no-op: don't break UI on unexpected values
        }
    }

    private double parseCurrencyValue(String text) {
        if (text == null)
            return 0;
        String digits = text.replaceAll("[^0-9]", "");
        if (digits.isEmpty())
            return 0;
        try {
            return Double.parseDouble(digits);
        } catch (NumberFormatException ex) {
            return 0;
        }
    }
}
