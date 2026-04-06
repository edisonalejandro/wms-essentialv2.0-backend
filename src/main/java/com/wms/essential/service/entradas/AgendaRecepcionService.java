package com.wms.essential.service.entradas;

import com.wms.essential.domain.AgendaRecepcion;
import com.wms.essential.exception.WmsException;
import com.wms.essential.repository.AgendaRecepcionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AgendaRecepcionService {

    private final AgendaRecepcionRepository repo;

    public List<AgendaRecepcion> listarSemana(String codAlmacen, LocalDate fechaInicio) {
        return repo.findByCodAlmacenAndFechaBetweenOrderByFechaAscHoraInicioAsc(
                codAlmacen, fechaInicio, fechaInicio.plusDays(6));
    }

    public List<AgendaRecepcion> listarDia(String codAlmacen, LocalDate fecha) {
        return repo.findByCodAlmacenAndFechaOrderByHoraInicioAsc(codAlmacen, fecha);
    }

    @Transactional
    public AgendaRecepcion crear(AgendaRecepcion agenda) {
        validarHorario(agenda);
        return repo.save(agenda);
    }

    @Transactional
    public AgendaRecepcion actualizar(Long id, AgendaRecepcion datos) {
        AgendaRecepcion existing = repo.findById(id)
                .orElseThrow(() -> WmsException.notFound("AgendaRecepcion", String.valueOf(id)));
        if ("AT".equals(existing.getCodEstado()) || "CA".equals(existing.getCodEstado()))
            throw WmsException.conflict("No se puede modificar una agenda en estado " + existing.getCodEstado());

        existing.setFecha(datos.getFecha());
        existing.setHoraInicio(datos.getHoraInicio());
        existing.setHoraFin(datos.getHoraFin());
        existing.setMuelle(datos.getMuelle());
        existing.setCodProveedor(datos.getCodProveedor());
        existing.setNomProveedorLibre(datos.getNomProveedorLibre());
        existing.setPatente(datos.getPatente());
        existing.setObservacion(datos.getObservacion());
        validarHorario(existing);
        return repo.save(existing);
    }

    @Transactional
    public AgendaRecepcion cambiarEstado(Long id, String nuevoEstado, String nroDocumento) {
        AgendaRecepcion agenda = repo.findById(id)
                .orElseThrow(() -> WmsException.notFound("AgendaRecepcion", String.valueOf(id)));

        switch (nuevoEstado) {
            case "CO" -> { if (!"PE".equals(agenda.getCodEstado())) throw WmsException.conflict("Solo se puede confirmar desde estado PE"); }
            case "AR" -> { if (!"PE".equals(agenda.getCodEstado()) && !"CO".equals(agenda.getCodEstado())) throw WmsException.conflict("El camión solo puede llegar desde PE o CO"); }
            case "AT" -> { if (!"AR".equals(agenda.getCodEstado())) throw WmsException.conflict("Solo se puede atender desde estado AR"); }
            case "CA" -> { if ("AT".equals(agenda.getCodEstado())) throw WmsException.conflict("No se puede cancelar una agenda ya atendida"); }
            default   -> throw WmsException.conflict("Estado inválido: " + nuevoEstado);
        }
        agenda.setCodEstado(nuevoEstado);
        if (nroDocumento != null && !nroDocumento.isBlank())
            agenda.setNroDocumento(nroDocumento);
        return repo.save(agenda);
    }

    @Transactional
    public void eliminar(Long id) {
        AgendaRecepcion agenda = repo.findById(id)
                .orElseThrow(() -> WmsException.notFound("AgendaRecepcion", String.valueOf(id)));
        if ("AT".equals(agenda.getCodEstado()))
            throw WmsException.conflict("No se puede eliminar una agenda ya atendida");
        repo.delete(agenda);
    }

    private void validarHorario(AgendaRecepcion a) {
        if (a.getHoraFin().isBefore(a.getHoraInicio()) || a.getHoraFin().equals(a.getHoraInicio()))
            throw WmsException.conflict("Hora fin debe ser posterior a hora inicio");
    }
}
