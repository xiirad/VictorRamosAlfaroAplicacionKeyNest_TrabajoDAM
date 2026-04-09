package com.mycompany.keynest;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;


import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

public class DashBoardController implements Initializable {

    @FXML private StackPane contentArea;
    @FXML private Button    btnPasswords;
    @FXML private Button    btnGenerator;
    @FXML private Button    btnOptions;
    @FXML private Label     profileNameLabel;
    @FXML private Label     profileRoleLabel;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        
        UsuarioEntry usuario = SessionManager.getInstance().getCurrentUser();
        if (usuario != null) {
            profileNameLabel.setText(usuario.getUser() + " " + usuario.getApellido());
            profileRoleLabel.setText("Desde: " + usuario.getUltimaFecha());
        }

        showPasswords();
    }

    @FXML
    private void showPasswords() {
        loadView("passwords_view.fxml");
        setActiveButton(btnPasswords);
    }

    @FXML
    private void showGenerator() {
        loadView("generator_view.fxml");
        setActiveButton(btnGenerator);
    }

    @FXML
    private void showOptions() {
        loadView("options_view.fxml");
        setActiveButton(btnOptions);
    }

    @FXML
    private void handleExit() throws IOException {
        SessionManager.getInstance().logout();
        App.setRoot("login");
    }

    private void loadView(String fxmlFile) {
        try {
            URL resource = getClass().getResource(fxmlFile);
            if (resource == null) {
                System.err.println("No se encontró el FXML: " + fxmlFile);
                return;
            }
            Node view = FXMLLoader.load(resource);
            contentArea.getChildren().setAll(view);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void setActiveButton(Button active) {
        for (Button btn : new Button[]{btnPasswords, btnGenerator, btnOptions}) {
            btn.getStyleClass().remove("nav-button-active");
        }
        if (!active.getStyleClass().contains("nav-button-active")) {
            active.getStyleClass().add("nav-button-active");
        }
    }
}