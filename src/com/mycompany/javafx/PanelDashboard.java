package com.mycompany.javafx;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.XYChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

import com.mycompany.service.FloraVehicularService;
import com.mycompany.persistence.repository.VehiculoChangeListener;

public class PanelDashboard extends VBox {

    private FloraVehicularService servicio;
    private Label lblTotal;
    private Label lblActivos;
    private Label lblInactivos;
    private Label lblMtto;

    private PieChart pieChart;
    private PieChart.Data pieActivos;
    private PieChart.Data pieInactivos;
    private PieChart.Data pieMtto;

    private BarChart<String, Number> barChart;
    private XYChart.Series<String, Number> barSeries;

    public PanelDashboard(FloraVehicularService servicio) {
        this.servicio = servicio;
        setPadding(new Insets(15));
        setSpacing(15);

        // Usar clase CSS para que el tema pueda controlar el fondo
        getStyleClass().add("dashboard-root");

        // Título
        Label titulo = new Label("Dashboard de Flota");
        titulo.getStyleClass().add("dashboard-title");
        getChildren().add(titulo);

        // Panel de estadísticas
        HBox statsPanel = crearPanelEstadisticas();
        getChildren().add(statsPanel);

        // Gráficos
        HBox graficosBox = new HBox(20);
        graficosBox.setPadding(new Insets(10));

        pieChart = crearGraficoPastel();
        barChart = crearGraficoBarras();

        graficosBox.getChildren().addAll(pieChart, barChart);
        getChildren().add(graficosBox);

        // El fondo lo controla la hoja de estilos según el tema

        // Suscribirse a cambios en el repositorio para refrescar el dashboard
        servicio.getVehiculoRepository().subscribe(new VehiculoChangeListener() {
            @Override
            public void vehiculosChanged() {
                Platform.runLater(() -> refreshStats());
            }
        });

        // Aplicar colores a los elementos de los gráficos para que coincidan
        // con los colores de los títulos de las tarjetas (activo=azul,
        // inactivo=naranja, mantenimiento=rojo)
        Platform.runLater(() -> {
            final String colorAct = "#2196F3"; // azul
            final String colorInac = "#FF9800"; // naranja
            final String colorMtto = "#F44336"; // rojo

            // Pie slices
            if (pieActivos != null) {
                if (pieActivos.getNode() != null)
                    pieActivos.getNode().setStyle("-fx-pie-color: " + colorAct + ";");
                pieActivos.nodeProperty().addListener((obs, oldN, newN) -> {
                    if (newN != null)
                        newN.setStyle("-fx-pie-color: " + colorAct + ";");
                });
            }
            if (pieInactivos != null) {
                if (pieInactivos.getNode() != null)
                    pieInactivos.getNode().setStyle("-fx-pie-color: " + colorInac + ";");
                pieInactivos.nodeProperty().addListener((obs, oldN, newN) -> {
                    if (newN != null)
                        newN.setStyle("-fx-pie-color: " + colorInac + ";");
                });
            }
            if (pieMtto != null) {
                if (pieMtto.getNode() != null)
                    pieMtto.getNode().setStyle("-fx-pie-color: " + colorMtto + ";");
                pieMtto.nodeProperty().addListener((obs, oldN, newN) -> {
                    if (newN != null)
                        newN.setStyle("-fx-pie-color: " + colorMtto + ";");
                });
            }

            // Bar chart bars
            if (barSeries != null) {
                for (int i = 0; i < barSeries.getData().size(); i++) {
                    final XYChart.Data<String, Number> d = barSeries.getData().get(i);
                    final String color = (i == 0) ? colorAct : (i == 1) ? colorInac : colorMtto;
                    if (d.getNode() != null)
                        d.getNode().setStyle("-fx-bar-fill: " + color + ";");
                    d.nodeProperty().addListener((obs, oldN, newN) -> {
                        if (newN != null)
                            newN.setStyle("-fx-bar-fill: " + color + ";");
                    });
                }
            }
        });
    }

