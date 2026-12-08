package cl.duoc.microfix.microfix_eft.service;

import cl.duoc.microfix.microfix_eft.exception.ValidacionException;
import cl.duoc.microfix.microfix_eft.model.Cliente;
import cl.duoc.microfix.microfix_eft.model.EquipoComputo;

import java.util.ArrayList;
import java.util.List;

public class GestorMicroFix {

    private final List<Cliente> clientes;
    private final List<EquipoComputo> equipos;

    //Constructor de MicroFix
    public GestorMicroFix() {
        this.clientes = new ArrayList<>();
        this.equipos = new ArrayList<>();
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
            if (c.getRut().equals(rutLimpio)) {
                return c;
            }
        }
        return null;
    }

    public void registrarEquipo(EquipoComputo equipo) throws ValidacionException {
        if (equipo == null) {
            throw new ValidacionException("El equipo no puede ser nulo.");
        }
        if (buscarEquipoPorCodigo(equipo.getCodigoOrden()) != null) {
            throw new ValidacionException("Ya existe una orden con el código " + equipo.getCodigoOrden() + ".");
        }

        Cliente dueno = equipo.getCliente();
        if (buscarClientePorRut(dueno.getRut()) == null) {
            clientes.add(dueno);
        }

        equipos.add(equipo);
    }

    public EquipoComputo buscarEquipoPorCodigo(String codigoOrden) {
        if (codigoOrden == null || codigoOrden.trim().isEmpty()) {
            return null;
        }
        String codigoLimpio = codigoOrden.trim().toUpperCase();
        for (EquipoComputo eq : equipos) {
            if (eq.getCodigoOrden().equals(codigoLimpio)) {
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
            throw new ValidacionException("La orden " + equipo.getCodigoOrden() + " ya se encuentra en estado Entregado.");
        }

        String siguienteEstado = EquipoComputo.ESTADOS_ORDENADOS.get(indiceActual + 1);
        equipo.setEstado(siguienteEstado);
        return siguienteEstado;
    }

    public List<EquipoComputo> filtrarPorEstado(String estadoFiltro) {
        if (estadoFiltro == null || estadoFiltro.trim().isEmpty() || estadoFiltro.equalsIgnoreCase("Todos")) {
            return new ArrayList<>(equipos);
        }
        List<EquipoComputo> resultado = new ArrayList<>();
        for (EquipoComputo eq : equipos) {
            if (eq.getEstado().equals(estadoFiltro)) {
                resultado.add(eq);
            }
        }
        return resultado;
    }

    public List<EquipoComputo> filtrarPorTipo(String tipoFiltro) {
        if (tipoFiltro == null || tipoFiltro.trim().isEmpty() || tipoFiltro.equalsIgnoreCase("Todos")) {
            return new ArrayList<>(equipos);
        }
        List<EquipoComputo> resultado = new ArrayList<>();
        for (EquipoComputo eq : equipos) {
            if (eq.getTipoEquipo().equalsIgnoreCase(tipoFiltro.trim())) {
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
}
