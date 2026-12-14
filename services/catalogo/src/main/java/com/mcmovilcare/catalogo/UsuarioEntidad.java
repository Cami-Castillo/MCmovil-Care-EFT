package com.mcmovilcare.catalogo;

import jakarta.persistence.*;

@Entity
@Table(name = "usuarios")
public class UsuarioEntidad {

    @Id
    @Column(length = 80)
    private String usuario;

    @Column(nullable = false, length = 120)
    private String nombre;

    @Column(nullable = false, unique = true, length = 150)
    private String correo;

    @Column(nullable = false)
    private String claveHash;

    @Column(length = 255)
    private String recuperacionHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Rol rol;

    @Column(nullable = false)
    private boolean activo = true;

    protected UsuarioEntidad() {
    }

    public UsuarioEntidad(
            String usuario,
            String nombre,
            String correo,
            String claveHash,
            Rol rol) {

        this.usuario = usuario;
        this.nombre = nombre;
        this.correo = correo;
        this.claveHash = claveHash;
        this.rol = rol;
    }

    public String getUsuario() {
        return usuario;
    }

    public String getNombre() {
        return nombre;
    }

    public String getCorreo() {
        return correo;
    }

    public String getClaveHash() {
        return claveHash;
    }

    public Rol getRol() {
        return rol;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public void setClaveHash(String claveHash) {
        this.claveHash = claveHash;
    }

    public void setRol(Rol rol) {
        this.rol = rol;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    public String getRecuperacionHash() {
        return recuperacionHash;
    }

    public void setRecuperacionHash(String recuperacionHash) {
        this.recuperacionHash = recuperacionHash;
    }
}