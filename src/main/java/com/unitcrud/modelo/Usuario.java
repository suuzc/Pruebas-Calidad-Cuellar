package com.unitcrud.modelo;

public class Usuario {

    private String nombre;
    private String email;
    private String password;
    private int id;

    // Constructor con parámetros
    public Usuario(String nombre, String email, String password) {
        this.nombre = nombre;
        this.email = email;
        this.password = password;
    }

    // Constructor con parámetros
    public Usuario(String nombre, String email, String password, int id) {
        this.nombre = nombre;
        this.email = email;
        this.password = password;
        this.id = id;
    }

    // Constructor vacío
    public Usuario() {
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }
}