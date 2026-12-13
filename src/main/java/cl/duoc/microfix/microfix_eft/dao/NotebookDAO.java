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

    public class NotebookDAO {

        public void insertar(Notebook notebook) throws SQLException {
            String sql = "INSERT INTO NOTEBOOKS (" +
                    "codigo_orden, marca, modelo, anio_compra, tipo_servicio, estado, " +
                    "pulgadas, estado_bateria, cargador_original, rut_cliente" +
                    ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
            try (Connection conn = ConexionBD.conectar();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, notebook.getCodigoOrden());
                ps.setString(2, notebook.getMarca());
                ps.setString(3, notebook.getModelo());
                ps.setInt(4, notebook.getAnioCompra());
                ps.setString(5, notebook.getTipoServicio());
                ps.setString(6, notebook.getEstado());
                ps.setDouble(7, notebook.getTamanoPantallaPulgadas());
                ps.setString(8, notebook.getEstadoBateria());
                ps.setInt(9, notebook.isIncluyeCargador() ? 1 : 0);
                ps.setString(10, notebook.getCliente().getRut());
                ps.executeUpdate();
            }
        }

        public List<Notebook> listarTodos() throws SQLException, ValidacionException {
            String sql = "SELECT n.codigo_orden, n.marca, n.modelo, n.anio_compra, n.tipo_servicio, " +
                    "n.estado, n.pulgadas, n.estado_bateria, n.cargador_original, " +
                    "c.rut, c.nombre, c.telefono " +
                    "FROM NOTEBOOKS n " +
                    "JOIN CLIENTES c ON n.rut_cliente = c.rut " +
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
                            rs.getString("estado_bateria"),
                            rs.getInt("cargador_original") == 1
                    );
                    nb.setEstado(rs.getString("estado"));
                    lista.add(nb);
                }
            }
            return lista;
        }

        public void actualizarEstado(String codigoOrden, String nuevoEstado) throws SQLException {
            String sql = "UPDATE NOTEBOOKS SET estado = ? WHERE codigo_orden = ?";
            try (Connection conn = ConexionBD.conectar();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, nuevoEstado);
                ps.setString(2, codigoOrden);
                ps.executeUpdate();
            }
        }
    }

