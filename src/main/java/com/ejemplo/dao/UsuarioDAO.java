package com.ejemplo.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.ejemplo.Database.DBConnect;
import com.ejemplo.models.Usuario;

public class UsuarioDAO {

    public List<Usuario> getAllUsers() throws SQLException {
        List<Usuario> users = new ArrayList<>();
        String query = "SELECT cuentas.idCuenta, clientes.nombreCompleto, "
                + "cuentas.numeroCuenta, cuentas.saldoActual, cuentas.estado "
                + "FROM cuentas INNER JOIN clientes "
                + "ON cuentas.idCliente = clientes.idCliente";

        try (Connection conn = DBConnect.connect();
                PreparedStatement ps = conn.prepareStatement(query);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Usuario usuario = new Usuario(rs.getInt("idCuenta"),
                        rs.getString("nombreCompleto"), rs.getString("numeroCuenta"),
                        rs.getString("estado"), rs.getBigDecimal("saldoActual"));
                users.add(usuario);
            }
        }
        return users;
    }
}
