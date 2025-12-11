package com.example.exaccapp.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

import java.io.Serializable;

@Entity(tableName = "accidents")
public class Accident implements Serializable {

    @PrimaryKey(autoGenerate = true)
    private int id;

    private String nombreCompletoFuncionario;
    private String cedula;
    private String ips;
    private String fechaAccidente;
    private int diasReposo;
    private boolean reposo;
    private int antiguedad;
    private boolean coberturaSeguroPrivado;
    private String contactoEmergencia;
    private String fotoUri;

    // Getters and Setters

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombreCompletoFuncionario() {
        return nombreCompletoFuncionario;
    }

    public void setNombreCompletoFuncionario(String nombreCompletoFuncionario) {
        this.nombreCompletoFuncionario = nombreCompletoFuncionario;
    }

    public String getCedula() {
        return cedula;
    }

    public void setCedula(String cedula) {
        this.cedula = cedula;
    }

    public String getIps() {
        return ips;
    }

    public void setIps(String ips) {
        this.ips = ips;
    }

    public String getFechaAccidente() {
        return fechaAccidente;
    }

    public void setFechaAccidente(String fechaAccidente) {
        this.fechaAccidente = fechaAccidente;
    }

    public int getDiasReposo() {
        return diasReposo;
    }

    public void setDiasReposo(int diasReposo) {
        this.diasReposo = diasReposo;
    }

    public boolean isReposo() {
        return reposo;
    }

    public void setReposo(boolean reposo) {
        this.reposo = reposo;
    }

    public int getAntiguedad() {
        return antiguedad;
    }

    public void setAntiguedad(int antiguedad) {
        this.antiguedad = antiguedad;
    }

    public boolean isCoberturaSeguroPrivado() {
        return coberturaSeguroPrivado;
    }

    public void setCoberturaSeguroPrivado(boolean coberturaSeguroPrivado) {
        this.coberturaSeguroPrivado = coberturaSeguroPrivado;
    }

    public String getContactoEmergencia() {
        return contactoEmergencia;
    }

    public void setContactoEmergencia(String contactoEmergencia) {
        this.contactoEmergencia = contactoEmergencia;
    }

    public String getFotoUri() {
        return fotoUri;
    }

    public void setFotoUri(String fotoUri) {
        this.fotoUri = fotoUri;
    }
}
