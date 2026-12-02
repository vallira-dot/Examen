package com.example.bunkerpacifico.repository;

import com.example.bunkerpacifico.database.DatabaseConnection;
import com.example.bunkerpacifico.model.Cliente;
import com.example.bunkerpacifico.model.ReservaEstudio;
import com.example.bunkerpacifico.model.SalaEnsayo;
import com.example.bunkerpacifico.model.SesionGrabacion;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ReservaEstudioRepository implements ReservaEstudioDao {

    @Override
    public void insertar(ReservaEstudio reserva) throws SQLException {
        if (reserva == null) {
            throw new IllegalArgumentException("La reserva no puede ser nula.");
        }

        String sql = "INSERT INTO reservas_estudio (" +
                "codigo_reserva, tipo_reserva, fecha, duracion_horas, cantidad_musicos, estado, cliente_rut, " +
                "tamano_sala, backline, cantidad_pistas, con_ingeniero" +
                ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, reserva.getCodigoReserva());
            stmt.setDate(3, Date.valueOf(reserva.getFecha()));
            stmt.setInt(4, reserva.getDuracionHoras());
            stmt.setInt(5, reserva.getCantidadMusicos());
            stmt.setString(6, reserva.getEstado());
            stmt.setString(7, reserva.getCliente().getRut());

            if (reserva instanceof SalaEnsayo) {
                SalaEnsayo sala = (SalaEnsayo) reserva;
                stmt.setString(2, "SALA_ENSAYO");
                stmt.setString(8, sala.getTamanoSala());
                stmt.setBoolean(9, sala.isBackline());
                stmt.setNull(10, Types.INTEGER);
                stmt.setNull(11, Types.BOOLEAN);
            } else if (reserva instanceof SesionGrabacion) {
                SesionGrabacion sesion = (SesionGrabacion) reserva;
                stmt.setString(2, "SESION_GRABACION");
                stmt.setNull(8, Types.VARCHAR);
                stmt.setNull(9, Types.BOOLEAN);
                stmt.setInt(10, sesion.getCantidadPistas());
                stmt.setBoolean(11, sesion.isConIngeniero());
            } else {
                throw new IllegalArgumentException("Tipo de reserva no soportado: " + reserva.getClass().getSimpleName());
            }

            stmt.executeUpdate();
        }
    }

    @Override
    public ReservaEstudio buscarPorCodigo(String codigoReserva) throws SQLException {
        if (codigoReserva == null || codigoReserva.trim().isEmpty()) {
            return null;
        }

        String sql = "SELECT r.codigo_reserva, r.tipo_reserva, r.fecha, r.duracion_horas, r.cantidad_musicos, " +
                "r.estado, r.tamano_sala, r.backline, r.cantidad_pistas, r.con_ingeniero, " +
                "c.rut, c.nombre_completo, c.telefono " +
                "FROM reservas_estudio r " +
                "INNER JOIN clientes c ON r.cliente_rut = c.rut " +
                "WHERE r.codigo_reserva = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, codigoReserva.trim().toUpperCase());

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapearReserva(rs);
                }
            }
        }
        return null;
    }

    @Override
    public boolean actualizar(ReservaEstudio reserva) throws SQLException {
        if (reserva == null) {
            throw new IllegalArgumentException("La reserva no puede ser nula.");
        }

        String sql = "UPDATE reservas_estudio SET " +
                "tipo_reserva = ?, fecha = ?, duracion_horas = ?, cantidad_musicos = ?, estado = ?, cliente_rut = ?, " +
                "tamano_sala = ?, backline = ?, cantidad_pistas = ?, con_ingeniero = ? " +
                "WHERE codigo_reserva = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setDate(2, Date.valueOf(reserva.getFecha()));
            stmt.setInt(3, reserva.getDuracionHoras());
            stmt.setInt(4, reserva.getCantidadMusicos());
            stmt.setString(5, reserva.getEstado());
            stmt.setString(6, reserva.getCliente().getRut());

            if (reserva instanceof SalaEnsayo) {
                SalaEnsayo sala = (SalaEnsayo) reserva;
                stmt.setString(1, "SALA_ENSAYO");
                stmt.setString(7, sala.getTamanoSala());
                stmt.setBoolean(8, sala.isBackline());
                stmt.setNull(9, Types.INTEGER);
                stmt.setNull(10, Types.BOOLEAN);
            } else if (reserva instanceof SesionGrabacion) {
                SesionGrabacion sesion = (SesionGrabacion) reserva;
                stmt.setString(1, "SESION_GRABACION");
                stmt.setNull(7, Types.VARCHAR);
                stmt.setNull(8, Types.BOOLEAN);
                stmt.setInt(9, sesion.getCantidadPistas());
                stmt.setBoolean(10, sesion.isConIngeniero());
            } else {
                throw new IllegalArgumentException("Tipo de reserva no soportado: " + reserva.getClass().getSimpleName());
            }

            stmt.setString(11, reserva.getCodigoReserva());
            return stmt.executeUpdate() > 0;
        }
    }

    @Override
    public boolean eliminarPorCodigo(String codigoReserva) throws SQLException {
        if (codigoReserva == null || codigoReserva.trim().isEmpty()) {
            return false;
        }

        String sql = "DELETE FROM reservas_estudio WHERE codigo_reserva = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, codigoReserva.trim().toUpperCase());
            return stmt.executeUpdate() > 0;
        }
    }

    @Override
    public List<ReservaEstudio> listarTodas() throws SQLException {
        List<ReservaEstudio> reservas = new ArrayList<>();
        String sql = "SELECT r.codigo_reserva, r.tipo_reserva, r.fecha, r.duracion_horas, r.cantidad_musicos, " +
                "r.estado, r.tamano_sala, r.backline, r.cantidad_pistas, r.con_ingeniero, " +
                "c.rut, c.nombre_completo, c.telefono " +
                "FROM reservas_estudio r " +
                "INNER JOIN clientes c ON r.cliente_rut = c.rut " +
                "ORDER BY r.codigo_reserva ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                reservas.add(mapearReserva(rs));
            }
        }
        return reservas;
    }

    @Override
    public String generarSiguienteCodigo() throws SQLException {
        String sql = "SELECT codigo_reserva FROM reservas_estudio ORDER BY codigo_reserva DESC LIMIT 1";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            if (rs.next()) {
                String ultimoCodigo = rs.getString("codigo_reserva");
                if (ultimoCodigo != null && ultimoCodigo.matches("RES-\\d{3,}")) {
                    int numero = Integer.parseInt(ultimoCodigo.substring(4));
                    return String.format("RES-%03d", numero + 1);
                }
            }
        }
        return "RES-001";
    }

    @Override
    public int contarActivasPorRut(String rut) throws SQLException {
        if (rut == null || rut.trim().isEmpty()) {
            return 0;
        }

        String sql = "SELECT COUNT(*) FROM reservas_estudio " +
                "WHERE cliente_rut = ? AND estado IN ('Agendada', 'En curso', 'Por pagar')";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, rut.trim().toUpperCase());
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }
    //R4
    @Override
    public int costoConDescuento(ReservaEstudio reserva) throws SQLException {
        if (reserva == null){
            return 0;
        }
        if (reserva.getCliente() == null || reserva.getCliente().getRut() == null) {
            return reserva.calcularCostoTotal();
        }
        int activas = contarActivasPorRut(reserva.getCliente().getRut());
        boolean aplicaDescuento = !"Finalizada".equals(reserva.getEstado()) && activas >= 3;
        return reserva.calcularCostoTotal(aplicaDescuento);
    }

    @Override
    public int contarActivasPorTipoDb(String tipoReservaDb) throws SQLException {
        if (tipoReservaDb == null || tipoReservaDb.trim().isEmpty()) {
            return 0;
        }

        String sql = "SELECT COUNT(*) FROM reservas_estudio " +
                "WHERE tipo_reserva = ? AND estado IN ('Agendada', 'En curso', 'Por pagar')";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, tipoReservaDb.trim().toUpperCase());
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    private ReservaEstudio mapearReserva(ResultSet rs) throws SQLException {
        Cliente cliente = new Cliente(
                rs.getString("rut"),
                rs.getString("nombre_completo"),
                rs.getString("telefono")
        );

        String tipo = rs.getString("tipo_reserva");
        LocalDate fecha = rs.getDate("fecha").toLocalDate();
        int duracion = rs.getInt("duracion_horas");
        int musicos = rs.getInt("cantidad_musicos");
        String estado = rs.getString("estado");

        if ("SALA_ENSAYO".equalsIgnoreCase(tipo)) {
            return new SalaEnsayo(
                    rs.getString("codigo_reserva"),
                    fecha,
                    duracion,
                    musicos,
                    estado,
                    cliente,
                    rs.getString("tamano_sala"),
                    rs.getBoolean("backline")
            );
        } else if ("SESION_GRABACION".equalsIgnoreCase(tipo)) {
            return new SesionGrabacion(
                    rs.getString("codigo_reserva"),
                    fecha,
                    duracion,
                    musicos,
                    estado,
                    cliente,
                    rs.getInt("cantidad_pistas"),
                    rs.getBoolean("con_ingeniero")
            );
        } else {
            throw new SQLException("Tipo de reserva desconocido en BD: " + tipo);
        }
    }

}