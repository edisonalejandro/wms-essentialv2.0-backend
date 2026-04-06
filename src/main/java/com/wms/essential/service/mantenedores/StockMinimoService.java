package com.wms.essential.service.mantenedores;

import com.wms.essential.domain.StockMinimo;
import com.wms.essential.domain.StockMinimoId;
import com.wms.essential.repository.StockMinimoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class StockMinimoService {

    private final StockMinimoRepository stockMinimoRepository;

    public List<StockMinimo> listarPorAlmacen(String codAlmacen) {
        return stockMinimoRepository.findByCodAlmacen(codAlmacen);
    }

    public List<StockMinimo> listarPorProducto(String codProducto) {
        return stockMinimoRepository.findByCodProducto(codProducto);
    }

    @Transactional
    public StockMinimo guardar(StockMinimo stockMinimo) {
        return stockMinimoRepository.save(stockMinimo);
    }

    @Transactional
    public void eliminar(String codProducto, String codAlmacen) {
        stockMinimoRepository.deleteById(new StockMinimoId(codProducto, codAlmacen));
    }
}
