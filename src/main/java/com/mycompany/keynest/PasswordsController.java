package com.mycompany.keynest;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

public class PasswordsController implements Initializable {

    @FXML
    private TextField webLabel;
    @FXML
    private TextField userLabel;
    @FXML
    private TextField contrLabel;

    @FXML
    private TableView<PasswordEntry> passwordTable;
    @FXML
    private TableColumn<PasswordEntry, String> websiteColumn;
    @FXML
    private TableColumn<PasswordEntry, String> usernameColumn;
    @FXML
    private TableColumn<PasswordEntry, String> passwordColumn;

    private final ObservableList<PasswordEntry> data = FXCollections.observableArrayList();
    private int currentUserId;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        websiteColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        usernameColumn.setCellValueFactory(new PropertyValueFactory<>("user"));
        passwordColumn.setCellValueFactory(new PropertyValueFactory<>("password"));

        passwordTable.setItems(data);

        passwordTable.getSelectionModel()
                .selectedItemProperty()
                .addListener((obs, oldVal, newVal) -> {
                    if (newVal != null) {
                        webLabel.setText(newVal.getName());
                        userLabel.setText(newVal.getUser());
                        contrLabel.setText(newVal.getPassword());
                    }
                });

        UsuarioEntry usuario = SessionManager.getInstance().getCurrentUser();
        if (usuario != null) {
            currentUserId = usuario.getId();
            loadPasswords();
        }
    }

    @FXML
    private void addPassword() {
        String web = webLabel.getText().trim();
        String user = userLabel.getText().trim();
        String pass = contrLabel.getText().trim();

        if (web.isEmpty() || user.isEmpty() || pass.isEmpty()) {
            return;
        }

        new Database().addPassword(currentUserId, web, user, pass);
        data.add(new PasswordEntry(web, user, pass));

        webLabel.clear();
        userLabel.clear();
        contrLabel.clear();
    }

    @FXML
    private void deletePassword() {
        PasswordEntry selected = passwordTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            return;
        }

        new Database().deletePassword(currentUserId, selected.getName(), selected.getUser());
        data.remove(selected);
    }

    private void loadPasswords() {
        List<PasswordEntry> passwords = new Database().getPasswords(currentUserId);
        data.setAll(passwords);
    }

    @FXML
    private void updatePassword() {
        PasswordEntry selected = passwordTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            return;
        }

        String newWeb = webLabel.getText().trim();
        String newUser = userLabel.getText().trim();
        String newPass = contrLabel.getText().trim();

        if (newWeb.isEmpty() || newUser.isEmpty() || newPass.isEmpty()) {
            return;
        }

        new Database().updatePassword(
                currentUserId,
                selected.getName(),
                selected.getUser(),
                newWeb,
                newUser,
                newPass
        );
        loadPasswords();

        webLabel.clear();
        userLabel.clear();
        contrLabel.clear();
    }
}
