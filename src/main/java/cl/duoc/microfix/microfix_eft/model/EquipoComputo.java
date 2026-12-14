package cl.duoc.microfix.microfix_eft.model;

import cl.duoc.microfix.microfix_eft.exception.ValidacionException;

import java.time.Year;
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

    private static final int ANIO_MINIMO = 2010;

    private final String codigoOrden;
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
        this.codigoOrden = validarYNormalizarCodigo(codigoOrden);
        setMarca(marca);
        setModelo(modelo);
        setAnioCompra(anioCompra);
        setTipoServicio(tipoServicio);
        this.estado = ESTADO_INGRESADO;
        setCliente(cliente);
    }

    private static String validarYNormalizarCodigo(String codigoOrden) throws ValidacionException {
        if (codigoOrden == null || !codigoOrden.trim().matches("^MF-\\d{4}$")) {
            throw new ValidacionException("El código de orden debe tener el formato MF-0000.");
        }
        return codigoOrden.trim().toUpperCase();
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
        int anioActual = Year.now().getValue();
        if (anioCompra < ANIO_MINIMO || anioCompra > anioActual) {
            throw new ValidacionException("El año de compra debe estar entre " + ANIO_MINIMO + " y " + anioActual + ".");
        }
        this.anioCompra = anioCompra;
    }

    public String getTipoServicio() {
        return tipoServicio;
    }

    public void setTipoServicio(String tipoServicio) throws ValidacionException {
        String normalizado = buscarCoincidencia(tipoServicio, TIPOS_SERVICIO);
        if (normalizado == null) {
            throw new ValidacionException("Tipo de servicio no válido.");
        }
        this.tipoServicio = normalizado;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) throws ValidacionException {
        String normalizado = buscarCoincidencia(estado, ESTADOS_ORDENADOS);
        if (normalizado == null) {
            throw new ValidacionException("Estado no válido.");
        }
        this.estado = normalizado;
    }

    public String avanzarEstado() throws ValidacionException {
        int indiceActual = ESTADOS_ORDENADOS.indexOf(this.estado);
        if (indiceActual < 0 || indiceActual >= ESTADOS_ORDENADOS.size() - 1) {
            throw new ValidacionException("La orden ya se encuentra en el estado final (" + ESTADO_ENTREGADO + ").");
        }
        this.estado = ESTADOS_ORDENADOS.get(indiceActual + 1);
        return this.estado;
    }

    private static String buscarCoincidencia(String valor, List<String> opciones) {
        if (valor == null) {
            return null;
        }
        String limpio = valor.trim();
        for (String opcion : opciones) {
            if (opcion.equalsIgnoreCase(limpio)) {
                return opcion;
            }
        }
        return null;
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

    @Override
    public String toString() {
        return codigoOrden + " - " + marca + " " + modelo + " (" + estado + ")";
    }
}