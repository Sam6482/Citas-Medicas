package com.example.citasmedicas;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import java.io.IOException;
import java.net.URL;
import java.time.LocalDate;
import java.util.Optional;
import java.util.ResourceBundle;

public class MisCitasController implements Initializable {

    @FXML private TableView<Cita> tablaCitas;
    @FXML private TableColumn<Cita, LocalDate> colFecha;
    @FXML private TableColumn<Cita, String> colHora;
    @FXML private TableColumn<Cita, String> colServicio;
    @FXML private TableColumn<Cita, Void> colEstado; // Void porque pondremos un Label personalizado
    @FXML private TableColumn<Cita, Void> colAcciones; // Void porque pondremos botones

    @FXML private TextField txtBuscar;

    private CitasService citasService = new CitasService();
    private String usuarioActual;
    private ObservableList<Cita> listaCitas = FXCollections.observableArrayList();

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        configurarColumnas();
    }

    public void initData(String usuario) {
        this.usuarioActual = usuario;
        cargarCitas();
    }

    private void cargarCitas() {
        listaCitas.clear();
        listaCitas.addAll(citasService.obtenerCitasUsuario(usuarioActual));
        tablaCitas.setItems(listaCitas);
    }

    private void configurarColumnas() {
        colFecha.setCellValueFactory(new PropertyValueFactory<>("fecha"));
        colHora.setCellValueFactory(new PropertyValueFactory<>("hora"));
        colServicio.setCellValueFactory(new PropertyValueFactory<>("servicio"));

        // COLUMNA ESTADO (Personalizada verde)
        colEstado.setCellFactory(param -> new TableCell<>() {
            private final Label lblEstado = new Label("Confirmada");
            private final HBox pane = new HBox(lblEstado);

            {
                lblEstado.getStyleClass().add("estado-confirmada");
                pane.setAlignment(Pos.CENTER_LEFT);
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    setGraphic(pane);
                }
            }
        });

        // COLUMNA ACCIONES (Botones Editar / Cancelar)
        colAcciones.setCellFactory(param -> new TableCell<>() {
            private final Button btnEditar = new Button("Editar");
            private final Button btnCancelar = new Button("Cancelar");
            private final HBox pane = new HBox(10, btnEditar, btnCancelar);

            {
                btnEditar.getStyleClass().add("btn-editar-tabla");
                btnCancelar.getStyleClass().add("btn-eliminar-tabla");
                pane.setAlignment(Pos.CENTER);

                // ACCIÓN EDITAR
                btnEditar.setOnAction(event -> {
                    Cita cita = getTableView().getItems().get(getIndex());
                    abrirEditarCita(cita);
                });

                // ACCIÓN CANCELAR
                btnCancelar.setOnAction(event -> {
                    Cita cita = getTableView().getItems().get(getIndex());
                    confirmarEliminacion(cita);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    setGraphic(pane);
                }
            }
        });
    }

    // --- LÓGICA ELIMINAR ---
    private void confirmarEliminacion(Cita cita) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Cancelar Cita");
        alert.setHeaderText(null);
        alert.setContentText("¿Seguro que quieres cancelar la cita de " + cita.getServicio() + "?");

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            if (citasService.eliminarCita(cita.getId())) {
                cargarCitas(); // Recargar tabla
            } else {
                mostrarAlerta("Error", "No se pudo cancelar la cita.");
            }
        }
    }

    // --- LÓGICA EDITAR ---
    private void abrirEditarCita(Cita cita) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("AgendarCita.fxml"));
            Parent root = loader.load();

            // Reutilizamos el controlador de AgendarCita, pero necesitamos adaptarlo para editar
            AgendarCitaController controller = loader.getController();

            // PASO CLAVE: Aquí necesitaríamos actualizar AgendarCitaController para que acepte una cita existente
            // Por simplicidad, podrías crear un método 'cargarDatosEdicion' en AgendarCitaController
            controller.iniciarEdicion(usuarioActual, cita, this);

            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initStyle(StageStyle.TRANSPARENT);
            stage.setScene(new Scene(root));
            stage.showAndWait();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Método público para recargar desde fuera si es necesario
    public void recargarTabla() {
        cargarCitas();
    }

    private void mostrarAlerta(String titulo, String contenido) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(contenido);
        alert.showAndWait();
    }
}