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
import javafx.scene.control.Alert;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MicroFixController {

    // Controles de Cliente
    @FXML private TextField txtRut;
    @FXML private TextField txtNombreCliente;
    @FXML private TextField txtTelefono;

    // Controles comunes de Equipo
    @FXML private ComboBox<String> cmbTipoEquipo;
    @FXML private TextField txtCodigoOrden;
    @FXML private TextField txtMarca;
    @FXML private TextField txtModelo;
    @FXML private TextField txtAnioCompra;
    @FXML private ComboBox<String> cmbTipoServicio;

    // Controles específicos de Notebook
    @FXML private VBox boxNotebook;
    @FXML private TextField txtPantalla;
    @FXML private ComboBox<String> cmbEstadoBateria;
    @FXML private CheckBox chkCargador;

    // Controles específicos de Computador de Escritorio
    @FXML private VBox boxEscritorio;
    @FXML private ComboBox<String> cmbGabinete;
    @FXML private CheckBox chkRefrigLiquida;
    @FXML private CheckBox chkGpuDedicada;

    // Controles de filtro, tabla e ingresos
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
    @FXML private Label lblTotalIngresos;

    private final GestorMicroFix gestor = new GestorMicroFix();
    private final ClienteDAO clienteDAO = new ClienteDAO();
    private final NotebookDAO notebookDAO = new NotebookDAO();
    private final ComputadorEscritorioDAO escritorioDAO = new ComputadorEscritorioDAO();
    private final ObservableList<EquipoComputo> listaObservableEquipos = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        configurarCombos();
        configurarTabla();
        configurarCambioTipoEquipo();
        cargarEquiposDesdeBD();
    }

    private void configurarCombos() {
        cmbTipoEquipo.setItems(FXCollections.observableArrayList("Notebook", "ComputadorEscritorio"));
        cmbTipoEquipo.setValue("Notebook");

        cmbTipoServicio.setItems(FXCollections.observableArrayList(EquipoComputo.TIPOS_SERVICIO));
        cmbTipoServicio.setValue(EquipoComputo.SERVICIO_MANTENCION);

        cmbEstadoBateria.setItems(FXCollections.observableArrayList(Notebook.ESTADOS_BATERIA));
        cmbEstadoBateria.setValue(Notebook.BATERIA_OPTIMA);

        cmbGabinete.setItems(FXCollections.observableArrayList(ComputadorEscritorio.FORMATOS_GABINETE));
        cmbGabinete.setValue(ComputadorEscritorio.GABINETE_ATX_TORRE);

        List<String> opcionesEstado = new ArrayList<>();
        opcionesEstado.add("Todos");
        opcionesEstado.addAll(EquipoComputo.ESTADOS_ORDENADOS);
        cmbFiltroEstado.setItems(FXCollections.observableArrayList(opcionesEstado));
        cmbFiltroEstado.setValue("Todos");

        cmbFiltroTipo.setItems(FXCollections.observableArrayList("Todos", "Notebook", "ComputadorEscritorio"));
        cmbFiltroTipo.setValue("Todos");
    }

    private void configurarTabla() {
        colCodigo.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getCodigoOrden()));
        colTipo.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getTipoEquipo()));
        colEquipo.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getMarca() + " " + data.getValue().getModelo()));
        colCliente.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getCliente().toString()));
        colServicio.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getTipoServicio()));
        colEstado.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getEstado()));
        colCosto.setCellValueFactory(data -> new SimpleStringProperty(
                "$" + data.getValue().calcularCostoMantencion()));

        tblEquipos.setItems(listaObservableEquipos);
    }

    private void configurarCambioTipoEquipo() {
        cmbTipoEquipo.valueProperty().addListener((obs, anterior, nuevo) -> {
            boolean esNotebook = "Notebook".equals(nuevo);
            boxNotebook.setVisible(esNotebook);
            boxNotebook.setManaged(esNotebook);
            boxEscritorio.setVisible(!esNotebook);
            boxEscritorio.setManaged(!esNotebook);
        });
    }

    // Lee notebooks y computadores de escritorio desde Oracle Cloud y sincroniza el gestor.
    private void cargarEquiposDesdeBD() {
        try {
            List<EquipoComputo> desdeBD = new ArrayList<>();
            desdeBD.addAll(notebookDAO.listarTodos());
            desdeBD.addAll(escritorioDAO.listarTodos());

            gestor.getEquipos().clear();
            for (EquipoComputo eq : desdeBD) {
                gestor.registrarEquipo(eq);
            }
            refrescarTablaYTotal(gestor.getEquipos());
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos",
                    "No se pudieron cargar las órdenes desde Oracle Cloud: " + e.getMessage());
        } catch (ValidacionException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Error de Validación", e.getMessage());
        }
    }

    @FXML
    private void handleRegistrarOrden() {
        try {
            String rut = txtRut.getText().trim();
            Cliente cliente = clienteDAO.buscarPorRut(rut);
            if (cliente == null) {
                cliente = new Cliente(rut, txtNombreCliente.getText().trim(), txtTelefono.getText().trim());
            }

            String tipoSeleccionado = cmbTipoEquipo.getValue();
            String codigo = txtCodigoOrden.getText().trim();
            String marca = txtMarca.getText().trim();
            String modelo = txtModelo.getText().trim();
            int anio = Integer.parseInt(txtAnioCompra.getText().trim());
            String servicio = cmbTipoServicio.getValue();

            EquipoComputo nuevoEquipo;
            if ("Notebook".equals(tipoSeleccionado)) {
                double pantalla = Double.parseDouble(txtPantalla.getText().trim());
                nuevoEquipo = new Notebook(
                        codigo, marca, modelo, anio, servicio, cliente,
                        pantalla, chkCargador.isSelected(), cmbEstadoBateria.getValue()
                );
                clienteDAO.insertarSiNoExiste(cliente);
                notebookDAO.insertar((Notebook) nuevoEquipo);
            } else {
                nuevoEquipo = new ComputadorEscritorio(
                        codigo, marca, modelo, anio, servicio, cliente,
                        cmbGabinete.getValue(), chkRefrigLiquida.isSelected(), chkGpuDedicada.isSelected()
                );
                clienteDAO.insertarSiNoExiste(cliente);
                escritorioDAO.insertar((ComputadorEscritorio) nuevoEquipo);
            }

            gestor.registrarEquipo(nuevoEquipo);
            refrescarTablaYTotal(gestor.getEquipos());
            handleLimpiarFormulario();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Orden Registrada",
                    "Orden " + nuevoEquipo.getCodigoOrden() + " guardada en Oracle Cloud.\n"
                            + nuevoEquipo.generarDetalleGarantia());

        } catch (NumberFormatException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Formato Numérico Inválido",
                    "El año de compra debe ser un entero y las pulgadas un número válido (ej: 15.6).");
        } catch (ValidacionException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Error de Validación", e.getMessage());
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos",
                    "No se pudo guardar en Oracle Cloud: " + e.getMessage());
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
            tblEquipos.refresh();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Estado Actualizado",
                    "La orden " + seleccionado.getCodigoOrden() + " avanzó a: " + nuevoEstado);
        } catch (ValidacionException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "No se puede avanzar", e.getMessage());
        } catch (SQLException e) {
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

        mostrarAlerta(Alert.AlertType.INFORMATION, "Detalle de Garantía - " + seleccionado.getCodigoOrden(),
                seleccionado.generarDetalleGarantia()
                        + "\nCosto total del servicio: $" + seleccionado.calcularCostoMantencion());
    }

    @FXML
    private void handleFiltrar() {
        String estado = cmbFiltroEstado.getValue();
        String tipo = cmbFiltroTipo.getValue();

        List<EquipoComputo> filtradosPorEstado = gestor.filtrarPorEstado(estado);
        List<EquipoComputo> resultadoFinal = new ArrayList<>();

        for (EquipoComputo eq : filtradosPorEstado) {
            if (tipo == null || tipo.equals("Todos") || eq.getTipoEquipo().equals(tipo)) {
                resultadoFinal.add(eq);
            }
        }

        listaObservableEquipos.setAll(resultadoFinal);
    }

    @FXML
    private void handleRestablecerFiltros() {
        cmbFiltroEstado.setValue("Todos");
        cmbFiltroTipo.setValue("Todos");
        refrescarTablaYTotal(gestor.getEquipos());
    }

    @FXML
    private void handleLimpiarFormulario() {
        txtRut.clear();
        txtNombreCliente.clear();
        txtTelefono.clear();
        txtCodigoOrden.clear();
        txtMarca.clear();
        txtModelo.clear();
        txtAnioCompra.clear();
        txtPantalla.clear();
        chkCargador.setSelected(false);
        chkRefrigLiquida.setSelected(false);
        chkGpuDedicada.setSelected(false);
    }

    private void refrescarTablaYTotal(List<EquipoComputo> lista) {
        listaObservableEquipos.setAll(lista);
        lblTotalIngresos.setText("Total Ingresos: $" + gestor.calcularTotalIngresos());
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}