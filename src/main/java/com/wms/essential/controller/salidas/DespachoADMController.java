package com.wms.essential.controller.salidas;

import com.wms.essential.domain.Bulto;
import com.wms.essential.domain.DetallePacking;
import com.wms.essential.domain.DocumentoSalida;
import com.wms.essential.service.salidas.DespachoADMService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/despacho")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN','SUP')")
public class DespachoADMController {

    private final DespachoADMService svc;

    // ─── Consultas ─────────────────────────────────────────────────────────────

    @GetMapping("/pendientes")
    public Page<DocumentoSalida> pendientes(
            @RequestParam String codAlmacen,
            @RequestParam(required = false) String estado,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "15") int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("fechaEmision").descending());
        return svc.listarPendientes(codAlmacen, estado, pageable);
    }

    @GetMapping("/historico")
    public Page<DocumentoSalida> historico(
            @RequestParam String codAlmacen,
            @RequestParam(required = false) String desde,
            @RequestParam(required = false) String hasta,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "15") int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("fechaDespacho").descending());
        return svc.historico(codAlmacen, desde, hasta, pageable);
    }

    // ─── Bultos ────────────────────────────────────────────────────────────────

    @GetMapping("/{nroDoc}/bultos")
    public List<Bulto> listarBultos(@PathVariable String nroDoc) {
        return svc.listarBultos(nroDoc);
    }

    @PostMapping("/{nroDoc}/bultos")
    public ResponseEntity<Bulto> crearBulto(
            @PathVariable String nroDoc,
            @RequestBody Map<String, Object> body) {
        String codAlmacen  = (String) body.get("codAlmacen");
        BigDecimal peso    = body.get("pesoTotal") != null
                ? new BigDecimal(body.get("pesoTotal").toString()) : null;
        return ResponseEntity.ok(svc.crearBulto(nroDoc, codAlmacen, peso));
    }

    @GetMapping("/bultos/{idBulto}/items")
    public List<DetallePacking> itemsBulto(@PathVariable Long idBulto) {
        return svc.listarItemsBulto(idBulto);
    }

    @PostMapping("/bultos/{idBulto}/items")
    public ResponseEntity<DetallePacking> agregarItem(
            @PathVariable Long idBulto,
            @RequestBody Map<String, Object> body) {
        String nroLinea       = (String) body.get("nroLinea");
        BigDecimal cantidad   = new BigDecimal(body.get("cantidadEmpacada").toString());
        return ResponseEntity.ok(svc.agregarItemBulto(idBulto, nroLinea, cantidad));
    }

    @PostMapping("/bultos/{idBulto}/cerrar")
    public ResponseEntity<Bulto> cerrarBulto(@PathVariable Long idBulto) {
        return ResponseEntity.ok(svc.cerrarBulto(idBulto));
    }

    // ─── Despacho ──────────────────────────────────────────────────────────────

    @PostMapping("/{nroDoc}/liberar")
    public ResponseEntity<DocumentoSalida> liberar(
            @PathVariable String nroDoc,
            @RequestBody Map<String, Object> body) {
        String nroGuia         = (String) body.get("nroGuia");
        Integer codTransportista = body.get("codTransportista") != null
                ? Integer.parseInt(body.get("codTransportista").toString()) : null;
        String patente         = (String) body.get("patenteVehiculo");
        return ResponseEntity.ok(svc.liberarParaDespacho(nroDoc, nroGuia, codTransportista, patente));
    }

    @PostMapping("/{nroDoc}/confirmar")
    public ResponseEntity<DocumentoSalida> confirmar(@PathVariable String nroDoc) {
        return ResponseEntity.ok(svc.confirmarDespacho(nroDoc));
    }

    @PostMapping("/{nroDoc}/confirmar-parcial")
    public ResponseEntity<DocumentoSalida> confirmarParcial(
            @PathVariable String nroDoc,
            @RequestBody Map<String, Object> body) {
        @SuppressWarnings("unchecked")
        List<Integer> raw = (List<Integer>) body.get("idBultos");
        List<Long> idBultos = raw.stream().map(Integer::longValue).toList();
        return ResponseEntity.ok(svc.confirmarDespachoParcial(nroDoc, idBultos));
    }

    @PostMapping("/{nroDoc}/anular")
    public ResponseEntity<DocumentoSalida> anular(@PathVariable String nroDoc) {
        return ResponseEntity.ok(svc.anularDespacho(nroDoc));
    }
}
