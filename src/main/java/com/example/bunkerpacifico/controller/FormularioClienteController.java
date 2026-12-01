package com.example.bunkerpacifico.controller;

import com.example.bunkerpacifico.model.Cliente;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

public class FormularioClienteController {

    @FXML
    private Label lblTituloCliente;

    @FXML
    private Label lblMensaje;

    @FXML
    private TextField txtRut;

    @FXML
    private TextField txtNombre;

    @FXML
    private TextField txtTelefono;

    @FXML
    private HBox btnGuardar;

    @FXML
    private Button btnGuardarCli; // En el FXML tiene texto "Cancelar"

    @FXML
    private Button btnCancelarCli; // En el FXML tiene texto "Guardar"

    private Cliente cliente;
    private boolean guardado = false;

    @FXML
    public void initialize() {
        if (lblMensaje != null) {
            lblMensaje.setText("");
        }

        // En el FXML el botón "Guardar" tiene fx:id="btnCancelarCli"
        if (btnCancelarCli != null) {
            btnCancelarCli.setOnAction(e -> guardar());
        }

        // En el FXML el botón "Cancelar" tiene fx:id="btnGuardarCli"
        if (btnGuardarCli != null) {
            btnGuardarCli.setOnAction(e -> cancelar());
        }
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
        if (cliente != null) {
            if (lblTituloCliente != null) {
                lblTituloCliente.setText("Editar cliente");
            }
            if (txtRut != null) {
                txtRut.setText(cliente.getRut());
                txtRut.setDisable(true);
            }
            if (txtNombre != null) {
                txtNombre.setText(cliente.getNombreCompleto());
            }
            if (txtTelefono != null) {
                txtTelefono.setText(cliente.getTelefono());
            }
        } else if (lblTituloCliente != null) {
            lblTituloCliente.setText("Nuevo cliente");
        }
    }

    public Cliente getCliente() {
        return cliente;
    }

    public boolean isGuardado() {
        return guardado;
    }

    private void guardar() {
        String rut = txtRut != null && txtRut.getText() != null ? txtRut.getText().trim() : "";
        String nombre = txtNombre != null && txtNombre.getText() != null ? txtNombre.getText().trim() : "";
        String telefono = txtTelefono != null && txtTelefono.getText() != null ? txtTelefono.getText().trim() : "";

        try {
            if (this.cliente == null) {
                this.cliente = new Cliente(rut, nombre, telefono);
            } else {
                this.cliente.setRut(rut);
                this.cliente.setNombreCompleto(nombre);
                this.cliente.setTelefono(telefono);
            }

            if (lblMensaje != null) {
                lblMensaje.setText("");
            }
            this.guardado = true;
            cerrarVentana();
        } catch (IllegalArgumentException ex) {
            mostrarMensaje(ex.getMessage());
        }
    }

    private void cancelar() {
        this.guardado = false;
        cerrarVentana();
    }

    private void mostrarMensaje(String texto) {
        if (lblMensaje != null) {
            lblMensaje.setText(texto);
        }
    }

    private void cerrarVentana() {
        Stage stage = null;
        if (btnCancelarCli != null && btnCancelarCli.getScene() != null) {
            stage = (Stage) btnCancelarCli.getScene().getWindow();
        } else if (btnGuardarCli != null && btnGuardarCli.getScene() != null) {
            stage = (Stage) btnGuardarCli.getScene().getWindow();
        }
        if (stage != null) {
            stage.close();
        }
    }
}
