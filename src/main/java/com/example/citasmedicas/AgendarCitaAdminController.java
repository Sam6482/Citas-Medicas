package com.example.citasmedicas;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import java.time.LocalDate;

public class AgendarCitaAdminController {

    @FXML private ComboBox<String> comboPaciente; // Nuevo campo
    @FXML private ComboBox<String> comboServicio;
    @FXML private DatePicker dateFecha;
    @FXML private TextField txtHora;
    @FXML private Label lblError;

    private CitasService citasService = new CitasService();

    private AdminMenuController adminMenuController;
    private Cita citaEnEdicion = null;
    private boolean esEdicion = false;

    // Inicialización (Cargar pacientes)
    public void initData(AdminMenuController controller) {
        this.adminMenuController = controller;
        this.esEdicion = false;
        cargarPacientes();
    }

    public void iniciarEdicion(Cita cita, AdminMenuController controller) {
        this.adminMenuController = controller;
        this.citaEnEdicion = cita;
        this.esEdicion = true;
        cargarPacientes();

        // Pre-llenar datos
        comboPaciente.setValue(cita.getPaciente());
        comboServicio.setValue(cita.getServicio());
        dateFecha.setValue(cita.getFecha());
        txtHora.setText(cita.getHora());
        // En modo edición, bloqueamos el paciente para no cambiarlo por error (opcional)
        comboPaciente.setDisable(true);
    }

    private void cargarPacientes() {
        comboPaciente.getItems().clear();
        comboPaciente.getItems().addAll(citasService.obtenerTodosLosPacientes());
    }

    @FXML
    protected void guardarCita() {
        String paciente = comboPaciente.getValue();
        String servicio = comboServicio.getValue();
        LocalDate fecha = dateFecha.getValue();
        String hora = txtHora.getText();

        if (paciente == null || servicio == null || fecha == null || hora.isEmpty()) {
            lblError.setText("Completa todos los campos.");
            lblError.setVisible(true);
            return;
        }

        // Validación (Permitir duplicados si es edición y no se cambió la hora)
        boolean validar = !esEdicion || (!fecha.equals(citaEnEdicion.getFecha()) || !hora.equals(citaEnEdicion.getHora()));

        if (validar && citasService.existeCita(servicio, fecha, hora)) {
            lblError.setText("Horario ocupado.");
            lblError.setVisible(true);
            return;
        }

        boolean exito;
        if (esEdicion) {
            exito = citasService.actualizarCita(citaEnEdicion.getId(), servicio, fecha, hora);
        } else {
            exito = citasService.agendarCita(paciente, servicio, fecha, hora);
        }

        if (exito) {
            adminMenuController.recargarTabla();
            cerrarVentana();
        } else {
            lblError.setText("Error al guardar en la base de datos.");
            lblError.setVisible(true);
        }
    }

    @FXML
    protected void cerrarVentana() {
        ((Stage) txtHora.getScene().getWindow()).close();
    }
}