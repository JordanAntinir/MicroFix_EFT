package cl.duoc.microfix.microfix_eft.dao;

import cl.duoc.microfix.microfix_eft.conexion.ConexionBD;
import cl.duoc.microfix.microfix_eft.exception.ValidacionException;
import cl.duoc.microfix.microfix_eft.model.Cliente;
import cl.duoc.microfix.microfix_eft.model.Notebook;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class NotebookDAO implements INotebookDAO {

    @Override
    public void insertar(Notebook notebook) throws SQLException {
        if (notebook == null) {
            throw new SQLException("El notebook no puede ser nulo.");
        }
        if (notebook.getCliente() == null) {
            throw new SQLException("El notebook debe tener un cliente asociado.");
        }
        String sql = "INSERT INTO NOTEBOOKS (" +
                "codigo_orden, marca, modelo, anio_compra, tipo_servicio, estado, " +
                "pulgadas, estado_bateria, cargador_original, rut_cliente" +
                ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = ConexionBD.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, notebook.getCodigoOrden().trim().toUpperCase());
            ps.setString(2, notebook.getMarca());
            ps.setString(3, notebook.getModelo());
            ps.setInt(4, notebook.getAnioCompra());
            ps.setString(5, notebook.getTipoServicio());
            ps.setString(6, notebook.getEstado());
            ps.setDouble(7, notebook.getTamanoPantallaPulgadas());
            ps.setString(8, notebook.getEstadoBateria());
            ps.setInt(9, notebook.isIncluyeCargador() ? 1 : 0);
            ps.setString(10, notebook.getCliente().getRut().trim().toUpperCase());
            ps.executeUpdate();
        }
    }

    @Override
    public List<Notebook> listarTodos() throws SQLException, ValidacionException {
        String sql = "SELECT n.codigo_orden, n.marca, n.modelo, n.anio_compra, n.tipo_servicio, " +
                "n.estado, n.pulgadas, n.estado_bateria, n.cargador_original, " +
                "c.rut, c.nombre, c.telefono " +
                "FROM NOTEBOOKS n " +
                "JOIN CLIENTES c ON UPPER(TRIM(n.rut_cliente)) = UPPER(TRIM(c.rut)) " +
                "ORDER BY n.codigo_orden";
        List<Notebook> lista = new ArrayList<>();
        try (Connection conn = ConexionBD.conectar();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Cliente cliente = new Cliente(
                        rs.getString("rut"),
                        rs.getString("nombre"),
                        rs.getString("telefono")
                );
                Notebook nb = new Notebook(
                        rs.getString("codigo_orden"),
                        rs.getString("marca"),
                        rs.getString("modelo"),
                        rs.getInt("anio_compra"),
                        rs.getString("tipo_servicio"),
                        cliente,
                        rs.getDouble("pulgadas"),
                        rs.getInt("cargador_original") == 1,
                        rs.getString("estado_bateria")
                );
                nb.setEstado(rs.getString("estado"));
                lista.add(nb);
            }
        }
        return lista;
    }

    @Override
    public void actualizarEstado(String codigoOrden, String nuevoEstado) throws SQLException {
        if (codigoOrden == null || codigoOrden.trim().isEmpty()) {
            throw new SQLException("El código de orden es obligatorio para actualizar el estado.");
        }
        if (nuevoEstado == null || nuevoEstado.trim().isEmpty()) {
            throw new SQLException("El nuevo estado es obligatorio.");
        }
        String codigoLimpio = codigoOrden.trim().toUpperCase();
        String estadoLimpio = nuevoEstado.trim();
        String sql = "UPDATE NOTEBOOKS SET estado = ? WHERE UPPER(TRIM(codigo_orden)) = ?";
        try (Connection conn = ConexionBD.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, estadoLimpio);
            ps.setString(2, codigoLimpio);
            int filasActualizadas = ps.executeUpdate();
            if (filasActualizadas == 0) {
                throw new SQLException("No se encontró el notebook con código " + codigoLimpio + ".");
            }
        }
    }

    @Override
    public void actualizar(Notebook notebook) throws SQLException {
        if (notebook == null) {
            throw new SQLException("El notebook no puede ser nulo.");
        }
        if (notebook.getCliente() == null) {
            throw new SQLException("El notebook debe tener un cliente asociado.");
        }
        String codigoLimpio = notebook.getCodigoOrden().trim().toUpperCase();
        String sql = "UPDATE NOTEBOOKS SET " +
                "marca = ?, modelo = ?, anio_compra = ?, tipo_servicio = ?, estado = ?, " +
                "pulgadas = ?, estado_bateria = ?, cargador_original = ?, rut_cliente = ? " +
                "WHERE UPPER(TRIM(codigo_orden)) = ?";
        try (Connection conn = ConexionBD.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, notebook.getMarca());
            ps.setString(2, notebook.getModelo());
            ps.setInt(3, notebook.getAnioCompra());
            ps.setString(4, notebook.getTipoServicio());
            ps.setString(5, notebook.getEstado());
            ps.setDouble(6, notebook.getTamanoPantallaPulgadas());
            ps.setString(7, notebook.getEstadoBateria());
            ps.setInt(8, notebook.isIncluyeCargador() ? 1 : 0);
            ps.setString(9, notebook.getCliente().getRut().trim().toUpperCase());
            ps.setString(10, codigoLimpio);
            int filasActualizadas = ps.executeUpdate();
            if (filasActualizadas == 0) {
                throw new SQLException("No se encontró el notebook con código " + codigoLimpio + ".");
            }
        }
    }

    @Override
    public void eliminarPorCodigo(String codigoOrden) throws SQLException {
        if (codigoOrden == null || codigoOrden.trim().isEmpty()) {
            throw new SQLException("El código de orden es obligatorio para eliminar el registro.");
        }
        String codigoLimpio = codigoOrden.trim().toUpperCase();
        String sql = "DELETE FROM NOTEBOOKS WHERE UPPER(TRIM(codigo_orden)) = ?";
        try (Connection conn = ConexionBD.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, codigoLimpio);
            int filasEliminadas = ps.executeUpdate();
            if (filasEliminadas == 0) {
                throw new SQLException("No se encontró el notebook con código " + codigoLimpio + ".");
            }
        }
    }
}