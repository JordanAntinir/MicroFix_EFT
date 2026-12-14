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

public class ClienteDAO implements IClienteDAO {

    @Override
    public Cliente buscarPorRut(String rut) throws SQLException, ValidacionException {
        if (rut == null || rut.trim().isEmpty()) {
            return null;
        }
        String rutLimpio = rut.trim().toUpperCase();
        String sql = "SELECT rut, nombre, telefono FROM CLIENTES WHERE UPPER(TRIM(rut)) = ?";
        try (Connection conn = ConexionBD.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, rutLimpio);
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

    @Override
    public void insertar(Cliente cliente) throws SQLException {
        if (cliente == null) {
            throw new SQLException("El cliente no puede ser nulo.");
        }
        String sql = "INSERT INTO CLIENTES (rut, nombre, telefono) VALUES (?, ?, ?)";
        try (Connection conn = ConexionBD.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, cliente.getRut().trim().toUpperCase());
            ps.setString(2, cliente.getNombreCompleto().trim());
            ps.setString(3, cliente.getTelefono().trim());
            ps.executeUpdate();
        }
    }

    @Override
    public void insertarSiNoExiste(Cliente cliente) throws SQLException, ValidacionException {
        if (cliente == null) {
            throw new ValidacionException("El cliente no puede ser nulo.");
        }
        if (buscarPorRut(cliente.getRut()) == null) {
            insertar(cliente);
        }
    }

    @Override
    public int actualizar(Cliente cliente) throws SQLException, ValidacionException {
        if (cliente == null) {
            throw new ValidacionException("El cliente no puede ser nulo.");
        }
        String sql = "UPDATE CLIENTES SET nombre = ?, telefono = ? WHERE UPPER(TRIM(rut)) = ?";
        try (Connection conn = ConexionBD.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, cliente.getNombreCompleto().trim());
            ps.setString(2, cliente.getTelefono().trim());
            ps.setString(3, cliente.getRut().trim().toUpperCase());
            return ps.executeUpdate();
        }
    }

    @Override
    public int eliminarSiSinEquipos(String rut) throws SQLException {
        if (rut == null || rut.trim().isEmpty()) {
            return 0;
        }
        String rutLimpio = rut.trim().toUpperCase();
        String sql = "DELETE FROM CLIENTES c WHERE UPPER(TRIM(c.rut)) = ? "
                + "AND NOT EXISTS (SELECT 1 FROM NOTEBOOKS n WHERE UPPER(TRIM(n.rut_cliente)) = UPPER(TRIM(c.rut))) "
                + "AND NOT EXISTS (SELECT 1 FROM COMPUTADORES_ESCRITORIO ce WHERE UPPER(TRIM(ce.rut_cliente)) = UPPER(TRIM(c.rut)))";
        try (Connection conn = ConexionBD.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, rutLimpio);
            return ps.executeUpdate();
        }
    }

    @Override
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