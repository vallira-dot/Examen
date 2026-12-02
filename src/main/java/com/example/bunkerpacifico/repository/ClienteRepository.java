package com.example.bunkerpacifico.repository;

import com.example.bunkerpacifico.database.DatabaseConnection;
import com.example.bunkerpacifico.model.Cliente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ClienteRepository implements ClienteDao {

    @Override
    public void insertar(Cliente cliente) throws SQLException {
        validarClienteParaEscritura(cliente);

        String sql = "INSERT INTO clientes (rut, nombre_completo, telefono) VALUES (?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, cliente.getRut().trim().toUpperCase());
            stmt.setString(2, cliente.getNombreCompleto().trim());
            stmt.setString(3, cliente.getTelefono().trim());
            stmt.executeUpdate();
        }
    }

    @Override
    public Cliente buscarPorRut(String rut) throws SQLException {
        if (rut == null || rut.trim().isEmpty()) {
            return null;
        }

        String sql = "SELECT rut, nombre_completo, telefono FROM clientes WHERE rut = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, rut.trim().toUpperCase());

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new Cliente(
                            rs.getString("rut"),
                            rs.getString("nombre_completo"),
                            rs.getString("telefono")
                    );
                }
            }
        }
        return null;
    }

    @Override
    public boolean actualizar(Cliente cliente) throws SQLException {
        validarClienteParaEscritura(cliente);

        String sql = "UPDATE clientes SET nombre_completo = ?, telefono = ? WHERE rut = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, cliente.getNombreCompleto().trim());
            stmt.setString(2, cliente.getTelefono().trim());
            stmt.setString(3, cliente.getRut().trim().toUpperCase());
            return stmt.executeUpdate() > 0;
        }
    }

    @Override
    public List<Cliente> listarTodos() throws SQLException {
        List<Cliente> clientes = new ArrayList<>();
        String sql = "SELECT rut, nombre_completo, telefono FROM clientes ORDER BY nombre_completo ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                clientes.add(new Cliente(
                        rs.getString("rut"),
                        rs.getString("nombre_completo"),
                        rs.getString("telefono")
                ));
            }
        }
        return clientes;
    }

    private void validarClienteParaEscritura(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("El cliente no puede ser nulo.");
        }
        if (cliente.getRut() == null || cliente.getRut().trim().isEmpty()) {
            throw new IllegalArgumentException("El RUT del cliente no puede estar vacío.");
        }
    }
}