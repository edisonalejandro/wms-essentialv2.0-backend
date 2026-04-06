package com.wms.essential.controller.etiquetas;

import com.wms.essential.service.etiquetas.EtiquetaService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/etiquetas")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN','SUP','OPE','OPEI')")
public class EtiquetaController {

    private final EtiquetaService svc;

    @GetMapping(value = "/articulo/{codProducto}", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> articulo(@PathVariable String codProducto) {
        byte[] pdf = svc.etiquetaArticulo(codProducto);
        return pdfResponse(pdf, "etiqueta_" + codProducto + ".pdf");
    }

    @GetMapping(value = "/ubicacion/{codUbicacion}", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> ubicacion(@PathVariable String codUbicacion) {
        byte[] pdf = svc.etiquetaUbicacion(codUbicacion);
        return pdfResponse(pdf, "etiqueta_ubi_" + codUbicacion + ".pdf");
    }

    @GetMapping(value = "/despacho/{nroDocumento}", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> despacho(@PathVariable String nroDocumento) {
        byte[] pdf = svc.etiquetaDespacho(nroDocumento);
        return pdfResponse(pdf, "despacho_" + nroDocumento + ".pdf");
    }

    @GetMapping(value = "/bulto/{idBulto}", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> bulto(@PathVariable Long idBulto) {
        byte[] pdf = svc.etiquetaBulto(idBulto);
        return pdfResponse(pdf, "bulto_" + idBulto + ".pdf");
    }

    @GetMapping(value = "/lpn/{codLpn}", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> lpn(@PathVariable String codLpn) {
        byte[] pdf = svc.etiquetaLpn(codLpn);
        return pdfResponse(pdf, "lpn_" + codLpn + ".pdf");
    }

    private ResponseEntity<byte[]> pdfResponse(byte[] pdf, String filename) {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + filename + "\"")
                .contentType(MediaType.APPLICATION_PDF)
                .contentLength(pdf.length)
                .body(pdf);
    }
}
