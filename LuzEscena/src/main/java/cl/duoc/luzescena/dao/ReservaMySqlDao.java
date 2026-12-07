package cl.duoc.luzescena.dao;

import cl.duoc.luzescena.database.ConexionDB;
import cl.duoc.luzescena.model.EstadoSolicitud;
import cl.duoc.luzescena.model.FocoLED;
import cl.duoc.luzescena.model.Organizador;
import cl.duoc.luzescena.model.Proyector;
import cl.duoc.luzescena.model.ReservaIluminacion;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ReservaMySqlDao implements ReservaDAO {

    private static final String SQL_SELECT_BASE = """
            SELECT r.codigo AS r_codigo,
                   r.descripcion,
                   r.jornadas,
                   r.estado,
                   o.codigo AS o_codigo,
                   o.nombre AS o_nombre,
                   o.correo AS o_correo,
                   f.reserva_id AS f_id,
                   f.potencia_watts,
                   f.tipo_montaje,
                   p.reserva_id AS p_id,
                   p.resolucion,
                   p.tipo_soporte
            FROM reservas r
            INNER JOIN organizadores o ON r.organizador_id = o.id
            LEFT JOIN focos_led f ON r.id = f.reserva_id
            LEFT JOIN proyectores p ON r.id = p.reserva_id
            """;

    @Override
    public List<ReservaIluminacion> listarTodas() throws PersistenciaException {
        String sql = SQL_SELECT_BASE + " ORDER BY r.id ASC";
        List<ReservaIluminacion> lista = new ArrayList<>();

        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(mapearReserva(rs));
            }
            return lista;

        } catch (SQLException e) {
            throw new PersistenciaException("Error al listar las reservas desde la base de datos.", e);
        }
    }

    @Override
    public List<Organizador> listarOrganizadores() throws PersistenciaException {
        String sql = "SELECT codigo, nombre, correo FROM organizadores ORDER BY codigo ASC";
        List<Organizador> lista = new ArrayList<>();

        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(new Organizador(rs.getString("codigo"), rs.getString("nombre"), rs.getString("correo")));
            }
            return lista;

        } catch (SQLException e) {
            throw new PersistenciaException("Error al listar los organizadores desde la base de datos.", e);
        } catch (IllegalArgumentException e) {
            throw new PersistenciaException("Hay un organizador con datos inválidos en la base de datos: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<ReservaIluminacion> buscarPorCodigo(String codigoReserva) throws PersistenciaException {
        if (codigoReserva == null || codigoReserva.isBlank()) {
            return Optional.empty();
        }
        String sql = SQL_SELECT_BASE + " WHERE r.codigo = ?";

        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, codigoReserva.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapearReserva(rs));
                }
                return Optional.empty();
            }

        } catch (SQLException e) {
            throw new PersistenciaException("Error al buscar la reserva " + codigoReserva + ".", e);
        }
    }

    @Override
    public boolean existeCodigo(String codigoReserva) throws PersistenciaException {
        if (codigoReserva == null || codigoReserva.isBlank()) {
            return false;
        }
        String sql = "SELECT 1 FROM reservas WHERE codigo = ? LIMIT 1";

        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, codigoReserva.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }

        } catch (SQLException e) {
            throw new PersistenciaException("Error al verificar existencia del código " + codigoReserva + ".", e);
        }
    }

    @Override
    public void guardar(ReservaIluminacion reserva) throws PersistenciaException {
        if (reserva == null) {
            throw new PersistenciaException("La reserva a guardar no puede ser nula.");
        }

        String sqlInsertReserva = """
                INSERT INTO reservas (codigo, descripcion, jornadas, estado, organizador_id)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (Connection conn = ConexionDB.getConnection()) {
            conn.setAutoCommit(false);

            try {
                long organizadorId = obtenerOCrearOrganizadorId(conn, reserva.getOrganizador());
                long reservaId;

                try (PreparedStatement ps = conn.prepareStatement(sqlInsertReserva, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, reserva.getCodigo());
                    ps.setString(2, reserva.getDescripcion());
                    ps.setInt(3, reserva.getJornadas());
                    ps.setString(4, reserva.getEstado().toString());
                    ps.setLong(5, organizadorId);
                    ps.executeUpdate();

                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new PersistenciaException("No se pudo obtener el ID generado para la reserva.");
                        }
                        reservaId = keys.getLong(1);
                    }
                }

                insertarSubtipo(conn, reservaId, reserva);
                conn.commit();

            } catch (SQLException e) {
                rollbackSeguro(conn);
                if (e.getErrorCode() == 1062) {
                    throw new PersistenciaException("Ya existe una reserva registrada con el código " + reserva.getCodigo() + ".", e);
                }
                throw new PersistenciaException("Error al guardar la reserva " + reserva.getCodigo() + ".", e);
            } catch (PersistenciaException e) {
                rollbackSeguro(conn);
                throw e;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo abrir la conexión para guardar la reserva.", e);
        }
    }

    @Override
    public void actualizar(ReservaIluminacion reserva) throws PersistenciaException {
        if (reserva == null) {
            throw new PersistenciaException("La reserva a actualizar no puede ser nula.");
        }

        String sqlUpdateReserva = """
                UPDATE reservas
                SET descripcion = ?, jornadas = ?, estado = ?
                WHERE id = ?
                """;

        try (Connection conn = ConexionDB.getConnection()) {
            conn.setAutoCommit(false);

            try {
                Long reservaId = buscarIdReserva(conn, reserva.getCodigo());
                if (reservaId == null) {
                    throw new PersistenciaException("No existe una reserva con código " + reserva.getCodigo() + ".");
                }

                try (PreparedStatement ps = conn.prepareStatement(sqlUpdateReserva)) {
                    ps.setString(1, reserva.getDescripcion());
                    ps.setInt(2, reserva.getJornadas());
                    ps.setString(3, reserva.getEstado().toString());
                    ps.setLong(4, reservaId);
                    if (ps.executeUpdate() == 0) {
                        throw new PersistenciaException("No se pudo actualizar la reserva " + reserva.getCodigo() + ".");
                    }
                }

                actualizarSubtipo(conn, reservaId, reserva);
                conn.commit();

            } catch (SQLException e) {
                rollbackSeguro(conn);
                throw new PersistenciaException("Error al actualizar la reserva " + reserva.getCodigo() + ".", e);
            } catch (PersistenciaException e) {
                rollbackSeguro(conn);
                throw e;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo abrir la conexión para actualizar la reserva.", e);
        }
    }

    @Override
    public void actualizarEstado(String codigoReserva, EstadoSolicitud nuevoEstado) throws PersistenciaException {
        if (codigoReserva == null || codigoReserva.isBlank() || nuevoEstado == null) {
            throw new PersistenciaException("Código de reserva y nuevo estado son obligatorios.");
        }

        String sql = "UPDATE reservas SET estado = ? WHERE codigo = ?";

        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, nuevoEstado.toString());
            ps.setString(2, codigoReserva.trim());

            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se encontró una reserva con código " + codigoReserva + ".");
            }

        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar el estado de la reserva " + codigoReserva + ".", e);
        }
    }

    @Override
    public void eliminar(String codigoReserva) throws PersistenciaException {
        if (codigoReserva == null || codigoReserva.isBlank()) {
            throw new PersistenciaException("El código de reserva es obligatorio para eliminar.");
        }

        try (Connection conn = ConexionDB.getConnection()) {
            conn.setAutoCommit(false);

            try {
                Long reservaId = buscarIdReserva(conn, codigoReserva.trim());
                if (reservaId == null) {
                    throw new PersistenciaException("No existe una reserva con código " + codigoReserva + ".");
                }

                ejecutarDeletePorReservaId(conn, "DELETE FROM focos_led WHERE reserva_id = ?", reservaId);
                ejecutarDeletePorReservaId(conn, "DELETE FROM proyectores WHERE reserva_id = ?", reservaId);
                int filas = ejecutarDeletePorReservaId(conn, "DELETE FROM reservas WHERE id = ?", reservaId);
                if (filas == 0) {
                    throw new PersistenciaException("No se pudo eliminar la reserva " + codigoReserva + ".");
                }

                conn.commit();

            } catch (SQLException e) {
                rollbackSeguro(conn);
                throw new PersistenciaException("Error al eliminar la reserva " + codigoReserva + ".", e);
            } catch (PersistenciaException e) {
                rollbackSeguro(conn);
                throw e;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo abrir la conexión para eliminar la reserva.", e);
        }
    }

    private long obtenerOCrearOrganizadorId(Connection conn, Organizador org) throws SQLException, PersistenciaException {
        String sqlBuscar = "SELECT id FROM organizadores WHERE codigo = ?";
        try (PreparedStatement ps = conn.prepareStatement(sqlBuscar)) {
            ps.setString(1, org.getCodigoOrg());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getLong("id");
                }
            }
        }

        String sqlInsert = "INSERT INTO organizadores (codigo, nombre, correo) VALUES (?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sqlInsert, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, org.getCodigoOrg());
            ps.setString(2, org.getNombreOrg());
            ps.setString(3, org.getCorreoOrg());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getLong(1);
                }
                throw new PersistenciaException("No se pudo obtener el ID del organizador insertado.");
            }
        }
    }

    private void insertarSubtipo(Connection conn, long reservaId, ReservaIluminacion reserva)
            throws SQLException, PersistenciaException {
        if (reserva instanceof FocoLED foco) {
            String sql = "INSERT INTO focos_led (reserva_id, potencia_watts, tipo_montaje) VALUES (?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setLong(1, reservaId);
                ps.setInt(2, foco.getPotencia());
                ps.setString(3, foco.getMontaje());
                ps.executeUpdate();
            }
        } else if (reserva instanceof Proyector proyector) {
            String sql = "INSERT INTO proyectores (reserva_id, resolucion, tipo_soporte) VALUES (?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setLong(1, reservaId);
                ps.setString(2, proyector.getResolucion());
                ps.setString(3, proyector.getSoporte());
                ps.executeUpdate();
            }
        } else {
            throw new PersistenciaException("Subtipo de reserva no soportado: " + reserva.getClass().getSimpleName());
        }
    }

    private void actualizarSubtipo(Connection conn, long reservaId, ReservaIluminacion reserva)
            throws SQLException, PersistenciaException {
        if (reserva instanceof FocoLED foco) {
            String sql = "UPDATE focos_led SET potencia_watts = ?, tipo_montaje = ? WHERE reserva_id = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, foco.getPotencia());
                ps.setString(2, foco.getMontaje());
                ps.setLong(3, reservaId);
                if (ps.executeUpdate() == 0) {
                    ejecutarDeletePorReservaId(conn, "DELETE FROM proyectores WHERE reserva_id = ?", reservaId);
                    insertarSubtipo(conn, reservaId, foco);
                }
            }
        } else if (reserva instanceof Proyector proyector) {
            String sql = "UPDATE proyectores SET resolucion = ?, tipo_soporte = ? WHERE reserva_id = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, proyector.getResolucion());
                ps.setString(2, proyector.getSoporte());
                ps.setLong(3, reservaId);
                if (ps.executeUpdate() == 0) {
                    ejecutarDeletePorReservaId(conn, "DELETE FROM focos_led WHERE reserva_id = ?", reservaId);
                    insertarSubtipo(conn, reservaId, proyector);
                }
            }
        } else {
            throw new PersistenciaException("Subtipo de reserva no soportado: " + reserva.getClass().getSimpleName());
        }
    }

    private Long buscarIdReserva(Connection conn, String codigoReserva) throws SQLException {
        String sql = "SELECT id FROM reservas WHERE codigo = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, codigoReserva);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getLong("id") : null;
            }
        }
    }

    private int ejecutarDeletePorReservaId(Connection conn, String sql, long id) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            return ps.executeUpdate();
        }
    }

    private ReservaIluminacion mapearReserva(ResultSet rs) throws SQLException, PersistenciaException {
        String codigo = rs.getString("r_codigo");

        try {
            Organizador organizador = new Organizador(
                    rs.getString("o_codigo"),
                    rs.getString("o_nombre"),
                    rs.getString("o_correo")
            );

            String descripcion = rs.getString("descripcion");
            int jornadas = rs.getInt("jornadas");
            EstadoSolicitud estadoDb = parsearEstado(rs.getString("estado"));

            ReservaIluminacion reserva;
            if (rs.getObject("f_id") != null) {
                reserva = new FocoLED(
                        codigo,
                        descripcion,
                        jornadas,
                        organizador,
                        rs.getInt("potencia_watts"),
                        rs.getString("tipo_montaje")
                );
            } else if (rs.getObject("p_id") != null) {
                reserva = new Proyector(
                        codigo,
                        descripcion,
                        jornadas,
                        organizador,
                        rs.getString("resolucion"),
                        rs.getString("tipo_soporte")
                );
            } else {
                throw new PersistenciaException("La reserva " + codigo + " no tiene detalle asociado en focos_led ni proyectores.");
            }

            sincronizarEstado(reserva, estadoDb);
            return reserva;

        } catch (IllegalArgumentException e) {
            // El modelo rechazó un dato guardado en la base: se informa como error de persistencia
            throw new PersistenciaException("La reserva " + codigo + " tiene datos inválidos en la base de datos: " + e.getMessage(), e);
        }
    }

    private EstadoSolicitud parsearEstado(String valor) throws PersistenciaException {
        if (valor == null) {
            return EstadoSolicitud.PENDIENTE;
        }
        String normalizado = valor.trim();
        for (EstadoSolicitud estado : EstadoSolicitud.values()) {
            if (estado.toString().equalsIgnoreCase(normalizado) || estado.name().equalsIgnoreCase(normalizado)) {
                return estado;
            }
        }
        throw new PersistenciaException("Estado desconocido en base de datos: " + valor);
    }

    private void sincronizarEstado(ReservaIluminacion reserva, EstadoSolicitud estadoObjetivo) {
        while (reserva.getEstado() != estadoObjetivo && !reserva.getEstado().esFinal()) {
            reserva.avanzarEstado();
        }
    }

    private void rollbackSeguro(Connection conn) {
        try {
            conn.rollback();
        } catch (SQLException ignored) {
            // Preserva la excepción original
        }
    }
}