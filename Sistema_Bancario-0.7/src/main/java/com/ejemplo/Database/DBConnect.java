package com.ejemplo.Database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnect {

    private static final String urlConnection = "jdbc:mysql://localhost:4001/sistemaBancario";
    private static final String user = "root";
    private static final String password = "250407";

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