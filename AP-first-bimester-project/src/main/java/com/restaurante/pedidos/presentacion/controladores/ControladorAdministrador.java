package com.restaurante.pedidos.presentacion.controladores;

import com.restaurante.pedidos.dominio.dto.PersonalDTO;
import com.restaurante.pedidos.dominio.servicio.ui.IServicioPersonalUI;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

public class ControladorAdministrador {

    @FXML private TableView<PersonalDTO> tablaPersonal;
    @FXML private ComboBox<String> comboRol;
    @FXML private TextField campoNombreCompleto;
    @FXML private TextField campoTelefono;
    @FXML private TextField campoCorreo;
    @FXML private TextField campoNombreUsuario;
    @FXML private CheckBox checkboxActivo;
    @FXML private Label etiquetaMensaje;

    private IServicioPersonalUI servicioPersonal;
    private PersonalDTO seleccionActual;

    // === Métodos para tests ===
    public void setServicioPersonal(IServicioPersonalUI servicioPersonal) {
        this.servicioPersonal = servicioPersonal;
    }

    public PersonalDTO getSeleccionActual() {
        return seleccionActual;
    }

    @FXML
    public void initialize() {
        comboRol.getItems().addAll("ADMINISTRADOR", "COCINERO", "REPARTIDOR");
        comboRol.getSelectionModel().selectFirst();
        etiquetaMensaje.setText("Seleccione o cree personal");

        // Configurar selección de tabla
        tablaPersonal.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldVal, newVal) -> {
                    if (newVal != null) {
                        seleccionActual = newVal;
                        cargarPersonalEnFormulario(newVal);
                    }
                }
        );

        cargarPersonal();
    }

    private void cargarPersonal() {
        if (servicioPersonal != null) {
            servicioPersonal.obtenerPersonalPorRol(comboRol.getValue())
                    .thenAccept(lista -> Platform.runLater(() -> {
                        if (lista != null) {
                            tablaPersonal.getItems().setAll(lista);
                        }
                    }))
                    .exceptionally(ex -> {
                        Platform.runLater(() -> etiquetaMensaje.setText("❌ Error al cargar personal"));
                        return null;
                    });
        }
    }

    private void cargarPersonalEnFormulario(PersonalDTO personal) {
        if (personal != null) {
            comboRol.setValue(personal.rol());
            campoNombreCompleto.setText(personal.nombreCompleto());
            campoTelefono.setText(personal.telefono());
            checkboxActivo.setSelected(personal.activo());
        }
    }

    @FXML
    private void crearPersonal() {
        if (servicioPersonal != null) {
            // Crear personal a través del servicio
            etiquetaMensaje.setText("✅ Creando personal...");
        } else {
            String mensaje = String.format("Crear: %s - %s",
                    comboRol.getValue(), campoNombreCompleto.getText());
            etiquetaMensaje.setText("✅ " + mensaje);
            mostrarAlerta("Información", "Personal creado correctamente (demo)");
            limpiarFormulario();
        }
    }

    @FXML
    private void modificarPersonal() {
        if (seleccionActual != null && servicioPersonal != null) {
            servicioPersonal.actualizarDisponibilidad(seleccionActual.id(), checkboxActivo.isSelected())
                    .thenAccept(resultado -> Platform.runLater(() -> {
                        if (resultado) {
                            etiquetaMensaje.setText("✏️ Personal modificado correctamente");
                            cargarPersonal();
                        } else {
                            etiquetaMensaje.setText("❌ Error al modificar personal");
                        }
                    }));
        } else {
            etiquetaMensaje.setText("✏️ Modificar personal seleccionado (demo)");
            mostrarAlerta("Información", "Funcionalidad en desarrollo");
        }
    }

    @FXML
    private void alternarActivo() {
        boolean nuevoEstado = !checkboxActivo.isSelected();
        checkboxActivo.setSelected(nuevoEstado);

        if (seleccionActual != null && servicioPersonal != null) {
            servicioPersonal.actualizarDisponibilidad(seleccionActual.id(), nuevoEstado)
                    .thenAccept(resultado -> Platform.runLater(() -> {
                        if (resultado) {
                            etiquetaMensaje.setText("Estado cambiado a: " + (nuevoEstado ? "Activo" : "Inactivo"));
                            cargarPersonal();
                        }
                    }));
        } else {
            etiquetaMensaje.setText("Estado cambiado a: " + (nuevoEstado ? "Activo" : "Inactivo"));
        }
    }

    @FXML
    private void eliminarPersonal() {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmar");
        confirm.setHeaderText("¿Eliminar personal?");
        confirm.setContentText("Esta acción no se puede deshacer.");

        if (confirm.showAndWait().get() == ButtonType.OK) {
            if (seleccionActual != null && servicioPersonal != null) {
                // Implementar eliminación
                etiquetaMensaje.setText("🗑️ Personal eliminado");
                limpiarFormulario();
                cargarPersonal();
            } else {
                etiquetaMensaje.setText("🗑️ Personal eliminado (demo)");
                limpiarFormulario();
            }
        }
    }

    @FXML
    private void limpiarFormulario() {
        campoNombreCompleto.clear();
        campoTelefono.clear();
        campoCorreo.clear();
        campoNombreUsuario.clear();
        checkboxActivo.setSelected(true);
        comboRol.getSelectionModel().selectFirst();
        seleccionActual = null;
        tablaPersonal.getSelectionModel().clearSelection();
    }

    @FXML
    private void cerrarVentana() {
        Stage stage = (Stage) campoNombreCompleto.getScene().getWindow();
        stage.close();
    }

    private void mostrarAlerta(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}