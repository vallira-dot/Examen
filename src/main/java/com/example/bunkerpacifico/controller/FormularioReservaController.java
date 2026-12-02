package com.example.bunkerpacifico.controller;

import com.example.bunkerpacifico.model.*;
import com.example.bunkerpacifico.repository.*;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

public class FormularioReservaController {

    private static final String ENSAYO = "Sala de ensayo";
    private static final String GRABACION = "Sesión de grabación";
    private static final int MAX_CLIENTE = 3, MAX_ENSAYO = 4, MAX_GRABACION = 2;

    @FXML private Button btnCancelarRe, btnGuardarRe, btnNuevoCliente;
    @FXML private CheckBox chkBackline, chkIngeniero;
    @FXML private ComboBox<Cliente> cmbCliente;
    @FXML private ComboBox<String> cmbTamano, cmbTipo;
    @FXML private Label lblCostoEstimado, lblEstado, lblMensaje, lblTituloForm;
    @FXML private TextField txtCodigo, txtDuracion, txtFecha, txtMusicos, txtPistas;

    private final ReservaEstudioDao reservaDao = new ReservaEstudioRepository();
    private final ClienteDao clienteDao = new ClienteRepository();
    private ReservaEstudio reservaEnEdicion;
    private boolean guardadaExitosamente;

    public boolean isGuardadaExitosamente() { return guardadaExitosamente; }

    @FXML
    public void initialize() {
        cmbTipo.setItems(FXCollections.observableArrayList(ENSAYO, GRABACION));
        cmbTipo.getSelectionModel().selectFirst();
        cmbTamano.setItems(FXCollections.observableArrayList("mediana", "grande"));
        cmbTamano.getSelectionModel().selectFirst();
        lblEstado.setText("Agendada");
        lblMensaje.setText("");

        if (btnNuevoCliente != null) {
            btnNuevoCliente.setDisable(false);
            btnNuevoCliente.setOnAction(e -> abrirDialogoNuevoCliente());
        }

        cargarClientes(null);

        cmbTipo.setOnAction(e -> { actualizarCamposPorTipo(); recalcularCostoEstimado(); });
        cmbTamano.setOnAction(e -> recalcularCostoEstimado());
        chkBackline.setOnAction(e -> recalcularCostoEstimado());
        chkIngeniero.setOnAction(e -> recalcularCostoEstimado());
        cmbCliente.setOnAction(e -> recalcularCostoEstimado());

        txtFecha.textProperty().addListener((o, a, n) -> recalcularCostoEstimado());
        txtDuracion.textProperty().addListener((o, a, n) -> recalcularCostoEstimado());
        txtMusicos.textProperty().addListener((o, a, n) -> recalcularCostoEstimado());
        txtPistas.textProperty().addListener((o, a, n) -> recalcularCostoEstimado());

        btnGuardarRe.setOnAction(e -> guardarReserva());
        btnCancelarRe.setOnAction(e -> cerrarVentana());

        cargarCodigoNuevo();
        actualizarCamposPorTipo();
        recalcularCostoEstimado();
    }

    public void cargarReservaParaEdicion(ReservaEstudio r) {
        if (r == null) return;
        this.reservaEnEdicion = r;
        lblTituloForm.setText("Editar reserva");
        txtCodigo.setText(r.getCodigoReserva());
        txtFecha.setText(r.getFecha().toString());
        txtDuracion.setText(String.valueOf(r.getDuracionHoras()));
        txtMusicos.setText(String.valueOf(r.getCantidadMusicos()));
        lblEstado.setText(r.getEstado());
        if (r.getCliente() != null) seleccionarClienteEnCombo(r.getCliente());

        if (r instanceof SalaEnsayo s) {
            cmbTipo.setValue(ENSAYO);
            cmbTamano.setValue(s.getTamanoSala());
            chkBackline.setSelected(s.isBackline());
        } else if (r instanceof SesionGrabacion g) {
            cmbTipo.setValue(GRABACION);
            txtPistas.setText(String.valueOf(g.getCantidadPistas()));
            chkIngeniero.setSelected(g.isConIngeniero());
        }

        actualizarCamposPorTipo();
        recalcularCostoEstimado();
        if ("Finalizada".equals(r.getEstado())) bloquearEdicionFinalizada();
    }

