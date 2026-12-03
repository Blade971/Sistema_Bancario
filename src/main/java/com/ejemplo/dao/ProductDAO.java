package com.ejemplo.dao;
//Data Access Object

//Representa la conexion de mi DB
import java.sql.Connection;
//Representa los errores de mi DB
import java.sql.SQLException;
//Prepara mis querys antes de pasarlas la DB
import java.sql.PreparedStatement;
//La clase que administra los resultados de la DB
import java.sql.ResultSet;

import java.util.ArrayList;
import java.util.List;

import com.ejemplo.Database.DBConnect;
import com.ejemplo.models.Product;

public class ProductDAO {

    public boolean insertProduct(Product prd){
        String query = "INSERT INTO productos "+
        "(nombre, precio, cantidad) "+
        "VALUES(?,?,?)";
        try {
            //Conectamos ala DB
            Connection conn = DBConnect.connect();
            //Cambiamos la query de texto a comando SQL
            PreparedStatement ps = conn.prepareStatement(query);
            //Inyectando datos al query
            ps.setString(1,prd.getName());
            ps.setDouble(2,prd.getPrice());
            ps.setInt(3,prd.getQuantity());

            //Ejecuto el query y veo que cuantas filas me modificaron
           return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error al insertar producto");
            e.printStackTrace(); 
            return false;
           }
    }

    public List<Product> getAllProducts(){
        List<Product> products = new ArrayList<>();
        String query = "SELECT * FROM productos";

        try {
            Connection conn = DBConnect.connect();
            PreparedStatement ps = conn.prepareStatement(query);

            ResultSet rs = ps.executeQuery();
            while(rs.next()){
                Product prd = new Product(rs.getInt("id"), rs.getString("nombre"), 
                rs.getDouble("precio"), rs.getInt("cantidad"));
                products.add(prd);
            }
        } catch (Exception e) {
            System.out.println("Fallo la carga de productos");
            e.printStackTrace();
        }
        return products;
    }

    public boolean updateProduct(Product prd){
        String query = "UPDATE productos "+
        "SET nombre = ?, precio = ?, cantidad = ? "+
        "WHERE id = ?";
         try {
            Connection conn = DBConnect.connect();
            PreparedStatement ps = conn.prepareStatement(query);
            ps.setString(1,prd.getName());
            ps.setDouble(2,prd.getPrice());
            ps.setInt(3,prd.getQuantity());
            ps.setInt(4,prd.getId());

           return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error al insertar producto");
            e.printStackTrace(); 
            return false;
           }
    }

    public boolean deleteProduct(int id){
        String query = "DELETE FROM productos WHERE id = ?";
        try {
            Connection conn = DBConnect.connect();
            PreparedStatement ps = conn.prepareStatement(query);
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error al insertar producto");
            e.printStackTrace(); 
            return false;
           }
    }
    
}
