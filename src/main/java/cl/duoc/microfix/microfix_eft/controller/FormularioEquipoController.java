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
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.sql.SQLException;

public class FormularioEquipoController {

    @FXML private Label lblTituloFormulario;
    @FXML private TextField txtRut;
    @FXML private TextField txtNombreCliente;
    @FXML private TextField txtTelefono;

    @FXML private ComboBox<String> cmbTipoEquipo;
    @FXML private TextField txtCodigoOrden;
    @FXML private TextField txtMarca;
    @FXML private TextField txtModelo;
    @FXML private TextField txtAnioCompra;
    @FXML private ComboBox<String> cmbTipoServicio;

    @FXML private VBox boxNotebook;
    @FXML private TextField txtPantalla;
    @FXML private ComboBox<String> cmbEstadoBateria;
    @FXML private CheckBox chkCargador;

    @FXML private VBox boxEscritorio;
    @FXML private ComboBox<String> cmbGabinete;
    @FXML private CheckBox chkRefrigLiquida;
    @FXML private CheckBox chkGpuDedicada;

    @FXML private Button btnGuardar;
    @FXML private Button btnLimpiar;

    private GestorMicroFix gestor;
    private ClienteDAO clienteDAO;
    private NotebookDAO notebookDAO;
    private ComputadorEscritorioDAO escritorioDAO;
    private EquipoComputo equipoEnEdicion;
    private Runnable onGuardarExitoso;

    @FXML
    public void initialize() {
        cmbTipoEquipo.getItems().setAll("Notebook", "ComputadorEscritorio");
        cmbTipoServicio.getItems().setAll(EquipoComputo.TIPOS_SERVICIO);
        cmbEstadoBateria.getItems().setAll(Notebook.ESTADOS_BATERIA);
        cmbGabinete.getItems().setAll(ComputadorEscritorio.FORMATOS_GABINETE);

        cmbTipoEquipo.valueProperty().addListener((obs, oldVal, newVal) -> actualizarPanelTipo(newVal));
        cmbTipoEquipo.setValue("Notebook");
        cmbTipoServicio.setValue(EquipoComputo.SERVICIO_MANTENCION);
        cmbEstadoBateria.setValue(Notebook.BATERIA_OPTIMA);
        cmbGabinete.setValue(ComputadorEscritorio.GABINETE_ATX_TORRE);
    }

    public void inicializarDatos(
            GestorMicroFix gestor,
            ClienteDAO clienteDAO,
            NotebookDAO notebookDAO,
            ComputadorEscritorioDAO escritorioDAO,
            EquipoComputo equipoEnEdicion,
            Runnable onGuardarExitoso
    ) {
        this.gestor = gestor;
        this.clienteDAO = clienteDAO;
        this.notebookDAO = notebookDAO;
        this.escritorioDAO = escritorioDAO;
        this.equipoEnEdicion = equipoEnEdicion;
        this.onGuardarExitoso = onGuardarExitoso;

        if (equipoEnEdicion != null) {
            lblTituloFormulario.setText("Editar Orden: " + equipoEnEdicion.getCodigoOrden());
            btnGuardar.setText("Guardar Cambios");
            btnLimpiar.setDisable(true);
            cargarDatosParaEdicion(equipoEnEdicion);
        } else {
            lblTituloFormulario.setText("Nueva Orden de Servicio");
            btnGuardar.setText("Registrar Orden");
            btnLimpiar.setDisable(false);
            txtCodigoOrden.setDisable(false);
            cmbTipoEquipo.setDisable(false);
        }
    }

    private void actualizarPanelTipo(String tipo) {
        boolean esNotebook = "Notebook".equals(tipo);
        if (boxNotebook != null) {
            boxNotebook.setVisible(esNotebook);
            boxNotebook.setManaged(esNotebook);
        }
        if (boxEscritorio != null) {
            boxEscritorio.setVisible(!esNotebook);
            boxEscritorio.setManaged(!esNotebook);
        }
    }

