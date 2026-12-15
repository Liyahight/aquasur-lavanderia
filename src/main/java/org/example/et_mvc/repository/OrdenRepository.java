package org.example.et_mvc.repository;

import org.example.et_mvc.dao.OrdenDAO;
import org.example.et_mvc.model.OrdenServicio;

import java.sql.SQLException;
import java.util.List;

public class OrdenRepository {

    private final OrdenDAO dao;

    public OrdenRepository(OrdenDAO dao){
        this.dao = dao;
    }
    public void agregar(OrdenServicio orden) throws SQLException {
        dao.agregar(orden);
    }
    public List<OrdenServicio> listar() throws SQLException {
        return dao.listar();
    }
    public void actualizar(OrdenServicio orden) throws SQLException {
        dao.actualizar(orden);
    }
    public void eliminar(String codigo) throws SQLException {
        dao.eliminar(codigo);
    }
}
