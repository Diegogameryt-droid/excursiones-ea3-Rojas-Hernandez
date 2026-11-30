package cl.duoc.excursiones.dao;

import cl.duoc.excursiones.conexion.ConexionBD;
import cl.duoc.excursiones.model.Excursion;
import cl.duoc.excursiones.model.Kayak;
import cl.duoc.excursiones.model.Trekking;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class ExcursionDAOMySQL implements ExcursionDAO {

    // Valores de la tabla tipo_excursion (los crea el script)
    private static final int TIPO_TREKKING = 1;
    private static final int TIPO_KAYAK = 2;

    private static final String SQL_SELECT =
            "SELECT id, id_tipo, codigo, participantes, distancia_km, "
            + "desnivel_metros, guia_bilingue, seguro_incluido, duracion_horas "
            + "FROM excursion ORDER BY id";

    private static final String SQL_INSERT =
            "INSERT INTO excursion (id_tipo, codigo, participantes, distancia_km, "
            + "desnivel_metros, guia_bilingue, seguro_incluido, duracion_horas) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String SQL_UPDATE =
            "UPDATE excursion SET id_tipo = ?, codigo = ?, participantes = ?, distancia_km = ?, "
            + "desnivel_metros = ?, guia_bilingue = ?, seguro_incluido = ?, duracion_horas = ? "
            + "WHERE id = ?";

    private static final String SQL_DELETE =
            "DELETE FROM excursion WHERE id = ?";

    // ================================================================ obtenerTodos

    @Override
    public List<Excursion> obtenerTodos() throws PersistenciaException {
        List<Excursion> excursiones = new ArrayList<>();
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_SELECT);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                excursiones.add(crearDesdeFila(rs));
            }
            return excursiones;

        } catch (SQLException e) {
            throw new PersistenciaException("No se pudieron obtener las excursiones: " + causa(e), e);
        }
    }

    /** Convierte una fila en Trekking o Kayak, con su id. */
    private Excursion crearDesdeFila(ResultSet rs) throws SQLException {
        String codigo = rs.getString("codigo");
        int participantes = rs.getInt("participantes");
        double distanciaKm = rs.getDouble("distancia_km");

        Excursion excursion;
        if (rs.getInt("id_tipo") == TIPO_TREKKING) {
            Trekking trekking = new Trekking(codigo, participantes, distanciaKm,
                    rs.getInt("desnivel_metros"), rs.getBoolean("guia_bilingue"));
            trekking.setSeguroIncluido(rs.getBoolean("seguro_incluido"));  // no va en el constructor
            excursion = trekking;
        } else {
            excursion = new Kayak(codigo, participantes, distanciaKm,
                    rs.getDouble("duracion_horas"));
        }
        excursion.setId(rs.getInt("id"));
        return excursion;
    }

    // ================================================================ insertar

    @Override
    public void insertar(Excursion excursion) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_INSERT, PreparedStatement.RETURN_GENERATED_KEYS)) {

            asignarDatos(ps, excursion);         // los ? del 1 al 8
            ps.executeUpdate();

            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (claves.next()) {
                    excursion.setId(claves.getInt(1));   // el id lo generó la base de datos
                }
            }

        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo insertar la excursión "
                    + excursion.getCodigo() + ": " + causa(e), e);
        }
    }

    // ================================================================ actualizar

    @Override
    public void actualizar(Excursion excursion) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_UPDATE)) {

            asignarDatos(ps, excursion);         // los ? del 1 al 8
            ps.setInt(9, excursion.getId());     // el ? del WHERE

            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("No se pudo actualizar la excursión "
                        + excursion.getCodigo() + ": no existe una excursión con id " + excursion.getId() + ".");
            }

        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo actualizar la excursión "
                    + excursion.getCodigo() + ": " + causa(e), e);
        }
    }

    // ================================================================ eliminar

    @Override
    public void eliminar(int id) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_DELETE)) {

            ps.setInt(1, id);
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("No se pudo eliminar la excursión: no existe una excursión con id "
                        + id + ".");
            }

        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo eliminar la excursión con id " + id + ": " + causa(e), e);
        }
    }

    // ================================================================ apoyo

    /**
     * Rellena los ? 1 a 8 (mismo orden en INSERT y UPDATE).
     * Lo que no corresponde al tipo se guarda como NULL.
     */
    private void asignarDatos(PreparedStatement ps, Excursion excursion) throws SQLException {
        ps.setString(2, excursion.getCodigo());
        ps.setInt(3, excursion.getParticipantes());
        ps.setDouble(4, excursion.getDistanciaKm());

        if (excursion instanceof Trekking t) {
            ps.setInt(1, TIPO_TREKKING);
            ps.setInt(5, t.getDesnivelMetros());
            ps.setBoolean(6, t.isGuiaBilingue());
            ps.setBoolean(7, t.isSeguroIncluido());
            ps.setNull(8, Types.DECIMAL);                // duracion_horas: no aplica
        } else if (excursion instanceof Kayak k) {
            ps.setInt(1, TIPO_KAYAK);
            ps.setNull(5, Types.INTEGER);                // desnivel_metros: no aplica
            ps.setNull(6, Types.BOOLEAN);                // guia_bilingue: no aplica
            ps.setNull(7, Types.BOOLEAN);                // seguro_incluido: no aplica
            ps.setDouble(8, k.getDuracionHoras());
        }
    }

    /** Mensaje comprensible para el usuario, sin detalle técnico. */
    private static String causa(SQLException e) {
        String estado = e.getSQLState() == null ? "" : e.getSQLState();
        if (estado.startsWith("08")) {
            return "no hay conexión con la base de datos.";
        }
        if (estado.startsWith("28")) {
            return "usuario o contraseña de la base de datos incorrectos.";
        }
        if (estado.startsWith("23")) {
            return "los datos no cumplen las reglas de la base de datos.";
        }
        return "error de la base de datos.";
    }
}
