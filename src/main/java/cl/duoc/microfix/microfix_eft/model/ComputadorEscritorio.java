package cl.duoc.microfix.microfix_eft.model;

import cl.duoc.microfix.microfix_eft.exception.ValidacionException;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class ComputadorEscritorio extends EquipoComputo {
    public static final String GABINETE_MINI_ITX = "Mini-ITX";
    public static final String GABINETE_MICRO_ATX = "Micro-ATX";
    public static final String GABINETE_ATX_TORRE = "ATX Torre";

    public static final List<String> FORMATOS_GABINETE = Collections.unmodifiableList(Arrays.asList(
            GABINETE_MINI_ITX,
            GABINETE_MICRO_ATX,
            GABINETE_ATX_TORRE
    ));

    private String formatoGabinete;
    private boolean refrigeracionLiquida;
    private boolean tarjetaGraficaDedicada;

    public ComputadorEscritorio(
            String codigoOrden,
            String marca,
            String modelo,
            int anioCompra,
            String tipoServicio,
            Cliente cliente,
            String formatoGabinete,
            boolean refrigeracionLiquida,
            boolean tarjetaGraficaDedicada
    ) throws ValidacionException {
        super(codigoOrden, marca, modelo, anioCompra, tipoServicio, cliente);
        setFormatoGabinete(formatoGabinete);
        this.refrigeracionLiquida = refrigeracionLiquida;
        this.tarjetaGraficaDedicada = tarjetaGraficaDedicada;
    }

    public String getFormatoGabinete() {
        return formatoGabinete;
    }

    public void setFormatoGabinete(String formatoGabinete) throws ValidacionException {
        String formatoNormalizado = normalizarFormatoGabinete(formatoGabinete);
        if (formatoNormalizado == null) {
            throw new ValidacionException(
                    "Formato de gabinete inválido. Valores permitidos: " + String.join(", ", FORMATOS_GABINETE) + "."
            );
        }
        this.formatoGabinete = formatoNormalizado;
    }

    private static String normalizarFormatoGabinete(String formato) {
        if (formato == null) {
            return null;
        }
        String limpio = formato.trim();
        for (String valido : FORMATOS_GABINETE) {
            if (valido.equalsIgnoreCase(limpio)) {
                return valido;
            }
        }
        return null;
    }

    public boolean isRefrigeracionLiquida() {
        return refrigeracionLiquida;
    }

    public void setRefrigeracionLiquida(boolean refrigeracionLiquida) {
        this.refrigeracionLiquida = refrigeracionLiquida;
    }

    public boolean isTarjetaGraficaDedicada() {
        return tarjetaGraficaDedicada;
    }

    public void setTarjetaGraficaDedicada(boolean tarjetaGraficaDedicada) {
        this.tarjetaGraficaDedicada = tarjetaGraficaDedicada;
    }

    @Override
    public int calcularCostoMantencion() {
        int costo = SERVICIO_REPARACION_HW.equals(getTipoServicio()) ? 45000 : 30000;
        if (refrigeracionLiquida) {
            costo += 12000;
        }
        if (tarjetaGraficaDedicada) {
            costo += 7000;
        }
        return costo;
    }

    @Override
    public int calcularDiasGarantia() {
        return SERVICIO_REPARACION_HW.equals(getTipoServicio()) ? 90 : 30;
    }

    @Override
    public String generarDetalleGarantia() {
        return "Garantía de " + calcularDiasGarantia() + " días para PC de Escritorio (" + getTipoServicio() + ").";
    }

    @Override
    public String getTipoEquipo() {
        return "ComputadorEscritorio";
    }
}