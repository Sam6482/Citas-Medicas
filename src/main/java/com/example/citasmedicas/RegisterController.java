package com.example.citasmedicas;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import java.io.IOException;

public class RegisterController {

    @FXML private TextField txtUsuario;
    @FXML private TextField txtNombre;
    @FXML private TextField txtCorreo;
    @FXML private PasswordField txtContrasena;
    @FXML private PasswordField txtConfirmar;
    @FXML private Label lblError;

    private RegistroService registroService = new RegistroService();

    @FXML
    protected void onRegistrarClick() {
        // 1. Obtener los datos
        String usuario = txtUsuario.getText();
        String nombre = txtNombre.getText();
        String correo = txtCorreo.getText();
        String pass = txtContrasena.getText();
        String confirm = txtConfirmar.getText();

        // 2. Validar campos vacíos
        if (usuario.isEmpty() || nombre.isEmpty() || correo.isEmpty() || pass.isEmpty()) {
            mostrarError("Por favor, llena todos los campos.");
            return;
        }

        // 3. Validar que contraseñas coincidan
        if (!pass.equals(confirm)) {
            mostrarError("Las contraseñas no coinciden.");
            return;
        }

        // 4. Intentar guardar en Oracle Cloud
        boolean exito = registroService.registrarCliente(usuario, nombre, correo, pass);

        if (exito) {
            mostrarAlerta("¡Cuenta Creada!", "Te has registrado correctamente. Ahora inicia sesión.");
            regresarAlLogin();
        } else {
            mostrarError("No se pudo registrar. El usuario o correo ya existen.");
        }
    }

    @FXML
    protected void onCancelarClick() {
        regresarAlLogin();
    }

    // Función para volver a la pantalla de Login.fxml
    private void regresarAlLogin() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("Login.fxml"));
            Scene scene = new Scene(fxmlLoader.load(), 800, 600);
            Stage stage = (Stage) txtUsuario.getScene().getWindow();
            stage.setScene(scene);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void mostrarError(String mensaje) {
        lblError.setText(mensaje);
        lblError.setVisible(true);
    }

    private void mostrarAlerta(String titulo, String contenido) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(contenido);
        alert.showAndWait();
    }
}