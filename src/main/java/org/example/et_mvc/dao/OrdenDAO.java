package org.example.et_mvc.dao;

import org.example.et_mvc.model.OrdenServicio;

import java.sql.SQLException;
import java.util.List;

public interface OrdenDAO {
    void agregar(OrdenServicio orden) throws SQLException;
    List<OrdenServicio> listar() throws SQLException;
    void actualizar(OrdenServicio orden) throws SQLException;
    void eliminar(String codigo) throws SQLException;
}
