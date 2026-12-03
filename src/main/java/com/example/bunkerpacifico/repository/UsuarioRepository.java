package com.example.bunkerpacifico.repository;

import com.example.bunkerpacifico.database.DatabaseConnection;
import com.example.bunkerpacifico.model.Usuario;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UsuarioRepository implements UsuarioDao {

    @Override
    public Usuario buscarPorCorreo(String correo) throws SQLException {
        if (correo == null || correo.trim().isEmpty()) {
            return null;
        }

        String sql = "SELECT id, correo, contrasena, nombre_completo, rol, activo " +
                "FROM usuarios WHERE LOWER(correo) = LOWER(?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, correo.trim());

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapearUsuario(rs);
                }
            }
        }
        return null;
    }

    @Override
    public Usuario autenticar(String correo, String contrasena) throws SQLException {
        if (correo == null || correo.trim().isEmpty() || contrasena == null || contrasena.isEmpty()) {
            return null;
        }

        String sql = "SELECT id, correo, contrasena, nombre_completo, rol, activo " +
                "FROM usuarios WHERE LOWER(correo) = LOWER(?) AND contrasena = ? AND activo = 1";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, correo.trim());
            stmt.setString(2, contrasena);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapearUsuario(rs);
                }
            }
        }
        return null;
    }

    @Override
    public void insertar(Usuario usuario) throws SQLException {
        if (usuario == null) {
            throw new IllegalArgumentException("El usuario no puede ser nulo.");
        }

        String sql = "INSERT INTO usuarios (correo, contrasena, nombre_completo, rol, activo) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, usuario.getCorreo().trim().toLowerCase());
            stmt.setString(2, usuario.getContrasena());
            stmt.setString(3, usuario.getNombreCompleto().trim());
            stmt.setString(4, usuario.getRol());
            stmt.setBoolean(5, usuario.isActivo());
            stmt.executeUpdate();

            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    usuario.setId(keys.getInt(1));
                }
            }
        }
    }

    @Override
    public boolean actualizar(Usuario usuario) throws SQLException {
        if (usuario == null || usuario.getId() <= 0) {
            throw new IllegalArgumentException("Usuario inválido para actualizar.");
        }

        String sql = "UPDATE usuarios SET correo = ?, contrasena = ?, nombre_completo = ?, rol = ?, activo = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, usuario.getCorreo().trim().toLowerCase());
            stmt.setString(2, usuario.getContrasena());
            stmt.setString(3, usuario.getNombreCompleto().trim());
            stmt.setString(4, usuario.getRol());
            stmt.setBoolean(5, usuario.isActivo());
            stmt.setInt(6, usuario.getId());
            return stmt.executeUpdate() > 0;
        }
    }

    @Override
    public List<Usuario> listarTodos() throws SQLException {
        List<Usuario> lista = new ArrayList<>();
        String sql = "SELECT id, correo, contrasena, nombre_completo, rol, activo FROM usuarios ORDER BY nombre_completo ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                lista.add(mapearUsuario(rs));
            }
        }
        return lista;
    }

    private Usuario mapearUsuario(ResultSet rs) throws SQLException {
        return new Usuario(
                rs.getInt("id"),
                rs.getString("correo"),
                rs.getString("contrasena"),
                rs.getString("nombre_completo"),
                rs.getString("rol"),
                rs.getBoolean("activo")
        );
    }
}