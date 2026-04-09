package com.mycompany.keynest;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

public class RegisterController implements Initializable {

    @FXML private TextField     userField;
    @FXML private TextField     apellidoField;
    @FXML private PasswordField passField;
    @FXML private PasswordField passConfirmField;
    @FXML private Label         errorLabel;
    @FXML private Label         successLabel;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        errorLabel.setVisible(false);
        successLabel.setVisible(false);
    }

    @FXML
    private void handleRegister() throws IOException {
        String user     = userField.getText().trim();
        String apellido = apellidoField.getText().trim();
        String pass     = passField.getText().trim();
        String passConf = passConfirmField.getText().trim();

        // Validaciones
        if (user.isEmpty() || apellido.isEmpty() || pass.isEmpty() || passConf.isEmpty()) {
            showError("Rellena todos los campos.");
            return;
        }
        if (!pass.equals(passConf)) {
            showError("Las contraseñas no coinciden.");
            return;
        }
        if (pass.length() < 6) {
            showError(" La contraseña debe tener al menos 6 caracteres.");
            return;
        }

        boolean ok = new Database().register(user, apellido, pass);

        if (!ok) {
            showError("El usuario ya existe. Elige otro nombre.");
            return;
        }

        // Registro exitoso → va al login
        errorLabel.setVisible(false);
        successLabel.setVisible(true);
        successLabel.setText("¡Cuenta creada! Redirigiendo...");

        // Pequeña pausa visual y navega al login
        new Thread(() -> {
            try {
                Thread.sleep(1200);
                javafx.application.Platform.runLater(() -> {
                    try { App.setRoot("login"); }
                    catch (IOException e) { e.printStackTrace(); }
                });
            } catch (InterruptedException ignored) {}
        }).start();
    }

    @FXML
    private void goToLogin() throws IOException {
        App.setRoot("login");
    }

    private void showError(String msg) {
        successLabel.setVisible(false);
        errorLabel.setText(msg);
        errorLabel.setVisible(true);
    }
}
