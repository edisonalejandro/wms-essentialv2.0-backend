package com.wms.essential.service.mantenedores;

import com.wms.essential.domain.ClaseArticulo;
import com.wms.essential.domain.FamiliaArticulo;
import com.wms.essential.exception.WmsException;
import com.wms.essential.repository.ClaseArticuloRepository;
import com.wms.essential.repository.FamiliaArticuloRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class FamiliaClaseService {

    private final FamiliaArticuloRepository familiaRepository;
    private final ClaseArticuloRepository claseRepository;

    // ── Familias ──────────────────────────────────────────────────

    public Page<FamiliaArticulo> buscarFamilias(String nombre, String estado, Pageable pageable) {
        Specification<FamiliaArticulo> spec = Specification.where(null);
        if (nombre != null && !nombre.isBlank()) {
            spec = spec.and((root, q, cb) ->
                cb.like(cb.lower(root.get("nomFamilia")), "%" + nombre.toLowerCase() + "%"));
        }
        if (estado != null && !estado.isBlank()) {
            spec = spec.and((root, q, cb) -> cb.equal(root.get("codEstado"), estado));
        }
        return familiaRepository.findAll(spec, pageable);
    }

    public List<FamiliaArticulo> listarFamiliasActivas() {
        return familiaRepository.findByCodEstado("A");
    }

    public FamiliaArticulo obtenerFamilia(String cod) {
        return familiaRepository.findById(cod)
                .orElseThrow(() -> WmsException.notFound("FamiliaArticulo", cod));
    }

    @Transactional
    public FamiliaArticulo crearFamilia(FamiliaArticulo familia) {
        if (familiaRepository.existsById(familia.getCodFamilia())) {
            throw WmsException.conflict("Ya existe una familia con codigo: " + familia.getCodFamilia());
        }
        return familiaRepository.save(familia);
    }

    @Transactional
    public FamiliaArticulo actualizarFamilia(String cod, FamiliaArticulo datos) {
        FamiliaArticulo familia = obtenerFamilia(cod);
        familia.setNomFamilia(datos.getNomFamilia());
        familia.setDescripcion(datos.getDescripcion());
        familia.setCodEstado(datos.getCodEstado());
        return familiaRepository.save(familia);
    }

    @Transactional
    public void desactivarFamilia(String cod) {
        FamiliaArticulo familia = obtenerFamilia(cod);
        familia.setCodEstado("I");
        familiaRepository.save(familia);
    }

    // ── Clases ────────────────────────────────────────────────────

    public Page<ClaseArticulo> buscarClases(String nombre, String codFamilia, String estado, Pageable pageable) {
        Specification<ClaseArticulo> spec = Specification.where(null);
        if (nombre != null && !nombre.isBlank()) {
            spec = spec.and((root, q, cb) ->
                cb.like(cb.lower(root.get("nomClase")), "%" + nombre.toLowerCase() + "%"));
        }
        if (codFamilia != null && !codFamilia.isBlank()) {
            spec = spec.and((root, q, cb) -> cb.equal(root.get("codFamilia"), codFamilia));
        }
        if (estado != null && !estado.isBlank()) {
            spec = spec.and((root, q, cb) -> cb.equal(root.get("codEstado"), estado));
        }
        return claseRepository.findAll(spec, pageable);
    }

    public List<ClaseArticulo> listarClasesPorFamilia(String codFamilia) {
        return claseRepository.findByCodFamiliaAndCodEstado(codFamilia, "A");
    }

    public ClaseArticulo obtenerClase(String cod) {
        return claseRepository.findById(cod)
                .orElseThrow(() -> WmsException.notFound("ClaseArticulo", cod));
    }

    @Transactional
    public ClaseArticulo crearClase(ClaseArticulo clase) {
        if (claseRepository.existsById(clase.getCodClase())) {
            throw WmsException.conflict("Ya existe una clase con codigo: " + clase.getCodClase());
        }
        return claseRepository.save(clase);
    }

    @Transactional
    public ClaseArticulo actualizarClase(String cod, ClaseArticulo datos) {
        ClaseArticulo clase = obtenerClase(cod);
        clase.setNomClase(datos.getNomClase());
        clase.setCodFamilia(datos.getCodFamilia());
        clase.setDescripcion(datos.getDescripcion());
        clase.setCodEstado(datos.getCodEstado());
        return claseRepository.save(clase);
    }

    @Transactional
    public void desactivarClase(String cod) {
        ClaseArticulo clase = obtenerClase(cod);
        clase.setCodEstado("I");
        claseRepository.save(clase);
    }
}
