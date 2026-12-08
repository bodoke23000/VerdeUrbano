package cl.duoc.dao;

import cl.duoc.conexion.ConexionBD;
import cl.duoc.model.OrdenJardineria;
import cl.duoc.model.Poda;
import cl.duoc.model.Riego;
import cl.duoc.model.Solicitante;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OrdenJardineriaDaoMySQL implements OrdenJardineriaDao {

    private static final int ID_TIPO_PODA  = 1;
    private static final int ID_TIPO_RIEGO = 2;

    @Override
    public void registrar(OrdenJardineria orden) throws PersistenciaException {
        try {
            Connection conexion = ConexionBD.getConnection();
            String query = "INSERT INTO orden_jardineria (id_tipo, codigo, descripcion, cantidad_visitas, estado, id_solicitante, plantas, altura, sistema, sector) VALUES (?,?,?,?,?,?,?,?,?,?)";
            PreparedStatement ins = conexion.prepareStatement(query, Statement.RETURN_GENERATED_KEYS);

            int idTipo = orden instanceof Poda ? ID_TIPO_PODA : ID_TIPO_RIEGO;
            ins.setInt(1, idTipo);
            ins.setString(2, orden.getCodigo());
            ins.setString(3, orden.getDescripcion());
            ins.setInt(4, orden.getCantidadVisitas());
            ins.setString(5, orden.getEstado());
            ins.setInt(6, orden.getSolicitante().getId());

            if (orden instanceof Poda poda) {
                ins.setInt(7, poda.getPlantas());
                ins.setString(8, poda.getAltura());
                ins.setNull(9, Types.VARCHAR);
                ins.setNull(10, Types.VARCHAR);
            } else if (orden instanceof Riego riego) {
                ins.setNull(7, Types.INTEGER);
                ins.setNull(8, Types.VARCHAR);
                ins.setString(9, riego.getSistema());
                ins.setString(10, riego.getSector());
            }

            ins.executeUpdate();

            ResultSet rs = ins.getGeneratedKeys();
            if (rs.next()) {
                orden.setId(rs.getInt(1));
            }
            rs.close();
            ins.close();
            conexion.close();

        } catch (SQLException e) {
            throw new PersistenciaException("Error al registrar la orden " + e.getMessage(), e);
        }
    }

    @Override
    public List<OrdenJardineria> listarTodos() throws PersistenciaException {
        List<OrdenJardineria> lista = new ArrayList<>();
        try {
            Connection conexion = ConexionBD.getConnection();
            String query = "SELECT oj.id, oj.id_tipo, oj.codigo, oj.descripcion, oj.cantidad_visitas, oj.estado, oj.plantas, oj.altura, oj.sistema, oj.sector, s.id AS id_sol, s.codigo AS cod_sol, s.nombre, s.correo FROM orden_jardineria oj JOIN solicitante s ON oj.id_solicitante = s.id ORDER BY oj.id";
            PreparedStatement sel = conexion.prepareStatement(query);
            ResultSet rs = sel.executeQuery();

            while (rs.next()) {
                Solicitante solicitante = new Solicitante(
                        rs.getString("cod_sol"),
                        rs.getString("nombre"),
                        rs.getString("correo")
                );
                solicitante.setId(rs.getInt("id_sol"));

                OrdenJardineria orden;
                if (rs.getInt("id_tipo") == ID_TIPO_PODA) {
                    Poda poda = new Poda(
                            rs.getString("codigo"),
                            rs.getString("descripcion"),
                            rs.getInt("cantidad_visitas"),
                            rs.getString("estado"),
                            solicitante,
                            rs.getInt("plantas"),
                            rs.getString("altura")
                    );
                    poda.setId(rs.getInt("id"));
                    orden = poda;
                } else {
                    Riego riego = new Riego(
                            rs.getString("codigo"),
                            rs.getString("descripcion"),
                            rs.getInt("cantidad_visitas"),
                            rs.getString("estado"),
                            solicitante,
                            rs.getString("sistema"),
                            rs.getString("sector")
                    );
                    riego.setId(rs.getInt("id"));
                    orden = riego;
                }
                lista.add(orden);
            }

            rs.close();
            sel.close();
            conexion.close();

        } catch (SQLException e) {
            throw new PersistenciaException("Error al listar las órdenes " + e.getMessage(), e);
        }
        return lista;
    }

    @Override
    public void actualizar(OrdenJardineria orden) throws PersistenciaException {
        try {
            Connection conexion = ConexionBD.getConnection();
            String query = "UPDATE orden_jardineria SET descripcion=?, cantidad_visitas=?, estado=?, plantas=?, altura=?, sistema=?, sector=? WHERE id=?";
            PreparedStatement upd = conexion.prepareStatement(query);

            upd.setString(1, orden.getDescripcion());
            upd.setInt(2, orden.getCantidadVisitas());
            upd.setString(3, orden.getEstado());

            if (orden instanceof Poda poda) {
                upd.setInt(4, poda.getPlantas());
                upd.setString(5, poda.getAltura());
                upd.setNull(6, Types.VARCHAR);
                upd.setNull(7, Types.VARCHAR);
            } else if (orden instanceof Riego riego) {
                upd.setNull(4, Types.INTEGER);
                upd.setNull(5, Types.VARCHAR);
                upd.setString(6, riego.getSistema());
                upd.setString(7, riego.getSector());
            }

            upd.setInt(8, orden.getId());
            int filas = upd.executeUpdate();
            upd.close();
            conexion.close();

            if (filas == 0) {
                throw new PersistenciaException("No existe una orden con el id " + orden.getId());
            }

        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar la orden " + e.getMessage(), e);
        }
    }

    @Override
    public void eliminar(int id) throws PersistenciaException {
        try {
            Connection conexion = ConexionBD.getConnection();
            String query = "DELETE FROM orden_jardineria WHERE id=?";
            PreparedStatement del = conexion.prepareStatement(query);
            del.setInt(1, id);
            int filas = del.executeUpdate();
            del.close();
            conexion.close();

            if (filas == 0) {
                throw new PersistenciaException("No existe una orden con el id " + id);
            }

        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar la orden " + e.getMessage(), e);
        }
    }

    @Override
    public boolean existeCodigo(String codigo) throws PersistenciaException {
        try {
            Connection conexion = ConexionBD.getConnection();
            String query = "SELECT 1 FROM orden_jardineria WHERE codigo=?";
            PreparedStatement sel = conexion.prepareStatement(query);
            sel.setString(1, codigo);
            ResultSet rs = sel.executeQuery();
            boolean existe = rs.next();
            rs.close();
            sel.close();
            conexion.close();
            return existe;

        } catch (SQLException e) {
            throw new PersistenciaException("Error al verificar el código de la orden " + e.getMessage(), e);
        }
    }
}