package com.example.bunkerpacifico.repository;

import com.example.bunkerpacifico.model.Cliente;

import java.sql.SQLException;
import java.util.List;

public interface ClienteDao {
    void insertar(Cliente cliente) throws SQLException;
    Cliente buscarPorRut(String rut) throws SQLException;
    boolean actualizar(Cliente cliente) throws SQLException;
    List<Cliente> listarTodos() throws SQLException;
}