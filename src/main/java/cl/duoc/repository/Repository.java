package cl.duoc.repository;

import cl.duoc.dao.OrdenJardineriaDao;
import cl.duoc.dao.PersistenciaException;
import cl.duoc.dao.SolicitanteDao;
import cl.duoc.model.OrdenJardineria;
import cl.duoc.model.Solicitante;

import java.util.List;

public class Repository {

    private final OrdenJardineriaDao ordenDao;
    private final SolicitanteDao solicitanteDao;

    public Repository(OrdenJardineriaDao ordenDao, SolicitanteDao solicitanteDao) {
        this.ordenDao = ordenDao;
        this.solicitanteDao = solicitanteDao;
    }

    public void registrarOrden(OrdenJardineria orden) throws PersistenciaException {
        if (ordenDao.existeCodigo(orden.getCodigo())) {
            throw new PersistenciaException("Ya existe una solicitud con el código " + orden.getCodigo());
        }
        ordenDao.registrar(orden);
    }

    public List<OrdenJardineria> listarOrdenes() throws PersistenciaException {
        return ordenDao.listarTodos();
    }

    public void actualizarOrden(OrdenJardineria orden) throws PersistenciaException {
        if ("Finalizada".equals(orden.getEstado())) {
            throw new PersistenciaException("Las solicitudes finalizadas no se pueden editar");
        }
        ordenDao.actualizar(orden);
    }

    public void eliminarOrden(OrdenJardineria orden) throws PersistenciaException {
        if ("Finalizada".equals(orden.getEstado())) {
            throw new PersistenciaException("Las solicitudes finalizadas no se pueden eliminar");
        }
        ordenDao.eliminar(orden.getId());
    }

    public void registrarSolicitante(Solicitante solicitante) throws PersistenciaException {
        if (solicitanteDao.existeCodigo(solicitante.getCodigo())) {
            throw new PersistenciaException("Ya existe un solicitante con el código " + solicitante.getCodigo());
        }
        solicitanteDao.registrar(solicitante);
    }

    public List<Solicitante> listarSolicitantes() throws PersistenciaException {
        return solicitanteDao.listarTodos();
    }

    public void registrarOrdenConNuevoSolicitante(OrdenJardineria orden) throws PersistenciaException {
        if (ordenDao.existeCodigo(orden.getCodigo())) {
            throw new PersistenciaException("Ya existe una solicitud con el código " + orden.getCodigo());
        }
        Solicitante solicitante = orden.getSolicitante();
        if (solicitanteDao.existeCodigo(solicitante.getCodigo())) {
            throw new PersistenciaException("Ya existe un solicitante con el código " + solicitante.getCodigo());
        }
        solicitanteDao.registrar(solicitante);
        ordenDao.registrar(orden);
    }

    public void avanzarEstado(OrdenJardineria orden) throws PersistenciaException {
        if ("Finalizada".equals(orden.getEstado())) {
            throw new PersistenciaException("Las solicitudes finalizadas no se pueden avanzar de estado");
        }
        if ("Pendiente".equals(orden.getEstado())) {
            orden.setEstado("En proceso");
        } else {
            orden.setEstado("Finalizada");
        }
        ordenDao.actualizar(orden);
    }
}