package cl.veranum.dao;

import java.util.List;

import cl.veranum.model.Reserva;

public interface ReservaDao {
    List<Reserva> listarTodos() throws PersistenciaException;
    Reserva buscarPorId(int id) throws PersistenciaException;
    void insertar(Reserva reserva) throws PersistenciaException;
    boolean actualizar(Reserva reserva) throws PersistenciaException;
    boolean eliminar(int id) throws PersistenciaException;
}