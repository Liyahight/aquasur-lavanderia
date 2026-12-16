package org.example.et_mvc.controller;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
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
    @FXML private Label lblBase;
    @FXML private Label lblDescuento;
    @FXML private Label lblRecargo;
    @FXML private Label lblFinal;
    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cmbFiltroEstado;
    @FXML private Label lblContador;

    private final ClienteRepository repoClientes = new ClienteRepository(new ClienteDAOImpl());

    private final OrdenRepository repositorio = new OrdenRepository(new OrdenDAOImpl());
    private final ObservableList<OrdenServicio> ordenes = FXCollections.observableArrayList();
    private final FilteredList<OrdenServicio> filtradas = new FilteredList<>(ordenes, o -> true);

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

        SortedList<OrdenServicio> ordenadas = new SortedList<>(filtradas);
        ordenadas.comparatorProperty().bind(tablaOrdenes.comparatorProperty());
        tablaOrdenes.setItems(ordenadas);

        cmbFiltroEstado.getItems().addAll("Todos", "PENDIENTE", "ENTREGADA");
        cmbFiltroEstado.setValue("Todos");
        txtBuscar.textProperty().addListener((obs, anterior, nuevo) -> aplicarFiltros());
        cmbFiltroEstado.valueProperty().addListener((obs, anterior, nuevo) -> aplicarFiltros());
        cmbCliente.setOnShowing(e -> cargarClientes());
        cargarOrdenes();
        cargarCombos();
        actualizarCampos();
        cmbServicio.valueProperty().addListener((obs, anterior, nuevo) -> actualizarCampos());
        tablaOrdenes.getSelectionModel().selectedItemProperty().addListener((obs, anterior, nueva) -> {
            if (nueva != null) {
                cargarEnFormulario(nueva);
            }
        });
    }
    private void cargarOrdenes() {
        try {
            ordenes.setAll(repositorio.listar());
            actualizarContador();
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

        cargarClientes();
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
    private String generarCodigo() {
        int maximo = 0;
        for (OrdenServicio o : ordenes) {
            int numero = Integer.parseInt(o.getCodigo().substring(3));
            if (numero > maximo) {
                maximo = numero;
            }
        }
        return String.format("AQ-%03d", maximo + 1);
    }

    @FXML
    private void limpiar() {
        cmbCliente.setValue(null);
        cmbServicio.setValue(null);
        cmbModalidad.setValue(null);
        cmbCategoria.setValue(null);
        txtPeso.clear();
        txtCantidad.clear();
    }

    @FXML
    private void registrar() {
        if (cmbCliente.getValue() == null || cmbServicio.getValue() == null || cmbModalidad.getValue() == null) {
            new Alert(Alert.AlertType.WARNING, "Debes elegir cliente, servicio y modalidad.").showAndWait();
            return;
        }
        try {
            String codigo = generarCodigo();
            OrdenServicio orden;

            if ("Por peso".equals(cmbServicio.getValue())) {
                double peso = Double.parseDouble(txtPeso.getText().trim());
                orden = new LavadoPeso(codigo, cmbCliente.getValue(), cmbModalidad.getValue(), peso);
            } else {
                if (cmbCategoria.getValue() == null) {
                    new Alert(Alert.AlertType.WARNING, "Debes elegir la prenda.").showAndWait();
                    return;
                }
                int cantidad = Integer.parseInt(txtCantidad.getText().trim());
                orden = new LavadoSeco(codigo, cmbCliente.getValue(), cmbModalidad.getValue(),
                        cmbCategoria.getValue(), cantidad);
            }

            repositorio.agregar(orden);
            cargarOrdenes();
            limpiar();

        } catch (NumberFormatException e) {
            new Alert(Alert.AlertType.ERROR, "Peso o cantidad no son números válidos.").showAndWait();
        } catch (IllegalArgumentException e) {
            new Alert(Alert.AlertType.ERROR, e.getMessage()).showAndWait();
        } catch (SQLException e) {
            new Alert(Alert.AlertType.ERROR, "Error de base de datos: " + e.getMessage()).showAndWait();
        }
    }

    @FXML
    private void marcarEntregada() {
        OrdenServicio seleccionada = tablaOrdenes.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            new Alert(Alert.AlertType.WARNING, "Selecciona una orden de la tabla.").showAndWait();
            return;
        }
        try {
            seleccionada.marcarEntregada();
            repositorio.actualizar(seleccionada);
            cargarOrdenes();
        } catch (IllegalStateException e) {
            new Alert(Alert.AlertType.ERROR, e.getMessage()).showAndWait();
        } catch (SQLException e) {
            new Alert(Alert.AlertType.ERROR, "Error de base de datos: " + e.getMessage()).showAndWait();
        }
    }

    @FXML
    private void modificar() {
        OrdenServicio seleccionada = tablaOrdenes.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            new Alert(Alert.AlertType.WARNING, "Selecciona una orden de la tabla.").showAndWait();
            return;
        }
        if (cmbCliente.getValue() == null || cmbModalidad.getValue() == null) {
            new Alert(Alert.AlertType.WARNING, "Debes elegir cliente y modalidad.").showAndWait();
            return;
        }
        try {
            seleccionada.setCliente(cmbCliente.getValue());
            seleccionada.setModalidad(cmbModalidad.getValue());

            if (seleccionada instanceof LavadoPeso) {
                LavadoPeso lp = (LavadoPeso) seleccionada;
                lp.setPeso(Double.parseDouble(txtPeso.getText().trim()));
            } else {
                LavadoSeco ls = (LavadoSeco) seleccionada;
                ls.setCategoria(cmbCategoria.getValue());
                ls.setCantidad(Integer.parseInt(txtCantidad.getText().trim()));
            }

            repositorio.actualizar(seleccionada);
            cargarOrdenes();
            limpiar();

        } catch (NumberFormatException e) {
            new Alert(Alert.AlertType.ERROR, "Peso o cantidad no son números válidos.").showAndWait();
        } catch (IllegalStateException e) {
            new Alert(Alert.AlertType.ERROR, e.getMessage()).showAndWait();
        } catch (IllegalArgumentException e) {
            new Alert(Alert.AlertType.ERROR, e.getMessage()).showAndWait();
        } catch (SQLException e) {
            new Alert(Alert.AlertType.ERROR, "Error de base de datos: " + e.getMessage()).showAndWait();
        }
    }

    @FXML
    private void eliminar() {
        OrdenServicio seleccionada = tablaOrdenes.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            new Alert(Alert.AlertType.WARNING, "Selecciona una orden de la tabla.").showAndWait();
            return;
        }
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Eliminar la orden " + seleccionada.getCodigo() + "?");
        if (confirmacion.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            try {
                repositorio.eliminar(seleccionada.getCodigo());
                cargarOrdenes();
            } catch (SQLException e) {
                new Alert(Alert.AlertType.ERROR, "Error de base de datos: " + e.getMessage()).showAndWait();
            }
        }
    }

    private void cargarEnFormulario(OrdenServicio o) {
        for (Cliente c : cmbCliente.getItems()) {
            if (c.getRut().equals(o.getCliente().getRut())) {
                cmbCliente.setValue(c);
            }
        }
        cmbModalidad.setValue(o.getModalidad());

        if (o instanceof LavadoPeso) {
            LavadoPeso lp = (LavadoPeso) o;
            cmbServicio.setValue("Por peso");
            txtPeso.setText(String.valueOf(lp.getPeso()));
        } else {
            LavadoSeco ls = (LavadoSeco) o;
            cmbServicio.setValue("En seco");
            cmbCategoria.setValue(ls.getCategoria());
            txtCantidad.setText(String.valueOf(ls.getCantidad()));
        }
        mostrarCobro(o);

    }
    private void cargarClientes() {
        String rutSeleccionado = (cmbCliente.getValue() == null) ? null : cmbCliente.getValue().getRut();
        try {
            cmbCliente.getItems().setAll(repoClientes.listar());
            if (rutSeleccionado != null) {
                for (Cliente c : cmbCliente.getItems()) {
                    if (c.getRut().equals(rutSeleccionado)) {
                        cmbCliente.setValue(c);
                    }
                }
            }
        } catch (SQLException e) {
            new Alert(Alert.AlertType.ERROR, "No se pudieron cargar los clientes: " + e.getMessage()).showAndWait();
        }
    }
    private void mostrarCobro(OrdenServicio o) {
        lblBase.setText("Valor base: $" + Math.round(o.calcularValorBase()));
        lblDescuento.setText("Descuento: $" + Math.round(o.calcularDescuento()));
        lblRecargo.setText("Recargo exprés: $" + Math.round(o.calcularRecargo()));
        lblFinal.setText("Valor final: $" + o.calcularValorFinal());
    }
    private void aplicarFiltros() {
        String texto = (txtBuscar.getText() == null) ? "" : txtBuscar.getText().trim().toLowerCase();
        String estado = cmbFiltroEstado.getValue();

        filtradas.setPredicate(o -> {
            boolean coincideTexto = o.getCodigo().toLowerCase().contains(texto)
                    || o.getCliente().getNombres().toLowerCase().contains(texto)
                    || o.getCliente().getApellidos().toLowerCase().contains(texto);
            boolean coincideEstado = estado == null || "Todos".equals(estado)
                    || o.getEstado().name().equals(estado);
            return coincideTexto && coincideEstado;
        });
        actualizarContador();
    }

    private void actualizarContador() {
        long total = 0;
        for (OrdenServicio o : filtradas) {
            total += o.calcularValorFinal();
        }
        lblContador.setText(filtradas.size() + " órdenes visualizadas · Total: $" + total);
    }
}
