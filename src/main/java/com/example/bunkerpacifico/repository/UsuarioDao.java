package com.example.bunkerpacifico.repository;

import com.example.bunkerpacifico.model.Usuario;
import java.sql.SQLException;
import java.util.List;

public interface UsuarioDao {
    Usuario buscarPorCorreo(String correo) throws SQLException;
    Usuario autenticar(String correo, String contrasena) throws SQLException;
    void insertar(Usuario usuario) throws SQLException;
    boolean actualizar(Usuario usuario) throws SQLException;
    List<Usuario> listarTodos() throws SQLException;
}