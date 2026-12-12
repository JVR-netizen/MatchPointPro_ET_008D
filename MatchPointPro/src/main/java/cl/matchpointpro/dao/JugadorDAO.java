package cl.matchpointpro.dao;

import cl.matchpointpro.conexion.Conexion;
import cl.matchpointpro.model.Jugador;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Acceso a la tabla jugador.
 */
public class JugadorDAO {

    private static final int ERROR_MYSQL_DUPLICADO = 1062;
    private static final int ERROR_MYSQL_CLAVE_FORANEA = 1451;

    private static final String SELECT_ALL =
            "SELECT id, rut, nombre_completo, telefono FROM jugador ORDER BY nombre_completo";
    private static final String INSERT =
            "INSERT INTO jugador (rut, nombre_completo, telefono) VALUES (?,?,?)";
    private static final String UPDATE =
            "UPDATE jugador SET rut = ?, nombre_completo = ?, telefono = ? WHERE id = ?";
    private static final String DELETE = "DELETE FROM jugador WHERE id = ?";
    private static final String SELECT_POR_RUT =
            "SELECT id, rut, nombre_completo, telefono FROM jugador WHERE rut = ?";

    public List<Jugador> obtenerTodos() throws PersistenciaException {
        List<Jugador> jugadores = new ArrayList<>();
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_ALL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                jugadores.add(mapear(rs));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al obtener jugadores: " + e.getMessage(), e);
        } catch (IllegalArgumentException e) {
            throw new PersistenciaException("Hay un jugador con datos inválidos en la base de datos: "
                    + e.getMessage(), e);
        }
        return jugadores;
    }

    /** Guarda un jugador nuevo y deja en el objeto el id generado por la base de datos. */
    public void insertar(Jugador jugador) throws PersistenciaException {
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, jugador.getRut());
            ps.setString(2, jugador.getNombreCompleto());
            ps.setString(3, jugador.getTelefono());
            ps.executeUpdate();
            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (claves.next()) {
                    jugador.setId(claves.getInt(1));
                }
            }
        } catch (SQLException e) {
            if (e.getErrorCode() == ERROR_MYSQL_DUPLICADO) {
                throw new PersistenciaException("Ya existe un jugador con el RUT " + jugador.getRut() + ".", e);
            }
            throw new PersistenciaException("Error al insertar jugador: " + e.getMessage(), e);
        }
    }

    public void actualizar(Jugador jugador) throws PersistenciaException {
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(UPDATE)) {
            ps.setString(1, jugador.getRut());
            ps.setString(2, jugador.getNombreCompleto());
            ps.setString(3, jugador.getTelefono());
            ps.setInt(4, jugador.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            if (e.getErrorCode() == ERROR_MYSQL_DUPLICADO) {
                throw new PersistenciaException("Ya existe otro jugador con el RUT " + jugador.getRut() + ".", e);
            }
            throw new PersistenciaException("Error al actualizar jugador: " + e.getMessage(), e);
        }
    }

    /** No permite eliminar a un jugador que todavía tiene artículos registrados. */
    public void eliminar(int id) throws PersistenciaException {
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(DELETE)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            if (e.getErrorCode() == ERROR_MYSQL_CLAVE_FORANEA) {
                throw new PersistenciaException(
                        "No se puede eliminar: el jugador tiene artículos registrados en el taller.", e);
            }
            throw new PersistenciaException("Error al eliminar jugador: " + e.getMessage(), e);
        }
    }

    /** @return el jugador con ese RUT (ya normalizado, "12345678-5") o null si no existe. */
    public Jugador buscarPorRut(String rut) throws PersistenciaException {
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_POR_RUT)) {
            ps.setString(1, rut);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al buscar el jugador: " + e.getMessage(), e);
        } catch (IllegalArgumentException e) {
            throw new PersistenciaException("El jugador tiene datos inválidos en la base de datos: "
                    + e.getMessage(), e);
        }
    }

    private static Jugador mapear(ResultSet rs) throws SQLException {
        Jugador jugador = new Jugador(rs.getString("rut"), rs.getString("nombre_completo"),
                rs.getString("telefono"));
        jugador.setId(rs.getInt("id"));
        return jugador;
    }
}
