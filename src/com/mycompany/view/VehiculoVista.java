package com.mycompany.view;

import com.mycompany.controller.VehiculoControlador;
import com.mycompany.model.Vehiculo;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.List;

public class VehiculoVista extends JFrame {
    private VehiculoControlador controlador;
    private final JTextField txtMarca = new JTextField();
    private final JTextField txtModelo = new JTextField();
    private final JTextField txtAnio = new JTextField();
    private final JTextField txtColor = new JTextField();
    private final JTextField txtPlacaPart1 = new JTextField();
    private final JTextField txtPlacaPart2 = new JTextField();
    private final JTextField txtKilometraje = new JTextField();
    private final JTextField txtBuscarPlacaPart1 = new JTextField();
    private final JTextField txtBuscarPlacaPart2 = new JTextField();
    private final JTextField txtFiltrarMarca = new JTextField();
    private final JComboBox<String> cmbKilometraje = new JComboBox<>(new String[]{"Todos", "0-999 (Nuevo)", "1000-9999 (Casi nuevo)", "10000+ (Usado)"});
    private final JLabel lblResumen = new JLabel(" ");
    private final JLabel lblMensaje = new JLabel(" ");
        private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"Marca", "Modelo", "Año", "Color", "Placa", "Kilometraje", "Estado"}, 0);
        // Modelo separado para los resultados de búsqueda (permanece vacío hasta buscar)
        private final DefaultTableModel searchTableModel = new DefaultTableModel(
            new Object[]{"Marca", "Modelo", "Año", "Color", "Placa", "Kilometraje", "Estado"}, 0);

    public VehiculoVista() {
        setTitle("Gestión de Vehículos");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 620);
        setLocationRelativeTo(null);
        initComponents();
    }

    public void setControlador(VehiculoControlador controlador) {
        this.controlador = controlador;
    }

    private void initComponents() {
        JPanel contentPane = new JPanel(new BorderLayout(10, 10));
        contentPane.setBorder(new EmptyBorder(10, 10, 10, 10));
        setContentPane(contentPane);

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Registrar", crearPanelRegistrar());
        tabbedPane.addTab("Listado", crearPanelListado());
        tabbedPane.addTab("Buscar/Filtrar", crearPanelBuscarFiltrar());

        contentPane.add(tabbedPane, BorderLayout.CENTER);
        lblMensaje.setForeground(new Color(0, 102, 204));
        contentPane.add(lblMensaje, BorderLayout.SOUTH);
    }

    private JPanel crearPanelRegistrar() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        JPanel formulario = new JPanel(new GridLayout(7, 2, 10, 10));

        formulario.add(new JLabel("Marca:"));
        formulario.add(txtMarca);
        formulario.add(new JLabel("Modelo:"));
        formulario.add(txtModelo);
        formulario.add(new JLabel("Año:"));
        formulario.add(txtAnio);
        formulario.add(new JLabel("Color:"));
        formulario.add(txtColor);
        formulario.add(new JLabel("Placa:"));
        JPanel placaPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
        placaPanel.add(txtPlacaPart1);
        placaPanel.add(new JLabel(" - "));
        placaPanel.add(txtPlacaPart2);
        formulario.add(placaPanel);
        formulario.add(new JLabel("Kilometraje:"));
        formulario.add(txtKilometraje);

        JButton btnRegistrar = new JButton("Registrar vehículo");
        btnRegistrar.addActionListener(this::onRegistrarVehiculo);

        // Reducir tamaño de los campos y centrar el formulario
        txtMarca.setColumns(15);
        txtModelo.setColumns(15);
        txtAnio.setColumns(6);
        txtColor.setColumns(10);
        txtPlacaPart1.setColumns(4);
        txtPlacaPart2.setColumns(4);
        txtKilometraje.setColumns(8);

        JPanel centerWrapper = new JPanel(new FlowLayout(FlowLayout.CENTER));
        formulario.setBorder(new EmptyBorder(10, 10, 10, 10));
        formulario.setPreferredSize(new Dimension(420, 260));
        centerWrapper.add(formulario);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        btnPanel.add(btnRegistrar);

        panel.add(centerWrapper, BorderLayout.CENTER);
        panel.add(btnPanel, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel crearPanelListado() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        JTable tabla = new JTable(tableModel);
        tabla.setEnabled(false);
        JScrollPane scrollPane = new JScrollPane(tabla);

        JButton btnListar = new JButton("Actualizar listado");
        btnListar.addActionListener(e -> listarVehiculos());

        lblResumen.setBorder(new EmptyBorder(6, 0, 0, 0));

        JPanel header = new JPanel(new BorderLayout(10, 10));
        header.add(btnListar, BorderLayout.WEST);
        header.add(lblResumen, BorderLayout.CENTER);

        panel.add(header, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }

    private JPanel crearPanelBuscarFiltrar() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        JPanel buscador = new JPanel(new GridLayout(3, 3, 10, 10));

        // Buscar por marca
        buscador.add(new JLabel("Buscar por marca:"));
        buscador.add(txtFiltrarMarca);
        JButton btnBuscarMarca = new JButton("Buscar marca");
        btnBuscarMarca.addActionListener(this::onBuscarPorMarca);
        buscador.add(btnBuscarMarca);

        // Buscar por placa (2 casillas separadas por guion)
        buscador.add(new JLabel("Buscar por placa:"));
        JPanel placaBuscarPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
        txtBuscarPlacaPart1.setColumns(4);
        txtBuscarPlacaPart2.setColumns(4);
        placaBuscarPanel.add(txtBuscarPlacaPart1);
        placaBuscarPanel.add(new JLabel(" - "));
        placaBuscarPanel.add(txtBuscarPlacaPart2);
        buscador.add(placaBuscarPanel);
        JButton btnBuscarPlaca = new JButton("Buscar placa");
        btnBuscarPlaca.addActionListener(this::onBuscarVehiculo);
        buscador.add(btnBuscarPlaca);

        // Buscar por kilometraje
        buscador.add(new JLabel("Buscar por kilometraje:"));
        buscador.add(cmbKilometraje);
        JButton btnBuscarKm = new JButton("Buscar km");
        btnBuscarKm.addActionListener(this::onBuscarPorKilometraje);
        buscador.add(btnBuscarKm);

        panel.add(buscador, BorderLayout.NORTH);

        // Tabla de resultados debajo del buscador (modelo separado, vacío hasta buscar)
        JTable tablaResultados = new JTable(searchTableModel);
        tablaResultados.setEnabled(false);
        JScrollPane scrollResultados = new JScrollPane(tablaResultados);
        panel.add(scrollResultados, BorderLayout.CENTER);

        return panel;
    }

    private void onRegistrarVehiculo(ActionEvent event) {
        if (controlador == null) {
            mostrarError("Controlador no inicializado.");
            return;
        }

        String marca = txtMarca.getText().trim();
        String modelo = txtModelo.getText().trim();
        String anioTexto = txtAnio.getText().trim();
        String color = txtColor.getText().trim();
        String placaParte1 = txtPlacaPart1.getText().trim();
        String placaParte2 = txtPlacaPart2.getText().trim();
        String placa = (placaParte1 + " - " + placaParte2).toUpperCase();
        String kilometrajeTexto = txtKilometraje.getText().trim();

        if (marca.isEmpty() || modelo.isEmpty() || anioTexto.isEmpty() || color.isEmpty() || placaParte1.isEmpty() || placaParte2.isEmpty() || kilometrajeTexto.isEmpty()) {
            mostrarError("Por favor complete todos los campos.");
            return;
        }

        int anio;
        try {
            anio = Integer.parseInt(anioTexto);
        } catch (NumberFormatException e) {
            mostrarError("Año inválido. Debe ser un número entero.");
            return;
        }

        double kilometraje;
        try {
            kilometraje = Double.parseDouble(kilometrajeTexto);
        } catch (NumberFormatException e) {
            mostrarError("Kilometraje inválido. Debe ser un número.");
            return;
        }

        Vehiculo vehiculo = new Vehiculo(marca, modelo, anio, color, placa, kilometraje);
        try {
            controlador.registrarVehiculo(vehiculo);
            mostrarMensaje("Vehículo registrado correctamente.");
            limpiarFormularioRegistro();
            listarVehiculos();
        } catch (Exception e) {
            mostrarError(e.getMessage());
        }
    }

    private void onBuscarVehiculo(ActionEvent event) {
        if (controlador == null) {
            mostrarError("Controlador no inicializado.");
            return;
        }

        String parte1 = txtBuscarPlacaPart1.getText().trim();
        String parte2 = txtBuscarPlacaPart2.getText().trim();
        if (parte1.isEmpty() || parte2.isEmpty()) {
            mostrarError("La placa no puede estar vacía.");
            return;
        }
        String placa = (parte1 + " - " + parte2).toUpperCase();

        Vehiculo vehiculo = controlador.buscarPorPlaca(placa);
        if (vehiculo == null) {
            mostrarError("No se encontró ningún vehículo con esa placa.");
            return;
        }

        mostrarResultadosBusqueda(java.util.Collections.singletonList(vehiculo));
        mostrarResumen(1, calcularPromedioKilometraje(java.util.Collections.singletonList(vehiculo)));
    }

    private void onBuscarPorMarca(ActionEvent event) {
        if (controlador == null) {
            mostrarError("Controlador no inicializado.");
            return;
        }

        String marca = txtFiltrarMarca.getText().trim();
        if (marca.isEmpty()) {
            mostrarError("La marca no puede estar vacía.");
            return;
        }

        List<Vehiculo> resultados = controlador.filtrar(marca, -1);
        if (resultados.isEmpty()) {
            mostrarError("No se encontraron vehículos para la marca especificada.");
            return;
        }

        mostrarResultadosBusqueda(resultados);
        mostrarResumen(resultados.size(), calcularPromedioKilometraje(resultados));
    }

    private void onBuscarPorKilometraje(ActionEvent event) {
        if (controlador == null) {
            mostrarError("Controlador no inicializado.");
            return;
        }

        int kmRange = cmbKilometraje.getSelectedIndex() - 1; // -1 Todos
        List<Vehiculo> resultados = controlador.filtrar("", kmRange);
        if (resultados.isEmpty()) {
            mostrarError("No se encontraron vehículos para el filtro especificado.");
            return;
        }

        mostrarResultadosBusqueda(resultados);
        mostrarResumen(resultados.size(), calcularPromedioKilometraje(resultados));
    }

    public void mostrarResultadosBusqueda(List<Vehiculo> vehiculos) {
        searchTableModel.setRowCount(0);
        if (vehiculos == null || vehiculos.isEmpty()) {
            mostrarMensaje("No hay vehículos para mostrar.");
            return;
        }

        for (Vehiculo vehiculo : vehiculos) {
            searchTableModel.addRow(new Object[]{
                    vehiculo.getMarca(),
                    vehiculo.getModelo(),
                    vehiculo.getAnio(),
                    vehiculo.getColor(),
                    vehiculo.getPlaca(),
                    vehiculo.getKilometraje(),
                    vehiculo.getEstado()
            });
        }
    }

    public void mostrarListaVehiculos(List<Vehiculo> vehiculos) {
        tableModel.setRowCount(0);
        if (vehiculos == null || vehiculos.isEmpty()) {
            mostrarMensaje("No hay vehículos para mostrar.");
            return;
        }

        for (Vehiculo vehiculo : vehiculos) {
            tableModel.addRow(new Object[]{
                    vehiculo.getMarca(),
                    vehiculo.getModelo(),
                    vehiculo.getAnio(),
                    vehiculo.getColor(),
                    vehiculo.getPlaca(),
                    vehiculo.getKilometraje(),
                    vehiculo.getEstado()
            });
        }
    }

    public void mostrarDetalleVehiculo(Vehiculo vehiculo) {
        if (vehiculo == null) {
            mostrarError("Vehículo no encontrado.");
            return;
        }

        String mensaje = String.format(
                "Marca: %s\nModelo: %s\nAño: %d\nColor: %s\nPlaca: %s\nKilometraje: %.1f\nEstado: %s",
                vehiculo.getMarca(),
                vehiculo.getModelo(),
                vehiculo.getAnio(),
                vehiculo.getColor(),
                vehiculo.getPlaca(),
                vehiculo.getKilometraje(),
                vehiculo.getEstado()
        );

        JOptionPane.showMessageDialog(this, mensaje, "Detalle del vehículo", JOptionPane.INFORMATION_MESSAGE);
    }

    public void mostrarResumen(int total, double promedioKilometraje) {
        lblResumen.setText(String.format("Total de vehículos: %d    Promedio de kilometraje: %.1f km", total, promedioKilometraje));
    }

    public void mostrarMensaje(String mensaje) {
        lblMensaje.setForeground(new Color(0, 102, 0));
        lblMensaje.setText(mensaje);
    }

    public void mostrarError(String mensaje) {
        lblMensaje.setForeground(Color.RED);
        lblMensaje.setText(mensaje);
        JOptionPane.showMessageDialog(this, mensaje, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private void limpiarFormularioRegistro() {
        txtMarca.setText("");
        txtModelo.setText("");
        txtAnio.setText("");
        txtColor.setText("");
        txtPlacaPart1.setText("");
        txtPlacaPart2.setText("");
        txtKilometraje.setText("");
    }

    private void listarVehiculos() {
        if (controlador == null) {
            mostrarError("Controlador no inicializado.");
            return;
        }
        List<Vehiculo> vehiculos = controlador.listarVehiculos();
        mostrarListaVehiculos(vehiculos);
        mostrarResumen(controlador.obtenerTotalVehiculos(), controlador.calcularPromedioKilometraje());
    }

    private double calcularPromedioKilometraje(List<Vehiculo> vehiculos) {
        if (vehiculos == null || vehiculos.isEmpty()) {
            return 0;
        }
        return vehiculos.stream().mapToDouble(Vehiculo::getKilometraje).average().orElse(0);
    }
}
