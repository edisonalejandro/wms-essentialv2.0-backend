package com.wms.essential.service.transport;

import com.wms.essential.domain.transport.*;
import com.wms.essential.exception.WmsException;
import com.wms.essential.repository.transport.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class VehiculoService {

    private final VehiculoRepository vehiculoRepo;
    private final TipoVehiculoRepository tipoRepo;
    private final CategoriaVehiculoRepository categoriaRepo;
    private final EmpresaTransportistaRepository transportistaRepo;
    private final ConductorRepository conductorRepo;

    // ── Tipos de vehículo ────────────────────────────────────────────────────

    public List<TipoVehiculo> listarTipos() {
        return tipoRepo.findByCodEstadoOrderByNomTipoVehiculoAsc("A");
    }

    public TipoVehiculo crearTipo(TipoVehiculo tipo) {
        tipo.setCodEstado("A");
        return tipoRepo.save(tipo);
    }

    @Transactional
    public TipoVehiculo actualizarTipo(Integer id, TipoVehiculo datos) {
        TipoVehiculo tipo = tipoRepo.findById(id)
                .orElseThrow(() -> WmsException.notFound("TipoVehiculo", String.valueOf(id)));
        tipo.setNomTipoVehiculo(datos.getNomTipoVehiculo());
        tipo.setCodEstado(datos.getCodEstado());
        return tipoRepo.save(tipo);
    }

    @Transactional
    public void eliminarTipo(Integer id) {
        TipoVehiculo tipo = tipoRepo.findById(id)
                .orElseThrow(() -> WmsException.notFound("TipoVehiculo", String.valueOf(id)));
        tipo.setCodEstado("I");
        tipoRepo.save(tipo);
    }

    // ── Categorías de vehículo ───────────────────────────────────────────────

    public List<CategoriaVehiculo> listarCategorias() {
        return categoriaRepo.findByCodEstadoOrderByNomCategoriaVehiculoAsc("A");
    }

    public CategoriaVehiculo crearCategoria(CategoriaVehiculo cat) {
        cat.setCodEstado("A");
        return categoriaRepo.save(cat);
    }

    @Transactional
    public CategoriaVehiculo actualizarCategoria(Integer id, CategoriaVehiculo datos) {
        CategoriaVehiculo cat = categoriaRepo.findById(id)
                .orElseThrow(() -> WmsException.notFound("CategoriaVehiculo", String.valueOf(id)));
        cat.setNomCategoriaVehiculo(datos.getNomCategoriaVehiculo());
        cat.setCodEstado(datos.getCodEstado());
        return categoriaRepo.save(cat);
    }

    @Transactional
    public void eliminarCategoria(Integer id) {
        CategoriaVehiculo cat = categoriaRepo.findById(id)
                .orElseThrow(() -> WmsException.notFound("CategoriaVehiculo", String.valueOf(id)));
        cat.setCodEstado("I");
        categoriaRepo.save(cat);
    }

    // ── Empresas transportistas ───────────────────────────────────────────────

    public List<EmpresaTransportista> listarTransportistas() {
        return transportistaRepo.findByCodEstadoOrderByNomTransportistaAsc("A");
    }

    public EmpresaTransportista crearTransportista(EmpresaTransportista t) {
        t.setCodEstado("A");
        return transportistaRepo.save(t);
    }

    @Transactional
    public EmpresaTransportista actualizarTransportista(Integer id, EmpresaTransportista datos) {
        EmpresaTransportista t = transportistaRepo.findById(id)
                .orElseThrow(() -> WmsException.notFound("EmpresaTransportista", String.valueOf(id)));
        t.setNomTransportista(datos.getNomTransportista());
        t.setRutTransportista(datos.getRutTransportista());
        t.setTelefono(datos.getTelefono());
        t.setCorreo(datos.getCorreo());
        t.setCodEstado(datos.getCodEstado());
        return transportistaRepo.save(t);
    }

    @Transactional
    public void eliminarTransportista(Integer id) {
        EmpresaTransportista t = transportistaRepo.findById(id)
                .orElseThrow(() -> WmsException.notFound("EmpresaTransportista", String.valueOf(id)));
        t.setCodEstado("I");
        transportistaRepo.save(t);
    }

    // ── Conductores ─────────────────────────────────────────────────────────

    public List<Conductor> listarConductores() {
        return conductorRepo.findByCodEstadoOrderByNomConductorAsc("A");
    }

    public Conductor crearConductor(Conductor c) {
        c.setCodEstado("A");
        return conductorRepo.save(c);
    }

    @Transactional
    public Conductor actualizarConductor(Integer id, Conductor datos) {
        Conductor c = conductorRepo.findById(id)
                .orElseThrow(() -> WmsException.notFound("Conductor", String.valueOf(id)));
        c.setNomConductor(datos.getNomConductor());
        c.setRutConductor(datos.getRutConductor());
        c.setLicencia(datos.getLicencia());
        c.setEmpresaTransportista(datos.getEmpresaTransportista());
        c.setCodEstado(datos.getCodEstado());
        return conductorRepo.save(c);
    }

    @Transactional
    public void eliminarConductor(Integer id) {
        Conductor c = conductorRepo.findById(id)
                .orElseThrow(() -> WmsException.notFound("Conductor", String.valueOf(id)));
        c.setCodEstado("I");
        conductorRepo.save(c);
    }

    // ── Vehículos ─────────────────────────────────────────────────────────

    public List<Vehiculo> listarVehiculos() {
        return vehiculoRepo.findByCodEstadoOrderByPatenteAsc("A");
    }

    public Vehiculo obtenerVehiculo(String patente) {
        return vehiculoRepo.findById(patente.toUpperCase())
                .orElseThrow(() -> WmsException.notFound("Vehiculo", patente));
    }

    public Vehiculo crearVehiculo(Vehiculo v) {
        v.setPatente(v.getPatente().toUpperCase());
        v.setCodEstado("A");
        return vehiculoRepo.save(v);
    }

    @Transactional
    public Vehiculo actualizarVehiculo(String patente, Vehiculo datos) {
        Vehiculo v = vehiculoRepo.findById(patente.toUpperCase())
                .orElseThrow(() -> WmsException.notFound("Vehiculo", patente));
        v.setTipoVehiculo(datos.getTipoVehiculo());
        v.setCategoriaVehiculo(datos.getCategoriaVehiculo());
        v.setEmpresaTransportista(datos.getEmpresaTransportista());
        v.setAnno(datos.getAnno());
        v.setMarca(datos.getMarca());
        v.setCodEstado(datos.getCodEstado());
        return vehiculoRepo.save(v);
    }

    @Transactional
    public void eliminarVehiculo(String patente) {
        Vehiculo v = vehiculoRepo.findById(patente.toUpperCase())
                .orElseThrow(() -> WmsException.notFound("Vehiculo", patente));
        v.setCodEstado("I");
        vehiculoRepo.save(v);
    }
}
