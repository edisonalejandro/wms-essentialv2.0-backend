package com.wms.essential.controller.transport;

import com.wms.essential.domain.transport.*;
import com.wms.essential.service.transport.VehiculoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/transportes")
@RequiredArgsConstructor
public class VehiculoController {

    private final VehiculoService service;

    // ── Tipos de vehículo ─────────────────────────────────────────────────────

    @GetMapping("/tipos-vehiculo")
    public List<TipoVehiculo> listarTipos() {
        return service.listarTipos();
    }

    @PostMapping("/tipos-vehiculo")
    @ResponseStatus(HttpStatus.CREATED)
    public TipoVehiculo crearTipo(@RequestBody TipoVehiculo tipo) {
        return service.crearTipo(tipo);
    }

    @PutMapping("/tipos-vehiculo/{id}")
    public TipoVehiculo actualizarTipo(@PathVariable Integer id, @RequestBody TipoVehiculo tipo) {
        return service.actualizarTipo(id, tipo);
    }

    @DeleteMapping("/tipos-vehiculo/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminarTipo(@PathVariable Integer id) {
        service.eliminarTipo(id);
    }

    // ── Categorías de vehículo ────────────────────────────────────────────────

    @GetMapping("/categorias-vehiculo")
    public List<CategoriaVehiculo> listarCategorias() {
        return service.listarCategorias();
    }

    @PostMapping("/categorias-vehiculo")
    @ResponseStatus(HttpStatus.CREATED)
    public CategoriaVehiculo crearCategoria(@RequestBody CategoriaVehiculo cat) {
        return service.crearCategoria(cat);
    }

    @PutMapping("/categorias-vehiculo/{id}")
    public CategoriaVehiculo actualizarCategoria(@PathVariable Integer id, @RequestBody CategoriaVehiculo cat) {
        return service.actualizarCategoria(id, cat);
    }

    @DeleteMapping("/categorias-vehiculo/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminarCategoria(@PathVariable Integer id) {
        service.eliminarCategoria(id);
    }

    // ── Empresas transportistas ───────────────────────────────────────────────

    @GetMapping("/transportistas")
    public List<EmpresaTransportista> listarTransportistas() {
        return service.listarTransportistas();
    }

    @PostMapping("/transportistas")
    @ResponseStatus(HttpStatus.CREATED)
    public EmpresaTransportista crearTransportista(@RequestBody EmpresaTransportista t) {
        return service.crearTransportista(t);
    }

    @PutMapping("/transportistas/{id}")
    public EmpresaTransportista actualizarTransportista(@PathVariable Integer id,
                                                         @RequestBody EmpresaTransportista t) {
        return service.actualizarTransportista(id, t);
    }

    @DeleteMapping("/transportistas/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminarTransportista(@PathVariable Integer id) {
        service.eliminarTransportista(id);
    }

    // ── Conductores ────────────────────────────────────────────────────────────

    @GetMapping("/conductores")
    public List<Conductor> listarConductores() {
        return service.listarConductores();
    }

    @PostMapping("/conductores")
    @ResponseStatus(HttpStatus.CREATED)
    public Conductor crearConductor(@RequestBody Conductor c) {
        return service.crearConductor(c);
    }

    @PutMapping("/conductores/{id}")
    public Conductor actualizarConductor(@PathVariable Integer id, @RequestBody Conductor c) {
        return service.actualizarConductor(id, c);
    }

    @DeleteMapping("/conductores/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminarConductor(@PathVariable Integer id) {
        service.eliminarConductor(id);
    }

    // ── Vehículos ─────────────────────────────────────────────────────────────

    @GetMapping("/vehiculos")
    public List<Vehiculo> listarVehiculos() {
        return service.listarVehiculos();
    }

    @GetMapping("/vehiculos/{patente}")
    public Vehiculo obtenerVehiculo(@PathVariable String patente) {
        return service.obtenerVehiculo(patente);
    }

    @PostMapping("/vehiculos")
    @ResponseStatus(HttpStatus.CREATED)
    public Vehiculo crearVehiculo(@RequestBody Vehiculo v) {
        return service.crearVehiculo(v);
    }

    @PutMapping("/vehiculos/{patente}")
    public Vehiculo actualizarVehiculo(@PathVariable String patente, @RequestBody Vehiculo v) {
        return service.actualizarVehiculo(patente, v);
    }

    @DeleteMapping("/vehiculos/{patente}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminarVehiculo(@PathVariable String patente) {
        service.eliminarVehiculo(patente);
    }
}
