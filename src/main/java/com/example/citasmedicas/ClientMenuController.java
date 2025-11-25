package com.example.citasmedicas;

import javafx.animation.PauseTransition;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.util.Duration;

import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;

public class ClientMenuController implements Initializable {

    @FXML private BorderPane mainBorderPane;
    @FXML private GridPane calendarGrid;
    @FXML private Label lblBienvenida;
    @FXML private HBox boxMensajeExito;

    private String usuarioActual;
    private Node vistaCalendario; // Para guardar la vista del calendario
    private CitasService citasService = new CitasService();

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        // Ocultar mensaje de éxito al inicio
        if (boxMensajeExito != null) {
            boxMensajeExito.setVisible(false);
        }
        // Guardar la vista del centro actual (que es el calendario al inicio)
        vistaCalendario = mainBorderPane.getCenter();
    }

    public void setNombreUsuario(String nombre) {
        this.usuarioActual = nombre;
        lblBienvenida.setText("¡Bienvenido, " + nombre + "!");

        // Cargar el calendario con los datos de la BD de este usuario
        cargarCalendarioDiciembre2025();
    }

    // --- NAVEGACIÓN ---

    @FXML
    protected void onMenuClick() {
        // Restaurar la vista del calendario
        if (vistaCalendario != null) {
            mainBorderPane.setCenter(vistaCalendario);
            // Recargar los datos por si hubo cambios
            cargarCalendarioDiciembre2025();
        }
    }

    @FXML
    protected void onAgendarClick() {
        abrirModal("AgendarCita.fxml");
    }

    @FXML
    protected void onMisCitasClick() {
        cambiarCentro("MisCitas.fxml");
    }

    @FXML
    protected void onPerfilClick() {
        cambiarCentro("Perfil.fxml");
    }

    // --- LÓGICA DE PANTALLAS ---

    private void cambiarCentro(String fxml) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxml));
            Parent view = loader.load();

            // Inyectar datos al controlador destino
            Object controller = loader.getController();
            if (controller instanceof MisCitasController) {
                ((MisCitasController) controller).initData(usuarioActual);
            } else if (controller instanceof PerfilController) {
                ((PerfilController) controller).initData(usuarioActual);
            }

            mainBorderPane.setCenter(view);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void abrirModal(String fxml) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxml));
            Parent root = loader.load();

            AgendarCitaController controller = loader.getController();
            controller.initData(usuarioActual, this);

            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initStyle(StageStyle.TRANSPARENT);
            stage.setScene(new Scene(root));
            stage.showAndWait();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // --- RESPUESTA DE ÉXITO ---
    public void procesarCitaExitosa(int dia) {
        // Mostrar barra azul
        if (boxMensajeExito != null) {
            boxMensajeExito.setVisible(true);
            PauseTransition pause = new PauseTransition(Duration.seconds(3));
            pause.setOnFinished(e -> boxMensajeExito.setVisible(false));
            pause.play();
        }
        // Recargar el calendario desde la BD para que se pinte el rojo
        cargarCalendarioDiciembre2025();
    }

    // --- CALENDARIO INTELIGENTE ---
    private void cargarCalendarioDiciembre2025() {
        // 1. Limpiar celdas viejas (pero dejar cabeceras si están en la fila 0)
        calendarGrid.getChildren().removeIf(node -> node instanceof StackPane);

        // 2. Obtener de la BD los días que este usuario tiene ocupados en Diciembre (12) de 2025
        List<Integer> diasOcupados = new ArrayList<>();
        if (usuarioActual != null) {
            diasOcupados = citasService.obtenerDiasOcupados(usuarioActual, 12, 2025);
        }

        // Configuración Diciembre 2025
        int dia = 1;
        int columnaInicio = 0; // Lunes es 0

        for (int fila = 1; fila < 7; fila++) {
            for (int col = 0; col < 7; col++) {

                // Espacios antes del día 1
                if (fila == 1 && col < columnaInicio) {
                    continue;
                }

                // Fin de mes
                if (dia > 31) {
                    break;
                }

                // Crear celda
                StackPane celda = new StackPane();
                Label lblDia = new Label(String.valueOf(dia));

                // --- LÓGICA DE COLOR ---
                if (diasOcupados.contains(dia)) {
                    // SI TIENE CITA -> ROJO
                    celda.setStyle("-fx-background-color: #e57373; -fx-border-color: #eeeeee;");
                    lblDia.setStyle("-fx-text-fill: white; -fx-font-weight: bold;");
                } else {
                    // SI ESTÁ LIBRE -> VERDE (Todos los demás)
                    celda.getStyleClass().add("dia-disponible");
                }

                celda.getChildren().add(lblDia);
                calendarGrid.add(celda, col, fila);

                dia++;
            }
        }
    }

    // ... (Resto de tu código) ...

    // --- CERRAR SESIÓN ---
    @FXML
    protected void cerrarSesion() {
        try {
            // Cargar la vista del Login
            FXMLLoader loader = new FXMLLoader(getClass().getResource("Login.fxml"));
            Scene scene = new Scene(loader.load(), 800, 600);

            // Obtener el escenario actual y cambiar la escena
            Stage stage = (Stage) lblBienvenida.getScene().getWindow();
            stage.setScene(scene);
            stage.centerOnScreen();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
