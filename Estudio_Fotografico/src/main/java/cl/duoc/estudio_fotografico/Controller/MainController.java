package cl.duoc.estudio_fotografico.Controller;

import cl.duoc.estudio_fotografico.Modelo.Cliente;
import cl.duoc.estudio_fotografico.Modelo.Evento;
import cl.duoc.estudio_fotografico.Modelo.Retrato;
import cl.duoc.estudio_fotografico.Modelo.Sesion;
import cl.duoc.estudio_fotografico.Repository.SesionRepository;
import cl.duoc.estudio_fotografico.Exception.PersistenciaException;

import java.time.LocalDate;
import java.util.List;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

public class MainController {

    private SesionRepository repository;
    private final ObservableList<Sesion> listaSesiones = FXCollections.observableArrayList();

    // Cliente
    @FXML private TextField txtRut;
    @FXML private TextField txtNombre;
    @FXML private TextField txtApellido;
    @FXML private TextField txtEmail;
    @FXML private TextField txtTelefono;
    // Cliente

    // Sesion
    @FXML private TextField txtId;
    @FXML private DatePicker dpFecha;
    @FXML private TextField txtHoras;
    @FXML private ComboBox<String> cbxEstado;
    @FXML private RadioButton rbRetrato;
    @FXML private RadioButton rbEvento;
    // Sesion

    // Panel Retrato
    @FXML private VBox boxRetrato;
    @FXML private ComboBox<String> cbxFondo;
    @FXML private TextField txtFotosEditadas;

    // Evento
    @FXML private VBox boxEvento;
    @FXML private ComboBox<String> cbxTipoEvento;
    @FXML private Spinner<Integer> spnFotografos;
    // Evento


    @FXML private Label lblCostoEstimado;
    @FXML private Label lblMensaje;
    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cbxFiltroEstado;
    @FXML private TableView<Sesion> tblSesiones;
    @FXML private TableColumn<Sesion, String> colId;
    @FXML private TableColumn<Sesion, String> colTipo;
    @FXML private TableColumn<Sesion, String> colCliente;
    @FXML private TableColumn<Sesion, String> colFecha;
    @FXML private TableColumn<Sesion, String> colHoras;
    @FXML private TableColumn<Sesion, String> colDetalle;
    @FXML private TableColumn<Sesion, String> colEstado;
    @FXML private TableColumn<Sesion, String> colCosto;

