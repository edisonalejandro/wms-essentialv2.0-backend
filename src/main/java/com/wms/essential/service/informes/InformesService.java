package com.wms.essential.service.informes;

import com.wms.essential.domain.MovimientoTransaccional;
import com.wms.essential.repository.MovimientoTransaccionalRepository;
import com.wms.essential.repository.ProductoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class InformesService {

    private final MovimientoTransaccionalRepository movRepo;
    private final ProductoRepository productoRepo;

    private static final DateTimeFormatter FMT = DateTimeFormatter
            .ofPattern("dd/MM/yyyy HH:mm")
            .withZone(ZoneId.systemDefault());

    // Tipos de transacción del sistema
    private static final Map<Integer, String[]> TIPOS = Map.ofEntries(
        Map.entry(100, new String[]{"Entrada Compra",        "E"}),
        Map.entry(110, new String[]{"Entrada Traspaso",      "E"}),
        Map.entry(120, new String[]{"Entrada Devolución",    "E"}),
        Map.entry(200, new String[]{"Carga Máquina",         "E"}),
        Map.entry(301, new String[]{"Almacenamiento LPN",    "E"}),
        Map.entry(302, new String[]{"Reubicación",           "E"}),
        Map.entry(303, new String[]{"Consolidación LPN",     "E"}),
        Map.entry(400, new String[]{"Ajuste Inventario",     "A"}),
        Map.entry(500, new String[]{"Reposición",            "S"}),
        Map.entry(600, new String[]{"Picking Pedido",        "S"}),
        Map.entry(610, new String[]{"Picking Ola",           "S"}),
        Map.entry(620, new String[]{"Despacho Traspaso",     "S"}),
        Map.entry(650, new String[]{"Packing",               "S"}),
        Map.entry(660, new String[]{"Despacho",              "S"}),
        Map.entry(700, new String[]{"Devolución Proveedor",  "E"}),
        Map.entry(800, new String[]{"Conteo Cíclico",        "A"})
    );

    public record KardexLineaDTO(
        Long   idMovimiento,
        String fecha,
        Integer sisTransaccion,
        String tipoMovimiento,
        String signo,           // "E"=entrada, "S"=salida, "A"=ajuste
        String nroDocumento,
        String codUbicacion,
        String codLpn,
        String codUsuario,
        BigDecimal cantidad,
        BigDecimal saldo
    ) {}

    public List<KardexLineaDTO> kardex(String codAlmacen, String codProducto,
                                        LocalDate fechaDesde, LocalDate fechaHasta) {
        Instant desde = fechaDesde.atStartOfDay(ZoneId.systemDefault()).toInstant();
        Instant hasta  = fechaHasta.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant();

        List<MovimientoTransaccional> movs = movRepo.findKardex(codAlmacen, codProducto, desde, hasta);

        List<KardexLineaDTO> resultado = new ArrayList<>();
        BigDecimal saldo = BigDecimal.ZERO;

        for (MovimientoTransaccional m : movs) {
            String[] tipo = TIPOS.getOrDefault(m.getSisTransaccion(), new String[]{"Movimiento " + m.getSisTransaccion(), "A"});
            String signo = tipo[1];
            BigDecimal cant = m.getCantidad() != null ? m.getCantidad() : BigDecimal.ZERO;

            saldo = switch (signo) {
                case "E" -> saldo.add(cant);
                case "S" -> saldo.subtract(cant);
                default  -> saldo.add(cant); // Ajuste: puede ser positivo/negativo según valor
            };

            resultado.add(new KardexLineaDTO(
                m.getIdMovimiento(),
                FMT.format(m.getFechaTransaccion()),
                m.getSisTransaccion(),
                tipo[0],
                signo,
                m.getNroDocumento(),
                m.getCodUbicacion(),
                m.getCodLpn(),
                m.getCodUsuario(),
                cant,
                saldo
            ));
        }

        return resultado;
    }
}
