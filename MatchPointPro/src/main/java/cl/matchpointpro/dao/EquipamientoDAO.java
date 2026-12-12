package cl.matchpointpro.dao;

import cl.matchpointpro.conexion.Conexion;
import cl.matchpointpro.model.BolsoTecnico;
import cl.matchpointpro.model.Equipamiento;
import cl.matchpointpro.model.Estado;
import cl.matchpointpro.model.RaquetaCompetencia;
import cl.matchpointpro.model.RaquetaJunior;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/**
 * Acceso a la tabla equipamiento. Los tres tipos se guardan en una sola tabla;
 * las columnas propias de cada tipo quedan en NULL para los demás.
 * <p>
 * Regla R1: un artículo en el último estado (Entregado) no se puede modificar ni eliminar.
 * Se vuelve a exigir aquí, en el WHERE de cada sentencia, además de la ventana.
 */
public class EquipamientoDAO {

    private static final int ERROR_MYSQL_DUPLICADO = 1062;

    private static final String ENTREGADO = Estado.ENTREGADO.name();

    private static final String SELECT_ALL = "SELECT * FROM equipamiento ORDER BY id";

    private static final String INSERT = "INSERT INTO equipamiento (id_tipo, codigo_serie, marca, modelo, "
            + "anio_lanzamiento, peso_gramos, estado, id_jugador, tamano_aro, patron_encordado, "
            + "longitud_pulgadas, material_marco, capacidad_raquetas, compartimentos_termicos) "
            + "VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?)";

    // No modifica el tipo ni el estado: el estado solo cambia con actualizarEstado.
    private static final String UPDATE = "UPDATE equipamiento SET codigo_serie = ?, marca = ?, modelo = ?, "
            + "anio_lanzamiento = ?, peso_gramos = ?, id_jugador = ?, tamano_aro = ?, patron_encordado = ?, "
            + "longitud_pulgadas = ?, material_marco = ?, capacidad_raquetas = ?, compartimentos_termicos = ? "
            + "WHERE id = ? AND estado <> '" + ENTREGADO + "'";

    // Solo avanza si el artículo sigue en el estado anterior que la ventana conoce.
    private static final String UPDATE_ESTADO = "UPDATE equipamiento SET estado = ? WHERE id = ? AND estado = ?";

    private static final String DELETE = "DELETE FROM equipamiento WHERE id = ? AND estado <> '" + ENTREGADO + "'";

    private static final String EXISTE_CODIGO =
            "SELECT COUNT(*) FROM equipamiento WHERE codigo_serie = ? AND id <> ?";
    private static final String CONTAR_ACTIVOS_JUGADOR =
            "SELECT COUNT(*) FROM equipamiento WHERE id_jugador = ? AND estado <> '" + ENTREGADO + "'";
    private static final String CONTAR_SIN_ENTREGAR_TIPO =
            "SELECT COUNT(*) FROM equipamiento WHERE id_tipo = ? AND estado <> '" + ENTREGADO + "'";

    // ------------------------------------------------------------ CRUD

