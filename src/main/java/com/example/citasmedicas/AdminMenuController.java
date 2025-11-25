package com.example.citasmedicas;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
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

public class AdminMenuController implements Initializable {

    @FXML private TableView<Cita> tablaCitas;
    @FXML private TableColumn<Cita, LocalDate> colFecha;
    @FXML private TableColumn<Cita, String> colHora;
    @FXML private TableColumn<Cita, String> colServicio;
    @FXML private TableColumn<Cita, String> colPaciente;
    @FXML private TableColumn<Cita, String> colMotivo; // Lo usaremos igual que servicio
    @FXML private TableColumn<Cita, Void> colEstado;
    @FXML private TableColumn<Cita, Void> colAcciones;
    @FXML private TextField txtBuscar;
    @FXML private Label lblBienvenida;

    private CitasService citasService = new CitasService();
    private ObservableList<Cita> listaCitas = FXCollections.observableArrayList();
    private FilteredList<Cita> listaFiltrada;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        configurarColumnas();
        recargarTabla();

        // Configurar el filtro de búsqueda
        listaFiltrada = new FilteredList<>(listaCitas, b -> true);
        txtBuscar.textProperty().addListener((observable, oldValue, newValue) -> {
            listaFiltrada.setPredicate(cita -> {
                if (newValue == null || newValue.isEmpty()) return true;
                String lowerCaseFilter = newValue.toLowerCase();

                // Busca por nombre de paciente
                if (cita.getPaciente().toLowerCase().contains(lowerCaseFilter)) return true;
                return false;
            });
        });
        tablaCitas.setItems(listaFiltrada);
    }

    public void setNombreAdmin(String nombre) {
        lblBienvenida.setText("¡Bienvenido, " + nombre + "!");
    }

    public void recargarTabla() {
        listaCitas.clear();
        listaCitas.addAll(citasService.obtenerTodasLasCitasAdmin());
    }

    private void configurarColumnas() {
        colFecha.setCellValueFactory(new PropertyValueFactory<>("fecha"));
        colHora.setCellValueFactory(new PropertyValueFactory<>("hora"));
        colServicio.setCellValueFactory(new PropertyValueFactory<>("servicio"));
        colMotivo.setCellValueFactory(new PropertyValueFactory<>("servicio")); // Repetimos servicio como motivo
        colPaciente.setCellValueFactory(new PropertyValueFactory<>("paciente"));

        // Estado
        colEstado.setCellFactory(param -> new TableCell<>() {
            private final Label lbl = new Label("Confirmada");
            private final HBox pane = new HBox(lbl);
            { lbl.getStyleClass().add("estado-confirmada"); pane.setAlignment(Pos.CENTER); }
            @Override protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : pane);
            }
        });

        // Botones
        colAcciones.setCellFactory(param -> new TableCell<>() {
            private final Button btnEd = new Button("Editar");
            private final Button btnEl = new Button("Eliminar");
            private final HBox pane = new HBox(10, btnEd, btnEl);
            {
                btnEd.getStyleClass().add("btn-editar-tabla");
                btnEl.getStyleClass().add("btn-eliminar-tabla");
                pane.setAlignment(Pos.CENTER);

                btnEd.setOnAction(e -> abrirEditar(getTableView().getItems().get(getIndex())));
                btnEl.setOnAction(e -> confirmarEliminar(getTableView().getItems().get(getIndex())));
            }
            @Override protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : pane);
            }
        });
    }

    @FXML
    protected void onNuevaCitaClick() {
        abrirModal(null); // null significa nueva cita
    }

    private void abrirEditar(Cita cita) {
        abrirModal(cita); // pasamos la cita a editar
    }

    private void abrirModal(Cita citaEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("AgendarCitaAdmin.fxml"));
            Parent root = loader.load();
            AgendarCitaAdminController controller = loader.getController();

            if (citaEditar != null) {
                controller.iniciarEdicion(citaEditar, this);
            } else {
                controller.initData(this);
            }

            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initStyle(StageStyle.TRANSPARENT);
            stage.setScene(new Scene(root));
            stage.showAndWait();
        } catch (IOException e) { e.printStackTrace(); }
    }

    private void confirmarEliminar(Cita cita) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Eliminar Cita");
        alert.setHeaderText(null);
        alert.setContentText("¿Eliminar la cita de " + cita.getPaciente() + "?");
        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            if (citasService.eliminarCita(cita.getId())) recargarTabla();
        }
    }

    @FXML
    protected void cerrarSesion() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("Login.fxml"));
            Scene scene = new Scene(loader.load(), 800, 600);
            ((Stage) txtBuscar.getScene().getWindow()).setScene(scene);
        } catch(IOException e) { e.printStackTrace(); }
    }
}