package com.wms.essential.service.mantenedores;

import com.wms.essential.domain.CodigoBarra;
import com.wms.essential.exception.WmsException;
import com.wms.essential.repository.CodigoBarraRepository;
import com.wms.essential.repository.ProductoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CodigoBarraService {

    private final CodigoBarraRepository codigoBarraRepository;
    private final ProductoRepository productoRepository;

    public List<CodigoBarra> listarPorProducto(String codProducto) {
        if (!productoRepository.existsById(codProducto)) {
            throw WmsException.notFound("Producto", codProducto);
        }
        return codigoBarraRepository.findByCodProductoAndCodEstado(codProducto, "A");
    }

    public CodigoBarra buscarPorCodigo(String codigo) {
        return codigoBarraRepository.findByCodigo(codigo)
                .orElseThrow(() -> WmsException.notFound("CodigoBarra", codigo));
    }

    @Transactional
    public CodigoBarra crear(String codProducto, CodigoBarra datos) {
        if (!productoRepository.existsById(codProducto)) {
            throw WmsException.notFound("Producto", codProducto);
        }
        if (codigoBarraRepository.existsByCodigo(datos.getCodigo())) {
            throw WmsException.conflict("Ya existe el código de barra: " + datos.getCodigo());
        }
        if (Boolean.TRUE.equals(datos.getEsPrincipal())) {
            codigoBarraRepository.findByCodProductoAndCodEstado(codProducto, "A").forEach(cb -> {
                cb.setEsPrincipal(false);
                codigoBarraRepository.save(cb);
            });
        }
        datos.setCodProducto(codProducto);
        datos.setCodEstado("A");
        return codigoBarraRepository.save(datos);
    }

    @Transactional
    public CodigoBarra actualizar(Long id, CodigoBarra datos) {
        CodigoBarra cb = codigoBarraRepository.findById(id)
                .orElseThrow(() -> WmsException.notFound("CodigoBarra", String.valueOf(id)));
        if (Boolean.TRUE.equals(datos.getEsPrincipal())) {
            codigoBarraRepository.findByCodProductoAndCodEstado(cb.getCodProducto(), "A").forEach(c -> {
                c.setEsPrincipal(false);
                codigoBarraRepository.save(c);
            });
        }
        cb.setCodigo(datos.getCodigo());
        cb.setTipo(datos.getTipo());
        cb.setEsPrincipal(datos.getEsPrincipal());
        return codigoBarraRepository.save(cb);
    }

    @Transactional
    public void eliminar(Long id) {
        CodigoBarra cb = codigoBarraRepository.findById(id)
                .orElseThrow(() -> WmsException.notFound("CodigoBarra", String.valueOf(id)));
        cb.setCodEstado("I");
        codigoBarraRepository.save(cb);
    }
}
