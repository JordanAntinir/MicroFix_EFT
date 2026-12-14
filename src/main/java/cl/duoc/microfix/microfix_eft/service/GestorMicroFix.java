package cl.duoc.microfix.microfix_eft.service;

import cl.duoc.microfix.microfix_eft.dao.ClienteDAO;
import cl.duoc.microfix.microfix_eft.dao.ComputadorEscritorioDAO;
import cl.duoc.microfix.microfix_eft.dao.IClienteDAO;
import cl.duoc.microfix.microfix_eft.dao.IComputadorEscritorioDAO;
import cl.duoc.microfix.microfix_eft.dao.INotebookDAO;
import cl.duoc.microfix.microfix_eft.dao.NotebookDAO;
import cl.duoc.microfix.microfix_eft.exception.ValidacionException;
import cl.duoc.microfix.microfix_eft.model.Cliente;
import cl.duoc.microfix.microfix_eft.model.ComputadorEscritorio;
import cl.duoc.microfix.microfix_eft.model.EquipoComputo;
import cl.duoc.microfix.microfix_eft.model.Notebook;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

public class GestorMicroFix {

    public static final int MAX_EQUIPOS_POR_CLIENTE = 4;
    public static final int MAX_NOTEBOOKS_ACTIVOS = 12;
    public static final int MAX_ESCRITORIOS_ACTIVOS = 8;

    private final IClienteDAO clienteDAO;
    private final INotebookDAO notebookDAO;
    private final IComputadorEscritorioDAO escritorioDAO;
    private final List<Cliente> clientes;
    private final List<EquipoComputo> equipos;

    public GestorMicroFix() {
        this(new ClienteDAO(), new NotebookDAO(), new ComputadorEscritorioDAO());
    }

    public GestorMicroFix(
            IClienteDAO clienteDAO,
            INotebookDAO notebookDAO,
            IComputadorEscritorioDAO escritorioDAO
    ) {
        this.clienteDAO = clienteDAO;
        this.notebookDAO = notebookDAO;
        this.escritorioDAO = escritorioDAO;
        this.clientes = new ArrayList<>();
        this.equipos = new ArrayList<>();
    }

    public void sincronizarDesdeBaseDatos() throws SQLException, ValidacionException {
        List<EquipoComputo> desdeBD = new ArrayList<>();
        desdeBD.addAll(notebookDAO.listarTodos());
        desdeBD.addAll(escritorioDAO.listarTodos());
        desdeBD.sort(Comparator.comparing(
                eq -> Objects.toString(eq.getCodigoOrden(), ""),
                String.CASE_INSENSITIVE_ORDER
        ));
        limpiarTodo();
        for (EquipoComputo eq : desdeBD) {
            registrarEquipo(eq);
        }
    }

    public void guardarNuevoEquipo(EquipoComputo nuevoEquipo) throws ValidacionException, SQLException {
        if (nuevoEquipo == null) {
            throw new ValidacionException("El equipo no puede ser nulo.");
        }
        validarEquipo(nuevoEquipo);
        Cliente dueno = nuevoEquipo.getCliente();
        clienteDAO.insertarSiNoExiste(dueno);
        if (nuevoEquipo instanceof Notebook nb) {
            notebookDAO.insertar(nb);
        } else if (nuevoEquipo instanceof ComputadorEscritorio pc) {
            escritorioDAO.insertar(pc);
        } else {
            throw new ValidacionException("Tipo de equipo no soportado.");
        }
        registrarEquipo(nuevoEquipo);
    }

    public void actualizarEquipoPersistido(EquipoComputo equipoEditado, String codigoOriginal)
            throws ValidacionException, SQLException {
        if (equipoEditado == null) {
            throw new ValidacionException("El equipo a actualizar no puede ser nulo.");
        }
        validarEquipo(equipoEditado, codigoOriginal);
        Cliente dueno = equipoEditado.getCliente();
        clienteDAO.insertarSiNoExiste(dueno);
        clienteDAO.actualizar(dueno);
        if (equipoEditado instanceof Notebook nb) {
            notebookDAO.actualizar(nb);
        } else if (equipoEditado instanceof ComputadorEscritorio pc) {
            escritorioDAO.actualizar(pc);
        } else {
            throw new ValidacionException("Tipo de equipo no soportado.");
        }
        sincronizarDesdeBaseDatos();
    }

    public void eliminarEquipoPersistido(EquipoComputo equipo) throws SQLException, ValidacionException {
        if (equipo == null || equipo.getCodigoOrden() == null || equipo.getCodigoOrden().isBlank()) {
            throw new ValidacionException("Debe seleccionar un equipo válido para eliminar.");
        }
        if (equipo instanceof Notebook) {
            notebookDAO.eliminarPorCodigo(equipo.getCodigoOrden());
        } else if (equipo instanceof ComputadorEscritorio) {
            escritorioDAO.eliminarPorCodigo(equipo.getCodigoOrden());
        } else {
            throw new SQLException("Tipo de equipo no soportado para eliminación.");
        }
        sincronizarDesdeBaseDatos();
    }

