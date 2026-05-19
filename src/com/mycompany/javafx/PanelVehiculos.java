package com.mycompany.javafx;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.application.Platform;

import com.mycompany.persistence.repository.VehiculoChangeListener;

import com.mycompany.model.entities.VehiculoEntity;
import com.mycompany.service.FloraVehicularService;

public class PanelVehiculos extends VBox {

    private FloraVehicularService servicio;
    private TableView<VehiculoEntity> tablaVehiculos;
    private ComboBox<String> cbFiltros;
    private VehiculoChangeListener repoListener;

    public PanelVehiculos(FloraVehicularService servicio) {
        this.servicio = servicio;
        setPadding(new Insets(15));
        setSpacing(10);

        // Panel de filtros y botones
        HBox filterPanel = crearPanelFiltros();
        getChildren().add(filterPanel);

        // Tabla de vehículos
        tablaVehiculos = crearTablaVehiculos();
        ScrollPane scrollPane = new ScrollPane(tablaVehiculos);
        scrollPane.setFitToWidth(true);
        getChildren().add(scrollPane);

        refrescarTabla();

        // Suscribirse a cambios para refrescar la tabla automáticamente
        repoListener = new VehiculoChangeListener() {
            @Override
            public void vehiculosChanged() {
                Platform.runLater(() -> refrescarTabla());
            }
        };
        servicio.getVehiculoRepository().subscribe(repoListener);
    }

    private HBox crearPanelFiltros() {
        HBox panel = new HBox(10);
        panel.setPadding(new Insets(10));
        panel.setStyle("-fx-border-color: #cccccc; -fx-border-radius: 3;");

        Label lblFiltro = new Label("Filtrar por:");

        cbFiltros = new ComboBox<>();
        cbFiltros.setItems(FXCollections.observableArrayList(
                "Todos",
                "Activos",
                "Inactivos",
                "Mantenimiento",
                "Particular",
                "Carga",
                "Transporte"));
        cbFiltros.setValue("Todos");
        cbFiltros.setOnAction(e -> aplicarFiltro());

        Button btnNuevo = new Button("+ Nuevo Vehículo");
        btnNuevo.setStyle("-fx-font-size: 12; -fx-padding: 5;");
        btnNuevo.setOnAction(e -> new DialogoNuevoVehiculo(servicio).showAndWait());

        Button btnEditar = new Button("Editar");
        btnEditar.setStyle("-fx-font-size: 12; -fx-padding: 5;");
        btnEditar.setOnAction(e -> editarVehiculo());

        Button btnEliminar = new Button("Eliminar");
        btnEliminar.setStyle("-fx-font-size: 12; -fx-padding: 5; -fx-text-fill: white; -fx-background-color: #F44336;");
        btnEliminar.setOnAction(e -> eliminarVehiculo());

        Button btnRefrescar = new Button("Refrescar");
        btnRefrescar.setStyle("-fx-font-size: 12; -fx-padding: 5;");
        btnRefrescar.setOnAction(e -> refrescarTabla());

        panel.getChildren().addAll(lblFiltro, cbFiltros, btnNuevo, btnEditar, btnEliminar, btnRefrescar);
        return panel;
    }

    private TableView<VehiculoEntity> crearTablaVehiculos() {
        TableView<VehiculoEntity> tabla = new TableView<>();

        TableColumn<VehiculoEntity, String> colPlaca = new TableColumn<>("Placa");
        colPlaca.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(
                cellData.getValue().getPlaca()));

        TableColumn<VehiculoEntity, String> colMarca = new TableColumn<>("Marca");
        colMarca.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(
                cellData.getValue().getMarca().getNombre()));

        TableColumn<VehiculoEntity, String> colModelo = new TableColumn<>("Modelo");
        colModelo.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(
                cellData.getValue().getModelo().getNombre()));

        TableColumn<VehiculoEntity, String> colColor = new TableColumn<>("Color");
        colColor.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(
                cellData.getValue().getColor() != null ? cellData.getValue().getColor() : ""));

        TableColumn<VehiculoEntity, Integer> colAnio = new TableColumn<>("Año");
        colAnio.setCellValueFactory(cellData -> new javafx.beans.property.SimpleObjectProperty<>(
                cellData.getValue().getAnio()));

        TableColumn<VehiculoEntity, String> colTipo = new TableColumn<>("Tipo");
        colTipo.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(
                cellData.getValue().getTipo()));

        TableColumn<VehiculoEntity, Double> colKm = new TableColumn<>("Kilometraje");
        colKm.setCellValueFactory(cellData -> new javafx.beans.property.SimpleObjectProperty<>(
                cellData.getValue().getKilometraje()));

        TableColumn<VehiculoEntity, String> colEstado = new TableColumn<>("Estado");
        colEstado.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(
                cellData.getValue().getEstado()));

        tabla.getColumns().addAll(colPlaca, colMarca, colModelo, colColor, colAnio, colTipo, colKm, colEstado);
        tabla.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        return tabla;
    }

    private void refrescarTabla() {
        ObservableList<VehiculoEntity> datos = FXCollections.observableArrayList(
                servicio.listarVehiculos());
        tablaVehiculos.setItems(datos);
    }

    private void aplicarFiltro() {
        String filtro = cbFiltros.getValue();
        ObservableList<VehiculoEntity> datos = FXCollections.observableArrayList();

        switch (filtro) {
            case "Todos":
                datos.addAll(servicio.listarVehiculos());
                break;
            case "Activos":
                datos.addAll(servicio.filtrarPorEstado("Activo"));
                break;
            case "Inactivos":
                datos.addAll(servicio.filtrarPorEstado("Inactivo"));
                break;
            case "Mantenimiento":
                datos.addAll(servicio.filtrarPorEstado("Mantenimiento"));
                break;
            case "Particular":
                datos.addAll(servicio.filtrarPorTipo("Particular"));
                break;
            case "Carga":
                datos.addAll(servicio.filtrarPorTipo("Carga"));
                break;
            case "Transporte":
                datos.addAll(servicio.filtrarPorTipo("Transporte"));
                break;
        }

        tablaVehiculos.setItems(datos);
    }

    private void editarVehiculo() {
        VehiculoEntity seleccionado = tablaVehiculos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta("Seleccione un vehículo", "Por favor, seleccione un vehículo para editar");
            return;
        }

        new DialogoEditarVehiculo(servicio, seleccionado).showAndWait();
        refrescarTabla();
    }

    private void eliminarVehiculo() {
        VehiculoEntity seleccionado = tablaVehiculos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta("Seleccione un vehículo", "Por favor, seleccione un vehículo para eliminar");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setContentText("¿Está seguro de que desea eliminar este vehículo?");

        confirmacion.getDialogPane().getStylesheets().add(ThemeManager.getCssPath());
        if (confirmacion.showAndWait().get() == ButtonType.OK) {
            servicio.eliminarVehiculo(seleccionado.getId());
            mostrarAlerta("Éxito", "Vehículo eliminado correctamente");
            refrescarTabla();
        }
    }

    private void mostrarAlerta(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setContentText(mensaje);
        alert.getDialogPane().getStylesheets().add(ThemeManager.getCssPath());
        alert.showAndWait();
    }
}
