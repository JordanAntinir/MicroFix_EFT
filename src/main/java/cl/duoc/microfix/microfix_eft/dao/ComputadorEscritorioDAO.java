package cl.duoc.microfix.microfix_eft.dao;

import cl.duoc.microfix.microfix_eft.conexion.ConexionBD;
import cl.duoc.microfix.microfix_eft.exception.ValidacionException;
import cl.duoc.microfix.microfix_eft.model.Cliente;
import cl.duoc.microfix.microfix_eft.model.ComputadorEscritorio;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ComputadorEscritorioDAO implements IComputadorEscritorioDAO {

    @Override
    public void insertar(ComputadorEscritorio pc) throws SQLException {
        if (pc == null) {
            throw new SQLException("El computador de escritorio no puede ser nulo.");
        }
        if (pc.getCliente() == null) {
            throw new SQLException("El computador de escritorio debe tener un cliente asociado.");
        }
        String sql = "INSERT INTO COMPUTADORES_ESCRITORIO (" +
                "codigo_orden, marca, modelo, anio_compra, tipo_servicio, estado, " +
                "formato_gabinete, refrigeracion_liquida, tarjeta_grafica_dedicada, rut_cliente" +
                ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = ConexionBD.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pc.getCodigoOrden().trim().toUpperCase());
            ps.setString(2, pc.getMarca());
            ps.setString(3, pc.getModelo());
            ps.setInt(4, pc.getAnioCompra());
            ps.setString(5, pc.getTipoServicio());
            ps.setString(6, pc.getEstado());
            ps.setString(7, pc.getFormatoGabinete());
            ps.setInt(8, pc.isRefrigeracionLiquida() ? 1 : 0);
            ps.setInt(9, pc.isTarjetaGraficaDedicada() ? 1 : 0);
            ps.setString(10, pc.getCliente().getRut().trim().toUpperCase());
            ps.executeUpdate();
        }
    }

    @Override
    public List<ComputadorEscritorio> listarTodos() throws SQLException, ValidacionException {
        String sql = "SELECT e.codigo_orden, e.marca, e.modelo, e.anio_compra, e.tipo_servicio, " +
                "e.estado, e.formato_gabinete, e.refrigeracion_liquida, e.tarjeta_grafica_dedicada, " +
                "c.rut, c.nombre, c.telefono " +
                "FROM COMPUTADORES_ESCRITORIO e " +
                "JOIN CLIENTES c ON UPPER(TRIM(e.rut_cliente)) = UPPER(TRIM(c.rut)) " +
                "ORDER BY e.codigo_orden";
        List<ComputadorEscritorio> lista = new ArrayList<>();
        try (Connection conn = ConexionBD.conectar();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Cliente cliente = new Cliente(
                        rs.getString("rut"),
                        rs.getString("nombre"),
                        rs.getString("telefono")
                );
                ComputadorEscritorio pc = new ComputadorEscritorio(
                        rs.getString("codigo_orden"),
                        rs.getString("marca"),
                        rs.getString("modelo"),
                        rs.getInt("anio_compra"),
                        rs.getString("tipo_servicio"),
                        cliente,
                        rs.getString("formato_gabinete"),
                        rs.getInt("refrigeracion_liquida") == 1,
                        rs.getInt("tarjeta_grafica_dedicada") == 1
                );
                pc.setEstado(rs.getString("estado"));
                lista.add(pc);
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
        String sql = "UPDATE COMPUTADORES_ESCRITORIO SET estado = ? WHERE UPPER(TRIM(codigo_orden)) = ?";
        try (Connection conn = ConexionBD.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, estadoLimpio);
            ps.setString(2, codigoLimpio);
            int filasActualizadas = ps.executeUpdate();
            if (filasActualizadas == 0) {
                throw new SQLException("No se encontró el computador de escritorio con código " + codigoLimpio + ".");
            }
        }
    }

    @Override
    public void actualizar(ComputadorEscritorio pc) throws SQLException {
        if (pc == null) {
            throw new SQLException("El computador de escritorio no puede ser nulo.");
        }
        if (pc.getCliente() == null) {
            throw new SQLException("El computador de escritorio debe tener un cliente asociado.");
        }
        String codigoLimpio = pc.getCodigoOrden().trim().toUpperCase();
        String sql = "UPDATE COMPUTADORES_ESCRITORIO SET " +
                "marca = ?, modelo = ?, anio_compra = ?, tipo_servicio = ?, estado = ?, " +
                "formato_gabinete = ?, refrigeracion_liquida = ?, tarjeta_grafica_dedicada = ?, rut_cliente = ? " +
                "WHERE UPPER(TRIM(codigo_orden)) = ?";
        try (Connection conn = ConexionBD.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pc.getMarca());
            ps.setString(2, pc.getModelo());
            ps.setInt(3, pc.getAnioCompra());
            ps.setString(4, pc.getTipoServicio());
            ps.setString(5, pc.getEstado());
            ps.setString(6, pc.getFormatoGabinete());
            ps.setInt(7, pc.isRefrigeracionLiquida() ? 1 : 0);
            ps.setInt(8, pc.isTarjetaGraficaDedicada() ? 1 : 0);
            ps.setString(9, pc.getCliente().getRut().trim().toUpperCase());
            ps.setString(10, codigoLimpio);
            int filasActualizadas = ps.executeUpdate();
            if (filasActualizadas == 0) {
                throw new SQLException("No se encontró el computador de escritorio con código " + codigoLimpio + ".");
            }
        }
    }

    @Override
    public void eliminarPorCodigo(String codigoOrden) throws SQLException {
        if (codigoOrden == null || codigoOrden.trim().isEmpty()) {
            throw new SQLException("El código de orden es obligatorio para eliminar el registro.");
        }
        String codigoLimpio = codigoOrden.trim().toUpperCase();
        String sql = "DELETE FROM COMPUTADORES_ESCRITORIO WHERE UPPER(TRIM(codigo_orden)) = ?";
        try (Connection conn = ConexionBD.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, codigoLimpio);
            int filasEliminadas = ps.executeUpdate();
            if (filasEliminadas == 0) {
                throw new SQLException("No se encontró el computador de escritorio con código " + codigoLimpio + ".");
            }
        }
    }
}