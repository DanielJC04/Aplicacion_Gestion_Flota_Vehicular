package com.mycompany.javafx;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import com.mycompany.model.entities.Seguro;
import com.mycompany.service.FloraVehicularService;

public class PanelSeguros extends VBox {

    private FloraVehicularService servicio;
    private TableView<Seguro> tablaSeguros;

    public PanelSeguros(FloraVehicularService servicio) {
        this.servicio = servicio;
        setPadding(new Insets(15));
        setSpacing(10);

        // Título
        Label titulo = new Label("Gestión de Seguros");
        titulo.setStyle("-fx-font-size: 18; -fx-font-weight: bold;");
        getChildren().add(titulo);

        // Panel de acciones
        HBox actionPanel = crearPanelAcciones();
        getChildren().add(actionPanel);

        // Tabla de seguros
        tablaSeguros = crearTablaSeguros();
        ScrollPane scrollPane = new ScrollPane(tablaSeguros);
        scrollPane.setFitToWidth(true);
        getChildren().add(scrollPane);

        refrescarTabla();
    }

    private HBox crearPanelAcciones() {
        HBox panel = new HBox(10);
        panel.setPadding(new Insets(10));
        panel.setStyle("-fx-border-color: #cccccc; -fx-border-radius: 3;");

        ToggleButton btnTodos = new ToggleButton("Todos");
        ToggleButton btnActivos = new ToggleButton("Activos");
        ToggleButton btnProximos = new ToggleButton("Por Vencer");

        btnTodos.setPrefWidth(100);
        btnActivos.setPrefWidth(100);
        btnProximos.setPrefWidth(100);

        ToggleGroup grupo = new ToggleGroup();
        btnTodos.setToggleGroup(grupo);
        btnActivos.setToggleGroup(grupo);
        btnProximos.setToggleGroup(grupo);
        btnTodos.setSelected(true);

        btnTodos.setOnAction(e -> refrescarTabla());
        btnActivos.setOnAction(e -> mostrarActivos());
        btnProximos.setOnAction(e -> mostrarProximos());

        Button btnNuevo = new Button("+ Nuevo Seguro");
        btnNuevo.setStyle("-fx-font-size: 12; -fx-padding: 5;");
        btnNuevo.setOnAction(e -> new DialogoNuevoSeguro(servicio).showAndWait());

        Button btnRefrescar = new Button("Refrescar");
        btnRefrescar.setStyle("-fx-font-size: 12; -fx-padding: 5;");
        btnRefrescar.setOnAction(e -> refrescarTabla());

        panel.getChildren().addAll(btnTodos, btnActivos, btnProximos, btnNuevo, btnRefrescar);
        return panel;
    }

    private TableView<Seguro> crearTablaSeguros() {
        TableView<Seguro> tabla = new TableView<>();

        TableColumn<Seguro, String> colVehiculo = new TableColumn<>("Vehículo");
        colVehiculo.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(
                cellData.getValue().getVehiculo().getPlaca()));

        TableColumn<Seguro, String> colCompania = new TableColumn<>("Compañía");
        colCompania.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(
                cellData.getValue().getCompania()));

        TableColumn<Seguro, String> colTipo = new TableColumn<>("Tipo");
        colTipo.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(
                cellData.getValue().getTipo()));

        TableColumn<Seguro, String> colVencimiento = new TableColumn<>("Vencimiento");
        colVencimiento.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(
                cellData.getValue().getFechaVencimiento().toString()));

        TableColumn<Seguro, Double> colPrima = new TableColumn<>("Prima");
        colPrima.setCellValueFactory(cellData -> new javafx.beans.property.SimpleObjectProperty<>(
                cellData.getValue().getPrima()));

        TableColumn<Seguro, String> colEstado = new TableColumn<>("Estado");
        colEstado.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(
                cellData.getValue().getEstado()));

        tabla.getColumns().addAll(colVehiculo, colCompania, colTipo, colVencimiento, colPrima, colEstado);
        tabla.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        return tabla;
    }

    private void refrescarTabla() {
        ObservableList<Seguro> datos = FXCollections.observableArrayList(
                servicio.getSeguroRepository().findAll());
        tablaSeguros.setItems(datos);
    }

    private void mostrarActivos() {
        ObservableList<Seguro> datos = FXCollections.observableArrayList(
                servicio.obtenerSegurosActivos());
        tablaSeguros.setItems(datos);
    }

    private void mostrarProximos() {
        ObservableList<Seguro> datos = FXCollections.observableArrayList(
                servicio.obtenerSegurosProximosAVencer());
        tablaSeguros.setItems(datos);
    }
}
