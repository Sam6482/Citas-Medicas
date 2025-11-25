package com.example.citasmedicas;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import java.time.LocalDate;

public class AgendarCitaController {

    @FXML private ComboBox<String> comboServicio;
    @FXML private DatePicker dateFecha;
    @FXML private TextField txtHora;
    @FXML private Label lblError;
    @FXML private Button btnAccion; // Necesitas ponerle fx:id="btnAccion" al botón en el FXML

    private CitasService citasService = new CitasService();
    private String usuarioActual;
    private ClientMenuController menuPrincipal;

    // Variables para edición
    private MisCitasController misCitasController;
    private Cita citaEnEdicion = null;
    private boolean esEdicion = false;

    // Inicialización normal (Agendar)
    public void initData(String usuario, ClientMenuController menuController) {
        this.usuarioActual = usuario;
        this.menuPrincipal = menuController;
        this.esEdicion = false;
    }

    // Inicialización para EDICIÓN (Nuevo método)
    public void iniciarEdicion(String usuario, Cita cita, MisCitasController controller) {
        this.usuarioActual = usuario;
        this.citaEnEdicion = cita;
        this.misCitasController = controller;
        this.esEdicion = true;

        // Pre-llenar campos
        comboServicio.setValue(cita.getServicio());
        dateFecha.setValue(cita.getFecha());
        txtHora.setText(cita.getHora());

        // Cambiar texto del botón (Si le pusiste fx:id al botón en el FXML)
        // btnAccion.setText("Actualizar");
    }

    @FXML
    protected void guardarCita() {
        String servicio = comboServicio.getValue();
        LocalDate fecha = dateFecha.getValue();
        String hora = txtHora.getText();

        if (servicio == null || fecha == null || hora.isEmpty()) {
            lblError.setText("Completa todos los campos.");
            lblError.setVisible(true);
            return;
        }

        // Si NO es edición, validamos duplicados (si es edición, permitimos guardar si es la misma hora)
        if (!esEdicion && citasService.existeCita(servicio, fecha, hora)) {
            lblError.setText("Horario ocupado.");
            lblError.setVisible(true);
            return;
        }

        boolean exito;
        if (esEdicion) {
            // ACTUALIZAR
            exito = citasService.actualizarCita(citaEnEdicion.getId(), servicio, fecha, hora);
        } else {
            // INSERTAR
            exito = citasService.agendarCita(usuarioActual, servicio, fecha, hora);
        }

        if (exito) {
            if (esEdicion && misCitasController != null) {
                misCitasController.recargarTabla(); // Actualizar tabla
            } else if (menuPrincipal != null) {
                menuPrincipal.procesarCitaExitosa(fecha.getDayOfMonth()); // Actualizar calendario
            }
            cerrarVentana();
        } else {
            lblError.setText("Error al guardar.");
            lblError.setVisible(true);
        }
    }

    @FXML
    protected void cerrarVentana() {
        Stage stage = (Stage) txtHora.getScene().getWindow();
        stage.close();
    }
}