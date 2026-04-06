package com.wms.essential.service.inventario;

import com.wms.essential.domain.InventarioAlmacen;
import com.wms.essential.repository.InventarioAlmacenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class InventarioService {

    private final InventarioAlmacenRepository inventarioRepo;

    public List<InventarioAlmacen> consultarPorUbicacion(String codAlmacen, String codUbicacion) {
        return inventarioRepo.findByCodAlmacenAndCodUbicacion(codAlmacen, codUbicacion);
    }

    public List<InventarioAlmacen> consultarPorProducto(String codAlmacen, String codProducto) {
        return inventarioRepo.findByCodAlmacenAndCodProducto(codAlmacen, codProducto);
    }

    public List<InventarioAlmacen> consultarPorLpn(String codAlmacen, String codLpn) {
        return inventarioRepo.findByCodAlmacenAndCodLpn(codAlmacen, codLpn);
    }
}
