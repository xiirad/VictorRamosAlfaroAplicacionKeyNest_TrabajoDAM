package com.mycompany.keynest;

import java.io.File;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Database {

    private static final String FOLDER = System.getProperty("user.home") + "/AppData/Local/KeyNest";
    private static final String PATH   = FOLDER + "/data.db";
    private static final String URL    = "jdbc:sqlite:" + PATH;

   
    public void init() {
        new File(FOLDER).mkdirs();

        String createUsuario =
            "CREATE TABLE IF NOT EXISTS Usuario (" +
            "  id          INTEGER PRIMARY KEY AUTOINCREMENT," +
            "  user        TEXT    NOT NULL UNIQUE," +
            "  apellido    TEXT    NOT NULL," +
            "  contrasena  TEXT    NOT NULL," +
            "  ultimaFecha TEXT    NOT NULL" +
            ")";

        String createContrasenas =
            "CREATE TABLE IF NOT EXISTS ContrasenaGuardada (" +
            "  id      INTEGER PRIMARY KEY AUTOINCREMENT," +
            "  idUser  INTEGER NOT NULL," +
            "  name    TEXT    NOT NULL," +
            "  web     TEXT    NOT NULL," +
            "  key     TEXT    NOT NULL," +
            "  FOREIGN KEY (idUser) REFERENCES Usuario(id)" +
            ")";

        try (Connection conn = DriverManager.getConnection(URL);
             Statement st = conn.createStatement()) {
            st.executeUpdate(createUsuario);
            st.executeUpdate(createContrasenas);
            System.out.println(" Base de datos lista");
        } catch (Exception e) {
            System.err.println("Error  al inicializar BD: " + e.getMessage());
        }
    }

    
    public boolean register(String user, String apellido, String contrasena) {
        String sql = "INSERT INTO Usuario (user, apellido, contrasena, ultimaFecha) VALUES (?, ?, ?, ?)";

        try (Connection conn = DriverManager.getConnection(URL);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            String passwordHash = CryptoManeger.hashPassword(contrasena);
            ps.setString(1, user);
            ps.setString(2, apellido);
            ps.setString(3, passwordHash);
            ps.setString(4, LocalDate.now().toString());
            ps.executeUpdate();
            return true;
        } catch (Exception e) {
            System.err.println("Error :  Al registrar: " + e.getMessage());
            return false;
        }
    }

    
    public UsuarioEntry login(String user, String contrasena) {
        String sql = "SELECT * FROM Usuario WHERE user = ?";

        try (Connection conn = DriverManager.getConnection(URL);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, user);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                String storedPassword = rs.getString("contrasena");
                if (!CryptoManeger.verifyPassword(contrasena, storedPassword)) {
                    return null;
                }
                return new UsuarioEntry(
                    rs.getInt("id"),
                    rs.getString("user"),
                    rs.getString("apellido"),
                    rs.getString("ultimaFecha")
                );
            }
        } catch (Exception e) {
            System.err.println("Error : En login: " + e.getMessage());
        }
        return null;
    }

   
    public void addPassword(int idUser, String name, String web, String key) {
        String sql = "INSERT INTO ContrasenaGuardada (idUser, name, web, key) VALUES (?, ?, ?, ?)";

        try (Connection conn = DriverManager.getConnection(URL);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idUser);
            ps.setString(2, name);
            ps.setString(3, web);
            ps.setString(4, CryptoManeger.cifrar(key));
            ps.executeUpdate();
            System.out.println(" Mensage : Contraseña guardada");
        } catch (Exception e) {
            System.err.println("Error : al guardar contraseña: " + e.getMessage());
        }
    }

    public void deletePassword(int idUser, String name, String web) {
        String sql = "DELETE FROM ContrasenaGuardada WHERE idUser = ? AND name = ? AND web = ?";

        try (Connection conn = DriverManager.getConnection(URL);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idUser);
            ps.setString(2, name);
            ps.setString(3, web);
            ps.executeUpdate();
            System.out.println(" Mensaje : Contraseña eliminada");
        } catch (Exception e) {
            System.err.println("Error : al eliminar contraseña: " + e.getMessage());
        }
    }

    public void updatePassword(int idUser, String oldName, String oldWeb, String newName, String newWeb, String newKey) {
        String sql = "UPDATE ContrasenaGuardada SET name = ?, web = ?, key = ? WHERE idUser = ? AND name = ? AND web = ?";

        try (Connection conn = DriverManager.getConnection(URL);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newName);
            ps.setString(2, newWeb);
            ps.setString(3, CryptoManeger.cifrar(newKey));
            ps.setInt(4, idUser);
            ps.setString(5, oldName);
            ps.setString(6, oldWeb);
            ps.executeUpdate();
            System.out.println(" Mensaje : Contraseña actualizada");
        } catch (Exception e) {
            System.err.println("Error : al actualizar contraseña: " + e.getMessage());
        }
    }

   
    public List<PasswordEntry> getPasswords(int idUser) {
        List<PasswordEntry> list = new ArrayList<>();
        String sql = "SELECT name, web, key FROM ContrasenaGuardada WHERE idUser = ?";

        try (Connection conn = DriverManager.getConnection(URL);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idUser);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new PasswordEntry(
                    rs.getString("name"),
                    rs.getString("web"),
                    CryptoManeger.descifrar(rs.getString("key"))
                ));
            }
        } catch (Exception e) {
            System.err.println("Error : al cargar contraseñas: " + e.getMessage());
        }
        return list;
    }
}