    private HBox crearPanelEstadisticas() {
        HBox panel = new HBox(20);
        panel.setPadding(new Insets(15));
        // Dejar que la hoja de estilos controle el fondo/borde según el tema
        panel.getStyleClass().add("dashboard-stats-panel");

        // Card Total
        lblTotal = new Label(String.valueOf(servicio.obtenerTotalVehiculos()));
        VBox cardTotal = crearCard("Total Vehículos", lblTotal, "#4CAF50");

        // Card Activos
        lblActivos = new Label(String.valueOf(servicio.obtenerVehiculosActivos()));
        VBox cardActivos = crearCard("Vehículos Activos", lblActivos, "#2196F3");

        // Card Inactivos
        lblInactivos = new Label(String.valueOf(servicio.obtenerVehiculosInactivos()));
        VBox cardInactivos = crearCard("Vehículos Inactivos", lblInactivos, "#FF9800");

        // Card Mantenimiento
        lblMtto = new Label(String.valueOf(servicio.obtenerVehiculosEnMantenimiento()));
        VBox cardMtto = crearCard("En Mantenimiento", lblMtto, "#F44336");

        panel.getChildren().addAll(cardTotal, cardActivos, cardInactivos, cardMtto);
        return panel;
    }

    private VBox crearCard(String titulo, Label lblValor, String color) {
        VBox card = new VBox(10);
        card.setPadding(new Insets(15));
        card.setStyle("-fx-background-color: " + color + "; -fx-border-radius: 5;");

        Label lblTitulo = new Label(titulo);
        lblTitulo.getStyleClass().add("card-title");

        lblValor.getStyleClass().add("card-value");

        card.getChildren().addAll(lblTitulo, lblValor);
        return card;
    }

    private PieChart crearGraficoPastel() {
        PieChart chart = new PieChart();
        chart.setTitle("Distribución de Estados");

        pieActivos = new PieChart.Data("Activos", servicio.obtenerVehiculosActivos());
        pieInactivos = new PieChart.Data("Inactivos", servicio.obtenerVehiculosInactivos());
        pieMtto = new PieChart.Data("Mantenimiento", servicio.obtenerVehiculosEnMantenimiento());

        chart.getData().addAll(pieActivos, pieInactivos, pieMtto);
        return chart;
    }

    private BarChart<String, Number> crearGraficoBarras() {
        CategoryAxis xAxis = new CategoryAxis();
        NumberAxis yAxis = new NumberAxis();
        BarChart<String, Number> chart = new BarChart<>(xAxis, yAxis);
        chart.setTitle("Vehículos por Estado");

        barSeries = new XYChart.Series<>();
        barSeries.setName("Cantidad");
        barSeries.getData().add(new XYChart.Data<>("Activos", servicio.obtenerVehiculosActivos()));
        barSeries.getData().add(new XYChart.Data<>("Inactivos", servicio.obtenerVehiculosInactivos()));
        barSeries.getData().add(new XYChart.Data<>("Mantenimiento", servicio.obtenerVehiculosEnMantenimiento()));

        chart.getData().add(barSeries);
        return chart;
    }

    private void refreshStats() {
        lblTotal.setText(String.valueOf(servicio.obtenerTotalVehiculos()));
        lblActivos.setText(String.valueOf(servicio.obtenerVehiculosActivos()));
        lblInactivos.setText(String.valueOf(servicio.obtenerVehiculosInactivos()));
        lblMtto.setText(String.valueOf(servicio.obtenerVehiculosEnMantenimiento()));

        if (pieActivos != null)
            pieActivos.setPieValue(servicio.obtenerVehiculosActivos());
        if (pieInactivos != null)
            pieInactivos.setPieValue(servicio.obtenerVehiculosInactivos());
        if (pieMtto != null)
            pieMtto.setPieValue(servicio.obtenerVehiculosEnMantenimiento());

        if (barSeries != null && barSeries.getData().size() >= 3) {
            barSeries.getData().get(0).setYValue(servicio.obtenerVehiculosActivos());
            barSeries.getData().get(1).setYValue(servicio.obtenerVehiculosInactivos());
            barSeries.getData().get(2).setYValue(servicio.obtenerVehiculosEnMantenimiento());
        }
    }
}
