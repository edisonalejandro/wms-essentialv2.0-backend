package com.wms.essential.service.mantenedores;

import com.wms.essential.domain.Producto;
import com.wms.essential.exception.WmsException;
import com.wms.essential.repository.ProductoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProductoService {

    private final ProductoRepository productoRepository;

    public Page<Producto> buscar(String descripcion, String estado, Pageable pageable) {
        return productoRepository.buscar(descripcion, estado, pageable);
    }

    public Producto obtener(String codProducto) {
        return productoRepository.findById(codProducto)
                .orElseThrow(() -> WmsException.notFound("Producto", codProducto));
    }

    @Transactional
    public Producto crear(Producto producto) {
        if (productoRepository.existsById(producto.getCodProducto())) {
            throw WmsException.conflict("Ya existe un producto con código: " + producto.getCodProducto());
        }
        return productoRepository.save(producto);
    }

    @Transactional
    public Producto actualizar(String codProducto, Producto datos) {
        Producto producto = obtener(codProducto);
        producto.setDescripcion(datos.getDescripcion());
        producto.setUnidadMedida(datos.getUnidadMedida());
        producto.setPeso(datos.getPeso());
        producto.setVolumen(datos.getVolumen());
        producto.setRotacion(datos.getRotacion());
        producto.setCodEstado(datos.getCodEstado());
        return productoRepository.save(producto);
    }

    @Transactional
    public void desactivar(String codProducto) {
        Producto producto = obtener(codProducto);
        producto.setCodEstado("I");
        productoRepository.save(producto);
    }
}
