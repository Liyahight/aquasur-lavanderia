package org.example.et_mvc.dao;

import org.example.et_mvc.model.Cliente;
import org.example.et_mvc.util.ConexionBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ClienteDAOImpl implements ClienteDAO {

    @Override
    public void agregar(Cliente cliente) throws SQLException {
        String sql = "INSERT INTO cliente (rut, nombres, apellidos, telefono, correo) VALUES (?, ?, ?, ?, ?)";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, cliente.getRut());
            ps.setString(2, cliente.getNombres());
            ps.setString(3, cliente.getApellidos());
            ps.setString(4, cliente.getTelefono());
            ps.setString(5, cliente.getCorreo());

            if (ps.executeUpdate() == 0) {
                throw new SQLException("No se pudo agregar al cliente.");
            }

        }

    }

    @Override
    public void eliminar(String rut) throws SQLException {
        String sql = "DELETE FROM cliente WHERE rut = ?";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, rut);

            if (ps.executeUpdate() == 0) {
                throw new SQLException("no se encontró el cliente a eliminar.");
            }
        }
    }

    @Override
    public void actualizar(Cliente cliente) throws SQLException {
        String sql = "UPDATE cliente SET nombres = ?, apellidos = ?, telefono = ?, correo = ? WHERE rut = ?";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, cliente.getNombres());
            ps.setString(2, cliente.getApellidos());
            ps.setString(3, cliente.getTelefono());
            ps.setString(4, cliente.getCorreo());
            ps.setString(5, cliente.getRut());

            if (ps.executeUpdate() == 0) {
                throw new SQLException("No se pudo actualizar el cliente.");

            }
        }
    }

    @Override
    public List<Cliente> listar() throws SQLException {
        String sql = "SELECT * FROM cliente";
        List<Cliente> clientes = new ArrayList<>();

        try (Connection conexion = ConexionBD.obtenerConexion();
        PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()){

            while (rs.next()){
                clientes.add(new Cliente(
                        rs.getString("rut"),
                        rs.getString("nombres"),
                        rs.getString("apellidos"),
                        rs.getString("telefono"),
                        rs.getString("correo")
                ));
            }
        }
        return clientes;
    }
}