    @FXML
    public void initialize() {
        cbxEstado.setItems(FXCollections.observableArrayList("Agendada", "Realizada", "En Edición", "Entregada"));
        cbxEstado.getSelectionModel().selectFirst();
        cbxFiltroEstado.setItems(FXCollections.observableArrayList("Todos", "Agendada", "Realizada", "En Edición", "Entregada"));
        cbxFiltroEstado.getSelectionModel().selectFirst();
        cbxFondo.setItems(FXCollections.observableArrayList("Blanco", "Color", "Ambiente"));
        cbxFondo.getSelectionModel().selectFirst();
        cbxTipoEvento.setItems(FXCollections.observableArrayList("Cumpleaños", "Matrimonio", "Corporativo"));
        cbxTipoEvento.getSelectionModel().selectFirst();
        spnFotografos.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 3, 1));
        dpFecha.setValue(LocalDate.now());
        configurarTabla();
        tblSesiones.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                cargarEnFormulario(newSel);
            }
        });
    }

    public void setRepository(SesionRepository repository) {
        this.repository = repository;
        cargarTabla();
    }

    private void configurarTabla() {
        colId.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getId()));
        colTipo.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue() instanceof Retrato ? "Retrato" : "Evento"));
        colCliente.setCellValueFactory(data -> {
            Cliente c = data.getValue().getCliente();
            return new SimpleStringProperty(c.getNombre() + " " + c.getApellido() + " (" + c.getRut() + ")");
        });
        colFecha.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getFecha().toString()));
        colHoras.setCellValueFactory(data -> new SimpleStringProperty(String.valueOf(data.getValue().getHoras())));
        colDetalle.setCellValueFactory(data -> {
            Sesion s = data.getValue();
            if (s instanceof Retrato r) {
                return new SimpleStringProperty("Fondo: " + r.getFondo() + " | Fotos: " + r.getFotos());
            } else if (s instanceof Evento e) {
                return new SimpleStringProperty(e.getTipoEvento() + " (" + e.getFotografos() + " fot.)");
            }
            return new SimpleStringProperty("-");
        });
        colEstado.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getEstado()));
        colCosto.setCellValueFactory(data -> new SimpleStringProperty(
                String.format("$%,.0f", data.getValue().calcularCosto())));

        tblSesiones.setItems(listaSesiones);
    }

    private void cargarTabla() {
        if (repository == null) return;
        listaSesiones.setAll(repository.obtenerTodas());
    }

    @FXML
    private void onTipoSesionChanged() {
        boolean esRetrato = rbRetrato.isSelected();
        boxRetrato.setVisible(esRetrato);
        boxRetrato.setManaged(esRetrato);

        boxEvento.setVisible(!esRetrato);
        boxEvento.setManaged(!esRetrato);
    }

    @FXML
    private void onRegistrar() {
        try {
            Sesion nueva = construirSesionDesdeFormulario();
            repository.registrar(nueva);
            cargarTabla();
            lblCostoEstimado.setText(String.format("Costo Total: $%,.0f", nueva.calcularCosto()));
            mostrarExito("Sesión " + nueva.getId() + " registrada correctamente.");
            onLimpiar();
        } catch (IllegalArgumentException | PersistenciaException e) {
            mostrarError(e.getMessage());
        } catch (Exception e) {
            mostrarError("Error inesperado: " + e.getMessage());
        }
    }

    @FXML
    private void onActualizar() {
        try {
            Sesion actualizada = construirSesionDesdeFormulario();
            repository.actualizar(actualizada);
            cargarTabla();
            lblCostoEstimado.setText(String.format("Costo Total: $%,.0f", actualizada.calcularCosto()));
            mostrarExito("Sesión " + actualizada.getId() + " actualizada.");
        } catch (IllegalArgumentException | PersistenciaException e) {
            mostrarError(e.getMessage());
        } catch (Exception e) {
            mostrarError("Error al actualizar: " + e.getMessage());
        }
    }

    @FXML
    private void onEliminar() {
        Sesion seleccionada = tblSesiones.getSelectionModel().getSelectedItem();
        String idEliminar = (seleccionada != null) ? seleccionada.getId() : txtId.getText().trim();

        if (idEliminar.isEmpty()) {
            mostrarError("Selecciona una sesión de la tabla o ingresa su ID para eliminar.");
            return;
        }

        try {
            repository.eliminar(idEliminar);
            cargarTabla();
            onLimpiar();
            mostrarExito("Sesión " + idEliminar + " eliminada.");
        } catch (IllegalArgumentException | PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onBuscar() {
        if (repository == null) return;
        String texto = txtBuscar.getText().trim();
        if (texto.isEmpty()) {
            cargarTabla();
            return;
        }
        List<Sesion> resultados = repository.buscar(texto);
        listaSesiones.setAll(resultados);
    }

    @FXML
    private void onFiltrarEstado() {
        if (repository == null) return;
        String estado = cbxFiltroEstado.getValue();
        if (estado == null || estado.equals("Todos")) {
            cargarTabla();
            return;
        }
        List<Sesion> filtradas = repository.obtenerTodas().stream()
                .filter(s -> s.getEstado().equalsIgnoreCase(estado))
                .toList();
        listaSesiones.setAll(filtradas);
    }

    @FXML
    private void onRefrescar() {
        txtBuscar.clear();
        cbxFiltroEstado.getSelectionModel().selectFirst();
        cargarTabla();
        mostrarExito("Listado sincronizado.");
    }

    @FXML
    private void onLimpiar() {
        txtId.clear();
        txtId.setDisable(false);
        txtRut.clear();
        txtNombre.clear();
        txtApellido.clear();
        txtEmail.clear();
        txtTelefono.clear();
        dpFecha.setValue(LocalDate.now());
        txtHoras.clear();
        cbxEstado.getSelectionModel().selectFirst();
        rbRetrato.setSelected(true);
        onTipoSesionChanged();
        cbxFondo.getSelectionModel().selectFirst();
        txtFotosEditadas.clear();
        cbxTipoEvento.getSelectionModel().selectFirst();
        spnFotografos.getValueFactory().setValue(1);
        lblCostoEstimado.setText("Costo Total: $0");
        tblSesiones.getSelectionModel().clearSelection();
    }

    private Sesion construirSesionDesdeFormulario() {
        Cliente cliente = new Cliente(
                txtRut.getText().trim(),
                txtNombre.getText().trim(),
                txtApellido.getText().trim(),
                txtEmail.getText().trim(),
                txtTelefono.getText().trim()
        );

        String id = txtId.getText().trim().toUpperCase();
        LocalDate fecha = dpFecha.getValue();
        int horas;
        try {
            horas = Integer.parseInt(txtHoras.getText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Las horas deben ser un número entero válido.");
        }
        String estado = cbxEstado.getValue();

        if (rbRetrato.isSelected()) {
            int fotos;
            try {
                fotos = Integer.parseInt(txtFotosEditadas.getText().trim());
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("La cantidad de fotos editadas debe ser un número entero.");
            }
            return new Retrato(id, horas, fecha, estado, cliente, cbxFondo.getValue(), fotos);
        } else {
            int fotografos = spnFotografos.getValue();
            return new Evento(id, horas, fecha, estado, cliente, fotografos, cbxTipoEvento.getValue());
        }
    }

    private void cargarEnFormulario(Sesion s) {
        txtId.setText(s.getId());
        txtId.setDisable(true);
        dpFecha.setValue(s.getFecha());
        txtHoras.setText(String.valueOf(s.getHoras()));
        cbxEstado.setValue(s.getEstado());

        Cliente c = s.getCliente();
        txtRut.setText(c.getRut());
        txtNombre.setText(c.getNombre());
        txtApellido.setText(c.getApellido());
        txtEmail.setText(c.getEmail());
        txtTelefono.setText(c.getTelefono());

        if (s instanceof Retrato r) {
            rbRetrato.setSelected(true);
            onTipoSesionChanged();
            cbxFondo.setValue(r.getFondo());
            txtFotosEditadas.setText(String.valueOf(r.getFotos()));
        } else if (s instanceof Evento e) {
            rbEvento.setSelected(true);
            onTipoSesionChanged();
            cbxTipoEvento.setValue(e.getTipoEvento());
            spnFotografos.getValueFactory().setValue(e.getFotografos());
        }

        lblCostoEstimado.setText(String.format("Costo Total: $%,.0f", s.calcularCosto()));
    }

    private void mostrarError(String mensaje) {
        lblMensaje.setStyle("-fx-text-fill: #db1616; -fx-font-weight: bold;");
        lblMensaje.setText("Error: " + mensaje);
    }

    private void mostrarExito(String mensaje) {
        lblMensaje.setStyle("-fx-text-fill: #2adb16; -fx-font-weight: bold;");
        lblMensaje.setText(mensaje);
    }
}