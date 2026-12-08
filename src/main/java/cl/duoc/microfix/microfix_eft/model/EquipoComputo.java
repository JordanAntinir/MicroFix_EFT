package cl.duoc.microfix.microfix_eft.model;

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
}
