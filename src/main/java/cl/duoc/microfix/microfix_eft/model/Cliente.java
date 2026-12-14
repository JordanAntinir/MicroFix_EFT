package cl.duoc.microfix.microfix_eft.model;

import cl.duoc.microfix.microfix_eft.exception.ValidacionException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Cliente {
    // Atributos
    private String rut;
    private String nombreCompleto;
    private String telefono;
    private final List<EquipoComputo> equipos;

    public Cliente(String rut, String nombreCompleto, String telefono) throws ValidacionException {
        this.equipos = new ArrayList<>();
        setRut(rut);
        setNombreCompleto(nombreCompleto);
        setTelefono(telefono);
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

        if (indiceGuion <= 0 || indiceGuion != limpio.length() - 2) {
            throw new ValidacionException("El RUT debe tener formato 12345678-9 o 12345678-K.");
        }

        String cuerpo = limpio.substring(0, indiceGuion);
        String dv = limpio.substring(indiceGuion + 1);

        if (cuerpo.length() < 7 || cuerpo.length() > 8 || !esSoloDigitos(cuerpo)) {
            throw new ValidacionException("El RUT debe tener entre 7 y 8 dígitos antes del guion.");
        }

        if (!dv.equals("K") && !esSoloDigitos(dv)) {
            throw new ValidacionException("El dígito verificador del RUT debe ser un número o K.");
        }

        this.rut = limpio;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) throws ValidacionException {
        if (nombreCompleto == null || nombreCompleto.trim().isEmpty()) {
            throw new ValidacionException("El nombre completo del cliente es obligatorio.");
        }
        this.nombreCompleto = nombreCompleto.trim();
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) throws ValidacionException {
        if (telefono == null) {
            throw new ValidacionException("El teléfono debe tener exactamente 9 dígitos numéricos.");
        }

        String limpio = telefono.trim();
        if (limpio.length() != 9 || !esSoloDigitos(limpio)) {
            throw new ValidacionException("El teléfono debe tener exactamente 9 dígitos numéricos.");
        }

        this.telefono = limpio;
    }

    private boolean esSoloDigitos(String texto) {
        if (texto == null || texto.isEmpty()) {
            return false;
        }
        for (int i = 0; i < texto.length(); i++) {
            if (!Character.isDigit(texto.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    public List<EquipoComputo> getEquipos() {
        return Collections.unmodifiableList(equipos);
    }

    public void agregarEquipo(EquipoComputo equipo) {
        if (equipo != null && !equipos.contains(equipo)) {
            equipos.add(equipo);
        }
    }

    @Override
    public String toString() {
        return nombreCompleto + " (" + rut + ")";
    }
}