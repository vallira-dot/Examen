package com.example.bunkerpacifico.controller;

import com.example.bunkerpacifico.model.Usuario;
import com.example.bunkerpacifico.repository.UsuarioDao;
import com.example.bunkerpacifico.repository.UsuarioRepository;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;

public class VentanaLoginController {

    private static final String RUTA_VENTANA_PRINCIPAL = "/com/example/bunkerpacifico/ventana-principal.fxml";

    private final UsuarioDao usuarioDao = new UsuarioRepository();

    @FXML
    private TextField correoField;

    @FXML
    private PasswordField contrasenaField;

    @FXML
    private Label mensajeLabel;

    @FXML
    private void iniciarSesion() {
        String correo = correoField.getText() == null ? "" : correoField.getText().trim();
        String contrasena = contrasenaField.getText() == null ? "" : contrasenaField.getText();

        if (correo.isEmpty() || contrasena.isEmpty()) {
            mostrarMensaje("Debes ingresar tu correo electrónico y contraseña.");
            return;
        }

        try {
            Usuario usuarioAutenticado = usuarioDao.autenticar(correo, contrasena);
            if (usuarioAutenticado == null) {
                mostrarMensaje("Correo o contraseña incorrectos, o cuenta inactiva.");
                return;
            }

            limpiarMensaje();
            abrirVentanaPrincipal(usuarioAutenticado);
        } catch (SQLException e) {
            mostrarMensaje("Error al conectar con la base de datos: " + e.getMessage());
        }
    }

    @FXML
    private void recuperarContrasena() {
        mostrarMensaje("Contacta al administrador del sistema para restablecer tu contraseña.");
    }

    @FXML
    private void crearCuenta() {
        mostrarMensaje("El registro de nuevas cuentas se gestiona desde administración.");
    }

    private void abrirVentanaPrincipal(Usuario usuarioAutenticado) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(RUTA_VENTANA_PRINCIPAL));
            Parent root = loader.load();

            // Si tu controlador principal tiene un método opcional como setUsuarioActual(Usuario),
            // puedes llamarlo aquí de forma segura si lo necesitas:
            Object controller = loader.getController();
            if (controller != null) {
                try {
                    controller.getClass().getMethod("setUsuarioActual", Usuario.class).invoke(controller, usuarioAutenticado);
                } catch (NoSuchMethodException ignored) {
                    // El controlador principal no requiere recibir el usuario
                } catch (Exception e) {
                    mostrarMensaje("Advertencia al pasar sesión: " + e.getMessage());
                }
            }

            Stage stage = (Stage) correoField.getScene().getWindow();
            Scene scene = new Scene(root);
            stage.setScene(scene);
            stage.setTitle("Búnker Pacífico | Gestión de Reservas");
            stage.centerOnScreen();
            stage.show();
        } catch (IOException e) {
            mostrarMensaje("No se pudo cargar la ventana principal: " + e.getMessage());
        }
    }

    private void mostrarMensaje(String mensaje) {
        if (mensajeLabel != null) {
            mensajeLabel.setText(mensaje);
        }
    }

    private void limpiarMensaje() {
        if (mensajeLabel != null) {
            mensajeLabel.setText("");
        }
    }
}