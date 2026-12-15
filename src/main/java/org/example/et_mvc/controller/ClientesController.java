package org.example.et_mvc.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import org.example.et_mvc.dao.ClienteDAOImpl;
import org.example.et_mvc.model.Cliente;
import org.example.et_mvc.repository.ClienteRepository;

import java.sql.SQLException;

public class ClientesController {
    @FXML private TableView<Cliente> tablaClientes;
    @FXML private TableColumn<Cliente, String> colRut;
    @FXML private TableColumn<Cliente, String> colNombres;
    @FXML private TableColumn<Cliente, String> colApellidos;
    @FXML private TableColumn<Cliente, String> colTelefono;
    @FXML private TableColumn<Cliente, String> colCorreo;

    private final ClienteRepository repositorio = new ClienteRepository(new ClienteDAOImpl());
    private final ObservableList<Cliente> clientes = FXCollections.observableArrayList();

    @FXML
    public void initialize(){
        colRut.setCellValueFactory(new PropertyValueFactory<>("rut"));
        colNombres.setCellValueFactory(new PropertyValueFactory<>("Nombres"));
        colApellidos.setCellValueFactory(new PropertyValueFactory<>("Apellidos"));
        colTelefono.setCellValueFactory(new PropertyValueFactory<>("Telefono"));
        colCorreo.setCellValueFactory(new PropertyValueFactory<>("Correo"));

        tablaClientes.setItems(clientes);
        cargarClientes();
    }

    private void cargarClientes(){
        try {
            clientes.setAll(repositorio.listar());
        }catch (SQLException e) {
            mostrarError("No se pudieron cargar los clientes: " + e.getMessage());
        }
    }

    private void mostrarError(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}
