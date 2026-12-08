package cl.duoc.controller;

import cl.duoc.dao.PersistenciaException;
import cl.duoc.model.OrdenJardineria;
import cl.duoc.model.Poda;
import cl.duoc.model.Riego;
import cl.duoc.model.Solicitante;
import cl.duoc.repository.Repository;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javafx.scene.Node;

import java.util.List;

public class FormController {

    private Repository repository;
    private OrdenJardineria ordenEnEdicion;
    private Runnable onGuardado;

    @FXML private TextField txtCodigo;
    @FXML private TextField txtDescripcion;
    @FXML private TextField txtCantidadVisitas;
    @FXML private ComboBox<String> cbTipo;
    @FXML private ComboBox<Solicitante> cbSolicitante;
    @FXML private ComboBox<String> cbEstado;

    @FXML private Label lblPlantas;
    @FXML private TextField txtPlantas;
    @FXML private Label lblAltura;
    @FXML private ComboBox<String> cbAltura;

    @FXML private Label lblSistema;
    @FXML private ComboBox<String> cbSistema;
    @FXML private Label lblSector;
    @FXML private ComboBox<String> cbSector;

    @FXML private Button btnGuardar;
    @FXML private Button btnCancelar;
    @FXML private Label lblMensaje;

    @FXML private CheckBox chkNuevoSolicitante;
    @FXML private Label lblCodSolicitante;
    @FXML private TextField txtCodSolicitante;
    @FXML private Label lblNomSolicitante;
    @FXML private TextField txtNomSolicitante;
    @FXML private Label lblCorSolicitante;
    @FXML private TextField txtCorSolicitante;

    public void setRepository(Repository repository) {
        this.repository = repository;
        cargarSolicitantes();
    }

    public void setOnGuardado(Runnable onGuardado) {
        this.onGuardado = onGuardado;
    }

    public void setOrdenEnEdicion(OrdenJardineria orden) {
        this.ordenEnEdicion = orden;
        if (orden != null) {
            precargarFormulario(orden);
        }
    }

    private void mostrarNuevoSolicitante(boolean nuevo) {
        cbSolicitante.setDisable(nuevo);
        mostrar(lblCodSolicitante, nuevo);
        mostrar(txtCodSolicitante, nuevo);
        mostrar(lblNomSolicitante, nuevo);
        mostrar(txtNomSolicitante, nuevo);
        mostrar(lblCorSolicitante, nuevo);
        mostrar(txtCorSolicitante, nuevo);
    }

    private void mostrar(Node nodo, boolean visible) {
        nodo.setVisible(visible);
        nodo.setManaged(visible);
    }

    @FXML
    private void initialize() {
        cbTipo.setItems(FXCollections.observableArrayList(Poda.TIPO, "Riego"));
        cbAltura.setItems(FXCollections.observableArrayList(Poda.ALT_BAJA, Poda.ALT_ALTA));
        cbSistema.setItems(FXCollections.observableArrayList("Goteo", "Aspersion"));
        cbSector.setItems(FXCollections.observableArrayList("Interior", "Exterior"));
        cbEstado.setItems(FXCollections.observableArrayList("Pendiente", "En proceso", "Finalizada"));

        cbTipo.valueProperty().addListener((obs, anterior, actual) -> actualizarCamposPorTipo(actual));
        ocultarCamposSubtipo();
        cbEstado.setValue("Pendiente");
        cbEstado.setDisable(true);
        chkNuevoSolicitante.selectedProperty().addListener((obs, anterior, actual) -> mostrarNuevoSolicitante(actual));
        mostrarNuevoSolicitante(false);
    }