    public String avanzarEstadoPersistido(String codigoOrden) throws ValidacionException, SQLException {
        EquipoComputo equipo = buscarEquipoPorCodigo(codigoOrden);
        if (equipo == null) {
            throw new ValidacionException("No se encontró ninguna orden con código " + codigoOrden + ".");
        }
        String estadoAnterior = equipo.getEstado();
        String nuevoEstado = avanzarEstadoEquipo(codigoOrden);
        try {
            if (equipo instanceof Notebook) {
                notebookDAO.actualizarEstado(equipo.getCodigoOrden(), nuevoEstado);
            } else if (equipo instanceof ComputadorEscritorio) {
                escritorioDAO.actualizarEstado(equipo.getCodigoOrden(), nuevoEstado);
            }
            return nuevoEstado;
        } catch (SQLException e) {
            equipo.setEstado(estadoAnterior);
            throw e;
        }
    }

    public void registrarCliente(Cliente cliente) throws ValidacionException {
        if (cliente == null) {
            throw new ValidacionException("El cliente no puede ser nulo.");
        }
        if (buscarClientePorRut(cliente.getRut()) != null) {
            throw new ValidacionException("Ya existe un cliente registrado con el RUT " + cliente.getRut() + ".");
        }
        clientes.add(cliente);
    }

    public Cliente buscarClientePorRut(String rut) {
        if (rut == null || rut.trim().isEmpty()) {
            return null;
        }
        String rutLimpio = rut.trim().toUpperCase();
        for (Cliente c : clientes) {
            String rutActual = c.getRut();
            if (rutActual != null && rutActual.trim().equalsIgnoreCase(rutLimpio)) {
                return c;
            }
        }
        return null;
    }

    public void validarEquipo(EquipoComputo equipo) throws ValidacionException {
        validarEquipo(equipo, null);
    }

    public void validarEquipo(EquipoComputo equipo, String codigoOriginal) throws ValidacionException {
        if (equipo == null) {
            throw new ValidacionException("El equipo no puede ser nulo.");
        }
        EquipoComputo existente = buscarEquipoPorCodigo(equipo.getCodigoOrden());
        boolean esMismoEquipo = codigoOriginal != null
                && !codigoOriginal.trim().isEmpty()
                && equipo.getCodigoOrden() != null
                && equipo.getCodigoOrden().trim().equalsIgnoreCase(codigoOriginal.trim());
        if (existente != null && !esMismoEquipo) {
            throw new ValidacionException("Ya existe una orden con el código " + equipo.getCodigoOrden() + ".");
        }
        Cliente dueno = equipo.getCliente();
        if (dueno == null) {
            throw new ValidacionException("El equipo debe tener un cliente asociado.");
        }
        validarCuposParaRegistro(equipo, dueno, codigoOriginal);
    }

    public void registrarEquipo(EquipoComputo equipo) throws ValidacionException {
        validarEquipo(equipo);
        Cliente dueno = equipo.getCliente();
        Cliente clienteRegistrado = buscarClientePorRut(dueno.getRut());
        if (clienteRegistrado == null) {
            clientes.add(dueno);
            clienteRegistrado = dueno;
        } else {
            equipo.setCliente(clienteRegistrado);
        }
        clienteRegistrado.agregarEquipo(equipo);
        equipos.add(equipo);
    }

    private boolean esMismoCodigo(EquipoComputo eq, String codigoOriginal) {
        if (codigoOriginal == null || codigoOriginal.trim().isEmpty() || eq == null || eq.getCodigoOrden() == null) {
            return false;
        }
        return eq.getCodigoOrden().trim().equalsIgnoreCase(codigoOriginal.trim());
    }

