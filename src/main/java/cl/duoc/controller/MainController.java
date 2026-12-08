package cl.duoc.controller;

import cl.duoc.dao.OrdenJardineriaDaoMySQL;
import cl.duoc.dao.PersistenciaException;
import cl.duoc.dao.SolicitanteDaoMySQL;
import cl.duoc.model.OrdenJardineria;
import cl.duoc.repository.Repository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Locale;

public class MainController {

    private final Repository repository = new Repository(
            new OrdenJardineriaDaoMySQL(),
            new SolicitanteDaoMySQL()
    );

    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");

    private ObservableList<OrdenJardineria> listaOrdenes;
    private FilteredList<OrdenJardineria> listaFiltrada;

    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cbFiltroTipo;

    @FXML private TableView<OrdenJardineria> tabla;
    @FXML private TableColumn<OrdenJardineria, String> colCodigo;
    @FXML private TableColumn<OrdenJardineria, String> colTipo;
    @FXML private TableColumn<OrdenJardineria, String> colSolicitante;
    @FXML private TableColumn<OrdenJardineria, String> colEstado;
    @FXML private TableColumn<OrdenJardineria, String> colValor;

    @FXML private Button btnEditar;
    @FXML private Button btnEliminar;
    @FXML private Button btnAvanzarEstado;

    @FXML private Label lblMensaje;

    @FXML
    private void initialize() {
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colSolicitante.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getSolicitante().toString()));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado()));
        colValor.setCellValueFactory(c -> new SimpleStringProperty(
                String.format(LOCALE_CL, "$%,.0f", c.getValue().calcularValor())));

        tabla.getSelectionModel().selectedItemProperty().addListener((obs, anterior, actual) -> {
            boolean haySeleccion = actual != null;
            boolean finalizada = haySeleccion && "Finalizada".equals(actual.getEstado());
            btnEditar.setDisable(!haySeleccion || finalizada);
            btnEliminar.setDisable(!haySeleccion || finalizada);
            btnAvanzarEstado.setDisable(!haySeleccion || finalizada);
        });

        txtBuscar.textProperty().addListener((obs, anterior, actual) -> aplicarFiltro());
        cbFiltroTipo.valueProperty().addListener((obs, anterior, actual) -> aplicarFiltro());

        cargarTabla();
    }

    @FXML
    private void onRegistrar() {
        abrirFormulario(null);
    }

    @FXML
    private void onEditar() {
        OrdenJardineria seleccionada = tabla.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Selecciona una solicitud de la tabla para editar.");
            return;
        }
        abrirFormulario(seleccionada);
    }

    @FXML
    private void onEliminar() {
        OrdenJardineria seleccionada = tabla.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Selecciona una solicitud de la tabla para eliminar.");
            return;
        }
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("¿Eliminar la solicitud " + seleccionada.getCodigo() + "?");
        confirmacion.setContentText("Esta acción no se puede deshacer.");
        confirmacion.showAndWait().ifPresent(respuesta -> {
            if (respuesta == ButtonType.OK) {
                try {
                    repository.eliminarOrden(seleccionada);
                    cargarTabla();
                    mostrarExito("Solicitud " + seleccionada.getCodigo() + " eliminada correctamente.");
                } catch (PersistenciaException e) {
                    mostrarError(e.getMessage());
                }
            }
        });
    }

    @FXML
    private void onAvanzarEstado() {
        OrdenJardineria seleccionada = tabla.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Selecciona una solicitud de la tabla para avanzar su estado.");
            return;
        }
        try {
            if ("Pendiente".equals(seleccionada.getEstado())) {
                seleccionada.setEstado("En proceso");
            } else if ("En proceso".equals(seleccionada.getEstado())) {
                seleccionada.setEstado("Finalizada");
            }
            repository.actualizarOrden(seleccionada);
            cargarTabla();
            mostrarExito("Estado de " + seleccionada.getCodigo() + " actualizado correctamente.");
        } catch (IllegalArgumentException | PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    private void abrirFormulario(OrdenJardineria orden) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/duoc/view/form-view.fxml"));
            Stage stage = new Stage();
            stage.setScene(new Scene(loader.load()));
            stage.setTitle(orden == null ? "Registrar solicitud" : "Editar solicitud");
            stage.initModality(Modality.APPLICATION_MODAL);

            FormController formController = loader.getController();
            formController.setRepository(repository);
            formController.setOrdenEnEdicion(orden);
            formController.setOnGuardado(this::cargarTabla);

            stage.showAndWait();
        } catch (IOException e) {
            mostrarError("No se pudo abrir el formulario: " + e.getMessage());
        }
    }

    private void cargarTabla() {
        try {
            listaOrdenes = FXCollections.observableArrayList(repository.listarOrdenes());
            listaFiltrada = new FilteredList<>(listaOrdenes, p -> true);
            tabla.setItems(listaFiltrada);
            aplicarFiltro();
            tabla.getSelectionModel().clearSelection();
            btnEditar.setDisable(true);
            btnEliminar.setDisable(true);
            btnAvanzarEstado.setDisable(true);
        } catch (PersistenciaException e) {
            mostrarError("Error al cargar las solicitudes: " + e.getMessage());
        }
    }

    private void aplicarFiltro() {
        if (listaFiltrada == null) return;
        String buscar = txtBuscar.getText().toLowerCase().trim();
        String tipo = cbFiltroTipo.getValue();

        listaFiltrada.setPredicate(orden -> {
            boolean coincideBuscar = buscar.isEmpty()
                    || orden.getCodigo().toLowerCase().contains(buscar)
                    || orden.getSolicitante().getNombre().toLowerCase().contains(buscar);
            boolean coincideTipo = tipo == null || "Todos".equals(tipo)
                    || orden.getTipo().equals(tipo);
            return coincideBuscar && coincideTipo;
        });
    }

    private void mostrarExito(String mensaje) {
        mostrarMensaje(mensaje, "#eef5ec", "#a9cfa1", "#1e4620");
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