    @FXML
    private void onGuardar() {
        try {
            if (ordenEnEdicion == null) {
                registrarNueva();
            } else {
                editarExistente();
            }
        } catch (IllegalArgumentException | PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        cerrarVentana();
    }

    private void registrarNueva() throws PersistenciaException {
        validarCamposComunes();
        OrdenJardineria orden = crearDesdeFormulario();
        if (chkNuevoSolicitante.isSelected()) {
            repository.registrarOrdenConNuevoSolicitante(orden);
        } else {
            repository.registrarOrden(orden);
        }
        if (onGuardado != null) onGuardado.run();
        cerrarVentana();
    }

    private void editarExistente() throws PersistenciaException {
        validarCamposComunes();
        String tipo = cbTipo.getValue();
        int visitas = leerEntero(txtCantidadVisitas.getText(), "La cantidad de visitas debe ser un número entero.");

        if (Poda.TIPO.equals(tipo)) {
            Poda poda = (Poda) ordenEnEdicion;
            poda.setDescripcion(txtDescripcion.getText());
            poda.setCantidadVisitas(visitas);
            poda.setEstado(cbEstado.getValue());
            poda.setPlantas(leerEntero(txtPlantas.getText(), "Las plantas deben ser un número entero."));
            poda.setAltura(cbAltura.getValue());
        } else {
            Riego riego = (Riego) ordenEnEdicion;
            riego.setDescripcion(txtDescripcion.getText());
            riego.setCantidadVisitas(visitas);
            riego.setEstado(cbEstado.getValue());
            riego.setSistema(cbSistema.getValue());
            riego.setSector(cbSector.getValue());
        }

        repository.actualizarOrden(ordenEnEdicion);
        if (onGuardado != null) onGuardado.run();
        cerrarVentana();
    }

    private void precargarFormulario(OrdenJardineria orden) {
        mostrar(chkNuevoSolicitante, false);
        cbEstado.setDisable(false);
        txtCodigo.setText(orden.getCodigo());
        txtCodigo.setDisable(true);
        txtDescripcion.setText(orden.getDescripcion());
        txtCantidadVisitas.setText(String.valueOf(orden.getCantidadVisitas()));
        cbTipo.setValue(orden.getTipo());
        cbTipo.setDisable(true);
        cbEstado.setValue(orden.getEstado());

        try {
            List<Solicitante> solicitantes = repository.listarSolicitantes();
            cbSolicitante.setItems(FXCollections.observableArrayList(solicitantes));
            solicitantes.stream()
                    .filter(s -> s.getId() == orden.getSolicitante().getId())
                    .findFirst()
                    .ifPresent(cbSolicitante::setValue);
        } catch (PersistenciaException e) {
            mostrarError("Error al cargar solicitantes: " + e.getMessage());
        }
        cbSolicitante.setDisable(true);

        if (orden instanceof Poda poda) {
            txtPlantas.setText(String.valueOf(poda.getPlantas()));
            cbAltura.setValue(poda.getAltura());
        } else if (orden instanceof Riego riego) {
            cbSistema.setValue(riego.getSistema());
            cbSector.setValue(riego.getSector());
        }
    }

    private OrdenJardineria crearDesdeFormulario() {
        String codigo = txtCodigo.getText().trim();
        String descripcion = txtDescripcion.getText().trim();
        int visitas = leerEntero(txtCantidadVisitas.getText(), "La cantidad de visitas debe ser un número entero.");
        String tipo = cbTipo.getValue();
        Solicitante solicitante;

        if (chkNuevoSolicitante.isSelected()) {
            solicitante = new Solicitante(
                    txtCodSolicitante.getText(),
                    txtNomSolicitante.getText(),
                    txtCorSolicitante.getText());
        } else {
            solicitante = cbSolicitante.getValue();
            if (solicitante == null) {
                throw new IllegalArgumentException("Selecciona un solicitante o registra uno nuevo.");
            }
        }

        if (Poda.TIPO.equals(tipo)) {
            int plantas = leerEntero(txtPlantas.getText(), "Las plantas deben ser un número entero.");
            String altura = cbAltura.getValue();
            if (altura == null) throw new IllegalArgumentException("Selecciona la altura.");
            return new Poda(codigo, descripcion, visitas, "Pendiente", solicitante, plantas, altura);
        } else {
            String sistema = cbSistema.getValue();
            String sector = cbSector.getValue();
            if (sistema == null) throw new IllegalArgumentException("Selecciona el sistema.");
            if (sector == null) throw new IllegalArgumentException("Selecciona el sector.");
            return new Riego(codigo, descripcion, visitas, "Pendiente", solicitante, sistema, sector);
        }
    }

    private void validarCamposComunes() {
        if (txtCodigo.getText().isBlank()) throw new IllegalArgumentException("El código no puede estar vacío.");
        if (txtDescripcion.getText().isBlank()) throw new IllegalArgumentException("La descripción no puede estar vacía.");
        if (txtCantidadVisitas.getText().isBlank()) throw new IllegalArgumentException("La cantidad de visitas no puede estar vacía.");
        if (cbTipo.getValue() == null) throw new IllegalArgumentException("Selecciona el tipo de solicitud.");
    }

    private void cargarSolicitantes() {
        try {
            List<Solicitante> solicitantes = repository.listarSolicitantes();
            cbSolicitante.setItems(FXCollections.observableArrayList(solicitantes));
        } catch (PersistenciaException e) {
            mostrarError("Error al cargar solicitantes: " + e.getMessage());
        }
    }

    private void actualizarCamposPorTipo(String tipo) {
        ocultarCamposSubtipo();
        if (Poda.TIPO.equals(tipo)) {
            lblPlantas.setVisible(true);
            txtPlantas.setVisible(true);
            lblAltura.setVisible(true);
            cbAltura.setVisible(true);
        } else if ("Riego".equals(tipo)) {
            lblSistema.setVisible(true);
            cbSistema.setVisible(true);
            lblSector.setVisible(true);
            cbSector.setVisible(true);
        }
    }

    private void ocultarCamposSubtipo() {
        lblPlantas.setVisible(false);
        txtPlantas.setVisible(false);
        lblAltura.setVisible(false);
        cbAltura.setVisible(false);
        lblSistema.setVisible(false);
        cbSistema.setVisible(false);
        lblSector.setVisible(false);
        cbSector.setVisible(false);
    }

    private int leerEntero(String texto, String mensajeError) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private void mostrarError(String mensaje) {
        lblMensaje.setStyle("-fx-padding: 8 10 8 10; -fx-background-color: #fbeeee; -fx-border-color: #e0a3a3; -fx-text-fill: #8a1f1f;");
        lblMensaje.setText(mensaje);
    }

    private void cerrarVentana() {
        ((Stage) btnCancelar.getScene().getWindow()).close();
    }
}