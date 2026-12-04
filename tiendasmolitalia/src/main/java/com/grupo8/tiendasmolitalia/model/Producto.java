package com.grupo8.tiendasmolitalia.model;

import jakarta.persistence.*;

// Entidad que mapea la tabla "productos" de la base de datos MySQL
@Entity
@Table(name = "productos")
public class Producto {

    // Clave primaria autogenerada (autoincremental)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Nombre obligatorio del producto
    @Column(nullable = false)
    private String nombre;

    // Precio obligatorio del producto
    @Column(nullable = false)
    private Double precio;

    private String categoria;
    private String marca;
    private String imagen;

    // Bandera de disponibilidad: true = visible en la tienda, false = fuera de
    // venta
    private Boolean disponible = true;

    // Constructor vacío obligatorio para JPA / Hibernate
    public Producto() {
    }

    // Constructor con los datos principales
    public Producto(String nombre, Double precio, String categoria, String marca, String imagen) {
        this.nombre = nombre;
        this.precio = precio;
        this.categoria = categoria;
        this.marca = marca;
        this.imagen = imagen;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public Double getPrecio() {
        return precio;
    }

    public void setPrecio(Double precio) {
        this.precio = precio;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        this.marca = marca;
    }

    public String getImagen() {
        return imagen;
    }

    public void setImagen(String imagen) {
        this.imagen = imagen;
    }

    public Boolean getDisponible() {
        return disponible;
    }

    public void setDisponible(Boolean disponible) {
        this.disponible = disponible;
    }
}
