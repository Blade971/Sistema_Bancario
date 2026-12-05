package com.ejemplo.Database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnect {

    private static final String urlConnection = "jdbc:mysql://localhost:4000/sistemaBancario";
    private static final String user = "root";
    private static final String password = "sixseven";

    public static Connection connect() {
        Connection conn = null;
        try{
            conn = DriverManager.getConnection(urlConnection, user, password);
            return conn;
        } catch (SQLException e){
            e.printStackTrace();
            return conn;
        }


}
}