    public List<Equipamiento> obtenerTodos() throws PersistenciaException {
        List<Equipamiento> lista = new ArrayList<>();
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_ALL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al obtener el equipamiento: " + e.getMessage(), e);
        } catch (IllegalArgumentException e) {
            throw new PersistenciaException("Hay un artículo con datos inválidos en la base de datos: "
                    + e.getMessage(), e);
        }
        return lista;
    }

    /** Guarda un artículo nuevo y deja en el objeto el id generado por la base de datos. */
    public void insertar(Equipamiento e) throws PersistenciaException {
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, e.getIdTipo());
            ps.setString(2, e.getCodigoSerie());
            ps.setString(3, e.getMarca());
            ps.setString(4, e.getModelo());
            ps.setInt(5, e.getAnioLanzamiento());
            ps.setDouble(6, e.getPesoGramos());
            ps.setString(7, e.getEstado().name());
            ps.setInt(8, e.getIdJugador());
            asignarDatosDelTipo(ps, e, 9);
            ps.executeUpdate();
            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (claves.next()) {
                    e.setId(claves.getInt(1));
                }
            }
        } catch (SQLException ex) {
            throw traducir(ex, e, "insertar");
        }
    }


    public void actualizar(Equipamiento e) throws PersistenciaException {
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(UPDATE)) {
            ps.setString(1, e.getCodigoSerie());
            ps.setString(2, e.getMarca());
            ps.setString(3, e.getModelo());
            ps.setInt(4, e.getAnioLanzamiento());
            ps.setDouble(5, e.getPesoGramos());
            ps.setInt(6, e.getIdJugador());
            asignarDatosDelTipo(ps, e, 7);
            ps.setInt(13, e.getId());
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("No se pudo modificar: el artículo no existe o ya fue entregado.");
            }
        } catch (SQLException ex) {
            throw traducir(ex, e, "actualizar");
        }
    }


    public void actualizarEstado(int id, Estado anterior, Estado nuevo) throws PersistenciaException {
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(UPDATE_ESTADO)) {
            ps.setString(1, nuevo.name());
            ps.setInt(2, id);
            ps.setString(3, anterior.name());
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException(
                        "No se pudo avanzar el estado: el artículo cambió o ya no existe. Revisa la tabla.");
            }
        } catch (SQLException ex) {
            throw new PersistenciaException("Error al avanzar el estado: " + ex.getMessage(), ex);
        }
    }

    public void eliminar(int id) throws PersistenciaException {
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(DELETE)) {
            ps.setInt(1, id);
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("No se pudo eliminar: el artículo no existe o ya fue entregado.");
            }
        } catch (SQLException ex) {
            throw new PersistenciaException("Error al eliminar el artículo: " + ex.getMessage(), ex);
        }
    }

    // ------------------------------------------------------------ consultas para las reglas

    /** @return true si otro artículo (distinto de excluirId) ya usa ese código de serie. */
    public boolean existeCodigo(String codigoSerie, int excluirId) throws PersistenciaException {
        return contar(EXISTE_CODIGO, codigoSerie, excluirId, "verificar el código de serie") > 0;
    }

    /** R2: artículos sin entregar que tiene un jugador. */
    public int contarActivosPorJugador(int idJugador) throws PersistenciaException {
        return contar(CONTAR_ACTIVOS_JUGADOR, idJugador, null, "contar los artículos del jugador");
    }

    /** R3: artículos de un tipo que están sin entregar en el taller. */
    public int contarSinEntregarPorTipo(int idTipo) throws PersistenciaException {
        return contar(CONTAR_SIN_ENTREGAR_TIPO, idTipo, null, "contar los artículos del tipo");
    }

    // ------------------------------------------------------------ apoyo

    private int contar(String sql, Object parametro1, Object parametro2, String accion)
            throws PersistenciaException {
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, parametro1);
            if (parametro2 != null) {
                ps.setObject(2, parametro2);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException ex) {
            throw new PersistenciaException("Error al " + accion + ": " + ex.getMessage(), ex);
        }
    }

    /**
     * Asigna las seis columnas propias de los tipos, a partir del parámetro indicado:
     * tamano_aro, patron_encordado, longitud_pulgadas, material_marco,
     * capacidad_raquetas, compartimentos_termicos. Las que no aplican al tipo van en NULL.
     */
    private static void asignarDatosDelTipo(PreparedStatement ps, Equipamiento e, int inicio) throws SQLException {
        ps.setNull(inicio, Types.INTEGER);
        ps.setNull(inicio + 1, Types.VARCHAR);
        ps.setNull(inicio + 2, Types.INTEGER);
        ps.setNull(inicio + 3, Types.VARCHAR);
        ps.setNull(inicio + 4, Types.INTEGER);
        ps.setNull(inicio + 5, Types.INTEGER);

        if (e instanceof RaquetaCompetencia competencia) {
            ps.setInt(inicio, competencia.getTamanoAro());
            ps.setString(inicio + 1, competencia.getPatronEncordado());
        } else if (e instanceof RaquetaJunior junior) {
            ps.setInt(inicio + 2, junior.getLongitudPulgadas());
            ps.setString(inicio + 3, junior.getMaterialMarco());
        } else if (e instanceof BolsoTecnico bolso) {
            ps.setInt(inicio + 4, bolso.getCapacidadRaquetas());
            ps.setInt(inicio + 5, bolso.getCompartimentosTermicos());
        }
    }

    private static Equipamiento mapear(ResultSet rs) throws SQLException {
        int tipo = rs.getInt("id_tipo");
        String codigo = rs.getString("codigo_serie");
        String marca = rs.getString("marca");
        String modelo = rs.getString("modelo");
        int anio = rs.getInt("anio_lanzamiento");
        double peso = rs.getDouble("peso_gramos");
        int idJugador = rs.getInt("id_jugador");

        Equipamiento e;
        switch (tipo) {
            case RaquetaCompetencia.ID_TIPO -> e = new RaquetaCompetencia(codigo, marca, modelo, anio, peso,
                    idJugador, rs.getInt("tamano_aro"), rs.getString("patron_encordado"));
            case RaquetaJunior.ID_TIPO -> e = new RaquetaJunior(codigo, marca, modelo, anio, peso,
                    idJugador, rs.getInt("longitud_pulgadas"), rs.getString("material_marco"));
            case BolsoTecnico.ID_TIPO -> e = new BolsoTecnico(codigo, marca, modelo, anio, peso,
                    idJugador, rs.getInt("capacidad_raquetas"), rs.getInt("compartimentos_termicos"));
            default -> throw new SQLException("Tipo de equipamiento desconocido: " + tipo);
        }
        e.setId(rs.getInt("id"));
        e.setEstado(Estado.valueOf(rs.getString("estado")));
        return e;
    }

    private static PersistenciaException traducir(SQLException ex, Equipamiento e, String accion) {
        if (ex.getErrorCode() == ERROR_MYSQL_DUPLICADO) {
            return new PersistenciaException("Ya existe un artículo con el código de serie "
                    + e.getCodigoSerie() + ".", ex);
        }
        return new PersistenciaException("Error al " + accion + " el artículo: " + ex.getMessage(), ex);
    }
}
