 package com.mycompany.keynest;

public class UsuarioEntry {

    private final int    id;
    private final String user;
    private final String apellido;
    private final String ultimaFecha;

    public UsuarioEntry(int id, String user, String apellido, String ultimaFecha) {
        this.id          = id;
        this.user        = user;
        this.apellido    = apellido;
        this.ultimaFecha = ultimaFecha;
    }

    public int    getId()          { return id; }
    public String getUser()        { return user; }
    public String getApellido()    { return apellido; }
    public String getUltimaFecha() { return ultimaFecha; }
    
}
