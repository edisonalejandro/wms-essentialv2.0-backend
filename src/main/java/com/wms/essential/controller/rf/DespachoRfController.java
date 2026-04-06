package com.wms.essential.controller.rf;

import com.wms.essential.domain.Bulto;
import com.wms.essential.domain.DocumentoSalida;
import com.wms.essential.service.salidas.DespachoADMService;
import com.wms.essential.repository.DocumentoSalidaRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/rf/despacho")
@RequiredArgsConstructor
@Tag(name = "RF - Despacho", description = "Endpoints de confirmación de carga para operadores RF")
public class DespachoRfController {

    private final DespachoADMService despachoService;
    private final DocumentoSalidaRepository docRepo;

    @GetMapping("/pendientes")
    @PreAuthorize("hasAnyRole('OPE','OPEI','SUP','ADMIN')")
    @Operation(summary = "Documentos listos para despacho físico (estado ED)")
    public ResponseEntity<List<DocumentoSalida>> pendientes(
            @RequestAttribute("codAlmacen") String codAlmacen) {
        List<DocumentoSalida> docs = docRepo.findByCodAlmacenAndCodEstadoOrderByFechaEmisionDesc(
                codAlmacen, "ED");
        return ResponseEntity.ok(docs);
    }

    @GetMapping("/{nroDoc}/bultos")
    @PreAuthorize("hasAnyRole('OPE','OPEI','SUP','ADMIN')")
    @Operation(summary = "Bultos de un documento de despacho")
    public ResponseEntity<List<Bulto>> bultos(@PathVariable String nroDoc) {
        return ResponseEntity.ok(despachoService.listarBultos(nroDoc));
    }

    @PostMapping("/{nroDoc}/confirmar")
    @PreAuthorize("hasAnyRole('OPE','OPEI','SUP','ADMIN')")
    @Operation(summary = "Confirmar carga física del documento")
    public ResponseEntity<DocumentoSalida> confirmar(@PathVariable String nroDoc) {
        return ResponseEntity.ok(despachoService.confirmarDespacho(nroDoc));
    }
}
