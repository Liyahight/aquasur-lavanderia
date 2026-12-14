package org.example.et_mvc.dao;

import org.example.et_mvc.model.Cliente;

import java.sql.SQLException;
import java.util.List;

public interface ClienteDAO {
    void agregar(Cliente cliente) throws SQLException;
    List<Cliente> listar() throws SQLException;
    void actualizar(Cliente cliente) throws SQLException;
    void eliminar(String rut) throws SQLException;
}
