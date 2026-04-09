package com.mycompany.keynest;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.CheckBox;
import javafx.scene.control.TextField;

import java.net.URL;
import java.util.ResourceBundle;

public class OptionsController implements Initializable {

    @FXML private TextField nameField;
    @FXML private TextField masterPassField;

    @FXML private CheckBox chkAutoLock;
    @FXML private CheckBox chkClipboardClear;
    @FXML private CheckBox chkDarkMode;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
      
    }

    @FXML
    private void saveOptions() {
        String name       = nameField.getText().trim();
        String masterPass = masterPassField.getText().trim();
        boolean autoLock  = chkAutoLock.isSelected();
        boolean clipboard = chkClipboardClear.isSelected();
        boolean darkMode  = chkDarkMode.isSelected();

       
        System.out.println("Opciones guardadas:");
        System.out.println("  Nombre: " + name);
        System.out.println("  Auto-lock: " + autoLock);
        System.out.println("  Limpiar portapapeles: " + clipboard);
        System.out.println("  Modo oscuro: " + darkMode);
    }
}