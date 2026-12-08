package cl.duoc.microfix.microfix_eft.model;

import cl.duoc.microfix.microfix_eft.exception.ValidacionException;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public abstract class EquipoComputo implements Garantizable {
    public static final String ESTADO_INGRESADO = "Ingresado";
    public static final String ESTADO_DIAGNOSTICO = "En Diagnostico";
    public static final String ESTADO_REPARACION = "En Reparacion";
    public static final String ESTADO_LISTO_RETIRO = "Listo para Retiro";
    public static final String ESTADO_ENTREGADO = "Entregado";

    public static final List<String> ESTADOS_ORDENADOS = Collections.unmodifiableList(Arrays.asList(
            ESTADO_INGRESADO,
            ESTADO_DIAGNOSTICO,
            ESTADO_REPARACION,
            ESTADO_LISTO_RETIRO,
            ESTADO_ENTREGADO
    ));

    public static final String SERVICIO_MANTENCION = "Mantencion Preventiva";
    public static final String SERVICIO_FORMATEO = "Formateo y Respaldo";
    public static final String SERVICIO_REPARACION_HW = "Reparacion Hardware";

    public static final List<String> TIPOS_SERVICIO = Collections.unmodifiableList(Arrays.asList(
            SERVICIO_MANTENCION,
            SERVICIO_FORMATEO,
            SERVICIO_REPARACION_HW
    ));

    private String codigoOrden;
    private String marca;
    private String modelo;
    private int anioCompra;
    private String tipoServicio;
    private String estado;
    private Cliente cliente;

    protected EquipoComputo(
            String codigoOrden,
            String marca,
            String modelo,
            int anioCompra,
            String tipoServicio,
            Cliente cliente
    ) throws ValidacionException {
        setCodigoOrdenInicial(codigoOrden);
        setMarca(marca);
        setModelo(modelo);
        setAnioCompra(anioCompra);
        setTipoServicio(tipoServicio);
        this.estado = ESTADO_INGRESADO;
        setCliente(cliente);
    }

    private void setCodigoOrdenInicial(String codigoOrden) throws ValidacionException {
        if (codigoOrden == null || !codigoOrden.trim().matches("^MF-\\d{4}$")) {
            throw new ValidacionException("El código de orden debe tener el formato MF-0000.");
        }
        this.codigoOrden = codigoOrden.trim().toUpperCase();
    }

    public String getCodigoOrden() {
        return codigoOrden;
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) throws ValidacionException {
        if (marca == null || marca.trim().isEmpty()) {
            throw new ValidacionException("La marca del equipo es obligatoria.");
        }
        this.marca = marca.trim();
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) throws ValidacionException {
        if (modelo == null || modelo.trim().isEmpty()) {
            throw new ValidacionException("El modelo del equipo es obligatorio.");
        }
        this.modelo = modelo.trim();
    }

    public int getAnioCompra() {
        return anioCompra;
    }

    public void setAnioCompra(int anioCompra) throws ValidacionException {
        if (anioCompra < 2010 || anioCompra > 2026) {
            throw new ValidacionException("El año de compra debe estar entre 2010 y 2026.");
        }
        this.anioCompra = anioCompra;
    }

    public String getTipoServicio() {
        return tipoServicio;
    }

    public void setTipoServicio(String tipoServicio) throws ValidacionException {
        if (tipoServicio == null || !TIPOS_SERVICIO.contains(tipoServicio)) {
            throw new ValidacionException("Tipo de servicio no válido.");
        }
        this.tipoServicio = tipoServicio;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) throws ValidacionException {
        if (estado == null || !ESTADOS_ORDENADOS.contains(estado)) {
            throw new ValidacionException("Estado no válido.");
        }
        this.estado = estado;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) throws ValidacionException {
        if (cliente == null) {
            throw new ValidacionException("El equipo debe estar asociado a un cliente.");
        }
        this.cliente = cliente;
        cliente.agregarEquipo(this);
    }

    public abstract int calcularCostoMantencion();
    public abstract String getTipoEquipo();
}
