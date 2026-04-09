/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.keynest;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.SecureRandom;
import java.security.spec.KeySpec;
import java.util.Base64;
import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;

/**
 *
 * @author victo
 */
public class CryptoManeger {
     private static final String FOLDER = 
        System.getProperty("user.home") + "/AppData/Local/KeyNest";
    private static final String KEY_PATH = FOLDER + "/secret.key";
    
    private static SecretKey clave;
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    private static final int GCM_TAG_BITS = 128;
    private static final int GCM_IV_BYTES = 12;
    private static final int PBKDF2_ITERATIONS = 120_000;
    private static final int PBKDF2_KEY_BITS = 256;

    public static void generarOCargarClave() throws Exception {
        File fichero = new File(KEY_PATH);

        if (!fichero.exists()) {
            KeyGenerator keyGen = KeyGenerator.getInstance("AES");
            keyGen.init(256);
            clave = keyGen.generateKey();
            byte[] claveBytes = clave.getEncoded();
            Files.write(Path.of(KEY_PATH), claveBytes);
            System.out.println("Generando clave nueva...");

        } else {
            byte[] claveBytes = Files.readAllBytes(Path.of(KEY_PATH));
            clave = new SecretKeySpec(claveBytes, "AES");
            System.out.println("Cargando clave existente...");
        }
            System.out.println("Clave cargada: " + (clave != null ? "OK" : "NULL")); // ← aquí

    }

    public static String cifrar(String texto) throws Exception {
        if (clave == null) {
            throw new IllegalStateException("La clave no está inicializada.");
        }

        byte[] iv = new byte[GCM_IV_BYTES];
        SECURE_RANDOM.nextBytes(iv);

        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.ENCRYPT_MODE, clave, new GCMParameterSpec(GCM_TAG_BITS, iv));
        byte[] textoCifrado = cipher.doFinal(texto.getBytes(StandardCharsets.UTF_8));

        return "v2:"
                + Base64.getEncoder().encodeToString(iv)
                + ":"
                + Base64.getEncoder().encodeToString(textoCifrado);
    }

    public static String descifrar(String textoCifrado) throws Exception {
        if (clave == null) {
            throw new IllegalStateException("La clave no está inicializada.");
        }

        if (textoCifrado != null && textoCifrado.startsWith("v2:")) {
            String[] parts = textoCifrado.split(":", 3);
            if (parts.length != 3) {
                throw new IllegalArgumentException("Formato cifrado inválido.");
            }

            byte[] iv = Base64.getDecoder().decode(parts[1]);
            byte[] payload = Base64.getDecoder().decode(parts[2]);
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.DECRYPT_MODE, clave, new GCMParameterSpec(GCM_TAG_BITS, iv));
            byte[] bytesDescifrados = cipher.doFinal(payload);
            return new String(bytesDescifrados, StandardCharsets.UTF_8);
        }

        // Compatibilidad con datos antiguos en AES (ECB implícito)
        Cipher legacyCipher = Cipher.getInstance("AES");
        legacyCipher.init(Cipher.DECRYPT_MODE, clave);
        byte[] bytesDescifrados = legacyCipher.doFinal(Base64.getDecoder().decode(textoCifrado));
        return new String(bytesDescifrados, StandardCharsets.UTF_8);
    }

    public static String hashPassword(String plainPassword) throws Exception {
        byte[] salt = new byte[16];
        SECURE_RANDOM.nextBytes(salt);

        SecretKeyFactory skf = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
        KeySpec spec = new PBEKeySpec(plainPassword.toCharArray(), salt, PBKDF2_ITERATIONS, PBKDF2_KEY_BITS);
        byte[] hash = skf.generateSecret(spec).getEncoded();

        return "pbkdf2$" + PBKDF2_ITERATIONS + "$"
                + Base64.getEncoder().encodeToString(salt) + "$"
                + Base64.getEncoder().encodeToString(hash);
    }

    public static boolean verifyPassword(String plainPassword, String storedPassword) throws Exception {
        if (storedPassword == null) {
            return false;
        }

        if (!storedPassword.startsWith("pbkdf2$")) {
            
            return storedPassword.equals(plainPassword);
        }

        String[] parts = storedPassword.split("\\$");
        if (parts.length != 4) {
            return false;
        }

        int iterations = Integer.parseInt(parts[1]);
        byte[] salt = Base64.getDecoder().decode(parts[2]);
        byte[] expected = Base64.getDecoder().decode(parts[3]);

        SecretKeyFactory skf = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
        KeySpec spec = new PBEKeySpec(plainPassword.toCharArray(), salt, iterations, expected.length * 8);
        byte[] candidate = skf.generateSecret(spec).getEncoded();
        return constantTimeEquals(expected, candidate);
    }

    private static boolean constantTimeEquals(byte[] a, byte[] b) {
        if (a == null || b == null || a.length != b.length) {
            return false;
        }
        int result = 0;
        for (int i = 0; i < a.length; i++) {
            result |= a[i] ^ b[i];
        }
        return result == 0;
    }
}