    private void abrirDialogoNuevoCliente() {
        Dialog<Cliente> dialog = new Dialog<>();
        dialog.setTitle("Nuevo cliente");
        dialog.setHeaderText("Registrar nuevo cliente");
        if (btnNuevoCliente != null && btnNuevoCliente.getScene() != null) {
            dialog.initOwner(btnNuevoCliente.getScene().getWindow());
        }
        ButtonType btnOkType = new ButtonType("Guardar cliente", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnOkType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10); grid.setVgap(10);
        grid.setPadding(new Insets(20, 24, 12, 24));
        TextField txtRut = new TextField(); txtRut.setPromptText("12345678-9");
        TextField txtNombre = new TextField(); txtNombre.setPromptText("Nombre completo");
        TextField txtTel = new TextField(); txtTel.setPromptText("912345678");
        Label lblErr = new Label(); lblErr.setStyle("-fx-text-fill: #c62828; -fx-font-weight: bold;"); lblErr.setWrapText(true);

        grid.add(new Label("RUT:"), 0, 0); grid.add(txtRut, 1, 0);
        grid.add(new Label("Nombre:"), 0, 1); grid.add(txtNombre, 1, 1);
        grid.add(new Label("Teléfono:"), 0, 2); grid.add(txtTel, 1, 2);
        grid.add(lblErr, 0, 3, 2, 1);
        dialog.getDialogPane().setContent(grid);

        final Cliente[] creado = new Cliente[1];
        Button btOk = (Button) dialog.getDialogPane().lookupButton(btnOkType);
        btOk.addEventFilter(ActionEvent.ACTION, ev -> {
            try {
                Cliente nuevo = new Cliente(txtRut.getText(), txtNombre.getText(), txtTel.getText());
                if (clienteDao.buscarPorRut(nuevo.getRut()) != null) {
                    lblErr.setText("Ya existe un cliente con el RUT " + nuevo.getRut() + ".");
                    ev.consume();
                    return;
                }
                clienteDao.insertar(nuevo);
                creado[0] = nuevo;
            } catch (IllegalArgumentException | SQLException ex) {
                lblErr.setText(ex.getMessage());
                ev.consume();
            }
        });

        dialog.setResultConverter(b -> b == btnOkType ? creado[0] : null);
        dialog.showAndWait().ifPresent(c -> {
            cargarClientes(c);
            lblMensaje.setStyle("-fx-text-fill: #0F766E;");
            lblMensaje.setText("Cliente registrado: " + c);
            recalcularCostoEstimado();
        });
    }

    private void bloquearEdicionFinalizada() {
        for (var node : List.of(btnGuardarRe, txtFecha, txtDuracion, txtMusicos, txtPistas, cmbCliente, cmbTipo, cmbTamano, chkBackline, chkIngeniero)) {
            if (node != null) node.setDisable(true);
        }
        if (btnNuevoCliente != null) btnNuevoCliente.setDisable(true);
        mostrarError("Una reserva finalizada no admite modificaciones.");
    }

    private void cargarClientes(Cliente seleccionar) {
        try {
            List<Cliente> lista = clienteDao.listarTodos();
            cmbCliente.setItems(FXCollections.observableArrayList(lista));
            if (seleccionar != null) {
                seleccionarClienteEnCombo(seleccionar);
            } else if (!lista.isEmpty() && reservaEnEdicion == null) {
                cmbCliente.getSelectionModel().selectFirst();
            }
        } catch (SQLException e) {
            mostrarError("No se pudieron cargar los clientes desde la base de datos.");
        }
    }

