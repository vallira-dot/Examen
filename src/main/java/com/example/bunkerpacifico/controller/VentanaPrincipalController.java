package com.example.bunkerpacifico.controller;

import com.example.bunkerpacifico.model.ReservaEstudio;
import com.example.bunkerpacifico.repository.ReservaEstudioRepository;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.time.LocalDate;

public class VentanaPrincipalController {

    private static final String RUTA_FXML_FORMULARIO = "/com/example/bunkerpacifico/formulario-reserva.fxml";

    @FXML private Button btnAvanzar;
    @FXML private Button btnComprobante;
    @FXML private Button btnEditar;
    @FXML private Button btnEliminar;
    @FXML private Button btnNueva;

    @FXML private ComboBox<String> cmbTipo;

    @FXML private TableColumn<ReservaEstudio, String> colCodigo;
    @FXML private TableColumn<ReservaEstudio, LocalDate> colFecha;
    @FXML private TableColumn<ReservaEstudio, String> colCliente;
    @FXML private TableColumn<ReservaEstudio, String> colTipo;
    @FXML private TableColumn<ReservaEstudio, String> colEstado;
    @FXML private TableColumn<ReservaEstudio, Integer> colCosto;

    @FXML private Label lblMensaje;
    @FXML private Label lblReservas;
    @FXML private Label lblTitulo;
    @FXML private Label lblTotal;

    @FXML private TableView<ReservaEstudio> tablaReservas;
    @FXML private TextField txtBuscar;

    private final ObservableList<ReservaEstudio> reservaEstudios = FXCollections.observableArrayList();
    private final ReservaEstudioRepository repository = new ReservaEstudioRepository();

    @FXML
    private void initialize() {
        configurarTabla();
        cmbTipo.getItems().addAll("Todos", "Sala de ensayo", "Sesión de grabación");
        cmbTipo.getSelectionModel().selectFirst();
        cmbTipo.valueProperty().addListener((obs, anterior, nuevo) -> aplicarFiltros());
        txtBuscar.textProperty().addListener((obs, anterior, nuevo) -> aplicarFiltros());

        cargarReservas();
        aplicarFiltros();
    }

    private void configurarTabla() {
        colCodigo.setCellValueFactory(f -> new ReadOnlyObjectWrapper<>(f.getValue().getCodigoReserva()));
        colFecha.setCellValueFactory(f -> new ReadOnlyObjectWrapper<>(f.getValue().getFecha()));
        colCliente.setCellValueFactory(f -> new ReadOnlyObjectWrapper<>(
                f.getValue().getCliente() != null ? f.getValue().getCliente().getNombreCompleto() : ""
        ));
        colTipo.setCellValueFactory(f -> new ReadOnlyObjectWrapper<>(f.getValue().getTipo()));
        colEstado.setCellValueFactory(f -> new ReadOnlyObjectWrapper<>(f.getValue().getEstado()));
        colCosto.setCellValueFactory(f -> new ReadOnlyObjectWrapper<>(costoConDescuentoSeguro(f.getValue())));
        //colCosto.setCellValueFactory(f -> new ReadOnlyObjectWrapper<>(f.getValue().calcularCostoTotal()));

        tablaReservas.setRowFactory(tabla -> new TableRow<>() {
            @Override
            protected void updateItem(ReservaEstudio reserva, boolean vacia) {
                super.updateItem(reserva, vacia);
                getStyleClass().removeAll("estado-agendada", "estado-en-curso", "estado-por-pagar", "estado-finalizada");
                if (reserva != null && !vacia && reserva.getEstado() != null) {
                    getStyleClass().add("estado-" + reserva.getEstado().toLowerCase().replace(" ", "-"));
                }
            }
        });
    }

    private void aplicarFiltros() {
        String tipo = cmbTipo.getValue();
        String texto = txtBuscar.getText() == null ? "" : txtBuscar.getText().trim().toLowerCase();
        boolean esTodos = tipo == null || "Todos".equals(tipo);

        tablaReservas.setItems(reservaEstudios.filtered(r -> {
            boolean coincideTipo = esTodos || tipo.equals(r.getTipo());
            String nombreCliente = r.getCliente() != null && r.getCliente().getNombreCompleto() != null
                    ? r.getCliente().getNombreCompleto().toLowerCase()
                    : "";
            boolean coincideTexto = texto.isEmpty()
                    || (r.getCodigoReserva() != null && r.getCodigoReserva().toLowerCase().contains(texto))
                    || nombreCliente.contains(texto);
            return coincideTipo && coincideTexto;
        }));
        actualizarIndicadores();
    }

