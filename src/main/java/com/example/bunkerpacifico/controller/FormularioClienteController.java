package com.example.bunkerpacifico.controller;

import com.example.bunkerpacifico.model.Cliente;
import com.example.bunkerpacifico.repository.ClienteDao;
import com.example.bunkerpacifico.repository.ClienteRepository;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

import java.sql.SQLException;

public class FormularioClienteController {

    @FXML private Button btnCancelarCli;
    @FXML private HBox btnGuardar;
    @FXML private Button btnGuardarCli;
    @FXML private Label lblMensaje;
    @FXML private Label lblTituloCliente;
    @FXML private TextField txtNombre;
    @FXML private TextField txtRut;
    @FXML private TextField txtTelefono;

    private final ClienteDao clienteDao = new ClienteRepository();
    private Cliente clienteGuardado;
    private boolean modoEdicion;

    @FXML
    public void initialize() {
        btnGuardarCli.setOnAction(event -> guardarCliente());
        btnCancelarCli.setOnAction(event -> cerrarVentana());
    }

    public void cargarClienteParaEdicion(Cliente cliente) {
        if (cliente == null) return;
        this.modoEdicion = true;
        if (lblTituloCliente != null) lblTituloCliente.setText("Editar Cliente");
        txtRut.setText(cliente.getRut());
        txtRut.setDisable(true);
        txtNombre.setText(cliente.getNombreCompleto());
        txtTelefono.setText(cliente.getTelefono());
    }

    public Cliente getClienteGuardado() {
        return clienteGuardado;
    }

    private void guardarCliente() {
        String rut = textoLimpio(txtRut).toUpperCase();
        String nombre = textoLimpio(txtNombre);
        String telefono = textoLimpio(txtTelefono);

        if (rut.isEmpty() || nombre.isEmpty() || telefono.isEmpty()) {
            mostrarError("Debes completar RUT, nombre completo y teléfono.");
            return;
        }

        try {
            Cliente cliente = new Cliente(rut, nombre, telefono);
            if (modoEdicion) {
                if (!clienteDao.actualizar(cliente)) {
                    mostrarError("No se encontró el cliente para actualizar.");
                    return;
                }
            } else {
                if (clienteDao.buscarPorRut(rut) != null) {
                    mostrarError("Ya existe un cliente registrado con el RUT " + rut + ".");
                    return;
                }
                clienteDao.insertar(cliente);
            }

            this.clienteGuardado = cliente;
            cerrarVentana();
        } catch (SQLException e) {
            mostrarError("Error de base de datos al guardar cliente: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
        }
    }

    private String textoLimpio(TextField campo) {
        return campo == null || campo.getText() == null ? "" : campo.getText().trim();
    }

    private void cerrarVentana() {
        var control = btnCancelarCli != null ? btnCancelarCli : btnGuardarCli;
        if (control != null && control.getScene() != null && control.getScene().getWindow() instanceof Stage stage) {
            stage.close();
        }
    }

    private void mostrarError(String mensaje) {
        lblMensaje.setStyle("-fx-text-fill: #c62828;");
        lblMensaje.setText(mensaje);
    }
}