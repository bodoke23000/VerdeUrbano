package cl.duoc.dao;

import cl.duoc.model.OrdenJardineria;
import java.util.List;

public interface OrdenJardineriaDao {

    void registrar(OrdenJardineria orden) throws PersistenciaException;

    List<OrdenJardineria> listarTodos() throws PersistenciaException;

    void actualizar(OrdenJardineria orden) throws PersistenciaException;

    void eliminar(int id) throws PersistenciaException;

    boolean existeCodigo(String codigo) throws PersistenciaException;
}
