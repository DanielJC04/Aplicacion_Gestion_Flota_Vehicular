package com.mycompany.javafx;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import com.mycompany.model.entities.Mantenimiento;
import com.mycompany.service.FloraVehicularService;

public class PanelMantenimientos extends VBox {

    private FloraVehicularService servicio;
    private TableView<Mantenimiento> tablaMantenimientos;

    public PanelMantenimientos(FloraVehicularService servicio) {
        this.servicio = servicio;
        setPadding(new Insets(15));
        setSpacing(10);

        // Título
        Label titulo = new Label("Gestión de Mantenimientos");
        titulo.setStyle("-fx-font-size: 18; -fx-font-weight: bold;");
        getChildren().add(titulo);

        // Panel de acciones
        HBox actionPanel = crearPanelAcciones();
        getChildren().add(actionPanel);

        // Tabla de mantenimientos
        tablaMantenimientos = crearTablaMantenimientos();
        ScrollPane scrollPane = new ScrollPane(tablaMantenimientos);
        scrollPane.setFitToWidth(true);
        getChildren().add(scrollPane);

        refrescarTabla();
    }

    private HBox crearPanelAcciones() {
        HBox panel = new HBox(10);
        panel.setPadding(new Insets(10));
        panel.setStyle("-fx-border-color: #cccccc; -fx-border-radius: 3;");

        ToggleButton btnTodos = new ToggleButton("Todos");
        ToggleButton btnProximos = new ToggleButton("Próximos");

        btnTodos.setPrefWidth(100);
        btnProximos.setPrefWidth(100);

        ToggleGroup grupo = new ToggleGroup();
        btnTodos.setToggleGroup(grupo);
        btnProximos.setToggleGroup(grupo);
        btnTodos.setSelected(true);

        btnTodos.setOnAction(e -> refrescarTabla());
        btnProximos.setOnAction(e -> mostrarProximos());

        Button btnNuevo = new Button("+ Nuevo Mantenimiento");
        btnNuevo.setStyle("-fx-font-size: 12; -fx-padding: 5;");
        btnNuevo.setOnAction(e -> {
            new DialogoNuevoMantenimiento(servicio).showAndWait();
            refrescarTabla();
        });

        Button btnCompletar = new Button("Completar");
        btnCompletar.setStyle("-fx-font-size: 12; -fx-padding: 5;");
        btnCompletar.setOnAction(e -> completarMantenimiento());

        Button btnRefrescar = new Button("Refrescar");
        btnRefrescar.setStyle("-fx-font-size: 12; -fx-padding: 5;");
        btnRefrescar.setOnAction(e -> refrescarTabla());

        panel.getChildren().addAll(btnTodos, btnProximos, btnNuevo, btnCompletar, btnRefrescar);
        return panel;
    }

    private TableView<Mantenimiento> crearTablaMantenimientos() {
        TableView<Mantenimiento> tabla = new TableView<>();

        TableColumn<Mantenimiento, String> colVehiculo = new TableColumn<>("Vehículo");
        colVehiculo.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(
                cellData.getValue().getVehiculo().getPlaca()));

        TableColumn<Mantenimiento, String> colTipo = new TableColumn<>("Tipo");
        colTipo.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(
                cellData.getValue().getTipo()));

        TableColumn<Mantenimiento, String> colDescripcion = new TableColumn<>("Descripción");
        colDescripcion.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(
                cellData.getValue().getDescripcion()));

        TableColumn<Mantenimiento, String> colFecha = new TableColumn<>("Fecha");
        colFecha.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(
                cellData.getValue().getFecha().toString()));

        TableColumn<Mantenimiento, String> colProximo = new TableColumn<>("Próximo");
        colProximo.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(
                cellData.getValue().getProximoMantenimiento() != null
                        ? cellData.getValue().getProximoMantenimiento().toString()
                        : "N/A"));

        TableColumn<Mantenimiento, String> colEstado = new TableColumn<>("Estado");
        colEstado.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(
                cellData.getValue().getEstado()));

        tabla.getColumns().addAll(colVehiculo, colTipo, colDescripcion, colFecha, colProximo, colEstado);
        tabla.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        return tabla;
    }

    private void refrescarTabla() {
        ObservableList<Mantenimiento> datos = FXCollections.observableArrayList(
                servicio.getMantenimientoRepository().findAll());
        tablaMantenimientos.setItems(datos);
    }

    private void mostrarProximos() {
        ObservableList<Mantenimiento> datos = FXCollections.observableArrayList(
                servicio.obtenerMantenimientosProximos());
        tablaMantenimientos.setItems(datos);
    }

    private void completarMantenimiento() {
        Mantenimiento seleccionado = tablaMantenimientos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta("Seleccione un mantenimiento", "Por favor, seleccione un mantenimiento");
            return;
        }

        servicio.completarMantenimiento(seleccionado.getId());
        mostrarAlerta("Éxito", "Mantenimiento completado");
        refrescarTabla();
        // Suscribirse a cambios en vehículos para refrescar los mantenimientos si es
        // necesario
        servicio.getVehiculoRepository().subscribe(new com.mycompany.persistence.repository.VehiculoChangeListener() {
            @Override
            public void vehiculosChanged() {
                Platform.runLater(() -> refrescarTabla());
            }
        });
    }

    private void mostrarAlerta(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setContentText(mensaje);
        alert.getDialogPane().getStylesheets().add(ThemeManager.getCssPath());
        alert.showAndWait();
    }
}
