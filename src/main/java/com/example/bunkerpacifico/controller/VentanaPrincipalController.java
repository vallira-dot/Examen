package com.example.bunkerpacifico.controller;

import com.example.bunkerpacifico.model.ReservaEstudio;

import com.example.bunkerpacifico.repository.ReservaEstudioRepository;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.sql.SQLException;
import java.time.LocalDate;


public class VentanaPrincipalController {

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
    //Las columnas muestran la información de la tabla
    private void configurarTabla() {
        colCodigo.setCellValueFactory(f -> new ReadOnlyObjectWrapper<>(f.getValue().getCodigoReserva()));
        colFecha.setCellValueFactory(f -> new ReadOnlyObjectWrapper<>(f.getValue().getFecha()));
        colCliente.setCellValueFactory(f -> new ReadOnlyObjectWrapper<>(f.getValue().getCliente().getNombreCompleto()));
        colTipo.setCellValueFactory(f -> new ReadOnlyObjectWrapper<>(f.getValue().getTipo()));
        colEstado.setCellValueFactory(f -> new ReadOnlyObjectWrapper<>(f.getValue().getEstado()));
        colCosto.setCellValueFactory(f -> new ReadOnlyObjectWrapper<>(f.getValue().calcularCostoTotal()));

        /*
         Requisito de interfaz adicional I2:cada fila se distingue visualmente según el estado de su reserva.
         Aquí solo se asigna la clase correspondiente a cada fila.
         */
        tablaReservas.setRowFactory(tabla -> new TableRow<>() {
            @Override
            protected void updateItem(ReservaEstudio reserva, boolean vacia) {
                super.updateItem(reserva, vacia);
                getStyleClass().removeAll("estado-agendada", "estado-en-curso", "estado-por-pagar", "estado-finalizada");
                if (reserva != null && !vacia) {
                    getStyleClass().add("estado-" + reserva.getEstado().toLowerCase().replace(" ", "-"));
                }
            }
        });

    }
    //Búsqueda en tiempo real
    private void aplicarFiltros() {
        String tipo = cmbTipo.getValue();
        String texto = txtBuscar.getText() == null ? "" : txtBuscar.getText().trim().toLowerCase();
        boolean esTodos = tipo == null || "Todos".equals(tipo);

        tablaReservas.setItems(reservaEstudios.filtered(r -> {
            boolean coincideTipo = esTodos || r.getTipo().equals(tipo);
            boolean coincideTexto = texto.isEmpty()
                    || r.getCodigoReserva().toLowerCase().contains(texto)
                    || r.getCliente().getNombreCompleto().toLowerCase().contains(texto);
            return coincideTipo && coincideTexto;
        }));
        actualizarIndicadores();
    }

    /*
    Actualización de indicadores.Requisito de interfaz adicional I4: indicadores permanentes.
    Muestran la cantidad y la suma del valor calculado de TODAS las reservas registradas (no solo las visibles por filtro).
    Se actualizan después de cada operación que cambia la lista o un costo: alta, eliminación y edición.
     */

    private void actualizarIndicadores() {
        int cantidad = reservaEstudios.size();
        int total = reservaEstudios.stream()
                .mapToInt(ReservaEstudio::calcularCostoTotal)
                .sum();

        lblReservas.setText("Reservas: " + cantidad);
        lblTotal.setText("Total: $" + total);
    }

    private void cargarReservas() {
        try {
            reservaEstudios.setAll(repository.listarTodas());
        } catch (SQLException e) {
            lblMensaje.setText("No se pudieron cargar las reservas.");
        }
    }
    //Botón para avanzar por los cuatro estados de la reserva.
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
        }
        tablaReservas.refresh();
        aplicarFiltros();
    }

    //Genera un comprobante en una ventana de alerta:
    @FXML
    private void onComprobante() {
        ReservaEstudio seleccionada = tablaReservas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            lblMensaje.setText("Selecciona una reserva para ver su comprobante.");
            return;
        }

        lblMensaje.setText("");
        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setTitle("Comprobante de reserva");
        alerta.setHeaderText("Reserva " + seleccionada.getCodigoReserva());
        alerta.setContentText(seleccionada.generarComprobante());
        alerta.showAndWait();
    }

    /*
    Botón para eliminar reserva (RF05)
    Regla adicional R1: una reserva en estado "Finalizada" no admite eliminación.
     */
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

    //Botón para generar nueva reserva
    @FXML
    private void onNueva() {
        lblMensaje.setText("Pendiente: formulario de reserva.");
    }

    //Botón para editar una reserva
    @FXML
    private void onEditar() {
        ReservaEstudio seleccionada = tablaReservas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            lblMensaje.setText("Selecciona una reserva para editar.");
            return;
        }
        // Pendiente: abrir el formulario de reserva en modo edición con "seleccionada".
        // Requiere el método abrirFormularioReserva(ReservaEstudio) acordado con el equipo.
        lblMensaje.setText("");
    }



}