    private void validarCuposParaRegistro(EquipoComputo equipo, Cliente dueno, String codigoOriginal) throws ValidacionException {
        String rutLimpio = Objects.toString(dueno.getRut(), "").trim().toUpperCase();
        long cantidadCliente = 0;
        for (EquipoComputo eq : equipos) {
            if (esMismoCodigo(eq, codigoOriginal)) {
                continue;
            }
            if (eq.getCliente() != null
                    && Objects.toString(eq.getCliente().getRut(), "").trim().equalsIgnoreCase(rutLimpio)) {
                cantidadCliente++;
            }
        }
        if (cantidadCliente >= MAX_EQUIPOS_POR_CLIENTE) {
            throw new ValidacionException(
                    "El cliente con RUT " + rutLimpio + " ya alcanzó el límite de "
                            + MAX_EQUIPOS_POR_CLIENTE + " equipos registrados."
            );
        }

        if (equipo instanceof Notebook) {
            long notebooksActivos = 0;
            for (EquipoComputo eq : equipos) {
                if (esMismoCodigo(eq, codigoOriginal)) {
                    continue;
                }
                if (eq instanceof Notebook && !EquipoComputo.ESTADO_ENTREGADO.equalsIgnoreCase(eq.getEstado())) {
                    notebooksActivos++;
                }
            }
            if (notebooksActivos >= MAX_NOTEBOOKS_ACTIVOS) {
                throw new ValidacionException(
                        "Se alcanzó la capacidad máxima de " + MAX_NOTEBOOKS_ACTIVOS
                                + " notebooks activos en taller (sin contar Entregado)."
                );
            }
        } else if (equipo instanceof ComputadorEscritorio) {
            long escritoriosActivos = 0;
            for (EquipoComputo eq : equipos) {
                if (esMismoCodigo(eq, codigoOriginal)) {
                    continue;
                }
                if (eq instanceof ComputadorEscritorio && !EquipoComputo.ESTADO_ENTREGADO.equalsIgnoreCase(eq.getEstado())) {
                    escritoriosActivos++;
                }
            }
            if (escritoriosActivos >= MAX_ESCRITORIOS_ACTIVOS) {
                throw new ValidacionException(
                        "Se alcanzó la capacidad máxima de " + MAX_ESCRITORIOS_ACTIVOS
                                + " computadores de escritorio activos en taller (sin contar Entregado)."
                );
            }
        }
    }

    public EquipoComputo buscarEquipoPorCodigo(String codigoOrden) {
        if (codigoOrden == null || codigoOrden.trim().isEmpty()) {
            return null;
        }
        String codigoLimpio = codigoOrden.trim().toUpperCase();
        for (EquipoComputo eq : equipos) {
            String codigoActual = eq.getCodigoOrden();
            if (codigoActual != null && codigoActual.trim().equalsIgnoreCase(codigoLimpio)) {
                return eq;
            }
        }
        return null;
    }

    public String avanzarEstadoEquipo(String codigoOrden) throws ValidacionException {
        EquipoComputo equipo = buscarEquipoPorCodigo(codigoOrden);
        if (equipo == null) {
            throw new ValidacionException("No se encontró ninguna orden con código " + codigoOrden + ".");
        }
        String estadoActual = equipo.getEstado();
        int indiceActual = EquipoComputo.ESTADOS_ORDENADOS.indexOf(estadoActual);
        if (indiceActual == -1) {
            throw new ValidacionException("El estado actual del equipo no es válido.");
        }
        if (indiceActual >= EquipoComputo.ESTADOS_ORDENADOS.size() - 1) {
            throw new ValidacionException("La orden " + equipo.getCodigoOrden()
                    + " ya se encuentra en estado " + EquipoComputo.ESTADO_ENTREGADO + ".");
        }
        String siguienteEstado = EquipoComputo.ESTADOS_ORDENADOS.get(indiceActual + 1);
        equipo.setEstado(siguienteEstado);
        return siguienteEstado;
    }

    public List<EquipoComputo> filtrarPorEstado(String estadoFiltro) {
        if (estadoFiltro == null || estadoFiltro.trim().isEmpty() || estadoFiltro.trim().equalsIgnoreCase("Todos")) {
            return new ArrayList<>(equipos);
        }
        String filtroLimpio = estadoFiltro.trim();
        List<EquipoComputo> resultado = new ArrayList<>();
        for (EquipoComputo eq : equipos) {
            if (Objects.toString(eq.getEstado(), "").equalsIgnoreCase(filtroLimpio)) {
                resultado.add(eq);
            }
        }
        return resultado;
    }

    public List<EquipoComputo> filtrarPorTipo(String tipoFiltro) {
        if (tipoFiltro == null || tipoFiltro.trim().isEmpty() || tipoFiltro.trim().equalsIgnoreCase("Todos")) {
            return new ArrayList<>(equipos);
        }
        String filtroLimpio = tipoFiltro.trim();
        List<EquipoComputo> resultado = new ArrayList<>();
        for (EquipoComputo eq : equipos) {
            if (Objects.toString(eq.getTipoEquipo(), "").equalsIgnoreCase(filtroLimpio)) {
                resultado.add(eq);
            }
        }
        return resultado;
    }

    public int calcularTotalIngresos() {
        int total = 0;
        for (EquipoComputo eq : equipos) {
            total += eq.calcularCostoMantencion();
        }
        return total;
    }

    public List<Cliente> getClientes() {
        return new ArrayList<>(clientes);
    }

    public List<EquipoComputo> getEquipos() {
        return new ArrayList<>(equipos);
    }

    public void limpiarTodo() {
        clientes.clear();
        equipos.clear();
    }
}