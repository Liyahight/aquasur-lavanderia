package org.example.et_mvc.dao;

import org.example.et_mvc.model.*;
import org.example.et_mvc.util.ConexionBD;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class OrdenDAOImpl implements OrdenDAO{
    @Override
    public void agregar(OrdenServicio orden) throws SQLException {
        String sql = "INSERT INTO orden (codigo, rut_cliente, fecha_ingreso, estado, modalidad) VALUES (?, ?, ?, ?, ?)";
        try (Connection conexion = ConexionBD.obtenerConexion()) {
            conexion.setAutoCommit(false);
            try (PreparedStatement ps = conexion.prepareStatement(sql)) {
                ps.setString(1, orden.getCodigo());
                ps.setString(2, orden.getCliente().getRut());
                ps.setDate(3, Date.valueOf(orden.getFechaIngreso()));
                ps.setString(4, orden.getEstado().name());
                ps.setString(5, orden.getModalidad().name());
                ps.executeUpdate();

                guardarDetalle(conexion, orden);
                conexion.commit();
            } catch (SQLException e) {
                conexion.rollback();
                throw e;
            }
        }
    }
    private void guardarDetalle(Connection conexion, OrdenServicio orden) throws SQLException {
        if (orden instanceof LavadoPeso) {
            LavadoPeso lavado = (LavadoPeso) orden;
            try (PreparedStatement ps = conexion.prepareStatement("INSERT INTO lavado_peso (codigo, peso) VALUES (?,?)")){
                ps.setString(1, lavado.getCodigo());
                ps.setDouble(2, lavado.getPeso());
                ps.executeUpdate();
            }
        } else if (orden instanceof LavadoSeco) {
            LavadoSeco lavado = (LavadoSeco) orden;
            try (PreparedStatement ps = conexion.prepareStatement("INSERT INTO lavado_seco (codigo, categoria, cantidad) VALUES (?, ?, ?)")){
                ps.setString(1, lavado.getCodigo());
                ps.setString(2, lavado.getCategoria().name());
                ps.setInt(3, lavado.getCantidad());
                ps.executeUpdate();
            }
        }
    }

    @Override
    public void eliminar(String codigo) throws SQLException {
        String sql = "DELETE FROM orden WHERE codigo = ?";
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, codigo);
            if (ps.executeUpdate() == 0){
                throw new SQLException("No se encontro la orden a eliminar.");
            }
        }
    }

    @Override
    public void actualizar(OrdenServicio orden) throws SQLException {
        String sql = "UPDATE orden SET rut_cliente = ?, modalidad = ?, estado = ? WHERE codigo = ?";
        try (Connection conexion = ConexionBD.obtenerConexion()){
            conexion.setAutoCommit(false);
            try (PreparedStatement ps = conexion.prepareStatement(sql)) {
                ps.setString(1, orden.getCliente().getRut());
                ps.setString(2, orden.getModalidad().name());
                ps.setString(3, orden.getEstado().name());
                ps.setString(4, orden.getCodigo());
                if (ps.executeUpdate() == 0) {
                    throw new SQLException("No se encontro la orden a actualizar.");
                }

                actualizarDetalle(conexion, orden);
                conexion.commit();
            }catch (SQLException e) {
                conexion.rollback();
                throw e;
            }
        }
    }
    private void actualizarDetalle(Connection conexion, OrdenServicio orden) throws SQLException {
        if (orden instanceof LavadoPeso) {
            LavadoPeso lp = (LavadoPeso) orden;
            String sql = "UPDATE lavado_peso SET peso = ? WHERE codigo = ?";
            try (PreparedStatement ps = conexion.prepareStatement(sql)) {
                ps.setDouble(1, lp.getPeso());
                ps.setString(2, lp.getCodigo());
                ps.executeUpdate();
            }
        }else if (orden instanceof LavadoSeco) {
            LavadoSeco ls = (LavadoSeco) orden;
            String sql = "UPDATE lavado_seco SET categoria = ?, cantidad = ? WHERE codigo = ?";
            try (PreparedStatement ps = conexion.prepareStatement(sql)){
                ps.setString(1, ls.getCategoria().name());
                ps.setInt(2, ls.getCantidad());
                ps.setString(3, ls.getCodigo());
            }
        }
    }

    @Override
    public List<OrdenServicio> listar() throws SQLException {
        String sql = "SELECT o.codigo, o.fecha_ingreso, o.estado, o.modalidad, "
                + "c.rut, c.nombres, c.apellidos, c.telefono, c.correo, "
                + "lp.peso, ls.categoria, ls.cantidad "
                + "FROM orden o "
                + "JOIN cliente c ON o.rut_cliente = c.rut "
                + "LEFT JOIN lavado_peso lp ON o.codigo = lp.codigo "
                + "LEFT JOIN lavado_seco ls ON o.codigo = ls.codigo "
                + "ORDER BY o.codigo";

        List<OrdenServicio> ordenes = new ArrayList<>();

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()){
                Cliente cliente = new Cliente(rs.getString("rut"), rs.getString("nombres"),
                        rs.getString("apellidos"), rs.getString("telefono"), rs.getString("correo"));

                String codigo = rs.getString("codigo");
                LocalDate fecha = rs.getDate("fecha_ingreso").toLocalDate();
                Estado estado = Estado.valueOf(rs.getString("estado"));
                Modalidad modalidad = Modalidad.valueOf(rs.getString("modalidad"));

                if (rs.getObject("peso") != null) {
                    ordenes.add(new LavadoPeso(codigo, cliente, fecha, modalidad, estado, rs.getDouble("peso")));

                } else {
                    CategoriaPrenda categoria = CategoriaPrenda.valueOf(rs.getString("categoria"));
                    ordenes.add(new LavadoSeco(codigo, cliente, fecha, modalidad, estado, categoria, rs.getInt("cantidad")));

                }
            }
        }
        return ordenes;

    }

}
