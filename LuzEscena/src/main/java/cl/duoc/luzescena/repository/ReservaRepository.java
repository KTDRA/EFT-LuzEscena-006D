package cl.duoc.luzescena.repository;

import cl.duoc.luzescena.dao.PersistenciaException;
import cl.duoc.luzescena.dao.ReservaDAO;
import cl.duoc.luzescena.dao.ReservaMySqlDao;
import cl.duoc.luzescena.model.EstadoSolicitud;
import cl.duoc.luzescena.model.ReservaIluminacion;
import cl.duoc.luzescena.model.Organizador;
import java.util.List;
import java.util.Optional;

public class ReservaRepository implements ReservaDAO {

    private final ReservaDAO dao;

    public ReservaRepository() {
        this.dao = new ReservaMySqlDao();
    }

    public ReservaRepository(ReservaDAO dao) {
        this.dao = dao;
    }

    @Override
    public List<ReservaIluminacion> listarTodas() throws PersistenciaException {
        return dao.listarTodas();
    }

    @Override
    public Optional<ReservaIluminacion> buscarPorCodigo(String codigoReserva) throws PersistenciaException {
        return dao.buscarPorCodigo(codigoReserva);
    }

    @Override
    public List<Organizador> listarOrganizadores() throws PersistenciaException {
        return dao.listarOrganizadores();
    }

    @Override
    public boolean existeCodigo(String codigoReserva) throws PersistenciaException {
        return dao.existeCodigo(codigoReserva);
    }

    @Override
    public void guardar(ReservaIluminacion reserva) throws PersistenciaException {
        dao.guardar(reserva);
    }

    @Override
    public void actualizar(ReservaIluminacion reserva) throws PersistenciaException {
        dao.actualizar(reserva);
    }

    @Override
    public void actualizarEstado(String codigoReserva, EstadoSolicitud nuevoEstado) throws PersistenciaException {
        dao.actualizarEstado(codigoReserva, nuevoEstado);
    }

    @Override
    public void eliminar(String codigoReserva) throws PersistenciaException {
        dao.eliminar(codigoReserva);
    }
}