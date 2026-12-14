package cl.veranum.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

import cl.veranum.database.ConexionDB;
import cl.veranum.model.Reserva;
import cl.veranum.model.ReservaEstandar;
import cl.veranum.model.ReservaSuite;

public class ReservaDaoImpl implements ReservaDao {

    private static final String SQL_SELECT_ALL =
            "SELECT id, codigo_reserva, rut_cliente, nombre_cliente, noches, tarifa_base, estado, tipo_habitacion, incluye_desayuno, acceso_spa, cantidad_huespedes " +
            "FROM reserva ORDER BY id ASC";

    private static final String SQL_SELECT_BY_ID =
            "SELECT id, codigo_reserva, rut_cliente, nombre_cliente, noches, tarifa_base, estado, tipo_habitacion, incluye_desayuno, acceso_spa, cantidad_huespedes " +
            "FROM reserva WHERE id = ?";

    private static final String SQL_INSERT =
            "INSERT INTO reserva (codigo_reserva, rut_cliente, nombre_cliente, noches, tarifa_base, estado, tipo_habitacion, incluye_desayuno, acceso_spa, cantidad_huespedes) "+
            "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String SQL_UPDATE =
            "UPDATE reserva SET codigo_reserva = ?, rut_cliente = ?, nombre_cliente = ?, noches = ?, tarifa_base = ?, estado = ?, tipo_habitacion = ?, incluye_desayuno = ?, acceso_spa = ?, cantidad_huespedes = ? WHERE id = ?";

    private static final String SQL_DELETE =
            "DELETE FROM reserva WHERE id = ?";

    
    @Override
    public List<Reserva> listarTodos() throws PersistenciaException{
        List<Reserva> reservas = new ArrayList<>();

        try (Connection con = ConexionDB.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_SELECT_ALL);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                reservas.add(mapearReserva(rs));
            }
            return reservas;

        } catch (SQLException e) {
            throw new PersistenciaException("Error al listar las reservas desde la base de datos.", e);
        }
    }

    @Override
    public Reserva buscarPorId(int id) throws PersistenciaException{
        try (Connection con = ConexionDB.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_SELECT_BY_ID)) {
            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearReserva(rs);
                }
                return null;
            }

        } catch (SQLException e) {
            throw new PersistenciaException("Error al buscar la reserva con ID " + id + ".", e);
        }
    }

    @Override
    public void insertar(Reserva reserva) throws PersistenciaException{
        try (Connection con = ConexionDB.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_INSERT, Statement.RETURN_GENERATED_KEYS)) {

            asignarParametros(ps, reserva);
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    reserva.setId(keys.getInt(1));
                }
            }

        } catch (SQLException e) {
            throw new PersistenciaException("Error al insertar la reserva '" + reserva.getCodigoReserva() + "'.", e);
        }
    }

    @Override
    public boolean actualizar(Reserva reserva) throws PersistenciaException{
        try (Connection con = ConexionDB.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_UPDATE)) {

            asignarParametros(ps, reserva);
            ps.setInt(11, reserva.getId());
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar la reserva con ID " + reserva.getId() + ".", e);
        }
    }

    @Override
    public boolean eliminar(int id) throws PersistenciaException{
        try (Connection con = ConexionDB.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_DELETE)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar la reserva con ID " + id + ".", e);
        }
    }

    private void asignarParametros(PreparedStatement ps, Reserva reserva) throws SQLException {
        ps.setString(1, reserva.getCodigoReserva());
        ps.setInt(2, reserva.getRutCliente());
        ps.setString(3, reserva.getNombreCliente());
        ps.setInt(4, reserva.getNoches());
        ps.setInt(5, reserva.getTarifaBase());
        ps.setString(6, reserva.getEstado());
        ps.setString(7, reserva.getTipoHabitacion());

        if (reserva instanceof ReservaEstandar estandar) {
            ps.setBoolean(8, estandar.isIncluyeDesayuno());
            ps.setNull(9, Types.BOOLEAN);
            ps.setNull(10, Types.INTEGER);
        } else if (reserva instanceof ReservaSuite suite) {
            ps.setNull(8, Types.BOOLEAN);
            ps.setBoolean(9, suite.isAccesoSpa());
            ps.setInt(10, suite.getCantidadHuespedes());
        } else {
            throw new IllegalArgumentException("Tipo de reserva no soportado: " + reserva.getClass().getSimpleName());
        }
    }

    private Reserva mapearReserva(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        String codigo = rs.getString("codigo_reserva");
        int rut = rs.getInt("rut_cliente");
        String nombre = rs.getString("nombre_cliente");
        int noches = rs.getInt("noches");
        int tarifaBase = rs.getInt("tarifa_base");
        String estado = rs.getString("estado");
        String tipo = rs.getString("tipo_habitacion");

        Reserva reserva;
        if ("SUITE".equalsIgnoreCase(tipo)) {
            boolean accesoSpa = rs.getBoolean("acceso_spa");
            int huespedes = rs.getInt("cantidad_huespedes");
            reserva = new ReservaSuite(id, codigo, rut, nombre, noches, tarifaBase, estado, accesoSpa, huespedes);
        } else {
            boolean incluyeDesayuno = rs.getBoolean("incluye_desayuno");
            reserva = new ReservaEstandar(id, codigo, rut, nombre, noches, tarifaBase, estado, incluyeDesayuno);
        }
        return reserva;
    }
}