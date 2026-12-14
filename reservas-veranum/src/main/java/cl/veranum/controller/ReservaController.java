package cl.veranum.controller;

import java.util.Locale;

import cl.veranum.dao.PersistenciaException;
import cl.veranum.dao.ReservaDao;
import cl.veranum.dao.ReservaDaoImpl;
import cl.veranum.model.Reserva;
import cl.veranum.model.ReservaEstandar;
import cl.veranum.model.ReservaSuite;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

public class ReservaController {

    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");

    private final ReservaDao dao = new ReservaDaoImpl();

    @FXML private ComboBox<String> cbTipo;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtRut;
    @FXML private TextField txtNombreCliente;
    @FXML private TextField txtNoches;
    @FXML private TextField txtTarifaBase;
    @FXML private ComboBox<String> cbEstado;
    @FXML private CheckBox chkIncluyeDesayuno;
    @FXML private CheckBox chkAccesoSpa;
    @FXML private TextField txtCantidadHuespedes;
    @FXML private Button btnRegistrar;
    @FXML private Button btnCancelar;

    @FXML private TableView<Reserva> tabla;
    @FXML private TableColumn<Reserva, Integer> colId;
    @FXML private TableColumn<Reserva, String> colTipo;
    @FXML private TableColumn<Reserva, String> colCodigo;
    @FXML private TableColumn<Reserva, Integer> colRut;
    @FXML private TableColumn<Reserva, String> colCliente;
    @FXML private TableColumn<Reserva, Integer> colNoches;
    @FXML private TableColumn<Reserva, String> colEstado;
    @FXML private TableColumn<Reserva, String> colTotal;

    @FXML private Label lblMensaje;

    private Reserva enEdicion;

