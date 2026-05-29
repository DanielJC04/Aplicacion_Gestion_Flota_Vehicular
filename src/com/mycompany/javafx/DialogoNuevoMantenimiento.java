package com.mycompany.javafx;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import com.mycompany.model.entities.Marca;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

import com.mycompany.model.entities.Mantenimiento;
import com.mycompany.model.entities.VehiculoEntity;
import com.mycompany.service.FloraVehicularService;

import java.time.LocalDate;

public class DialogoNuevoMantenimiento extends Stage {

    private FloraVehicularService servicio;

    public DialogoNuevoMantenimiento(FloraVehicularService servicio) {
        this.servicio = servicio;
        initUI();
    }

    private void initUI() {
        setTitle("Registrar Mantenimiento");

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
        // Marca filter: crear ComboBox de marcas y filtrar por marca + texto
        cbVehiculo.setConverter(new javafx.util.StringConverter<VehiculoEntity>() {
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

        // Filtrar según lo que se escribe en el editor
        cbVehiculo.getEditor().textProperty().addListener((obs, oldVal, newVal) -> {
            final String filter = newVal == null ? "" : newVal.toLowerCase();
            filteredVehiculos.setPredicate(v -> {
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
            cbVehiculo.show();
        });
        ObservableList<String> marcaOptions = FXCollections.observableArrayList();
        marcaOptions.add("Todas");
        for (Marca m : servicio.getMarcaRepository().findAll()) {
            if (m.getNombre() != null && !marcaOptions.contains(m.getNombre()))
                marcaOptions.add(m.getNombre());
        }
        ComboBox<String> cbMarca = new ComboBox<>(marcaOptions);
        cbMarca.setValue("Todas");

        // Función para actualizar el predicado combinando marca seleccionada y texto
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

        // Mantener editor sincronizado con la selección
        cbVehiculo.valueProperty().addListener((obs, oldV, newV) -> {
            if (newV != null)
                cbVehiculo.getEditor().setText(cbVehiculo.getConverter().toString(newV));
        });

        grid.add(lblVehiculo, 0, 0);
        grid.add(cbVehiculo, 1, 0);
        // Añadir filtro de marca en la misma fila, columnas 2-3
        Label lblMarca = new Label("Marca:");
        grid.add(lblMarca, 2, 0);
        grid.add(cbMarca, 3, 0);

        // Tipo
        Label lblTipo = new Label("Tipo:");
        ComboBox<String> cbTipo = new ComboBox<>();
        cbTipo.setItems(FXCollections.observableArrayList("Preventivo", "Correctivo"));
        grid.add(lblTipo, 0, 1);
        grid.add(cbTipo, 1, 1);

        // Descripción
        Label lblDescripcion = new Label("Descripción:");
        TextArea txtDescripcion = new TextArea();
        txtDescripcion.setWrapText(true);
        grid.add(lblDescripcion, 0, 2);
        grid.add(txtDescripcion, 1, 2);

        // Taller
        Label lblTaller = new Label("Taller:");
        ComboBox<String> cbTaller = new ComboBox<>();
        cbTaller.setItems(FXCollections.observableArrayList(
                "AutoCenter Barranquilla", "ServiAutos Premium"));
        grid.add(lblTaller, 0, 3);
        grid.add(cbTaller, 1, 3);

        // Responsable
        Label lblResponsable = new Label("Responsable:");
        TextField txtResponsable = new TextField();
        txtResponsable.setEditable(false);
        grid.add(lblResponsable, 0, 4);
        grid.add(txtResponsable, 1, 4);

        // Auto-asignar responsable según taller seleccionado
        cbTaller.setOnAction(ev -> {
            String tallerSel = cbTaller.getValue();
            if (tallerSel == null)
                return;
            switch (tallerSel) {
                case "AutoCenter Barranquilla":
                    txtResponsable.setText("Daniel Caballero");
                    break;
                case "ServiAutos Premium":
                    txtResponsable.setText("Luis Carcamo");
                    break;
                default:
                    txtResponsable.setText("");
            }
        });

        // Costo
        Label lblCosto = new Label("Costo:");
        TextField txtCosto = new TextField();
        grid.add(lblCosto, 0, 5);
        grid.add(txtCosto, 1, 5);

        // Próximo Mantenimiento
        Label lblProximo = new Label("Próximo Mantenimiento:");
        DatePicker dpProximo = new DatePicker(LocalDate.now().plusMonths(6));
        grid.add(lblProximo, 0, 6);
        grid.add(dpProximo, 1, 6);

        // Botones
        HBox btnBox = new HBox(10);
        btnBox.setPadding(new Insets(20, 0, 0, 0));

        Button btnGuardar = new Button("Guardar");
        btnGuardar.setPrefWidth(100);
        btnGuardar.setOnAction(e -> guardarMantenimiento(cbVehiculo, cbTipo, txtDescripcion,
                cbTaller, txtResponsable, txtCosto, dpProximo));

        Button btnCancelar = new Button("Cancelar");
        btnCancelar.setPrefWidth(100);
        btnCancelar.setOnAction(e -> close());

        btnBox.getChildren().addAll(btnGuardar, btnCancelar);
        grid.add(btnBox, 0, 7);

        ScrollPane scroll = new ScrollPane(grid);
        scroll.setFitToWidth(true);

        Scene scene = new Scene(scroll);
        ThemeManager.applyToScene(scene);
        setScene(scene);
        // Mostrar el diálogo maximizado (pantalla completa relativa)
        setResizable(true);
        setMaximized(true);
    }

    private void guardarMantenimiento(ComboBox<VehiculoEntity> cbVehiculo,
            ComboBox<String> cbTipo, TextArea txtDescripcion,
            ComboBox<String> cbTaller, TextField txtResponsable,
            TextField txtCosto, DatePicker dpProximo) {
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

            Mantenimiento mtto = new Mantenimiento(vehiculo, cbTipo.getValue(),
                    txtDescripcion.getText(), cbTaller.getValue());

            mtto.setResponsable(txtResponsable.getText());
            mtto.setCosto(Double.parseDouble(txtCosto.getText()));
            mtto.setProximoMantenimiento(dpProximo.getValue());

            servicio.registrarMantenimiento(vehiculo, mtto);
            mostrarExito("Mantenimiento registrado correctamente");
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
