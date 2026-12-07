package cl.duoc.luzescena.dao;

import cl.duoc.luzescena.model.EstadoSolicitud;
import cl.duoc.luzescena.model.Organizador;
import cl.duoc.luzescena.model.ReservaIluminacion;
import java.util.List;
import java.util.Optional;

public interface ReservaDAO {

    List<ReservaIluminacion> listarTodas() throws PersistenciaException;

    List<Organizador> listarOrganizadores() throws PersistenciaException;

    Optional<ReservaIluminacion> buscarPorCodigo(String codigoReserva) throws PersistenciaException;

    boolean existeCodigo(String codigoReserva) throws PersistenciaException;

    void guardar(ReservaIluminacion reserva) throws PersistenciaException;

    void actualizar(ReservaIluminacion reserva) throws PersistenciaException;

    void actualizarEstado(String codigoReserva, EstadoSolicitud nuevoEstado) throws PersistenciaException;

    void eliminar(String codigoReserva) throws PersistenciaException;
}