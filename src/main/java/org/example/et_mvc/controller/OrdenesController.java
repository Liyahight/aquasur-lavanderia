package org.example.et_mvc.controller;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import org.example.et_mvc.dao.OrdenDAOImpl;
import org.example.et_mvc.model.LavadoPeso;
import org.example.et_mvc.model.OrdenServicio;
import org.example.et_mvc.repository.OrdenRepository;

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
}
