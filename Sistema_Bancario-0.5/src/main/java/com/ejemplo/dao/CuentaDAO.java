package com.ejemplo.dao;

import com.ejemplo.Database.DBConnect;
import java.sql.*;
import java.math.BigDecimal;

public class CuentaDAO {
    public int buscar(String numero, String nombre) throws SQLException {
        String query = "SELECT cuentas.idCuenta, clientes.nombreCompleto FROM cuentas INNER JOIN clientes ON cuentas.idCliente = clientes.idCliente WHERE cuentas.numeroCuenta = ?";
        try (Connection c = DBConnect.connect(); PreparedStatement ps = c.prepareStatement(query)) {
            ps.setString(1, numero);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && rs.getString("nombreCompleto").equalsIgnoreCase(nombre))
                    return rs.getInt("idCuenta");
            }
        }
        return 0;
    }

    private BigDecimal saldo(Connection c, int id) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT * FROM cuentas WHERE idCuenta = ? FOR UPDATE")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && "ACTIVO".equalsIgnoreCase(rs.getString("estado")))
                    return rs.getBigDecimal("saldoActual");
            }
        }
        throw new SQLException("Cuenta inexistente o inactiva");
    }

    private void actualizar(Connection c, int id, BigDecimal saldo) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("UPDATE cuentas SET saldoActual = ? WHERE idCuenta = ?")) {
            ps.setBigDecimal(1, saldo);
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }

    public void movimiento(Integer origen, int destino, BigDecimal monto) throws SQLException {
        if (monto.signum() <= 0 || monto.scale() > 2 || monto.precision() > 15 || (origen != null && origen == destino))
            throw new SQLException("Cantidad o cuenta inválida");
        try (Connection c = DBConnect.connect()) {
            c.setAutoCommit(false);
            try {
                BigDecimal saldoDestino, saldoOrigen = null;
                if (origen != null && origen < destino) {
                    saldoOrigen = saldo(c, origen);
                    saldoDestino = saldo(c, destino);
                } else {
                    saldoDestino = saldo(c, destino);
                    if (origen != null)
                        saldoOrigen = saldo(c, origen);
                }
                if (origen != null) {
                    if (saldoOrigen.compareTo(monto) < 0)
                        throw new SQLException("Saldo insuficiente");
                    actualizar(c, origen, saldoOrigen.subtract(monto));
                }
                actualizar(c, destino, saldoDestino.add(monto));
                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO transacciones (idCuentaOrigen, idCuentaDestino, tipoMovimiento, monto, descripcion, fechaHora, estado) VALUES (?, ?, ?, ?, ?, ?, ?)")) {
                    if (origen == null)
                        ps.setNull(1, Types.INTEGER);
                    else
                        ps.setInt(1, origen);
                    ps.setInt(2, destino);
                    ps.setString(3, origen == null ? "Deposito" : "Transferencia");
                    ps.setBigDecimal(4, monto);
                    ps.setString(5, "Simulador Bancario");
                    ps.setTimestamp(6, new Timestamp(System.currentTimeMillis()));
                    ps.setString(7, "COMPLETADO");
                    ps.executeUpdate();
                }
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    public boolean desactivar(int id) throws SQLException {
        try (Connection c = DBConnect.connect();
                PreparedStatement ps = c
                        .prepareStatement("UPDATE cuentas SET estado = ? WHERE idCuenta = ? AND saldoActual = 0")) {
            ps.setString(1, "INACTIVO");
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        }
    }
}