    private void actualizarIndicadores() {
        int cantidad = reservaEstudios.size();
        int total = reservaEstudios.stream()
                .mapToInt(this::costoConDescuentoSeguro)
                .sum();

        lblReservas.setText("Reservas: " + cantidad);
        lblTotal.setText("Total: $" + total);
    }
    //                .mapToInt(ReservaEstudio::calcularCostoTotal)
    //                .sum();
    private void cargarReservas() {
        try {
            reservaEstudios.setAll(repository.listarTodas());
        } catch (SQLException e) {
            lblMensaje.setText("No se pudieron cargar las reservas.");
        }
    }

    @FXML
    private void onAvanzar() {
        ReservaEstudio seleccionada = tablaReservas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            lblMensaje.setText("Selecciona una reserva para avanzar su estado.");
            return;
        }

        try {
            seleccionada.avanzarEstado();
            repository.actualizar(seleccionada);
            lblMensaje.setText("");
        } catch (IllegalStateException e) {
            lblMensaje.setText(e.getMessage());
        } catch (SQLException e) {
            lblMensaje.setText("No se pudo guardar el cambio de estado.");
            cargarReservas();
        }
        tablaReservas.refresh();
        aplicarFiltros();
    }

    @FXML
    private void onComprobante() {
        ReservaEstudio seleccionada = tablaReservas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            lblMensaje.setText("Selecciona una reserva para ver su comprobante.");
            return;
        }

        lblMensaje.setText("");
        int costoBase = seleccionada.calcularCostoTotal();
        int costoFinal = costoConDescuentoSeguro(seleccionada);

        String detalle = seleccionada.generarComprobante();
        if (costoFinal < costoBase) {
            detalle += "\n----------------------------------------"
                    + "\nDescuento(10%): -$" + (costoBase - costoFinal)
                    + "\nTotal final con descuento: $" + costoFinal;
        }

        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setTitle("Comprobante de reserva");
        alerta.setHeaderText("Reserva " + seleccionada.getCodigoReserva());
        alerta.setContentText(detalle);
        alerta.showAndWait();
    }

    @FXML
    private void onEliminar() {
        ReservaEstudio seleccionada = tablaReservas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            lblMensaje.setText("Selecciona una reserva para eliminar.");
            return;
        }

        if ("Finalizada".equals(seleccionada.getEstado())) {
            lblMensaje.setText("Una reserva finalizada no admite modificaciones ni eliminación.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Eliminar reserva");
        confirmacion.setHeaderText("¿Eliminar la reserva " + seleccionada.getCodigoReserva() + "?");
        confirmacion.setContentText("Esta acción no se puede deshacer.");

        if (confirmacion.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }

        try {
            repository.eliminarPorCodigo(seleccionada.getCodigoReserva());
            reservaEstudios.remove(seleccionada);
            lblMensaje.setText("");
        } catch (SQLException e) {
            lblMensaje.setText("No se pudo eliminar la reserva.");
        }
        aplicarFiltros();
    }

    @FXML
    private void onNueva() {
        abrirFormularioReserva(null);
    }

    @FXML
    private void onEditar() {
        ReservaEstudio seleccionada = tablaReservas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            lblMensaje.setText("Selecciona una reserva para editar.");
            return;
        }
        if ("Finalizada".equals(seleccionada.getEstado())) {
            lblMensaje.setText("Una reserva finalizada no admite modificaciones ni eliminación.");
            return;
        }
        abrirFormularioReserva(seleccionada);
    }

    private void abrirFormularioReserva(ReservaEstudio reserva) {
        URL fxmlUrl = getClass().getResource(RUTA_FXML_FORMULARIO);
        if (fxmlUrl == null) {
            lblMensaje.setText("No se encontró el FXML del formulario en: " + RUTA_FXML_FORMULARIO);
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            Parent root = loader.load();

            FormularioReservaController controller = loader.getController();
            if (controller != null && reserva != null) {
                controller.cargarReservaParaEdicion(reserva);
            }

            Stage dialog = new Stage();
            dialog.setTitle(reserva == null ? "Nueva reserva" : "Editar reserva");
            dialog.initModality(Modality.APPLICATION_MODAL);
            if (tablaReservas.getScene() != null && tablaReservas.getScene().getWindow() != null) {
                dialog.initOwner(tablaReservas.getScene().getWindow());
            }
            dialog.setScene(new Scene(root));
            dialog.setResizable(false);
            dialog.showAndWait();

            if (controller != null && controller.isGuardadaExitosamente()) {
                cargarReservas();
                aplicarFiltros();
                lblMensaje.setText("");
            }
        } catch (IOException e) {
            lblMensaje.setText("No se pudo abrir el formulario de reserva: " + e.getMessage());
        }
    }

    private int costoConDescuentoSeguro(ReservaEstudio reserva) {
        try {
            return repository.costoConDescuento(reserva);
        } catch (SQLException e) {
            return reserva.calcularCostoTotal();
        }
    }
}
