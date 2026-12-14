package cl.duoc.microfix.microfix_eft.controller;

import cl.duoc.microfix.microfix_eft.dao.ClienteDAO;
import cl.duoc.microfix.microfix_eft.dao.ComputadorEscritorioDAO;
import cl.duoc.microfix.microfix_eft.dao.NotebookDAO;
import cl.duoc.microfix.microfix_eft.exception.ValidacionException;
import cl.duoc.microfix.microfix_eft.model.Cliente;
import cl.duoc.microfix.microfix_eft.model.ComputadorEscritorio;
import cl.duoc.microfix.microfix_eft.model.EquipoComputo;
import cl.duoc.microfix.microfix_eft.model.Notebook;
import cl.duoc.microfix.microfix_eft.service.GestorMicroFix;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public class MicroFixController {

    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cmbFiltroEstado;
    @FXML private ComboBox<String> cmbFiltroTipo;
    @FXML private TableView<EquipoComputo> tblEquipos;
    @FXML private TableColumn<EquipoComputo, String> colCodigo;
    @FXML private TableColumn<EquipoComputo, String> colTipo;
    @FXML private TableColumn<EquipoComputo, String> colEquipo;
    @FXML private TableColumn<EquipoComputo, String> colCliente;
    @FXML private TableColumn<EquipoComputo, String> colServicio;
    @FXML private TableColumn<EquipoComputo, String> colEstado;
    @FXML private TableColumn<EquipoComputo, String> colCosto;
    @FXML private Label lblCantidadEquipos;
    @FXML private Label lblTotalIngresos;

    private final GestorMicroFix gestor = new GestorMicroFix();
    private final ClienteDAO clienteDAO = new ClienteDAO();
    private final NotebookDAO notebookDAO = new NotebookDAO();
    private final ComputadorEscritorioDAO escritorioDAO = new ComputadorEscritorioDAO();
    private final ObservableList<EquipoComputo> listaObservableEquipos = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        configurarCombos();
        configurarBusquedaEnTiempoReal();
        configurarTabla();
        cargarEquiposDesdeBD();
    }

    private void configurarCombos() {
        List<String> opcionesEstado = new ArrayList<>();
        opcionesEstado.add("Todos");
        if (EquipoComputo.ESTADOS_ORDENADOS != null) {
            opcionesEstado.addAll(EquipoComputo.ESTADOS_ORDENADOS);
        }
        cmbFiltroEstado.setItems(FXCollections.observableArrayList(opcionesEstado));
        cmbFiltroEstado.setValue("Todos");

        cmbFiltroTipo.setItems(FXCollections.observableArrayList("Todos", "Notebook", "ComputadorEscritorio"));
        cmbFiltroTipo.setValue("Todos");
    }

    private void configurarBusquedaEnTiempoReal() {
        if (txtBuscar != null) {
            txtBuscar.textProperty().addListener((obs, oldVal, newVal) -> aplicarFiltrosYActualizarTotal());
        }
    }

    private void configurarTabla() {
        colCodigo.setCellValueFactory(data -> new SimpleStringProperty(
                seguroTexto(data.getValue().getCodigoOrden())));
        colTipo.setCellValueFactory(data -> new SimpleStringProperty(
                seguroTexto(data.getValue().getTipoEquipo())));
        colEquipo.setCellValueFactory(data -> new SimpleStringProperty(
                seguroTexto(data.getValue().getMarca()) + " " + seguroTexto(data.getValue().getModelo())));
        colCliente.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getCliente() != null ? data.getValue().getCliente().toString() : "Sin cliente"));
        colServicio.setCellValueFactory(data -> new SimpleStringProperty(
                seguroTexto(data.getValue().getTipoServicio())));
        colEstado.setCellValueFactory(data -> new SimpleStringProperty(
                seguroTexto(data.getValue().getEstado())));
        colCosto.setCellValueFactory(data -> new SimpleStringProperty(
                formatearPesos(data.getValue().calcularCostoMantencion())));

        tblEquipos.setItems(listaObservableEquipos);
    }

    private void cargarEquiposDesdeBD() {
        try {
            List<EquipoComputo> desdeBD = new ArrayList<>();
            desdeBD.addAll(notebookDAO.listarTodos());
            desdeBD.addAll(escritorioDAO.listarTodos());
            desdeBD.sort(Comparator.comparing(
                    eq -> seguroTexto(eq.getCodigoOrden()),
                    String.CASE_INSENSITIVE_ORDER));

            gestor.limpiarTodo();
            for (EquipoComputo eq : desdeBD) {
                gestor.registrarEquipo(eq);
            }
            aplicarFiltrosYActualizarTotal();
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos",
                    "No se pudieron cargar las órdenes desde Oracle Cloud: " + e.getMessage());
        } catch (ValidacionException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Error de Validación", e.getMessage());
        }
    }

    @FXML
    private void handleNuevaOrden() {
        abrirFormularioEquipo(null);
    }

    @FXML
    private void handleEditarEquipo() {
        EquipoComputo seleccionado = tblEquipos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Sin Selección",
                    "Seleccione una orden en la tabla para editarla.");
            return;
        }
        abrirFormularioEquipo(seleccionado);
    }

    private void abrirFormularioEquipo(EquipoComputo equipoEnEdicion) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/cl/duoc/microfix/microfix_eft/view/formulario_equipo.fxml"));
            Parent root = loader.load();

            FormularioEquipoController controller = loader.getController();
            controller.inicializarDatos(
                    gestor,
                    clienteDAO,
                    notebookDAO,
                    escritorioDAO,
                    equipoEnEdicion,
                    this::cargarEquiposDesdeBD
            );

            Stage stage = new Stage();
            stage.setTitle(equipoEnEdicion == null
                    ? "Nueva Orden"
                    : "Editar Orden - " + seguroTexto(equipoEnEdicion.getCodigoOrden()));
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);
            if (tblEquipos.getScene() != null && tblEquipos.getScene().getWindow() != null) {
                stage.initOwner(tblEquipos.getScene().getWindow());
            }
            stage.showAndWait();
        } catch (IOException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Vista",
                    "No se pudo abrir el formulario de equipo: " + e.getMessage());
        }
    }

    @FXML
    private void handleEliminarEquipo() {
        EquipoComputo seleccionado = tblEquipos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Sin Selección",
                    "Seleccione una orden en la tabla para eliminarla.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar Eliminación");
        confirmacion.setHeaderText(null);
        confirmacion.setContentText("¿Desea eliminar la orden " + seguroTexto(seleccionado.getCodigoOrden())
                + " (" + seguroTexto(seleccionado.getMarca()) + " " + seguroTexto(seleccionado.getModelo()) + ") de Oracle Cloud?");

        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isEmpty() || respuesta.get() != ButtonType.OK) {
            return;
        }

        try {
            if (seleccionado instanceof Notebook) {
                notebookDAO.eliminarPorCodigo(seleccionado.getCodigoOrden());
            } else if (seleccionado instanceof ComputadorEscritorio) {
                escritorioDAO.eliminarPorCodigo(seleccionado.getCodigoOrden());
            }
            cargarEquiposDesdeBD();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Orden Eliminada",
                    "La orden " + seguroTexto(seleccionado.getCodigoOrden()) + " fue eliminada correctamente.");
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos",
                    "No se pudo eliminar la orden en Oracle Cloud: " + e.getMessage());
        }
    }

    @FXML
    private void handleAvanzarEstado() {
        EquipoComputo seleccionado = tblEquipos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Sin Selección",
                    "Seleccione una orden en la tabla para avanzar su estado.");
            return;
        }

        try {
            String nuevoEstado = gestor.avanzarEstadoEquipo(seleccionado.getCodigoOrden());
            if (seleccionado instanceof Notebook) {
                notebookDAO.actualizarEstado(seleccionado.getCodigoOrden(), nuevoEstado);
            } else if (seleccionado instanceof ComputadorEscritorio) {
                escritorioDAO.actualizarEstado(seleccionado.getCodigoOrden(), nuevoEstado);
            }
            aplicarFiltrosYActualizarTotal();
            tblEquipos.refresh();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Estado Actualizado",
                    "La orden " + seguroTexto(seleccionado.getCodigoOrden()) + " avanzó a: " + nuevoEstado);
        } catch (ValidacionException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "No se puede avanzar", e.getMessage());
        } catch (SQLException e) {
            cargarEquiposDesdeBD();
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos",
                    "No se pudo actualizar el estado en Oracle Cloud: " + e.getMessage());
        }
    }

    @FXML
    private void handleVerGarantia() {
        EquipoComputo seleccionado = tblEquipos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Sin Selección",
                    "Seleccione una orden en la tabla para consultar su garantía.");
            return;
        }

        mostrarAlerta(Alert.AlertType.INFORMATION, "Detalle de Garantía - " + seguroTexto(seleccionado.getCodigoOrden()),
                seleccionado.generarDetalleGarantia()
                        + "\nCosto total del servicio: " + formatearPesos(seleccionado.calcularCostoMantencion()));
    }

    @FXML
    private void handleFiltrar() {
        aplicarFiltrosYActualizarTotal();
    }

    @FXML
    private void handleRestablecerFiltros() {
        if (txtBuscar != null) {
            txtBuscar.clear();
        }
        cmbFiltroEstado.setValue("Todos");
        cmbFiltroTipo.setValue("Todos");
        aplicarFiltrosYActualizarTotal();
    }

    private void aplicarFiltrosYActualizarTotal() {
        String estado = cmbFiltroEstado.getValue();
        String tipoFiltro = normalizarTipoEquipo(cmbFiltroTipo.getValue());
        String textoBusqueda = (txtBuscar == null || txtBuscar.getText() == null)
                ? ""
                : txtBuscar.getText().trim().toLowerCase();

        List<EquipoComputo> filtradosPorEstado = gestor.filtrarPorEstado(estado);
        List<EquipoComputo> resultadoFinal = new ArrayList<>();

        for (EquipoComputo eq : filtradosPorEstado) {
            String tipoEquipo = normalizarTipoEquipo(eq.getTipoEquipo());
            boolean coincideTipo = tipoFiltro == null
                    || tipoFiltro.equalsIgnoreCase("Todos")
                    || (tipoEquipo != null && tipoEquipo.equalsIgnoreCase(tipoFiltro));

            Cliente cli = eq.getCliente();
            String codigo = seguroTexto(eq.getCodigoOrden()).toLowerCase();
            String rut = (cli != null ? seguroTexto(cli.getRut()) : "").toLowerCase();
            String nombre = (cli != null ? seguroTexto(cli.getNombreCompleto()) : "").toLowerCase();

            boolean coincideTexto = textoBusqueda.isEmpty()
                    || codigo.contains(textoBusqueda)
                    || rut.contains(textoBusqueda)
                    || nombre.contains(textoBusqueda);

            if (coincideTipo && coincideTexto) {
                resultadoFinal.add(eq);
            }
        }

        listaObservableEquipos.setAll(resultadoFinal);

        double totalVisible = resultadoFinal.stream()
                .mapToDouble(EquipoComputo::calcularCostoMantencion)
                .sum();

        if (lblCantidadEquipos != null) {
            lblCantidadEquipos.setText("Equipos: " + resultadoFinal.size());
        }
        lblTotalIngresos.setText("Total Ingresos: " + formatearPesos(totalVisible));
    }

    private String normalizarTipoEquipo(String tipo) {
        if (tipo == null) {
            return null;
        }
        String limpio = tipo.trim();
        if (limpio.equalsIgnoreCase("ComputadorEscritorio") || limpio.equalsIgnoreCase("Computador de Escritorio")) {
            return "ComputadorEscritorio";
        }
        if (limpio.equalsIgnoreCase("Notebook")) {
            return "Notebook";
        }
        return limpio;
    }

    private String seguroTexto(String valor) {
        return valor != null ? valor : "";
    }

    private String formatearPesos(double monto) {
        return String.format("$%,.0f", monto);
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}