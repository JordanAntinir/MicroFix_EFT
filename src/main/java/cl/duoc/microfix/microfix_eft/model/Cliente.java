package cl.duoc.microfix.microfix_eft.model;

import cl.duoc.microfix.microfix_eft.exception.ValidacionException;

import java.util.ArrayList;

public class Cliente {
    //Atributos
    private String rut;
    private String nombre;
    private String telefono;

    private final List<EquipoComputo> equipos;

    public Cliente(String rut, String nombre, String telefono) throws ValidacionException {
        this.rut = rut;
        this.nombre = nombre;
        this.telefono = telefono;
        this.equipos = new ArrayList<>();
    }

    public String getRut() {
        return rut;
    }
}
