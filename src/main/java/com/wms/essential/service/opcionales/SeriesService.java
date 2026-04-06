package com.wms.essential.service.opcionales;

import com.wms.essential.domain.SerieArticulo;
import com.wms.essential.exception.WmsException;
import com.wms.essential.repository.SerieArticuloRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SeriesService {

    private final SerieArticuloRepository serieRepo;

    public Page<SerieArticulo> listar(String codAlmacen, String codProducto, Pageable pageable) {
        return serieRepo.findByCodAlmacenAndCodProductoOrderByFechaCreacionDesc(codAlmacen, codProducto, pageable);
    }

    public List<SerieArticulo> listarDisponibles(String codAlmacen) {
        return serieRepo.findByCodAlmacenAndCodEstadoOrderByFechaIngresoDesc(codAlmacen, "DI");
    }

    public SerieArticulo buscar(String nroSerie, String codAlmacen) {
        return serieRepo.findByNroSerieAndCodAlmacen(nroSerie, codAlmacen)
                .orElseThrow(() -> WmsException.notFound("SerieArticulo", nroSerie));
    }

    @Transactional
    public SerieArticulo ingresar(String codAlmacen, String codProducto, String nroSerie,
                                   String codUbicacion, String codLpn, String nroDocumento,
                                   String observaciones, String codUsuario) {

        if (serieRepo.existsByNroSerieAndCodAlmacen(nroSerie, codAlmacen)) {
            throw WmsException.conflict("El número de serie '" + nroSerie + "' ya existe en este almacén");
        }

        SerieArticulo serie = SerieArticulo.builder()
                .nroSerie(nroSerie)
                .codAlmacen(codAlmacen)
                .codProducto(codProducto)
                .codUbicacion(codUbicacion)
                .codLpn(codLpn)
                .nroDocumento(nroDocumento)
                .observaciones(observaciones)
                .codUsuario(codUsuario)
                .codEstado("DI")
                .fechaIngreso(LocalDate.now())
                .build();

        return serieRepo.save(serie);
    }

    @Transactional
    public SerieArticulo despachar(String nroSerie, String codAlmacen, String nroDocumento) {
        SerieArticulo serie = buscar(nroSerie, codAlmacen);

        if (!"DI".equals(serie.getCodEstado())) {
            throw WmsException.unprocessable("La serie no está disponible (estado: " + serie.getCodEstado() + ")", "nroSerie");
        }

        serie.setCodEstado("DS");
        serie.setNroDocumento(nroDocumento);
        serie.setFechaEgreso(LocalDate.now());
        return serieRepo.save(serie);
    }

    @Transactional
    public SerieArticulo anular(String nroSerie, String codAlmacen) {
        SerieArticulo serie = buscar(nroSerie, codAlmacen);
        serie.setCodEstado("DI");
        serie.setFechaEgreso(null);
        return serieRepo.save(serie);
    }

    @Transactional
    public void eliminar(Long idSerie) {
        SerieArticulo serie = serieRepo.findById(idSerie)
                .orElseThrow(() -> WmsException.notFound("SerieArticulo", String.valueOf(idSerie)));
        if ("DS".equals(serie.getCodEstado())) {
            throw WmsException.conflict("No se puede eliminar una serie ya despachada");
        }
        serieRepo.delete(serie);
    }
}