    @FXML
    private void initialize() {
        cbTipo.setItems(FXCollections.observableArrayList("ESTANDAR", "SUITE"));
        cbEstado.setItems(FXCollections.observableArrayList("ACTIVO", "PENDIENTE", "CANCELADO"));
        cbTipo.valueProperty().addListener((obs, anterior, actual) -> actualizarCamposPorTipo());

        colId.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getId()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipoHabitacion()));
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigoReserva()));
        colRut.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getRutCliente()));
        colCliente.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombreCliente()));
        colNoches.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getNoches()));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado()));
        colTotal.setCellValueFactory(c ->
                new SimpleStringProperty(formatearMonto(c.getValue().calcularTotalEstadia())));
        tabla.setPlaceholder(new Label("No hay reservas para mostrar."));

        limpiarFormulario();
        cargarTabla();
    }

    @FXML
    private void onRegistrar() {
        Reserva reserva;
        try {
            reserva = crearDesdeFormulario();
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
            return;
        }

        try {
            if (enEdicion == null) {
                dao.insertar(reserva);
                cargarTabla();
                limpiarFormulario();
                mostrarExito(describir(reserva) + " registrada correctamente.");
            } else {
                reserva.setId(enEdicion.getId());
                dao.actualizar(reserva);
                cargarTabla();
                limpiarFormulario();
                mostrarExito(describir(reserva) + " actualizada correctamente.");
            }
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onEditar() {
        Reserva seleccionada = tabla.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Selecciona una reserva de la tabla para editar.");
            return;
        }
        enEdicion = seleccionada;
        cbTipo.setValue(seleccionada.getTipoHabitacion());
        cbTipo.setDisable(true);
        if (txtCodigo != null) {
            txtCodigo.setText(seleccionada.getCodigoReserva());
            txtCodigo.setDisable(true);
        }
        txtRut.setText(String.valueOf(seleccionada.getRutCliente()));
        txtNombreCliente.setText(seleccionada.getNombreCliente());
        txtNoches.setText(String.valueOf(seleccionada.getNoches()));
        txtTarifaBase.setText(String.valueOf(seleccionada.getTarifaBase()));
        cbEstado.setValue(seleccionada.getEstado());
        actualizarCamposPorTipo();
        if (seleccionada instanceof ReservaEstandar estandar) {
            chkIncluyeDesayuno.setSelected(estandar.isIncluyeDesayuno());
        } else if (seleccionada instanceof ReservaSuite suite) {
            chkAccesoSpa.setSelected(suite.isAccesoSpa());
            txtCantidadHuespedes.setText(String.valueOf(suite.getCantidadHuespedes()));
        }
        btnRegistrar.setText("Guardar cambios");
        btnCancelar.setDisable(false);
        txtRut.requestFocus();
        mostrarInfo("Editando " + describir(seleccionada) + ". Modifica los datos y presiona Guardar cambios.");
    }

    @FXML
    private void onCancelar() {
        limpiarFormulario();
        mostrarInfo("Edición cancelada.");
    }

    @FXML
    private void onEliminar() {
        Reserva seleccionada = tabla.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Selecciona una reserva de la tabla para eliminar.");
            return;
        }
        try {
            dao.eliminar(seleccionada.getId());
            if (enEdicion != null && enEdicion.getId() == seleccionada.getId()) {
                limpiarFormulario();
            }
            cargarTabla();
            mostrarExito(describir(seleccionada) + " eliminada correctamente.");
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    private void cargarTabla() {
        try {
            tabla.setItems(FXCollections.observableArrayList(dao.listarTodos()));
        } catch (PersistenciaException e) {
            tabla.getItems().clear();
            mostrarError("Error al leer la información: " + e.getMessage());
        }
    }

    private Reserva crearDesdeFormulario() {
        String tipo = cbTipo.getValue();
        if (tipo == null || tipo.isBlank()) {
            throw new IllegalArgumentException("Selecciona el tipo de habitación.");
        }
        String codigo = generarCodigoReserva(tipo);
        String nombreCliente = txtNombreCliente.getText() == null ? "" : txtNombreCliente.getText().trim();
        if (nombreCliente.isEmpty()) {
            throw new IllegalArgumentException("Cliente: no puede estar vacío.");
        }
        String estado = cbEstado.getValue();
        if (estado == null || estado.isBlank()) {
            throw new IllegalArgumentException("Selecciona el estado de la reserva.");
        }
        int rut = leerEntero(txtRut.getText(), "RUT: debe ser un número entero.");
        int noches = leerEntero(txtNoches.getText(), "Noches: debe ser un número entero.");
        int tarifaBase = leerEntero(txtTarifaBase.getText(), "Tarifa base: debe ser un número entero.");

        if ("SUITE".equalsIgnoreCase(tipo)) {
            boolean accesoSpa = chkAccesoSpa.isSelected();
            int huespedes = leerEntero(txtCantidadHuespedes.getText(), "Huéspedes: debe ser un número entero.");
            return new ReservaSuite(0, codigo, rut, nombreCliente, noches, tarifaBase, estado, accesoSpa, huespedes);
        }
        return new ReservaEstandar(0, codigo, rut, nombreCliente, noches, tarifaBase, estado, chkIncluyeDesayuno.isSelected());
    }

    private String generarCodigoReserva(String tipo) {
        if (enEdicion != null) {
            return enEdicion.getCodigoReserva();
        }
        String prefijo = "SUITE".equalsIgnoreCase(tipo) ? "VER-S-" : "VER-E-";
        long correlativo = (System.currentTimeMillis() % 900000) + 100000;
        return prefijo + correlativo;
    }

    private int leerEntero(String texto, String mensajeError) {
        if (texto == null || texto.isBlank()) {
            throw new IllegalArgumentException(mensajeError);
        }
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private void actualizarCamposPorTipo() {
        boolean esEstandar = "ESTANDAR".equalsIgnoreCase(cbTipo.getValue());
        boolean esSuite = "SUITE".equalsIgnoreCase(cbTipo.getValue());
        chkIncluyeDesayuno.setDisable(!esEstandar);
        if (!esEstandar) {
            chkIncluyeDesayuno.setSelected(false);
        }
        chkAccesoSpa.setDisable(!esSuite);
        txtCantidadHuespedes.setDisable(!esSuite);
        if (!esSuite) {
            chkAccesoSpa.setSelected(false);
            txtCantidadHuespedes.clear();
        }
    }

    private void limpiarFormulario() {
        enEdicion = null;
        cbTipo.setDisable(false);
        cbTipo.setValue(null);
        if (txtCodigo != null) {
            txtCodigo.clear();
            txtCodigo.setDisable(true);
            txtCodigo.setPromptText("Automático");
        }
        txtRut.clear();
        txtNombreCliente.clear();
        txtNoches.clear();
        txtTarifaBase.clear();
        cbEstado.setValue(null);
        chkIncluyeDesayuno.setSelected(false);
        chkAccesoSpa.setSelected(false);
        txtCantidadHuespedes.clear();
        btnRegistrar.setText("Registrar");
        btnCancelar.setDisable(true);
        actualizarCamposPorTipo();
        tabla.getSelectionModel().clearSelection();
    }

    private String describir(Reserva reserva) {
        return reserva.getCodigoReserva() + " (" + reserva.getTipoHabitacion() + ")";
    }

    private String formatearMonto(double monto) {
        return String.format(LOCALE_CL, "$%,.0f", monto);
    }

    private void mostrarExito(String mensaje) {
        mostrarMensaje(mensaje, "#eef5ec", "#a9cfa1", "#1e4620");
    }

    private void mostrarInfo(String mensaje) {
        mostrarMensaje(mensaje, "#eef3f8", "#a8c1d9", "#1f3a56");
    }

    private void mostrarError(String mensaje) {
        mostrarMensaje(mensaje, "#fbeeee", "#e0a3a3", "#8a1f1f");
    }

    private void mostrarMensaje(String mensaje, String fondo, String borde, String texto) {
        lblMensaje.setStyle("-fx-padding: 8 10 8 10; -fx-background-color: " + fondo
                + "; -fx-border-color: " + borde + "; -fx-text-fill: " + texto + ";");
        lblMensaje.setText(mensaje);
    }
}