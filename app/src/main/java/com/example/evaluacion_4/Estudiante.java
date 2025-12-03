package com.example.evaluacion_4;
import androidx.annotation.NonNull;

public class Estudiante {

    // idDocumento se usa para almacenar el ID de Firestore al recuperarlo.
    private String idDocumento;
    private String rut;
    private String nombre;
    private String apellido;
    private int edad;

    // Constructor vacío requerido por Firebase para la deserialización
    public Estudiante() {
    }

    // Constructor completo
    public Estudiante(String idDocumento, String rut, String nombre, String apellido, int edad) {
        this.idDocumento = idDocumento;
        this.rut = rut;
        this.nombre = nombre;
        this.apellido = apellido;
        this.edad = edad;
    }

    // Getters
    public String getIdDocumento() { return idDocumento; }
    public String getRut() { return rut; }
    public String getNombre() { return nombre; }
    public String getApellido() { return apellido; }
    public int getEdad() { return edad; }

    // Setters
    public void setIdDocumento(String idDocumento) { this.idDocumento = idDocumento; }
    public void setRut(String rut) { this.rut = rut; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public void setApellido(String apellido) { this.apellido = apellido; }
    public void setEdad(int edad) { this.edad = edad; }

    // Método útil para depuración
    @NonNull
    @Override
    public String toString() {
        return "Estudiante{" +
                "idDocumento='" + idDocumento + '\'' +
                ", rut='" + rut + '\'' +
                ", nombre='" + nombre + '\'' +
                ", apellido='" + apellido + '\'' +
                ", edad=" + edad +
                '}';
    }
}