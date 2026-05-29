package com.mycompany.javafx;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import com.mycompany.service.FloraVehicularService;
import com.mycompany.observer.AlertaObserver;
import com.mycompany.DatosDemo;
import com.mycompany.persistence.repository.VehiculoChangeListener;

public class FloraVehicularApp extends Application implements AlertaObserver {

    private FloraVehicularService servicio;
    private BorderPane root;
    private Label labelAlertas;
    private MenuBar menuBar;
    private Scene scene;
    // Labels del panel superior (se actualizan dinámicamente)
    private Label topLblTotal;
    private Label topLblActivos;
    private Label topLblKmPromedio;

    @Override
    public void start(Stage stage) {
        servicio = new FloraVehicularService();

        // Cargar datos de demostración sólo si se habilita vía variable de entorno
        String loadDemo = System.getenv("LOAD_DEMO_DATA");
        if ("true".equalsIgnoreCase(loadDemo)) {
            DatosDemo.inicializarDatos(servicio);
        }

        // Registrar como observador
        com.mycompany.observer.SistemaAlertas.getInstance().subscribe(this);

        root = new BorderPane();
        root.setPadding(new Insets(10));

        // Crear menú
        createMenuBar(stage);

        // Crear panel de control superior (combina menú + top panel)
        createTopPanel();

        // Crear panel central con tabs
        createCenterPanel();

        scene = new Scene(root, 1200, 700);
        // Cargar tema por defecto (claro cálido)
        applyTheme();
        stage.setTitle("Sistema de Gestión de Flota de Vehículos");
        stage.setScene(scene);
        // Abrir la aplicación en pantalla completa / maximizada
        stage.setMaximized(true);
        stage.setFullScreen(true);
        stage.show();

        // Suscribirse a cambios en vehículos para refrescar el panel superior
        servicio.getVehiculoRepository().subscribe(new VehiculoChangeListener() {
            @Override
            public void vehiculosChanged() {
                Platform.runLater(() -> updateTopStats());
            }
        });
    }

    private void createMenuBar(Stage stage) {
        menuBar = new MenuBar();

        // Menú Archivo
        Menu menuArchivo = new Menu("Archivo");
        MenuItem salir = new MenuItem("Salir");
        salir.setOnAction(e -> stage.close());
        menuArchivo.getItems().addAll(salir);

        // Menú Vehículos
        Menu menuVehiculos = new Menu("Vehículos");
        MenuItem nuevoVehiculo = new MenuItem("Nuevo Vehículo");
        nuevoVehiculo.setOnAction(e -> new DialogoNuevoVehiculo(servicio).showAndWait());
        menuVehiculos.getItems().addAll(nuevoVehiculo);

        // Menú Reportes
        Menu menuReportes = new Menu("Reportes");
        MenuItem reporteFlota = new MenuItem("Reporte de Flota");
        reporteFlota.setOnAction(e -> mostrarReporteFlota());
        menuReportes.getItems().addAll(reporteFlota);

        menuBar.getMenus().addAll(menuArchivo, menuVehiculos, menuReportes);
    }

    private void createTopPanel() {
        VBox topPanel = new VBox(10);
        topPanel.getStyleClass().add("top-panel");

        HBox statsBox = new HBox(20);
        statsBox.setPadding(new Insets(10));

        topLblTotal = new Label("Total Vehículos: " + servicio.obtenerTotalVehiculos());
        topLblActivos = new Label("Activos: " + servicio.obtenerVehiculosActivos());
        topLblKmPromedio = new Label(String.format("Km Promedio: %.0f", servicio.obtenerKilometrajePromedio()));

        topLblTotal.getStyleClass().add("top-stat");
        topLblActivos.getStyleClass().add("top-stat");
        topLblKmPromedio.getStyleClass().add("top-stat");

        statsBox.getChildren().addAll(topLblTotal, topLblActivos, topLblKmPromedio);

        labelAlertas = new Label("Sistema iniciado correctamente");
        labelAlertas.getStyleClass().add("alert-label");

        topPanel.getChildren().addAll(statsBox, labelAlertas);

        // Combinar menú y panel superior
        root.setTop(new VBox(menuBar, topPanel));
    }

    private void updateTopStats() {
        if (topLblTotal != null)
            topLblTotal.setText("Total Vehículos: " + servicio.obtenerTotalVehiculos());
        if (topLblActivos != null)
            topLblActivos.setText("Activos: " + servicio.obtenerVehiculosActivos());
        if (topLblKmPromedio != null)
            topLblKmPromedio.setText(String.format("Km Promedio: %.0f", servicio.obtenerKilometrajePromedio()));
    }

    private void applyTheme() {
        if (scene == null)
            return;
        try {
            ThemeManager.applyToScene(scene);
        } catch (Exception ex) {
            // ignore
        }
    }

    private void createCenterPanel() {
        TabPane tabPane = new TabPane();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        // Tab Dashboard
        Tab tabDashboard = new Tab("Dashboard", new PanelDashboard(servicio));
        tabDashboard.setClosable(false);

        // Tab Vehículos
        Tab tabVehiculos = new Tab("Vehículos", new PanelVehiculos(servicio));
        tabVehiculos.setClosable(false);

        // Tab Mantenimientos
        Tab tabMantenimientos = new Tab("Mantenimientos", new PanelMantenimientos(servicio));
        tabMantenimientos.setClosable(false);

        // Tab Seguros
        Tab tabSeguros = new Tab("Seguros", new PanelSeguros(servicio));
        tabSeguros.setClosable(false);

        tabPane.getTabs().addAll(tabDashboard, tabVehiculos, tabMantenimientos, tabSeguros);
        root.setCenter(tabPane);
    }

    private void mostrarReporteFlota() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Reporte de Flota");
        alert.setHeaderText("Estadísticas de la Flota");

        String reporte = String.format(
                "Total de Vehículos: %d%n" +
                        "Vehículos Activos: %d%n" +
                        "Vehículos Inactivos: %d%n" +
                        "Vehículos en Mantenimiento: %d%n" +
                        "Kilometraje Promedio: %.2f%n" +
                        "Costo Promedio Mantenimiento: $%.2f",
                servicio.obtenerTotalVehiculos(),
                servicio.obtenerVehiculosActivos(),
                servicio.obtenerVehiculosInactivos(),
                servicio.obtenerVehiculosEnMantenimiento(),
                servicio.obtenerKilometrajePromedio(),
                servicio.obtenerCostoMantenimientoPromedio());

        alert.setContentText(reporte);
        alert.getDialogPane().getStylesheets().add(ThemeManager.getCssPath());
        alert.showAndWait();
    }

    @Override
    public void update(String mensaje, String tipo) {
        labelAlertas.setText(tipo + ": " + mensaje);
        String color = tipo.equals("ERROR") ? "#FF0000" : tipo.equals("WARNING") ? "#FF9900" : "#00AA00";
        labelAlertas.setStyle("-fx-text-fill: " + color + "; -fx-font-weight: bold;");
    }

    @Override
    public void onMantenimientoProximo(String vehiculo, int diasFaltantes) {
        update("Mantenimiento próximo para " + vehiculo + " en " + diasFaltantes + " días", "WARNING");
    }

    @Override
    public void onSeguroProximoAVencer(String vehiculo, int diasFaltantes) {
        update("Seguro próximo a vencer para " + vehiculo + " en " + diasFaltantes + " días", "WARNING");
    }

    public static void main(String[] args) {
        Application.launch(FloraVehicularApp.class, args);
    }
}
