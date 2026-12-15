package org.example.et_mvc.repository;

import org.example.et_mvc.dao.ClienteDAO;
import org.example.et_mvc.model.Cliente;

import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class ClienteRepository {
    private final ClienteDAO dao;

    public ClienteRepository(ClienteDAO dao){
        this.dao = dao;
    }

    public void agregar(Cliente cliente) throws SQLException {
        dao.agregar(cliente);
    }

    public List<Cliente> listar() throws SQLException {
        return dao.listar();
    }

    public void actualizar(Cliente cliente) throws SQLException {
        dao.actualizar(cliente);
    }
    public void eliminar(String rut) throws SQLException {
        dao.eliminar(rut);
    }
}
