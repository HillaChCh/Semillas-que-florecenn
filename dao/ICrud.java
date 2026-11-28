package semillasflorecen.dao;

import semillasflorecen.excepciones.PersistenciaException;
import java.util.List;
import java.util.Optional;

// contrato que cumplen los DAO del CRUD
// C = insertar, R = buscar y listar, U = actualizar, D = eliminar
public interface ICrud<T> {

    int insertar(T entidad) throws PersistenciaException;

    // Optional porque puede que no exista el registro
    Optional<T> buscarPorId(int id) throws PersistenciaException;

    List<T> listar() throws PersistenciaException;

    void actualizar(T entidad) throws PersistenciaException;

    void eliminar(int id) throws PersistenciaException;
}
