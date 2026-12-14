package cl.duoc.microfix.microfix_eft.dao;

import cl.duoc.microfix.microfix_eft.exception.ValidacionException;
import cl.duoc.microfix.microfix_eft.model.ComputadorEscritorio;
import java.sql.SQLException;
import java.util.List;

public interface IComputadorEscritorioDAO {
    void insertar(ComputadorEscritorio pc) throws SQLException;
    List<ComputadorEscritorio> listarTodos() throws SQLException, ValidacionException;
    void actualizarEstado(String codigoOrden, String nuevoEstado) throws SQLException;
    void actualizar(ComputadorEscritorio pc) throws SQLException;
    void eliminarPorCodigo(String codigoOrden) throws SQLException;
}