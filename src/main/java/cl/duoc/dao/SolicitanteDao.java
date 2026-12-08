package cl.duoc.dao;

import cl.duoc.model.Solicitante;
import java.util.List;

public interface SolicitanteDao {

    void registrar(Solicitante solicitante) throws PersistenciaException;

    List<Solicitante> listarTodos() throws PersistenciaException;

    boolean existeCodigo(String codigo) throws PersistenciaException;
}