    private void seleccionarClienteEnCombo(Cliente objetivo) {
        cmbCliente.getItems().stream().filter(c -> c.equals(objetivo)).findFirst()
                .ifPresentOrElse(cmbCliente::setValue, () -> cmbCliente.setValue(objetivo));
    }

    private void cargarCodigoNuevo() {
        if (reservaEnEdicion != null) return;
        try {
            txtCodigo.setText(reservaDao.generarSiguienteCodigo());
        } catch (SQLException e) {
            txtCodigo.setText("RES-001");
            mostrarError("No se pudo generar el código correlativo desde BD.");
        }
    }

    private void actualizarCamposPorTipo() {
        boolean bloqueada = reservaEnEdicion != null && "Finalizada".equals(reservaEnEdicion.getEstado());
        boolean esEnsayo = ENSAYO.equals(cmbTipo.getValue());
        cmbTamano.setDisable(bloqueada || !esEnsayo);
        chkBackline.setDisable(bloqueada || !esEnsayo);
        txtPistas.setDisable(bloqueada || esEnsayo);
        chkIngeniero.setDisable(bloqueada || esEnsayo);
    }

    private void recalcularCostoEstimado() {
        try {
            int duracion = Integer.parseInt(txtDuracion.getText().trim());
            int musicos = Integer.parseInt(txtMusicos.getText().trim());
            Cliente c = cmbCliente.getValue();
            LocalDate fecha = obtenerFechaParaCalculo();
            Cliente baseCliente = c != null ? c : new Cliente("11111111-1", "Temporal", "911111111");

            ReservaEstudio borrador = ENSAYO.equals(cmbTipo.getValue())
                    ? new SalaEnsayo("RES-001", fecha, duracion, musicos, baseCliente, cmbTamano.getValue(), chkBackline.isSelected())
                    : new SesionGrabacion("RES-001", fecha, duracion, musicos, baseCliente, Integer.parseInt(txtPistas.getText().trim()), chkIngeniero.isSelected());

            boolean desc = c != null && calcularTotalActivasProyectadas(c) >= MAX_CLIENTE;
            int costo = borrador.calcularCostoTotal(desc);
            lblCostoEstimado.setText(desc ? "Costo estimado: $" + costo + " (10% desc.)" : "Costo estimado: $" + costo);
        } catch (IllegalArgumentException | SQLException e) {
            lblCostoEstimado.setText("Costo estimado: $0");
        }
    }

    private LocalDate obtenerFechaParaCalculo() {
        try {
            LocalDate f = LocalDate.parse(txtFecha.getText().trim());
            return f.isBefore(LocalDate.now()) ? LocalDate.now() : f;
        } catch (Exception e) {
            return LocalDate.now();
        }
    }

    private int calcularTotalActivasProyectadas(Cliente cliente) throws SQLException {
        int activasBd = reservaDao.contarActivasPorRut(cliente.getRut());
        boolean yaActiva = reservaEnEdicion != null && cliente.equals(reservaEnEdicion.getCliente())
                && !"Finalizada".equals(reservaEnEdicion.getEstado());
        return yaActiva ? activasBd : activasBd + 1;
    }

