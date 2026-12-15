package org.example.et_mvc.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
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

    @FXML private TextField txtRut;
    @FXML private TextField txtNombres;
    @FXML private TextField txtApellidos;
    @FXML private TextField txtTelefono;
    @FXML private TextField txtCorreo;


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

    @FXML
    private void limpiar() {
        txtRut.clear();
        txtNombres.clear();
        txtApellidos.clear();
        txtTelefono.clear();
        txtCorreo.clear();
    }

    @FXML
    private void agregar(){
        String rut = txtRut.getText().trim().toUpperCase();
        String nombres = txtNombres.getText().trim();
        String apellidos = txtApellidos.getText().trim();
        String telefono = txtTelefono.getText().trim();
        String correo = txtCorreo.getText().trim();

        if (!rut.matches("\\d{7,8}-[0-9K]")){
            mostrarError("El rut debe tener el formato 12345678-K");
            return;
        }

        if (nombres.isEmpty() || apellidos.isEmpty() || telefono.isEmpty() || correo.isEmpty()) {
            mostrarError("Todos los campos son obligatorios.");
            return;
        }
        try {
            repositorio.agregar(new Cliente(rut, nombres, apellidos, telefono, correo));
            cargarClientes();
            limpiar();
        }catch (SQLException e){
            mostrarError("No se pudo agregar el cliente: " + e.getMessage());
        }
    }

    private void mostrarError(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}
