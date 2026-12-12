package cl.duoc.microfix.microfix_eft.controller;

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

import java.util.ArrayList;
import java.util.List;

// Controlador principal de la vista JavaFX de MicroFix.
// Qué hace: recibe las acciones del usuario desde microfix-view.fxml, valida conversiones
// numéricas y reglas de negocio usando try / catch, y actualiza la tabla y los indicadores.
// Cómo lo hace: vincula los controles gráficos mediante @FXML, delega toda la lógica al
// objeto GestorMicroFix y usa ObservableList para sincronizar la TableView.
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
    private final ObservableList<EquipoComputo> listaObservableEquipos = FXCollections.observableArrayList();

    // Método de inicialización ejecutado automáticamente por JavaFX al cargar el FXML.
    // Qué hace: configura todos los ComboBox, enlaza las columnas de la TableView,
    // activa el cambio dinámico de formulario y carga datos de ejemplo iniciales.
    // Cómo lo hace: invoca métodos auxiliares privados para mantener ordenado el arranque.
    @FXML
    public void initialize() {
        configurarCombos();
        configurarTabla();
        configurarCambioTipoEquipo();
        cargarDatosDemo();
        refrescarTablaYTotal(gestor.getEquipos());
    }

    // Llena las listas desplegables (ComboBox) con las constantes del modelo.
    // Qué hace: carga tipos de equipo, servicios, estados de batería, formatos de gabinete y filtros.
    // Cómo lo hace: utiliza FXCollections.observableArrayList(...) tomando las listas inmodificables
    // definidas en EquipoComputo, Notebook y ComputadorEscritorio (sin usar enum).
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

    // Configura cómo cada columna de la tabla obtiene su texto desde EquipoComputo.
    // Qué hace: define qué dato muestra cada columna (código, tipo, marca/modelo, cliente, servicio, estado y costo).
    // Cómo lo hace: asigna setCellValueFactory con SimpleStringProperty sobre cada celda para evitar
    // errores de reflexión con module-info.java y aplicar polimorfismo en getTipoEquipo() y calcularCostoMantencion().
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

    // Muestra u oculta los campos según si se selecciona Notebook o ComputadorEscritorio.
    // Qué hace: alterna entre el panel boxNotebook y boxEscritorio cuando cambia cmbTipoEquipo.
    // Cómo lo hace: agrega un listener en valueProperty() que ajusta setVisible(...) y setManaged(...).
    private void configurarCambioTipoEquipo() {
        cmbTipoEquipo.valueProperty().addListener((obs, anterior, nuevo) -> {
            boolean esNotebook = "Notebook".equals(nuevo);
            boxNotebook.setVisible(esNotebook);
            boxNotebook.setManaged(esNotebook);
            boxEscritorio.setVisible(!esNotebook);
            boxEscritorio.setManaged(!esNotebook);
        });
    }

    // Carga dos órdenes de prueba iniciales para visualizar la tabla al abrir la app.
    // Qué hace: registra un Notebook y un ComputadorEscritorio de ejemplo en el gestor.
    // Cómo lo hace: crea los objetos dentro de un bloque try / catch para manejar ValidacionException.
    private void cargarDatosDemo() {
        try {
            Cliente c1 = new Cliente("18456321-7", "Camila Soto", "987654321");
            Notebook nb = new Notebook(
                    "MF-0001", "Lenovo", "ThinkPad T14", 2022,
                    EquipoComputo.SERVICIO_MANTENCION, c1, 14.0, true, Notebook.BATERIA_OPTIMA
            );
            gestor.registrarEquipo(nb);

            Cliente c2 = new Cliente("16987452-K", "Matias Rojas", "912345678");
            ComputadorEscritorio pc = new ComputadorEscritorio(
                    "MF-0002", "ASUS", "ROG Strix", 2023,
                    EquipoComputo.SERVICIO_REPARACION_HW, c2,
                    ComputadorEscritorio.GABINETE_ATX_TORRE, true, true
            );
            gestor.registrarEquipo(pc);
        } catch (ValidacionException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error en datos iniciales", e.getMessage());
        }
    }

    // Maneja el clic en el botón "Registrar Orden".
    // Qué hace: lee el formulario, reutiliza o crea el Cliente, instancia Notebook o
    // ComputadorEscritorio según corresponda, lo registra en el gestor y actualiza la tabla.
    // Cómo lo hace: envuelve todo el proceso en try / catch para atrapar NumberFormatException
    // (si año o pantalla no son números) y ValidacionException (si falla una regla del modelo).
    @FXML
    private void handleRegistrarOrden() {
        try {
            String rut = txtRut.getText();
            Cliente cliente = gestor.buscarClientePorRut(rut);
            if (cliente == null) {
                cliente = new Cliente(rut, txtNombreCliente.getText(), txtTelefono.getText());
            }

            String tipoSeleccionado = cmbTipoEquipo.getValue();
            String codigo = txtCodigoOrden.getText();
            String marca = txtMarca.getText();
            String modelo = txtModelo.getText();
            int anio = Integer.parseInt(txtAnioCompra.getText().trim());
            String servicio = cmbTipoServicio.getValue();

            EquipoComputo nuevoEquipo;
            if ("Notebook".equals(tipoSeleccionado)) {
                double pantalla = Double.parseDouble(txtPantalla.getText().trim());
                nuevoEquipo = new Notebook(
                        codigo, marca, modelo, anio, servicio, cliente,
                        pantalla, chkCargador.isSelected(), cmbEstadoBateria.getValue()
                );
            } else {
                nuevoEquipo = new ComputadorEscritorio(
                        codigo, marca, modelo, anio, servicio, cliente,
                        cmbGabinete.getValue(), chkRefrigLiquida.isSelected(), chkGpuDedicada.isSelected()
                );
            }

            gestor.registrarEquipo(nuevoEquipo);
            refrescarTablaYTotal(gestor.getEquipos());
            handleLimpiarFormulario();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Orden Registrada",
                    "Orden " + nuevoEquipo.getCodigoOrden() + " registrada correctamente.\n"
                            + nuevoEquipo.generarDetalleGarantia());

        } catch (NumberFormatException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Formato Numérico Inválido",
                    "El año de compra debe ser un entero y las pulgadas un número válido (ej: 15.6).");
        } catch (ValidacionException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Error de Validación", e.getMessage());
        }
    }

    // Maneja el clic en "Avanzar Estado Seleccionado".
    // Qué hace: avanza al siguiente estado secuencial la orden seleccionada en la tabla.
    // Cómo lo hace: obtiene getSelectionModel().getSelectedItem(), llama a gestor.avanzarEstadoEquipo(...)
    // dentro de try / catch y refresca la tabla con tblEquipos.refresh().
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
            tblEquipos.refresh();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Estado Actualizado",
                    "La orden " + seleccionado.getCodigoOrden() + " avanzó a: " + nuevoEstado);
        } catch (ValidacionException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "No se puede avanzar", e.getMessage());
        }
    }

    // Muestra el detalle de garantía de la orden seleccionada.
    // Qué hace: despliega una ventana emergente con los días y condiciones de garantía del equipo.
    // Cómo lo hace: toma el equipo seleccionado de la tabla y llama a generarDetalleGarantia()
    // definido en la interfaz Garantizable.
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

    // Filtra la tabla combinando estado y tipo seleccionados.
    // Qué hace: muestra en la TableView solo los equipos que cumplen ambos filtros activos.
    // Cómo lo hace: solicita al gestor los equipos filtrados por estado y luego descarta los que
    // no coincidan con cmbFiltroTipo si este no está en "Todos".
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

    // Restablece los filtros a "Todos" y muestra todas las órdenes.
    // Qué hace: limpia los filtros activos de la vista.
    // Cómo lo hace: asigna "Todos" a ambos ComboBox de filtro y recarga todos los equipos del gestor.
    @FXML
    private void handleRestablecerFiltros() {
        cmbFiltroEstado.setValue("Todos");
        cmbFiltroTipo.setValue("Todos");
        refrescarTablaYTotal(gestor.getEquipos());
    }

    // Limpia todas las cajas de texto y casillas del formulario de ingreso.
    // Qué hace: deja el formulario listo para ingresar una nueva orden.
    // Cómo lo hace: ejecuta clear() en los TextField y desmarca los CheckBox.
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

    // Actualiza la lista visible en la tabla y el indicador superior de ingresos totales.
    // Qué hace: sincroniza la TableView y el Label lblTotalIngresos tras cualquier cambio.
    // Cómo lo hace: reemplaza los elementos de listaObservableEquipos y consulta gestor.calcularTotalIngresos().
    private void refrescarTablaYTotal(List<EquipoComputo> lista) {
        listaObservableEquipos.setAll(lista);
        lblTotalIngresos.setText("Total Ingresos: $" + gestor.calcularTotalIngresos());
    }

    // Método auxiliar reutilizable para mostrar mensajes emergentes al usuario.
    // Qué hace: despliega un cuadro de diálogo JavaFX con título y mensaje claro.
    // Cómo lo hace: instancia Alert con el tipo recibido, quita el encabezado extra y llama a showAndWait().
    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}