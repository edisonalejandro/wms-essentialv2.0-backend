package com.wms.essential.util;

import com.wms.essential.domain.MovimientoTransaccional;
import com.wms.essential.repository.MovimientoTransaccionalRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
public class MovimientoHelper {

    private final MovimientoTransaccionalRepository movimientoRepository;

    public void registrar(int transaccion, String almacen, String usuario,
                          String ubicacion, String ubicacion2,
                          String producto, String lpn,
                          String nroDocumento, String nroLinea,
                          BigDecimal cantidad, BigDecimal cantidad2,
                          String maquina, String dispositivo) {
        movimientoRepository.save(MovimientoTransaccional.builder()
                .sisTransaccion(transaccion)
                .codAlmacen(almacen)
                .codUsuario(usuario)
                .codUbicacion(ubicacion)
                .codUbicacion2(ubicacion2)
                .codProducto(producto)
                .codLpn(lpn)
                .nroDocumento(nroDocumento)
                .nroLinea(nroLinea)
                .cantidad(cantidad)
                .cantidad2(cantidad2)
                .codMaquina(maquina)
                .codDispositivo(dispositivo)
                .build());
    }
}
