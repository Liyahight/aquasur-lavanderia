package org.example.et_mvc.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import org.example.et_mvc.dao.ClienteDAOImpl;
import org.example.et_mvc.model.Cliente;
import org.example.et_mvc.repository.ClienteRepository;

import java.sql.SQLException;
import java.util.Locale;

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
    @FXML private TextField txtBuscar;
    private FilteredList<Cliente> filtrados;


    private final ClienteRepository repositorio = new ClienteRepository(new ClienteDAOImpl());
    private final ObservableList<Cliente> clientes = FXCollections.observableArrayList();

    @FXML
    public void initialize(){
        colRut.setCellValueFactory(new PropertyValueFactory<>("rut"));
        colNombres.setCellValueFactory(new PropertyValueFactory<>("Nombres"));
        colApellidos.setCellValueFactory(new PropertyValueFactory<>("Apellidos"));
        colTelefono.setCellValueFactory(new PropertyValueFactory<>("Telefono"));
        colCorreo.setCellValueFactory(new PropertyValueFactory<>("Correo"));

        filtrados = new FilteredList<>(clientes, c -> true);
        tablaClientes.setItems(filtrados);

        txtBuscar.textProperty().addListener((obs, anterior, nuevo) -> {
            String filtro = nuevo.trim().toLowerCase();
            filtrados.setPredicate(c ->
                    filtro.isEmpty()
            || c.getRut().toLowerCase().contains(filtro)
            || c.getNombres().toLowerCase().contains(filtro)
            || c.getApellidos().toLowerCase().contains(filtro));
        });
        cargarClientes();

        tablaClientes.getSelectionModel().selectedItemProperty().addListener((obs, anterior, seleccionado) ->{
            if (seleccionado != null) {
                txtRut.setText(seleccionado.getRut());
                txtNombres.setText(seleccionado.getNombres());
                txtApellidos.setText(seleccionado.getApellidos());
                txtTelefono.setText(seleccionado.getTelefono());
                txtCorreo.setText(seleccionado.getCorreo());
                txtRut.setDisable(true);
            }
        });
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
        txtRut.setDisable(false);
        tablaClientes.getSelectionModel().clearSelection();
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

    @FXML
    private void eliminar(){
        Cliente seleccionado = tablaClientes.getSelectionModel().getSelectedItem();
        if(seleccionado == null) {
            mostrarError("Seleccione un cliente en la tabla.");
            return;
        }
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setContentText("¿Eliminar al cliente " + seleccionado.getRut() + "?");

        if (confirmacion.showAndWait().get() == ButtonType.OK){
            try {
                repositorio.eliminar(seleccionado.getRut());
                cargarClientes();
                limpiar();
            }catch (SQLException e) {
                mostrarError("No se pudo eliminar al cliente: " + e.getMessage());
            }
        }
    }

    @FXML
    private void modificar() {
        Cliente seleccionado = tablaClientes.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Seleccione un cliente de la tabla.");
            return;
        }
        String nombres = txtNombres.getText().trim();
        String apellidos = txtApellidos.getText().trim();
        String telefono = txtTelefono.getText().trim();
        String correo = txtCorreo.getText().trim();

        if (nombres.isEmpty() || apellidos.isEmpty() || telefono.isEmpty() || correo.isEmpty()) {
            mostrarError("Todos los campos son obligatorios.");
            return;
        }
        try {
            repositorio.actualizar(new Cliente(seleccionado.getRut(), nombres, apellidos, telefono, correo));
            cargarClientes();
            limpiar();
        } catch (SQLException e) {
            mostrarError("No se pudo modificar al cliente " + e.getMessage());
        }

    }

}