    private void cargarDatosParaEdicion(EquipoComputo equipo) {
        Cliente cliente = equipo.getCliente();
        if (cliente != null) {
            txtRut.setText(cliente.getRut());
            txtNombreCliente.setText(cliente.getNombreCompleto());
            txtTelefono.setText(cliente.getTelefono());
        }

        txtCodigoOrden.setText(equipo.getCodigoOrden());
        txtCodigoOrden.setDisable(true);

        txtMarca.setText(equipo.getMarca());
        txtModelo.setText(equipo.getModelo());
        txtAnioCompra.setText(String.valueOf(equipo.getAnioCompra()));
        cmbTipoServicio.setValue(equipo.getTipoServicio());

        if (equipo instanceof Notebook nb) {
            cmbTipoEquipo.setValue("Notebook");
            cmbTipoEquipo.setDisable(true);
            txtPantalla.setText(String.valueOf(nb.getTamanoPantallaPulgadas()));
            cmbEstadoBateria.setValue(nb.getEstadoBateria());
            chkCargador.setSelected(nb.isIncluyeCargador());
        } else if (equipo instanceof ComputadorEscritorio pc) {
            cmbTipoEquipo.setValue("ComputadorEscritorio");
            cmbTipoEquipo.setDisable(true);
            cmbGabinete.setValue(pc.getFormatoGabinete());
            chkRefrigLiquida.setSelected(pc.isRefrigeracionLiquida());
            chkGpuDedicada.setSelected(pc.isTarjetaGraficaDedicada());
        }
    }

