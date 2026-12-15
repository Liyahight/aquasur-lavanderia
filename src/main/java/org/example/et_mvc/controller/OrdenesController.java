package org.example.et_mvc.controller;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import org.example.et_mvc.dao.ClienteDAOImpl;
import org.example.et_mvc.dao.OrdenDAOImpl;
import org.example.et_mvc.model.*;
import org.example.et_mvc.repository.OrdenRepository;
import org.example.et_mvc.repository.ClienteRepository;

import java.sql.SQLException;

public class OrdenesController {
    @FXML private TableView<OrdenServicio> tablaOrdenes;
    @FXML private TableColumn<OrdenServicio, String> colCodigo;
    @FXML private TableColumn<OrdenServicio, String> colCliente;
    @FXML private TableColumn<OrdenServicio, String> colFecha;
    @FXML private TableColumn<OrdenServicio, String> colServicio;
    @FXML private TableColumn<OrdenServicio, String> colModalidad;
    @FXML private TableColumn<OrdenServicio, String> colEstado;
    @FXML private TableColumn<OrdenServicio, String> colValor;
    @FXML private ComboBox<Cliente> cmbCliente;
    @FXML private ComboBox<String> cmbServicio;
    @FXML private ComboBox<Modalidad> cmbModalidad;
    @FXML private ComboBox<CategoriaPrenda> cmbCategoria;
    @FXML private TextField txtPeso;
    @FXML private TextField txtCantidad;
    @FXML private Label lblPeso;
    @FXML private Label lblCategoria;
    @FXML private Label lblCantidad;

    private final ClienteRepository repoClientes = new ClienteRepository(new ClienteDAOImpl());

    private final OrdenRepository repositorio = new OrdenRepository(new OrdenDAOImpl());
    private final ObservableList<OrdenServicio> ordenes = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colCliente.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getCliente().getNombres() + " " + c.getValue().getCliente().getApellidos()));
        colFecha.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getFechaIngreso().toString()));
        colServicio.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue() instanceof LavadoPeso ? "Por peso" : "En seco"));
        colModalidad.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getModalidad().name()));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado().name()));
        colValor.setCellValueFactory(c -> new SimpleStringProperty("$" + c.getValue().calcularValorFinal()));

        tablaOrdenes.setItems(ordenes);
        cargarOrdenes();
        cargarCombos();
        actualizarCampos();
        cmbServicio.valueProperty().addListener((obs, anterior, nuevo) -> actualizarCampos());
    }
    private void cargarOrdenes() {
        try {
            ordenes.setAll(repositorio.listar());
        } catch (SQLException e) {
            Alert alerta = new Alert(Alert.AlertType.ERROR,
                    "No se pudieron cargar las órdenes: " + e.getMessage());
            alerta.showAndWait();
        }
    }

    private void cargarCombos() {
        cmbServicio.getItems().addAll("Por peso", "En seco");
        cmbModalidad.getItems().setAll(Modalidad.values());
        cmbCategoria.getItems().setAll(CategoriaPrenda.values());
        try {
            cmbCliente.getItems().setAll(repoClientes.listar());
        } catch (SQLException e) {
            new Alert(Alert.AlertType.ERROR, "No se pudieron cargar los clientes: " + e.getMessage()).showAndWait();
        }
    }

    private void actualizarCampos() {
        boolean esPeso = "Por peso".equals(cmbServicio.getValue());
        boolean esSeco = "En seco".equals(cmbServicio.getValue());

        lblPeso.setVisible(esPeso);
        txtPeso.setVisible(esPeso);

        lblCategoria.setVisible(esSeco);
        cmbCategoria.setVisible(esSeco);
        lblCantidad.setVisible(esSeco);
        txtCantidad.setVisible(esSeco);
    }

    @FXML
    private void registrar() {
    }

    @FXML
    private void limpiar() {
    }
}
