package com.example.citasmedicas;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import java.io.IOException;

public class HelloController {

    @FXML private TextField usuarioField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorUsuarioLbl;
    @FXML private Label errorPasswordLbl;
    @FXML private Label errorGeneralLbl;

    private LoginService loginService = new LoginService();

    @FXML
    protected void onLoginButtonClick() {
        resetStyles();
        String usuario = usuarioField.getText();
        String password = passwordField.getText();

        if (usuario.isEmpty() || password.isEmpty()) {
            errorGeneralLbl.setText("Campos faltantes *");
            errorGeneralLbl.setVisible(true);
            return;
        }

        LoginService.TipoUsuario tipo = loginService.autenticar(usuario, password);

        if (tipo == LoginService.TipoUsuario.CLIENTE) {
            abrirMenuCliente(usuario);
        } else if (tipo == LoginService.TipoUsuario.ADMINISTRADOR) {
            // --- CAMBIO AQUÍ: ABRIR EL MENÚ DE ADMIN ---
            abrirMenuAdmin(usuario);
        } else {
            errorGeneralLbl.setText("Credenciales incorrectas.");
            errorGeneralLbl.setVisible(true);
        }
    }

    // Método para abrir el menú de clientes (Calendario)
    private void abrirMenuCliente(String usuario) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("MenuCliente.fxml"));
            Parent root = loader.load();
            ClientMenuController controller = loader.getController();
            controller.setNombreUsuario(usuario);

            Stage stage = (Stage) usuarioField.getScene().getWindow();
            stage.setScene(new Scene(root, 1000, 700));
            stage.centerOnScreen();
        } catch (IOException e) { e.printStackTrace(); }
    }

    // Método para abrir el menú de administrador (Tabla)
    private void abrirMenuAdmin(String usuario) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("MenuAdministrador.fxml"));
            Parent root = loader.load();

            AdminMenuController controller = loader.getController();
            controller.setNombreAdmin(usuario);

            Stage stage = (Stage) usuarioField.getScene().getWindow();
            stage.setScene(new Scene(root, 1000, 700));
            stage.centerOnScreen();
        } catch (IOException e) {
            e.printStackTrace();
            mostrarAlerta("Error", "No se pudo cargar el menú de administrador.");
        }
    }

    @FXML
    protected void onIrARegistroClick() {
        cambiarPantalla("Register.fxml");
    }

    @FXML
    protected void onOlvideContrasenaClick() {
        cambiarPantalla("RecuperarCuenta.fxml");
    }

    private void cambiarPantalla(String fxml) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxml));
            Scene scene = new Scene(loader.load(), 800, 600);
            Stage stage = (Stage) usuarioField.getScene().getWindow();
            stage.setScene(scene);
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void resetStyles() {
        errorGeneralLbl.setVisible(false);
        usuarioField.getStyleClass().remove("campo-error");
        passwordField.getStyleClass().remove("campo-error");
    }

    private void mostrarAlerta(String titulo, String contenido) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(contenido);
        alert.showAndWait();
    }
}