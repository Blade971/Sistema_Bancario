package com.ejemplo.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.ejemplo.Database.DBConnect;
import com.ejemplo.models.Movement;

public class MovementDAO {

    public List<Movement> getMovements(int idCuenta) throws SQLException {
        List<Movement> movements = new ArrayList<>();
        String query = "SELECT * FROM transacciones WHERE idCuentaOrigen = ? OR idCuentaDestino = ?";

        try (Connection conn = DBConnect.connect();
                PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setInt(1, idCuenta);
            ps.setInt(2, idCuenta);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int otraCuenta = rs.getInt("idCuentaOrigen");
                    if (otraCuenta == idCuenta) {
                        otraCuenta = rs.getInt("idCuentaDestino");
                    }
                    String destino = "Sin cuenta";
                    if (otraCuenta != 0) {
                        destino = getNumeroCuenta(conn, otraCuenta);
                    }
                    Movement movement = new Movement(destino,
                            rs.getString("fechaHora"), rs.getString("tipoMovimiento"),
                            rs.getBigDecimal("monto"));
                    movements.add(movement);
                }
            }
        }
        return movements;
    }

    private String getNumeroCuenta(Connection conn, int idCuenta) throws SQLException {
        String query = "SELECT * FROM cuentas WHERE idCuenta = ?";
        try (PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setInt(1, idCuenta);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("numeroCuenta");
                }
            }
        }
        return "Sin cuenta";
    }
}
