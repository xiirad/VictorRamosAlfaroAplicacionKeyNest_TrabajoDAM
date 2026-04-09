package com.mycompany.keynest;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.control.TextField;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;

import java.net.URL;
import java.security.SecureRandom;
import java.util.ResourceBundle;

public class GeneratorController implements Initializable {

    @FXML private Slider lengthSlider;
    @FXML private Label  lengthValueLabel;

    @FXML private CheckBox chkUppercase;
    @FXML private CheckBox chkLowercase;
    @FXML private CheckBox chkNumbers;
    @FXML private CheckBox chkSymbols;

    @FXML private TextField generatedPassword;

    private static final String UPPER   = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final String LOWER   = "abcdefghijklmnopqrstuvwxyz";
    private static final String DIGITS  = "0123456789";
    private static final String SYMBOLS = "!@#$%^&*()-_=+[]{}|;:,.<>?";

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        
        lengthValueLabel.setText(String.valueOf((int) lengthSlider.getValue()));
        lengthSlider.valueProperty().addListener((obs, oldVal, newVal) ->
            lengthValueLabel.setText(String.valueOf(newVal.intValue()))
        );
    }

    @FXML
    private void generatePassword() {
        StringBuilder charset = new StringBuilder();
        if (chkUppercase.isSelected()) charset.append(UPPER);
        if (chkLowercase.isSelected()) charset.append(LOWER);
        if (chkNumbers.isSelected())   charset.append(DIGITS);
        if (chkSymbols.isSelected())   charset.append(SYMBOLS);

        if (charset.length() == 0) {
            generatedPassword.setText("Selecciona al menos una opción");
            return;
        }

        int length = (int) lengthSlider.getValue();
        SecureRandom random = new SecureRandom();
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(charset.charAt(random.nextInt(charset.length())));
        }
        generatedPassword.setText(sb.toString());
    }

    @FXML
    private void copyPassword() {
        String pwd = generatedPassword.getText();
        if (pwd == null || pwd.isEmpty()) return;

        ClipboardContent content = new ClipboardContent();
        content.putString(pwd);
        Clipboard.getSystemClipboard().setContent(content);
    }
}