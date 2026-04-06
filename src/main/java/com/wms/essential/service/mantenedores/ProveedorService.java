package com.wms.essential.service.mantenedores;

import com.wms.essential.domain.Proveedor;
import com.wms.essential.exception.WmsException;
import com.wms.essential.repository.ProveedorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProveedorService {

    private final ProveedorRepository proveedorRepository;

    public Page<Proveedor> buscar(String nombre, String estado, Pageable pageable) {
        Specification<Proveedor> spec = Specification.where(null);
        if (nombre != null && !nombre.isBlank()) {
            spec = spec.and((root, q, cb) ->
                cb.like(cb.lower(root.get("nomProveedor")), "%" + nombre.toLowerCase() + "%"));
        }
        if (estado != null && !estado.isBlank()) {
            spec = spec.and((root, q, cb) -> cb.equal(root.get("codEstado"), estado));
        }
        return proveedorRepository.findAll(spec, pageable);
    }

    public Proveedor obtener(String codProveedor) {
        return proveedorRepository.findById(codProveedor)
                .orElseThrow(() -> WmsException.notFound("Proveedor", codProveedor));
    }

    @Transactional
    public Proveedor crear(Proveedor proveedor) {
        if (proveedorRepository.existsById(proveedor.getCodProveedor())) {
            throw WmsException.conflict("Ya existe un proveedor con código: " + proveedor.getCodProveedor());
        }
        return proveedorRepository.save(proveedor);
    }

    @Transactional
    public Proveedor actualizar(String cod, Proveedor datos) {
        Proveedor proveedor = obtener(cod);
        proveedor.setNomProveedor(datos.getNomProveedor());
        proveedor.setDireccion(datos.getDireccion());
        proveedor.setTelefono(datos.getTelefono());
        proveedor.setEmail(datos.getEmail());
        proveedor.setCodEstado(datos.getCodEstado());
        return proveedorRepository.save(proveedor);
    }

    @Transactional
    public void desactivar(String cod) {
        Proveedor proveedor = obtener(cod);
        proveedor.setCodEstado("I");
        proveedorRepository.save(proveedor);
    }
}
