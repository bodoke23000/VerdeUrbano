package cl.duoc.dao;

import cl.duoc.conexion.ConexionBD;
import cl.duoc.model.Solicitante;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SolicitanteDaoMySQL implements SolicitanteDao {

    @Override
    public void registrar(Solicitante solicitante) throws PersistenciaException {
        try {
            Connection conexion = ConexionBD.getConnection();
            String query = "INSERT INTO solicitante (codigo, nombre, correo) VALUES (?,?,?)";
            PreparedStatement ins = conexion.prepareStatement(query, Statement.RETURN_GENERATED_KEYS);
            ins.setString(1, solicitante.getCodigo());
            ins.setString(2, solicitante.getNombre());
            ins.setString(3, solicitante.getCorreo());
            ins.executeUpdate();

            ResultSet rs = ins.getGeneratedKeys();
            if (rs.next()) {
                solicitante.setId(rs.getInt(1));
            }
            rs.close();
            ins.close();
            conexion.close();

        } catch (SQLException e) {
            throw new PersistenciaException("Error al registrar el solicitante " + e.getMessage(), e);
        }
    }

    @Override
    public List<Solicitante> listarTodos() throws PersistenciaException {
        List<Solicitante> lista = new ArrayList<>();
        try {
            Connection conexion = ConexionBD.getConnection();
            String query = "SELECT id, codigo, nombre, correo FROM solicitante ORDER BY id";
            PreparedStatement sel = conexion.prepareStatement(query);
            ResultSet rs = sel.executeQuery();

            while (rs.next()) {
                Solicitante solicitante = new Solicitante(
                        rs.getString("codigo"),
                        rs.getString("nombre"),
                        rs.getString("correo")
                );
                solicitante.setId(rs.getInt("id"));
                lista.add(solicitante);
            }

            rs.close();
            sel.close();
            conexion.close();

        } catch (SQLException e) {
            throw new PersistenciaException("Error al listar los solicitantes " + e.getMessage(), e);
        }
        return lista;
    }

    @Override
    public boolean existeCodigo(String codigo) throws PersistenciaException {
        try {
            Connection conexion = ConexionBD.getConnection();
            String query = "SELECT 1 FROM solicitante WHERE codigo=?";
            PreparedStatement sel = conexion.prepareStatement(query);
            sel.setString(1, codigo);
            ResultSet rs = sel.executeQuery();
            boolean existe = rs.next();
            rs.close();
            sel.close();
            conexion.close();
            return existe;

        } catch (SQLException e) {
            throw new PersistenciaException("Error al verificar el código del solicitante " + e.getMessage(), e);
        }
    }
}
