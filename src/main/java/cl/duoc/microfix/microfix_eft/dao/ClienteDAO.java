package cl.duoc.microfix.microfix_eft.dao;

import cl.duoc.microfix.microfix_eft.conexion.ConexionBD;
import cl.duoc.microfix.microfix_eft.exception.ValidacionException;
import cl.duoc.microfix.microfix_eft.model.Cliente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ClienteDAO {

    public Cliente buscarPorRut(String rut) throws SQLException, ValidacionException {
        String sql = "SELECT rut, nombre, telefono FROM CLIENTES WHERE rut = ?";
        try (Connection conn = ConexionBD.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, rut);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Cliente(
                            rs.getString("rut"),
                            rs.getString("nombre"),
                            rs.getString("telefono")
                    );
                }
                return null;
            }
        }
    }

    public void insertar(Cliente cliente) throws SQLException {
        String sql = "INSERT INTO CLIENTES (rut, nombre, telefono) VALUES (?, ?, ?)";
        try (Connection conn = ConexionBD.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, cliente.getRut());
            ps.setString(2, cliente.getNombreCompleto());
            ps.setString(3, cliente.getTelefono());
            ps.executeUpdate();
        }
    }

    public void insertarSiNoExiste(Cliente cliente) throws SQLException, ValidacionException {
        if (buscarPorRut(cliente.getRut()) == null) {
            insertar(cliente);
        }
    }

    public List<Cliente> listarTodos() throws SQLException, ValidacionException {
        String sql = "SELECT rut, nombre, telefono FROM CLIENTES ORDER BY nombre";
        List<Cliente> lista = new ArrayList<>();
        try (Connection conn = ConexionBD.conectar();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new Cliente(
                        rs.getString("rut"),
                        rs.getString("nombre"),
                        rs.getString("telefono")
                ));
            }
        }
        return lista;
    }
}