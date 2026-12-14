package cl.duoc.microfix.microfix_eft.dao;

import cl.duoc.microfix.microfix_eft.exception.ValidacionException;
import cl.duoc.microfix.microfix_eft.model.Notebook;
import java.sql.SQLException;
import java.util.List;

public interface INotebookDAO {
    void insertar(Notebook notebook) throws SQLException;
    List<Notebook> listarTodos() throws SQLException, ValidacionException;
    void actualizarEstado(String codigoOrden, String nuevoEstado) throws SQLException;
    void actualizar(Notebook notebook) throws SQLException;
    void eliminarPorCodigo(String codigoOrden) throws SQLException;
}