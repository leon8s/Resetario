package com.primera.cocinafacil.models;

import java.io.Serializable;

public class Receta implements Serializable {
    private int id;
    private String nombre;
    private String ingredientes;
    private String pasos;
    private String categoria;
    private String imagenPath;
    private boolean favorito;
    private long fechaCreacion;

    // Constructor vacío
    public Receta() {
        this.fechaCreacion = System.currentTimeMillis();
    }

    // Constructor completo
    public Receta(int id, String nombre, String ingredientes, String pasos, 
                  String categoria, String imagenPath, boolean favorito) {
        this.id = id;
        this.nombre = nombre;
        this.ingredientes = ingredientes;
        this.pasos = pasos;
        this.categoria = categoria;
        this.imagenPath = imagenPath;
        this.favorito = favorito;
        this.fechaCreacion = System.currentTimeMillis();
    }

    // Constructor sin ID (para nuevas recetas)
    public Receta(String nombre, String ingredientes, String pasos, 
                  String categoria, String imagenPath) {
        this.nombre = nombre;
        this.ingredientes = ingredientes;
        this.pasos = pasos;
        this.categoria = categoria;
        this.imagenPath = imagenPath;
        this.favorito = false;
        this.fechaCreacion = System.currentTimeMillis();
    }

    // Getters y Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getIngredientes() {
        return ingredientes;
    }

    public void setIngredientes(String ingredientes) {
        this.ingredientes = ingredientes;
    }

    public String getPasos() {
        return pasos;
    }

    public void setPasos(String pasos) {
        this.pasos = pasos;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public String getImagenPath() {
        return imagenPath;
    }

    public void setImagenPath(String imagenPath) {
        this.imagenPath = imagenPath;
    }

    public boolean isFavorito() {
        return favorito;
    }

    public void setFavorito(boolean favorito) {
        this.favorito = favorito;
    }

    public long getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(long fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    // Método para obtener el texto formateado para compartir
    public String getTextoParaCompartir() {
        StringBuilder sb = new StringBuilder();
        sb.append("🍳 ").append(nombre).append("\n\n");
        sb.append("📂 Categoría: ").append(categoria).append("\n\n");
        sb.append("🥗 INGREDIENTES:\n").append(ingredientes).append("\n\n");
        sb.append("👨‍🍳 PREPARACIÓN:\n").append(pasos).append("\n\n");
        sb.append("---\nCompartido desde Cocina Fácil 📱");
        return sb.toString();
    }

    @Override
    public String toString() {
        return "Receta{" +
                "id=" + id +
                ", nombre='" + nombre + '\'' +
                ", categoria='" + categoria + '\'' +
                ", favorito=" + favorito +
                '}';
    }
}
