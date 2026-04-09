package com.mycompany.keynest;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

public class LoginController implements Initializable {

    @FXML private TextField     userField;
    @FXML private PasswordField passField;
    @FXML private Label         errorLabel;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        errorLabel.setVisible(false);
    }

    @FXML
    private void handleLogin() throws IOException {
        String user = userField.getText().trim();
        String pass = passField.getText().trim();

        if (user.isEmpty() || pass.isEmpty()) {
            showError("Rellena todos los campos.");
            return;
        }

        UsuarioEntry usuario = new Database().login(user, pass);

        if (usuario == null) {
            showError("Usuario o contraseña incorrectos.");
            return;
        }

        SessionManager.getInstance().setCurrentUser(usuario);
        App.setRoot("dashboard");
    }

    @FXML
    private void goToRegister() throws IOException {
        App.setRoot("register");
    }

    private void showError(String msg) {
        errorLabel.setText(msg);
        errorLabel.setVisible(true);
    }
}
