package com.mycompany.keynest;

public class SessionManager {

    private static SessionManager instance;
    private UsuarioEntry currentUser;

    private SessionManager() {}

    public static SessionManager getInstance() {
        if (instance == null) {
            instance = new SessionManager();
        }
        return instance;
    }

    public void setCurrentUser(UsuarioEntry user) { this.currentUser = user;}
    public UsuarioEntry getCurrentUser() {return currentUser;}
    public void logout() {this.currentUser = null;}
}
