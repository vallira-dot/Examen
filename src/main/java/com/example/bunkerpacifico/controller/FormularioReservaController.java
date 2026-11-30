package com.example.bunkerpacifico.controller;

import com.example.bunkerpacifico.model.Cliente;
import com.example.bunkerpacifico.model.ReservaEstudio;
import com.example.bunkerpacifico.model.SalaEnsayo;
import com.example.bunkerpacifico.model.SesionGrabacion;
import com.example.bunkerpacifico.repository.ClienteDao;
import com.example.bunkerpacifico.repository.ClienteRepository;
import com.example.bunkerpacifico.repository.ReservaEstudioDao;
import com.example.bunkerpacifico.repository.ReservaEstudioRepository;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

public class FormularioReservaController {

    @FXML
    private Button btnCancelarRe;

    @FXML
    private Button btnGuardarRe;

    @FXML
    private Button btnNuevoCliente;

    @FXML
    private CheckBox chkBackline;

    @FXML
    private CheckBox chkIngeniero;

    @FXML
    private ComboBox<Cliente> cmbCliente;

    @FXML
    private ComboBox<String> cmbTamano;

    @FXML
    private ComboBox<String> cmbTipo;

    @FXML
    private Label lblCostoEstimado;

    @FXML
    private Label lblEstado;

    @FXML
    private Label lblMensaje;

    @FXML
    private Label lblTituloForm;

    @FXML
    private TextField txtCodigo;

    @FXML
    private TextField txtDuracion;

    @FXML
    private TextField txtFecha;

    @FXML
    private TextField txtMusicos;

    @FXML
    private TextField txtPistas;

    private final ClienteDao clienteDao;
    private final ReservaEstudioDao reservaEstudioDao;

    public FormularioReservaController() {
        this.clienteDao = new ClienteRepository();
        this.reservaEstudioDao = new ReservaEstudioRepository();
    }

    @FXML
    public void initialize() {
        cmbTipo.setItems(FXCollections.observableArrayList("SALA_ENSAYO", "SESION_GRABACION"));
        cmbTamano.setItems(FXCollections.observableArrayList("Pequena", "Mediana", "Grande"));

        if (lblEstado.getText() == null || lblEstado.getText().trim().isEmpty()) {
            lblEstado.setText("Activa");
        }

        cmbTipo.setOnAction(event -> actualizarVisibilidadPorTipo());
        btnGuardarRe.setOnAction(event -> guardarReserva());
        btnCancelarRe.setOnAction(event -> cerrarVentana());
        btnNuevoCliente.setOnAction(event -> abrirNuevoCliente());

        cargarClientes();
        actualizarVisibilidadPorTipo();
    }

    private void cargarClientes() {
        try {
            List<Cliente> clientes = clienteDao.listarTodos();
            cmbCliente.setItems(FXCollections.observableArrayList(clientes));
        } catch (SQLException e) {
            mostrarError("Error al cargar clientes: " + e.getMessage());
        }
    }

    private void actualizarVisibilidadPorTipo() {
        String tipo = cmbTipo.getValue();
        boolean esSala = "SALA_ENSAYO".equals(tipo);
        boolean esSesion = "SESION_GRABACION".equals(tipo);

        cmbTamano.setDisable(!esSala);
        chkBackline.setDisable(!esSala);

        txtPistas.setDisable(!esSesion);
        chkIngeniero.setDisable(!esSesion);
    }

    private void guardarReserva() {
        try {
            String codigo = txtCodigo.getText().trim().toUpperCase();
            String tipo = cmbTipo.getValue();
            Cliente clienteSeleccionado = cmbCliente.getValue();

            if (codigo.isEmpty()) {
                mostrarError("Debes ingresar el código de reserva.");
                return;
            }
            if (clienteSeleccionado == null) {
                mostrarError("Debes seleccionar un cliente.");
                return;
            }
            if (tipo == null || tipo.trim().isEmpty()) {
                mostrarError("Debes seleccionar el tipo de reserva.");
                return;
            }

            LocalDate fecha = LocalDate.parse(txtFecha.getText().trim());
            int duracionHoras = Integer.parseInt(txtDuracion.getText().trim());
            int cantidadMusicos = Integer.parseInt(txtMusicos.getText().trim());
            String estado = (lblEstado.getText() != null && !lblEstado.getText().trim().isEmpty())
                    ? lblEstado.getText().trim()
                    : "Activa";

            ReservaEstudio reserva;

            if ("SALA_ENSAYO".equals(tipo)) {
                String tamanoSala = cmbTamano.getValue();
                if (tamanoSala == null || tamanoSala.trim().isEmpty()) {
                    mostrarError("Debes seleccionar el tamaño de sala.");
                    return;
                }
                boolean backline = chkBackline.isSelected();
                reserva = new SalaEnsayo(
                        codigo,
                        fecha,
                        duracionHoras,
                        cantidadMusicos,
                        estado,
                        clienteSeleccionado,
                        tamanoSala,
                        backline
                );
            } else {
                int cantidadPistas = Integer.parseInt(txtPistas.getText().trim());
                boolean conIngeniero = chkIngeniero.isSelected();
                reserva = new SesionGrabacion(
                        codigo,
                        fecha,
                        duracionHoras,
                        cantidadMusicos,
                        estado,
                        clienteSeleccionado,
                        cantidadPistas,
                        conIngeniero
                );
            }

            reservaEstudioDao.insertar(reserva);

            if (lblCostoEstimado != null) {
                lblCostoEstimado.setText("$" + reserva.calcularCostoTotal());
            }
            mostrarExito("Reserva guardada correctamente.");
            cerrarVentana();

        } catch (DateTimeParseException e) {
            mostrarError("Formato de fecha inválido. Usa AAAA-MM-DD (ej. 2026-12-01).");
        } catch (NumberFormatException e) {
            mostrarError("Duración, músicos o pistas deben ser números enteros válidos.");
        } catch (SQLException e) {
            mostrarError("Error de base de datos al guardar la reserva: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
        }
    }

    private void abrirNuevoCliente() {
        mostrarError("Conecta aquí la apertura de tu FXML de clientes y luego llama a cargarClientes().");
    }

    private void cerrarVentana() {
        Stage stage = (Stage) btnCancelarRe.getScene().getWindow();
        if (stage != null) {
            stage.close();
        }
    }

    private void mostrarError(String mensaje) {
        lblMensaje.setStyle("-fx-text-fill: #c62828;");
        lblMensaje.setText(mensaje);
    }

    private void mostrarExito(String mensaje) {
        lblMensaje.setStyle("-fx-text-fill: #2e7d32;");
        lblMensaje.setText(mensaje);
    }
}
