package com.example.bunkerpacifico.repository;

import com.example.bunkerpacifico.model.ReservaEstudio;
import java.sql.SQLException;
import java.util.List;

public interface ReservaEstudioDao {
    void insertar(ReservaEstudio reserva) throws SQLException;
    ReservaEstudio buscarPorCodigo(String codigoReserva) throws SQLException;
    boolean actualizar(ReservaEstudio reserva) throws SQLException;
    boolean eliminarPorCodigo(String codigoReserva) throws SQLException;
    List<ReservaEstudio> listarTodas() throws SQLException;

    String generarSiguienteCodigo() throws SQLException;
    int contarActivasPorRut(String rut) throws SQLException;
    int contarActivasPorTipoDb(String tipoReservaDb) throws SQLException;
    int costoConDescuento(ReservaEstudio reserva) throws SQLException;
}