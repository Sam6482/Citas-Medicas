package com.example.citasmedicas;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.stage.Stage;

public class ModalPassController {

    @FXML private PasswordField txtNueva;
    @FXML private Label lblError;

    private PerfilService perfilService = new PerfilService();
    private String usuarioActual;

    // Recibe el usuario desde la pantalla anterior
    public void initData(String usuario) {
        this.usuarioActual = usuario;
    }

    @FXML
    protected void guardar() {
        String pass = txtNueva.getText();

        // 1. Validaciones simples
        if (pass.isEmpty()) {
            lblError.setText("Escribe una contraseña.");
            lblError.setVisible(true);
            return;
        }

        if (pass.length() < 4) {
            lblError.setText("Mínimo 4 caracteres.");
            lblError.setVisible(true);
            return;
        }

        // 2. Intentar cambiar en la BD
        boolean exito = perfilService.cambiarContrasena(usuarioActual, pass);

        if (exito) {
            // --- MENSAJE DE ÉXITO ---
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Éxito");
            alert.setHeaderText(null);
            alert.setContentText("Contraseña cambiada con éxito.");
            alert.showAndWait(); // Espera a que le den OK

            // 3. Cerrar la ventanita
            cerrar();
        } else {
            lblError.setText("Error al actualizar. Intenta de nuevo.");
            lblError.setVisible(true);
        }
    }

    @FXML
    protected void cerrar() {
        // Obtiene la ventana actual y la cierra
        Stage stage = (Stage) txtNueva.getScene().getWindow();
        stage.close();
    }
}