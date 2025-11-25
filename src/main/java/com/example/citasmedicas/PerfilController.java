package com.example.citasmedicas;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import java.io.IOException;

public class PerfilController {

    @FXML private TextField txtNombre;
    @FXML private TextField txtCorreo;
    @FXML private TextField txtTelefono;

    private PerfilService perfilService = new PerfilService();
    private String usuarioActual;

    public void initData(String usuario) {
        this.usuarioActual = usuario;
        cargarDatos();
    }

    private void cargarDatos() {
        PerfilService.DatosUsuario datos = perfilService.obtenerDatosUsuario(usuarioActual);
        if (datos != null) {
            txtNombre.setText(datos.nombreCompleto);
            txtCorreo.setText(datos.correo);
            txtTelefono.setText(datos.telefono);
        }
    }

    @FXML
    protected void abrirCambiarContrasena() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("ModalCambiarPass.fxml"));
            Parent root = loader.load();

            ModalPassController controller = loader.getController();
            controller.initData(usuarioActual);

            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initStyle(StageStyle.TRANSPARENT);
            stage.setScene(new Scene(root));
            stage.showAndWait();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}