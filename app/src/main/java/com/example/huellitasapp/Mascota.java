package com.example.huellitasapp;

import com.google.firebase.firestore.Exclude;

/**
 * Clase modelo (POJO) que representa un documento de la coleccion "mascotas".
 * Los nombres de los atributos son los nombres de los campos en Firestore:
 * nombre, especie, edad, vacunado, estado, descripcion.
 */
public class Mascota {

    private String id;           // ID del documento (NO se guarda como campo)
    private String nombre;       // ej: "Canela"
    private String especie;      // Perro | Gato | Otro
    private int edad;            // anios (entero) -> Number en Firestore
    private boolean vacunado;    // true | false   -> Boolean en Firestore
    private String estado;       // Disponible | En proceso | Adoptado
    private String descripcion;  // texto libre

    // Constructor vacio: OBLIGATORIO para que Firestore pueda usar toObject()
    public Mascota() {
    }

    public Mascota(String nombre, String especie, int edad, boolean vacunado,
                   String estado, String descripcion) {
        this.nombre = nombre;
        this.especie = especie;
        this.edad = edad;
        this.vacunado = vacunado;
        this.estado = estado;
        this.descripcion = descripcion;
    }

    // @Exclude evita que el id se guarde como un campo mas dentro del documento
    @Exclude
    public String getId() {
        return id;
    }

    @Exclude
    public void setId(String id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getEspecie() {
        return especie;
    }

    public void setEspecie(String especie) {
        this.especie = especie;
    }

    public int getEdad() {
        return edad;
    }

    public void setEdad(int edad) {
        this.edad = edad;
    }

    // En un boolean el getter se llama "isVacunado"; Firestore lo guarda como campo "vacunado"
    public boolean isVacunado() {
        return vacunado;
    }

    public void setVacunado(boolean vacunado) {
        this.vacunado = vacunado;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }
}