    private void guardarReserva() {
        try {
            if (reservaEnEdicion != null && "Finalizada".equals(reservaEnEdicion.getEstado())) {
                bloquearEdicionFinalizada();
                return;
            }
            String codigo = textoLimpio(txtCodigo).toUpperCase();
            String tipo = cmbTipo.getValue();
            Cliente cliente = cmbCliente.getValue();
            String fechaStr = textoLimpio(txtFecha);
            String durStr = textoLimpio(txtDuracion);
            String musStr = textoLimpio(txtMusicos);

            if (codigo.isEmpty() || fechaStr.isEmpty() || durStr.isEmpty() || musStr.isEmpty() || tipo == null || cliente == null) {
                mostrarError("Completa código, fecha, duración, músicos, tipo y cliente.");
                return;
            }

            LocalDate fecha = LocalDate.parse(fechaStr);
            int duracion = Integer.parseInt(durStr);
            int musicos = Integer.parseInt(musStr);
            if (!validarLimitesActivos(cliente, tipo)) return;

            String estadoActual = reservaEnEdicion != null ? reservaEnEdicion.getEstado() : null;
            ReservaEstudio reserva;
            if (ENSAYO.equals(tipo)) {
                reserva = reservaEnEdicion == null
                        ? new SalaEnsayo(codigo, fecha, duracion, musicos, cliente, cmbTamano.getValue(), chkBackline.isSelected())
                        : new SalaEnsayo(codigo, fecha, duracion, musicos, estadoActual, cliente, cmbTamano.getValue(), chkBackline.isSelected());
            } else {
                String pistasStr = textoLimpio(txtPistas);
                if (pistasStr.isEmpty()) {
                    mostrarError("Debes ingresar la cantidad de pistas.");
                    return;
                }
                int pistas = Integer.parseInt(pistasStr);
                reserva = reservaEnEdicion == null
                        ? new SesionGrabacion(codigo, fecha, duracion, musicos, cliente, pistas, chkIngeniero.isSelected())
                        : new SesionGrabacion(codigo, fecha, duracion, musicos, estadoActual, cliente, pistas, chkIngeniero.isSelected());
            }

            if (reservaEnEdicion == null) reservaDao.insertar(reserva);
            else reservaDao.actualizar(reserva);

            guardadaExitosamente = true;
            cerrarVentana();
        } catch (DateTimeParseException e) {
            mostrarError("Formato de fecha inválido. Usa YYYY-MM-DD.");
        } catch (NumberFormatException e) {
            mostrarError("Duración, músicos y pistas deben ser números enteros válidos.");
        } catch (SQLException | IllegalArgumentException e) {
            mostrarError(e.getMessage());
        }
    }

    private boolean validarLimitesActivos(Cliente cliente, String tipo) throws SQLException {
        int activasCliente = reservaDao.contarActivasPorRut(cliente.getRut());
        boolean mismoCliente = reservaEnEdicion != null && cliente.equals(reservaEnEdicion.getCliente())
                && !"Finalizada".equals(reservaEnEdicion.getEstado());
        if (!mismoCliente && activasCliente >= MAX_CLIENTE) {
            mostrarError("El cliente ya alcanzó el máximo de " + MAX_CLIENTE + " reservas activas.");
            return false;
        }

        String tipoDb = ENSAYO.equals(tipo) ? "SALA_ENSAYO" : "SESION_GRABACION";
        int activasTipo = reservaDao.contarActivasPorTipoDb(tipoDb);
        boolean mismoTipo = reservaEnEdicion != null && tipo.equals(reservaEnEdicion.getTipo())
                && !"Finalizada".equals(reservaEnEdicion.getEstado());
        int limiteTipo = ENSAYO.equals(tipo) ? MAX_ENSAYO : MAX_GRABACION;
        if (!mismoTipo && activasTipo >= limiteTipo) {
            mostrarError("No hay disponibilidad: máximo de " + limiteTipo + " reservas activas para " + tipo + ".");
            return false;
        }
        return true;
    }

    private String textoLimpio(TextField tf) {
        return tf == null || tf.getText() == null ? "" : tf.getText().trim();
    }

    private void cerrarVentana() {
        var control = btnCancelarRe != null ? btnCancelarRe : txtCodigo;
        if (control != null && control.getScene() != null && control.getScene().getWindow() instanceof Stage s) {
            s.close();
        }
    }

    private void mostrarError(String msg) {
        lblMensaje.setStyle("-fx-text-fill: #c62828;");
        lblMensaje.setText(msg);
    }
}