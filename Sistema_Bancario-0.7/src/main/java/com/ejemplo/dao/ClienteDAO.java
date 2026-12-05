package com.ejemplo.dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import com.ejemplo.Database.DBConnect;
import com.ejemplo.models.Cliente;
import com.ejemplo.models.Usuario;

public class ClienteDAO {
    public Cliente getCliente(int id) throws SQLException {
        try (Connection c = DBConnect.connect();
                PreparedStatement ps = c.prepareStatement("SELECT * FROM clientes WHERE idCliente = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next())
                    return new Cliente(id, rs.getString("nombreCompleto"), rs.getString("correoElectronico"),
                            rs.getString("telefono"));
            }
        }
        return null;
    }

    public java.util.List<Cliente> getClientesPorNombre(String nombre) throws SQLException {
        java.util.List<Cliente> clientes = new java.util.ArrayList<>();
        String query = "SELECT * FROM clientes WHERE nombreCompleto = ?";
        try (Connection c = DBConnect.connect();
                PreparedStatement ps = c.prepareStatement(query)) {
            ps.setString(1, nombre);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    clientes.add(new Cliente(rs.getInt("idCliente"), rs.getString("nombreCompleto"),
                            rs.getString("correoElectronico"), rs.getString("telefono")));
                }
            }
        }
        return clientes;
    }

    public Usuario getCuenta(int id) throws SQLException {
        String query = "SELECT cuentas.idCuenta, clientes.nombreCompleto, cuentas.numeroCuenta, cuentas.saldoActual, cuentas.estado FROM cuentas INNER JOIN clientes ON cuentas.idCliente = clientes.idCliente WHERE clientes.idCliente = ?";
                        
        try (Connection c = DBConnect.connect();
                PreparedStatement ps = c.prepareStatement(query)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next())
                    return new Usuario(rs.getInt("idCuenta"), rs.getString("nombreCompleto"), rs.getString("numeroCuenta"),
                            rs.getString("estado"), rs.getBigDecimal("saldoActual"));
            }
        }
        return null;
    }

    public int registrar(String nombre, String correo, String telefono) throws SQLException {
        try (Connection c = DBConnect.connect()) {
            c.setAutoCommit(false);
            try {
                int id;
                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO clientes (nombreCompleto, correoElectronico, telefono, fechaRegistro, estado) VALUES (?, ?, ?, ?, ?)",
                        Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, nombre);
                    ps.setString(2, correo);
                    ps.setString(3, telefono);
                    ps.setDate(4, Date.valueOf(java.time.LocalDate.now()));
                    ps.setString(5, "ACTIVO");
                    ps.executeUpdate();
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (!rs.next())
                            throw new SQLException("No se creó cliente");
                        id = rs.getInt(1);
                    }
                }
                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO cuentas (idCliente, numeroCuenta, saldoActual, estado, fechaApertura) VALUES (?, ?, ?, ?, ?)")) {
                    ps.setInt(1, id);
                    ps.setString(2, "SB" + java.util.UUID.randomUUID().toString().replace("-", "").substring(0, 18));
                    ps.setBigDecimal(3, BigDecimal.ZERO);
                    ps.setString(4, "ACTIVO");
                    ps.setDate(5, Date.valueOf(java.time.LocalDate.now()));
                    ps.executeUpdate();
                }
                c.commit();
                return id;
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    public void actualizar(Cliente cliente) throws SQLException {
        try (Connection c = DBConnect.connect();
                PreparedStatement ps = c.prepareStatement(
                        "UPDATE clientes SET nombreCompleto = ?, correoElectronico = ?, telefono = ? WHERE idCliente = ?")) {
            ps.setString(1, cliente.nombre());
            ps.setString(2, cliente.correo());
            ps.setString(3, cliente.telefono());
            ps.setInt(4, cliente.id());
            ps.executeUpdate();
        }
    }


}