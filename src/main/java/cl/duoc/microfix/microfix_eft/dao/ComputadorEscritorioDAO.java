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

public class ComputadorEscritorioDAO {

    public void insertar(ComputadorEscritorio pc) throws SQLException {
        String sql = "INSERT INTO COMPUTADORES_ESCRITORIO (" +
                "codigo_orden, marca, modelo, anio_compra, tipo_servicio, estado, " +
                "formato_gabinete, refrigeracion_liquida, tarjeta_grafica_dedicada, rut_cliente" +
                ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = ConexionBD.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pc.getCodigoOrden());
            ps.setString(2, pc.getMarca());
            ps.setString(3, pc.getModelo());
            ps.setInt(4, pc.getAnioCompra());
            ps.setString(5, pc.getTipoServicio());
            ps.setString(6, pc.getEstado());
            ps.setString(7, pc.getFormatoGabinete());
            ps.setInt(8, pc.isRefrigeracionLiquida() ? 1 : 0);
            ps.setInt(9, pc.isTarjetaGraficaDedicada() ? 1 : 0);
            ps.setString(10, pc.getCliente().getRut());
            ps.executeUpdate();
        }
    }

    public List<ComputadorEscritorio> listarTodos() throws SQLException, ValidacionException {
        String sql = "SELECT e.codigo_orden, e.marca, e.modelo, e.anio_compra, e.tipo_servicio, " +
                "e.estado, e.formato_gabinete, e.refrigeracion_liquida, e.tarjeta_grafica_dedicada, " +
                "c.rut, c.nombre, c.telefono " +
                "FROM COMPUTADORES_ESCRITORIO e " +
                "JOIN CLIENTES c ON e.rut_cliente = c.rut " +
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

    public void actualizarEstado(String codigoOrden, String nuevoEstado) throws SQLException {
        String sql = "UPDATE COMPUTADORES_ESCRITORIO SET estado = ? WHERE codigo_orden = ?";
        try (Connection conn = ConexionBD.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nuevoEstado);
            ps.setString(2, codigoOrden);
            ps.executeUpdate();
        }
    }
}