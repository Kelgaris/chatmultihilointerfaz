package com.example.chatmultihilointerfaz.client;


public class Mensaje {


    private final String usuario;
    private final String contenido;
    private final boolean propio;

    public Mensaje(String usuario, String contenido, boolean propio) {
        this.usuario = usuario;
        this.contenido = contenido;
        this.propio = propio;

    }

    public String getUsuario() {
        return usuario;
    }

    public String getContenido() {
        return contenido;
    }

    public boolean esPropio() {
        return propio;
    }
}
