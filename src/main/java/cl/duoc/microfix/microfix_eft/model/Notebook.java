package cl.duoc.microfix.microfix_eft.model;

import cl.duoc.microfix.microfix_eft.exception.ValidacionException;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class Notebook extends EquipoComputo {

    public static final String BATERIA_OPTIMA = "Optima";
    public static final String BATERIA_DESGASTADA = "Desgastada";
    public static final String BATERIA_DANADA = "Dañada";

    public static final List<String> ESTADOS_BATERIA = Collections.unmodifiableList(Arrays.asList(
            BATERIA_OPTIMA,
            BATERIA_DESGASTADA,
            BATERIA_DANADA
    ));

    private double tamanoPantallaPulgadas;
    private boolean incluyeCargador;
    private String estadoBateria;

    public Notebook(
            String codigoOrden,
            String marca,
            String modelo,
            int anioCompra,
            String tipoServicio,
            Cliente cliente,
            double tamanoPantallaPulgadas,
            boolean incluyeCargador,
            String estadoBateria
    ) throws ValidacionException {
        super(codigoOrden, marca, modelo, anioCompra, tipoServicio, cliente);
        setTamanoPantallaPulgadas(tamanoPantallaPulgadas);
        this.incluyeCargador = incluyeCargador;
        setEstadoBateria(estadoBateria);
    }

    public double getTamanoPantallaPulgadas() {
        return tamanoPantallaPulgadas;
    }

    public void setTamanoPantallaPulgadas(double tamanoPantallaPulgadas) throws ValidacionException {
        if (tamanoPantallaPulgadas < 11.0 || tamanoPantallaPulgadas > 18.4) {
            throw new ValidacionException("El tamaño de pantalla debe estar entre 11.0 y 18.4 pulgadas.");
        }
        this.tamanoPantallaPulgadas = tamanoPantallaPulgadas;
    }

    public boolean isIncluyeCargador() {
        return incluyeCargador;
    }

    public void setIncluyeCargador(boolean incluyeCargador) {
        this.incluyeCargador = incluyeCargador;
    }

    public String getEstadoBateria() {
        return estadoBateria;
    }

    public void setEstadoBateria(String estadoBateria) throws ValidacionException {
        String estadoNormalizado = normalizarEstadoBateria(estadoBateria);
        if (estadoNormalizado == null) {
            throw new ValidacionException(
                    "Estado de batería no válido. Valores permitidos: " + String.join(", ", ESTADOS_BATERIA) + "."
            );
        }
        this.estadoBateria = estadoNormalizado;
    }

    private static String normalizarEstadoBateria(String estado) {
        if (estado == null) {
            return null;
        }
        String limpio = estado.trim();
        if (limpio.equalsIgnoreCase("Dañada") || limpio.equalsIgnoreCase(BATERIA_DANADA)) {
            return BATERIA_DANADA;
        }
        for (String valido : ESTADOS_BATERIA) {
            if (valido.equalsIgnoreCase(limpio)) {
                return valido;
            }
        }
        return null;
    }

    @Override
    public int calcularCostoMantencion() {
        int costo = SERVICIO_REPARACION_HW.equals(getTipoServicio()) ? 40000 : 25000;
        if (BATERIA_DANADA.equalsIgnoreCase(estadoBateria) || "Dañada".equalsIgnoreCase(estadoBateria)) {
            costo += 8000;
        }
        if (tamanoPantallaPulgadas > 16.0) {
            costo += 5000;
        }
        return costo;
    }

    @Override
    public int calcularDiasGarantia() {
        return SERVICIO_REPARACION_HW.equals(getTipoServicio()) ? 90 : 30;
    }

    @Override
    public String generarDetalleGarantia() {
        return "Garantía de " + calcularDiasGarantia() + " días para Notebook (" + getTipoServicio() + ").";
    }

    @Override
    public String getTipoEquipo() {
        return "Notebook";
    }
}