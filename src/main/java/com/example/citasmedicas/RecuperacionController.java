package com.example.citasmedicas;

import com.example.citasmedicas.RegistroService;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import java.io.IOException;

public class RecuperacionController {

    // --- CAMPOS DE LA PANTALLA 1 (Correo) ---
    @FXML private TextField txtCorreoRecuperacion;
    @FXML private Label lblErrorCorreo;

    // --- CAMPOS DE LA PANTALLA 2 (Código) ---
    @FXML private TextField txtCodigoInput;
    @FXML private Label lblErrorCodigo;

    // --- CAMPOS DE LA PANTALLA 3 (Nueva Contraseña) ---
    @FXML private PasswordField txtNuevaPass;
    @FXML private PasswordField txtConfirmarPass;
    @FXML private Label lblErrorCambio;

    // Variables estáticas para "recordar" datos al cambiar de pantalla
    private static String codigoGenerado;
    private static String correoUsuario;

    // Servicios
    private EmailService emailService = new EmailService();
    private RegistroService registroService = new RegistroService();

    // ---------------------------------------------------------
    // PANTALLA 1: ENVIAR EL CORREO
    // ---------------------------------------------------------
    @FXML
    protected void enviarCodigoClick() {
        String correo = txtCorreoRecuperacion.getText();

        if (correo.isEmpty()) {
            lblErrorCorreo.setText("Ingresa un correo.");
            lblErrorCorreo.setVisible(true);
            return;
        }

        // 1. Generar código aleatorio
        String codigo = emailService.generarCodigo();

        // 2. Enviar correo
        boolean enviado = emailService.enviarCorreo(correo, codigo);

        if (enviado) {
            // Guardamos en memoria temporalmente
            codigoGenerado = codigo;
            correoUsuario = correo;

            // Cambiamos a la pantalla de ingresar código
            cambiarPantalla("VerificarCodigo.fxml");
        } else {
            lblErrorCorreo.setText("Error al enviar. Verifica tu internet o el correo.");
            lblErrorCorreo.setVisible(true);
        }
    }

    // ---------------------------------------------------------
    // PANTALLA 2: VALIDAR EL CÓDIGO
    // ---------------------------------------------------------
    @FXML
    protected void validarCodigoClick() {
        String codigoIngresado = txtCodigoInput.getText();

        if (codigoIngresado.equals(codigoGenerado)) {
            // ¡Código correcto! Vamos a la pantalla de cambiar contraseña
            cambiarPantalla("CambiarContrasena.fxml");
        } else {
            lblErrorCodigo.setText("Código incorrecto.");
            lblErrorCodigo.setVisible(true);
        }
    }

    // ---------------------------------------------------------
    // PANTALLA 3: GUARDAR LA NUEVA CONTRASEÑA
    // ---------------------------------------------------------
    @FXML
    protected void guardarNuevaContrasenaClick() {
        String nueva = txtNuevaPass.getText();
        String confirmar = txtConfirmarPass.getText();

        // Validaciones
        if (nueva.isEmpty() || confirmar.isEmpty()) {
            lblErrorCambio.setText("Por favor escribe la nueva contraseña.");
            lblErrorCambio.setVisible(true);
            return;
        }

        if (!nueva.equals(confirmar)) {
            lblErrorCambio.setText("Las contraseñas no coinciden.");
            lblErrorCambio.setVisible(true);
            return;
        }

        // Guardar en la Base de Datos Oracle
        boolean exito = registroService.actualizarContrasena(correoUsuario, nueva);

        if (exito) {
            mostrarAlerta("¡Éxito!", "Tu contraseña ha sido actualizada. Inicia sesión.");

            // Limpiamos variables por seguridad
            codigoGenerado = null;
            correoUsuario = null;

            // Regresamos al Login
            volverAlLogin();
        } else {
            lblErrorCambio.setText("Error al guardar. Verifica tu conexión.");
            lblErrorCambio.setVisible(true);
        }
    }

    // ---------------------------------------------------------
    // NAVEGACIÓN Y UTILIDADES
    // ---------------------------------------------------------
    @FXML
    protected void volverAlLogin() {
        cambiarPantalla("Login.fxml");
    }

    @FXML
    protected void volverACorreo() {
        cambiarPantalla("RecuperarCuenta.fxml");
    }

    // Método inteligente para cambiar pantallas detectando qué ventana está abierta
    private void cambiarPantalla(String fxml) {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource(fxml));
            Scene scene = new Scene(fxmlLoader.load(), 800, 600);
            Stage stage = null;

            // Buscamos la ventana actual (Stage) dependiendo de qué campo esté activo
            if (txtCorreoRecuperacion != null && txtCorreoRecuperacion.getScene() != null) {
                stage = (Stage) txtCorreoRecuperacion.getScene().getWindow();
            } else if (txtCodigoInput != null && txtCodigoInput.getScene() != null) {
                stage = (Stage) txtCodigoInput.getScene().getWindow();
            } else if (txtNuevaPass != null && txtNuevaPass.getScene() != null) {
                stage = (Stage) txtNuevaPass.getScene().getWindow();
            }

            if (stage != null) {
                stage.setScene(scene);
            }

        } catch (IOException e) {
            e.printStackTrace();
            mostrarAlerta("Error", "No se pudo cargar la pantalla: " + fxml);
        }
    }

    private void mostrarAlerta(String titulo, String contenido) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(contenido);
        alert.showAndWait();
    }
}