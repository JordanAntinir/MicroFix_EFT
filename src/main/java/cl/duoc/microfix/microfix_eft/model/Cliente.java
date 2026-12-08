package cl.duoc.microfix.microfix_eft.model;

import cl.duoc.microfix.microfix_eft.exception.ValidacionException;

import java.util.ArrayList;
import java.util.List;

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

    public void setRut(String rut) throws ValidacionException {
        if (rut == null || rut.trim().isEmpty()) {
            throw new ValidacionException("El RUT del cliente es obligatorio.");
        }

        String limpio = rut.trim().toUpperCase();
        int indiceGuion = limpio.indexOf('-');
}