    @FXML
    private void handleGuardarOrden() {
        try {
            validarCamposObligatorios();

            String anioTexto = textoSeguro(txtAnioCompra);
            int anio = Integer.parseInt(anioTexto);

            Cliente clienteForm = new Cliente(
                    textoSeguro(txtRut),
                    textoSeguro(txtNombreCliente),
                    textoSeguro(txtTelefono)
            );

            if (equipoEnEdicion == null) {
                registrarNuevaOrden(clienteForm, anio);
            } else {
                actualizarOrdenExistente(clienteForm, anio);
            }

            if (onGuardarExitoso != null) {
                onGuardarExitoso.run();
            }
            cerrarVentana();

        } catch (NumberFormatException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Dato numérico inválido",
                    "Verifique que el año de compra sea un entero válido y las pulgadas un número válido (ej: 15.6).");
        } catch (ValidacionException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validación", e.getMessage());
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error en Oracle Cloud", e.getMessage());
        }
    }

    private void validarCamposObligatorios() throws ValidacionException {
        if (textoSeguro(txtRut).isEmpty() || textoSeguro(txtNombreCliente).isEmpty()) {
            throw new ValidacionException("El RUT y el nombre del cliente son obligatorios.");
        }
        if (equipoEnEdicion == null && textoSeguro(txtCodigoOrden).isEmpty()) {
            throw new ValidacionException("El código de orden es obligatorio.");
        }
        if (textoSeguro(txtMarca).isEmpty() || textoSeguro(txtModelo).isEmpty()) {
            throw new ValidacionException("La marca y el modelo del equipo son obligatorios.");
        }
        if (textoSeguro(txtAnioCompra).isEmpty()) {
            throw new ValidacionException("El año de compra es obligatorio.");
        }
    }

    private void registrarNuevaOrden(Cliente clienteForm, int anio) throws ValidacionException, SQLException {
        String tipo = cmbTipoEquipo.getValue();
        EquipoComputo nuevoEquipo;

        if ("Notebook".equals(tipo)) {
            String pantallaTexto = textoSeguro(txtPantalla).replace(',', '.');
            if (pantallaTexto.isEmpty()) {
                throw new ValidacionException("El tamaño de pantalla en pulgadas es obligatorio.");
            }
            double pulgadas = Double.parseDouble(pantallaTexto);
            nuevoEquipo = new Notebook(
                    textoSeguro(txtCodigoOrden),
                    textoSeguro(txtMarca),
                    textoSeguro(txtModelo),
                    anio,
                    cmbTipoServicio.getValue(),
                    clienteForm,
                    pulgadas,
                    chkCargador.isSelected(),
                    cmbEstadoBateria.getValue()
            );
        } else {
            nuevoEquipo = new ComputadorEscritorio(
                    textoSeguro(txtCodigoOrden),
                    textoSeguro(txtMarca),
                    textoSeguro(txtModelo),
                    anio,
                    cmbTipoServicio.getValue(),
                    clienteForm,
                    cmbGabinete.getValue(),
                    chkRefrigLiquida.isSelected(),
                    chkGpuDedicada.isSelected()
            );
        }

        if (gestor != null) {
            gestor.validarEquipo(nuevoEquipo);
        }

        if (clienteDAO != null) {
            clienteDAO.insertarSiNoExiste(clienteForm);
        }
        if (nuevoEquipo instanceof Notebook nb && notebookDAO != null) {
            notebookDAO.insertar(nb);
        } else if (nuevoEquipo instanceof ComputadorEscritorio pc && escritorioDAO != null) {
            escritorioDAO.insertar(pc);
        }

        if (gestor != null) {
            gestor.registrarEquipo(nuevoEquipo);
        }
    }

    private void actualizarOrdenExistente(Cliente clienteForm, int anio) throws ValidacionException, SQLException {
        String codigoOriginal = equipoEnEdicion.getCodigoOrden();

        equipoEnEdicion.setMarca(textoSeguro(txtMarca));
        equipoEnEdicion.setModelo(textoSeguro(txtModelo));
        equipoEnEdicion.setAnioCompra(anio);
        equipoEnEdicion.setTipoServicio(cmbTipoServicio.getValue());
        equipoEnEdicion.setCliente(clienteForm);

        if (equipoEnEdicion instanceof Notebook nb) {
            String pantallaTexto = textoSeguro(txtPantalla).replace(',', '.');
            if (pantallaTexto.isEmpty()) {
                throw new ValidacionException("El tamaño de pantalla en pulgadas es obligatorio.");
            }
            double pulgadas = Double.parseDouble(pantallaTexto);
            nb.setTamanoPantallaPulgadas(pulgadas);
            nb.setEstadoBateria(cmbEstadoBateria.getValue());
            nb.setIncluyeCargador(chkCargador.isSelected());

            if (gestor != null) {
                gestor.validarEquipo(nb, codigoOriginal);
            }
            if (clienteDAO != null) {
                clienteDAO.insertarSiNoExiste(clienteForm);
                clienteDAO.actualizar(clienteForm);
            }
            if (notebookDAO != null) {
                notebookDAO.actualizar(nb);
            }

        } else if (equipoEnEdicion instanceof ComputadorEscritorio pc) {
            pc.setFormatoGabinete(cmbGabinete.getValue());
            pc.setRefrigeracionLiquida(chkRefrigLiquida.isSelected());
            pc.setTarjetaGraficaDedicada(chkGpuDedicada.isSelected());

            if (gestor != null) {
                gestor.validarEquipo(pc, codigoOriginal);
            }
            if (clienteDAO != null) {
                clienteDAO.insertarSiNoExiste(clienteForm);
                clienteDAO.actualizar(clienteForm);
            }
            if (escritorioDAO != null) {
                escritorioDAO.actualizar(pc);
            }
        }
    }

    @FXML
    private void handleLimpiarCampos() {
        txtRut.clear();
        txtNombreCliente.clear();
        txtTelefono.clear();
        if (equipoEnEdicion == null) {
            txtCodigoOrden.clear();
            txtCodigoOrden.setDisable(false);
            cmbTipoEquipo.setDisable(false);
        }
        txtMarca.clear();
        txtModelo.clear();
        txtAnioCompra.clear();
        txtPantalla.clear();
        chkCargador.setSelected(false);
        chkRefrigLiquida.setSelected(false);
        chkGpuDedicada.setSelected(false);
        cmbTipoEquipo.setValue("Notebook");
        cmbTipoServicio.setValue(EquipoComputo.SERVICIO_MANTENCION);
        cmbEstadoBateria.setValue(Notebook.BATERIA_OPTIMA);
        cmbGabinete.setValue(ComputadorEscritorio.GABINETE_ATX_TORRE);
    }

    @FXML
    private void handleCancelar() {
        cerrarVentana();
    }

    private void cerrarVentana() {
        Stage stage = (Stage) btnGuardar.getScene().getWindow();
        stage.close();
    }

    private String textoSeguro(TextField campo) {
        return (campo == null || campo.getText() == null) ? "" : campo.getText().trim();
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}