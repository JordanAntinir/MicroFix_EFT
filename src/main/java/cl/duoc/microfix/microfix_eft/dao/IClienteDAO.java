package cl.duoc.microfix.microfix_eft.dao;

import cl.duoc.microfix.microfix_eft.exception.ValidacionException;
import cl.duoc.microfix.microfix_eft.model.Cliente;
import java.sql.SQLException;
import java.util.List;

public interface IClienteDAO {
    Cliente buscarPorRut(String rut) throws SQLException, ValidacionException;
    void insertar(Cliente cliente) throws SQLException;
    void insertarSiNoExiste(Cliente cliente) throws SQLException, ValidacionException;
    int actualizar(Cliente cliente) throws SQLException, ValidacionException;
    int eliminarSiSinEquipos(String rut) throws SQLException;
    List<Cliente> listarTodos() throws SQLException, ValidacionException;
}