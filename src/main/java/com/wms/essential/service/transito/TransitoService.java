package com.wms.essential.service.transito;

import com.wms.essential.domain.DocumentoEntrada;
import com.wms.essential.domain.DocumentoSalida;
import com.wms.essential.repository.DocumentoEntradaRepository;
import com.wms.essential.repository.DocumentoSalidaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class TransitoService {

    private final DocumentoSalidaRepository salidaRepo;
    private final DocumentoEntradaRepository entradaRepo;

    private static final DateTimeFormatter FMT = DateTimeFormatter
            .ofPattern("dd/MM/yyyy HH:mm").withZone(ZoneId.systemDefault());

    // DTO para documentos de salida TR
    public record TransitoSalidaDTO(
        String  nroDocumento,
        String  codEstado,
        String  descripcionEstado,
        String  nroGuia,
        String  patenteVehiculo,
        String  observaciones,
        String  fechaEmision,
        String  fechaDespacho,
        String  codUsuario
    ) {}

    // DTO para documentos de entrada TR (por recibir)
    public record TransitoEntradaDTO(
        String  nroDocumento,
        String  codEstado,
        String  descripcionEstado,
        String  nroDocOrigen,
        String  observaciones,
        String  fechaEmision,
        String  fechaRecepcion,
        String  codUsuario
    ) {}

    // DTO resumen dashboard
    public record TransitoDashboardDTO(
        long salidaPendiente,
        long salidaEnProceso,
        long salidaDespachada,
        long entradaPendiente,
        long entradaEnRecepcion,
        long entradaRecibida,
        List<TransitoSalidaDTO> ultimasSalidas,
        List<TransitoEntradaDTO> ultimasEntradas
    ) {}

    private static final Map<String, String> ESTADO_SALIDA = Map.of(
        "PE", "Pendiente", "LI", "Liberado", "EP", "En Picking",
        "PC", "Picking Completo", "EE", "En Packing", "EM", "Empacado",
        "ED", "En Despacho", "DE", "Despachado", "CE", "Cerrado"
    );

    private static final Map<String, String> ESTADO_ENTRADA = Map.of(
        "PE", "Pendiente", "ER", "En Recepción", "RC", "Recibido Completo", "CE", "Cerrado"
    );

    public List<TransitoSalidaDTO> getSalidas(String codAlmacen) {
        return salidaRepo.findByCodAlmacenAndTipoDocumentoOrderByFechaCreacionDesc(codAlmacen, "TR")
                .stream().map(this::toSalidaDTO).toList();
    }

    public List<TransitoEntradaDTO> getEntradas(String codAlmacen) {
        return entradaRepo.findByCodAlmacenAndTipoDocumentoAndCodEstadoIn(
                    codAlmacen, "TR", List.of("PE", "ER", "RC", "CE"))
                .stream().map(this::toEntradaDTO).toList();
    }

    public TransitoDashboardDTO getDashboard(String codAlmacen) {
        List<DocumentoSalida> salidas = salidaRepo
                .findByCodAlmacenAndTipoDocumentoOrderByFechaCreacionDesc(codAlmacen, "TR");
        List<DocumentoEntrada> entradas = entradaRepo
                .findByCodAlmacenAndTipoDocumentoAndCodEstadoIn(
                    codAlmacen, "TR", List.of("PE", "ER", "RC", "CE"));

        return new TransitoDashboardDTO(
            salidas.stream().filter(s -> s.getCodEstado().equals("PE")).count(),
            salidas.stream().filter(s -> List.of("LI","EP","PC","EE","EM","ED").contains(s.getCodEstado())).count(),
            salidas.stream().filter(s -> List.of("DE","CE").contains(s.getCodEstado())).count(),
            entradas.stream().filter(e -> e.getCodEstado().equals("PE")).count(),
            entradas.stream().filter(e -> e.getCodEstado().equals("ER")).count(),
            entradas.stream().filter(e -> List.of("RC","CE").contains(e.getCodEstado())).count(),
            salidas.stream().limit(5).map(this::toSalidaDTO).toList(),
            entradas.stream().limit(5).map(this::toEntradaDTO).toList()
        );
    }

    private TransitoSalidaDTO toSalidaDTO(DocumentoSalida s) {
        return new TransitoSalidaDTO(
            s.getNroDocumento(),
            s.getCodEstado(),
            ESTADO_SALIDA.getOrDefault(s.getCodEstado(), s.getCodEstado()),
            s.getNroGuia(),
            s.getPatenteVehiculo(),
            s.getObservaciones(),
            s.getFechaEmision() != null ? s.getFechaEmision().toString() : null,
            s.getFechaDespacho() != null ? FMT.format(s.getFechaDespacho()) : null,
            s.getCodUsuario()
        );
    }

    private TransitoEntradaDTO toEntradaDTO(DocumentoEntrada e) {
        return new TransitoEntradaDTO(
            e.getNroDocumento(),
            e.getCodEstado(),
            ESTADO_ENTRADA.getOrDefault(e.getCodEstado(), e.getCodEstado()),
            e.getNroDocOrigen(),
            e.getObservaciones(),
            e.getFechaEmision() != null ? e.getFechaEmision().toString() : null,
            e.getFechaRecepcion() != null ? FMT.format(e.getFechaRecepcion()) : null,
            e.getCodUsuario()
        );
    }
}
