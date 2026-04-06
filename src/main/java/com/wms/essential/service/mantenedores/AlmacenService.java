package com.wms.essential.service.mantenedores;

import com.wms.essential.domain.Almacen;
import com.wms.essential.exception.WmsException;
import com.wms.essential.repository.AlmacenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AlmacenService {
    private final AlmacenRepository almacenRepository;

    public List<Almacen> listar() { return almacenRepository.findAll(); }

    public Almacen obtener(String cod) {
        return almacenRepository.findById(cod)
                .orElseThrow(() -> WmsException.notFound("Almacen", cod));
    }

    @Transactional
    public Almacen crear(Almacen almacen) {
        if (almacenRepository.existsById(almacen.getCodAlmacen()))
            throw WmsException.conflict("Ya existe almacén con código: " + almacen.getCodAlmacen());
        return almacenRepository.save(almacen);
    }

    @Transactional
    public Almacen actualizar(String cod, Almacen datos) {
        Almacen a = obtener(cod);
        a.setNomAlmacen(datos.getNomAlmacen());
        a.setDireccion(datos.getDireccion());
        a.setCodEstado(datos.getCodEstado());
        return almacenRepository.save(a);
    }
}
