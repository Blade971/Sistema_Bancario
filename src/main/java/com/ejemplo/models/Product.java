package com.ejemplo.models;

public class Product {
    private int id;
    private String nombre;
    private Double precio;
    private int cantidad;

    //Donde los datios vienen la DB
    public Product(int id, String name, double price, int quantity) {
        this.id = id;
        this.nombre = name;
        this.precio = price;
        this.cantidad = quantity;
    }

    //Donde los datos que creo yo
    public Product(String name, double price, int quantity) {
        this.nombre = name;
        this.precio = price;
        this.cantidad = quantity;
    }

    public int getId(){
        return this.id;
    }

    public void setId(int id){
        this.id = id;
    }

    public String getName(){
        return this.nombre;
    }

    public void setName(String name){
        this.nombre = name;
    }

    public double getPrice(){
        return this.precio;
    }

    public void setPrice(double price){
        this.precio = price;
    }

    public int getQuantity(){
        return this.cantidad;
    }

    public void setQuantity(int quantity){
        this.cantidad = quantity;
    }
}
