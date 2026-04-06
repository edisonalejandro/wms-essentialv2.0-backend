package com.wms.essential.service.etiquetas;

import com.lowagie.text.*;
import com.lowagie.text.pdf.*;
import com.wms.essential.domain.*;
import com.wms.essential.exception.WmsException;
import com.wms.essential.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EtiquetaService {

    private final ProductoRepository productoRepo;
    private final UbicacionFisicaRepository ubicacionRepo;
    private final DocumentoSalidaRepository docSalidaRepo;
    private final BultoRepository bultoRepo;
    private final DetalleSalidaRepository detalleSalidaRepo;
    private final LpnRepository lpnRepo;

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm").withZone(ZoneId.systemDefault());
    private static final DateTimeFormatter FMT_DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy").withZone(ZoneId.systemDefault());

    private static final Font FONT_TITLE  = new Font(Font.HELVETICA, 14, Font.BOLD, new Color(30, 41, 59));
    private static final Font FONT_HEADER = new Font(Font.HELVETICA, 10, Font.BOLD, new Color(255, 255, 255));
    private static final Font FONT_LABEL  = new Font(Font.HELVETICA, 8,  Font.NORMAL, new Color(100, 116, 139));
    private static final Font FONT_VALUE  = new Font(Font.HELVETICA, 10, Font.BOLD,   new Color(30, 41, 59));
    private static final Font FONT_SMALL  = new Font(Font.HELVETICA, 7,  Font.NORMAL, new Color(148, 163, 184));
    private static final Font FONT_BIG    = new Font(Font.HELVETICA, 18, Font.BOLD,   new Color(30, 41, 59));
    private static final Color COLOR_HEADER = new Color(99, 102, 241);
    private static final Color COLOR_ALT    = new Color(248, 250, 252);

    // ─────────────────────────────────────────────
    //  ETIQUETA ARTÍCULO
    // ─────────────────────────────────────────────
    public byte[] etiquetaArticulo(String codProducto) {
        Producto prod = productoRepo.findById(codProducto)
                .orElseThrow(() -> WmsException.notFound("Producto", codProducto));

        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Rectangle pageSize = new Rectangle(283, 170);
            Document doc = new Document(pageSize, 10, 10, 10, 10);
            PdfWriter.getInstance(doc, out);
            doc.open();

            // Header banner
            PdfPTable banner = new PdfPTable(1);
            banner.setWidthPercentage(100);
            PdfPCell bannerCell = new PdfPCell(new Phrase("WMS Essential — Artículo", FONT_HEADER));
            bannerCell.setBackgroundColor(COLOR_HEADER);
            bannerCell.setPadding(6);
            bannerCell.setBorder(Rectangle.NO_BORDER);
            banner.addCell(bannerCell);
            doc.add(banner);
            doc.add(new Paragraph(" ", FONT_SMALL));

            PdfPTable table = new PdfPTable(2);
            table.setWidthPercentage(100);
            table.setWidths(new float[]{1, 2.5f});
            addRow(table, "CÓDIGO",      prod.getCodProducto(), false);
            addRow(table, "DESCRIPCIÓN", prod.getDescripcion(), true);
            addRow(table, "UNIDAD",      prod.getUnidadMedida() != null ? prod.getUnidadMedida() : "UN", false);
            doc.add(table);

            doc.close();
            return out.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Error generando etiqueta artículo", e);
        }
    }

    // ─────────────────────────────────────────────
    //  ETIQUETA UBICACIÓN FÍSICA
    // ─────────────────────────────────────────────
    public byte[] etiquetaUbicacion(String codUbicacion) {
        UbicacionFisica ubi = ubicacionRepo.findById(codUbicacion)
                .orElseThrow(() -> WmsException.notFound("UbicacionFisica", codUbicacion));

        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Rectangle pageSize = new Rectangle(226, 113);
            Document doc = new Document(pageSize, 8, 8, 8, 8);
            PdfWriter.getInstance(doc, out);
            doc.open();

            PdfPTable banner = new PdfPTable(1);
            banner.setWidthPercentage(100);
            PdfPCell bc = new PdfPCell(new Phrase("UBICACIÓN FÍSICA", FONT_HEADER));
            bc.setBackgroundColor(new Color(14, 165, 233));
            bc.setPadding(5); bc.setBorder(Rectangle.NO_BORDER);
            bc.setHorizontalAlignment(Element.ALIGN_CENTER);
            banner.addCell(bc);
            doc.add(banner);
            doc.add(new Paragraph(" ", FONT_SMALL));

            Paragraph cod = new Paragraph(ubi.getCodUbicacion(), FONT_BIG);
            cod.setAlignment(Element.ALIGN_CENTER);
            doc.add(cod);

            if (ubi.getCodZona() != null) {
                Paragraph zona = new Paragraph("Zona: " + ubi.getCodZona() +
                        (ubi.getCalle() != null ? "  Calle: " + ubi.getCalle() : ""), FONT_SMALL);
                zona.setAlignment(Element.ALIGN_CENTER);
                doc.add(zona);
            }

            doc.close();
            return out.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Error generando etiqueta ubicación", e);
        }
    }

    // ─────────────────────────────────────────────
    //  GUÍA DE DESPACHO — hoja A4 completa
    // ─────────────────────────────────────────────
    public byte[] etiquetaDespacho(String nroDocumento) {
        DocumentoSalida ds = docSalidaRepo.findById(nroDocumento)
                .orElseThrow(() -> WmsException.notFound("DocumentoSalida", nroDocumento));

        List<Bulto>        bultos   = bultoRepo.findByNroDocSalidaOrderByFechaCreacionDesc(nroDocumento);
        List<DetalleSalida> detalles = detalleSalidaRepo.findByNroDocumento(nroDocumento);

        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Document doc = new Document(PageSize.A4, 36, 36, 36, 36);
            PdfWriter.getInstance(doc, out);
            doc.open();

            // ── Título ──────────────────────────
            PdfPTable titleBanner = new PdfPTable(2);
            titleBanner.setWidthPercentage(100);
            titleBanner.setWidths(new float[]{3, 1});

            PdfPCell titleCell = new PdfPCell();
            titleCell.setBorder(Rectangle.NO_BORDER);
            titleCell.setBackgroundColor(COLOR_HEADER);
            titleCell.setPadding(12);
            Paragraph titleP = new Paragraph("GUÍA DE DESPACHO", new Font(Font.HELVETICA, 18, Font.BOLD, Color.WHITE));
            titleCell.addElement(titleP);
            Paragraph subtitleP = new Paragraph("WMS Essential", new Font(Font.HELVETICA, 9, Font.NORMAL, new Color(199, 210, 254)));
            titleCell.addElement(subtitleP);
            titleBanner.addCell(titleCell);

            PdfPCell nroCell = new PdfPCell();
            nroCell.setBorder(Rectangle.NO_BORDER);
            nroCell.setBackgroundColor(new Color(79, 70, 229));
            nroCell.setPadding(12);
            nroCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
            Paragraph nroP = new Paragraph(nroDocumento, new Font(Font.HELVETICA, 11, Font.BOLD, Color.WHITE));
            nroP.setAlignment(Element.ALIGN_RIGHT);
            nroCell.addElement(nroP);
            if (ds.getNroGuia() != null) {
                Paragraph guiaP = new Paragraph("Guía: " + ds.getNroGuia(), new Font(Font.HELVETICA, 8, Font.NORMAL, new Color(199, 210, 254)));
                guiaP.setAlignment(Element.ALIGN_RIGHT);
                nroCell.addElement(guiaP);
            }
            titleBanner.addCell(nroCell);
            doc.add(titleBanner);
            doc.add(new Paragraph(" ", FONT_SMALL));

            // ── Datos cabecera ───────────────────
            PdfPTable cabecera = new PdfPTable(4);
            cabecera.setWidthPercentage(100);
            cabecera.setSpacingBefore(8);
            addRowHeader(cabecera, "CLIENTE",           ds.getCodCliente() != null ? ds.getCodCliente() : "—");
            addRowHeader(cabecera, "ALMACÉN",           ds.getCodAlmacen());
            addRowHeader(cabecera, "ESTADO",            estadoLabel(ds.getCodEstado()));
            addRowHeader(cabecera, "TIPO",              ds.getTipoDocumento() != null ? ds.getTipoDocumento() : "—");
            addRowHeader(cabecera, "TRANSPORTE",        ds.getPatenteVehiculo() != null ? ds.getPatenteVehiculo() : "—");
            addRowHeader(cabecera, "FECHA EMISIÓN",     ds.getFechaEmision() != null ? FMT_DATE.format(ds.getFechaEmision()) : "—");
            addRowHeader(cabecera, "FECHA DESPACHO",    ds.getFechaDespacho() != null ? FMT.format(ds.getFechaDespacho()) : "Pendiente");
            addRowHeader(cabecera, "BULTOS",            String.valueOf(bultos.size()));
            doc.add(cabecera);
            doc.add(new Paragraph(" ", FONT_SMALL));

            // ── Detalle de líneas ────────────────
            if (!detalles.isEmpty()) {
                Paragraph detalleTitle = new Paragraph("Detalle de Productos", new Font(Font.HELVETICA, 11, Font.BOLD, new Color(30, 41, 59)));
                detalleTitle.setSpacingBefore(8);
                detalleTitle.setSpacingAfter(6);
                doc.add(detalleTitle);

                PdfPTable tDet = new PdfPTable(5);
                tDet.setWidthPercentage(100);
                tDet.setWidths(new float[]{1.5f, 3, 1.2f, 1, 1});

                // Header row
                String[] headers = {"CÓDIGO", "DESCRIPCIÓN", "LOTE", "CANT.SOLIC.", "CANT.DESP."};
                for (String h : headers) {
                    PdfPCell hc = new PdfPCell(new Phrase(h, FONT_HEADER));
                    hc.setBackgroundColor(new Color(71, 85, 105));
                    hc.setPadding(6); hc.setBorder(Rectangle.NO_BORDER);
                    tDet.addCell(hc);
                }

                boolean alt = false;
                for (DetalleSalida d : detalles) {
                    Color bg = alt ? COLOR_ALT : Color.WHITE;
                    addDetRow(tDet, d.getCodProducto(), bg);
                    addDetRow(tDet, "—", bg); // descripcion no en entidad, usar código extendido si disponible
                    addDetRow(tDet, d.getLote() != null ? d.getLote() : "—", bg);
                    addDetRow(tDet, d.getCantidadSolicitada() != null ? d.getCantidadSolicitada().toPlainString() : "—", bg);
                    addDetRow(tDet, d.getCantidadDespachada() != null ? d.getCantidadDespachada().toPlainString() : "—", bg);
                    alt = !alt;
                }
                doc.add(tDet);
                doc.add(new Paragraph(" ", FONT_SMALL));
            }

            // ── Bultos ───────────────────────────
            if (!bultos.isEmpty()) {
                Paragraph bultosTitle = new Paragraph("Bultos", new Font(Font.HELVETICA, 11, Font.BOLD, new Color(30, 41, 59)));
                bultosTitle.setSpacingAfter(6);
                doc.add(bultosTitle);

                PdfPTable tBulto = new PdfPTable(3);
                tBulto.setWidthPercentage(100);
                tBulto.setWidths(new float[]{2, 1, 1});
                String[] bHeaders = {"CÓDIGO BULTO", "ESTADO", "PESO"};
                for (String h : bHeaders) {
                    PdfPCell hc = new PdfPCell(new Phrase(h, FONT_HEADER));
                    hc.setBackgroundColor(new Color(71, 85, 105));
                    hc.setPadding(6); hc.setBorder(Rectangle.NO_BORDER);
                    tBulto.addCell(hc);
                }
                boolean alt = false;
                for (Bulto b : bultos) {
                    Color bg = alt ? COLOR_ALT : Color.WHITE;
                    addDetRow(tBulto, b.getCodBulto(), bg);
                    addDetRow(tBulto, b.getCodEstado(), bg);
                    addDetRow(tBulto, b.getPesoTotal() != null ? b.getPesoTotal().toPlainString() + " kg" : "—", bg);
                    alt = !alt;
                }
                doc.add(tBulto);
            }

            // ── Firma ────────────────────────────
            doc.add(new Paragraph(" "));
            doc.add(new Paragraph(" "));
            PdfPTable firma = new PdfPTable(2);
            firma.setWidthPercentage(100);
            firma.setSpacingBefore(16);
            addFirma(firma, "ENTREGADO POR");
            addFirma(firma, "RECIBIDO POR (CLIENTE)");
            doc.add(firma);

            doc.close();
            return out.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Error generando guía de despacho", e);
        }
    }

    // ─────────────────────────────────────────────
    //  ETIQUETA BULTO
    // ─────────────────────────────────────────────
    public byte[] etiquetaBulto(Long idBulto) {
        Bulto bulto = bultoRepo.findById(idBulto)
                .orElseThrow(() -> WmsException.notFound("Bulto", String.valueOf(idBulto)));

        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Rectangle pageSize = new Rectangle(283, 170);
            Document doc = new Document(pageSize, 10, 10, 10, 10);
            PdfWriter.getInstance(doc, out);
            doc.open();

            PdfPTable banner = new PdfPTable(1);
            banner.setWidthPercentage(100);
            PdfPCell bc = new PdfPCell(new Phrase("BULTO DE DESPACHO", FONT_HEADER));
            bc.setBackgroundColor(new Color(15, 118, 110));
            bc.setPadding(6); bc.setBorder(Rectangle.NO_BORDER);
            bc.setHorizontalAlignment(Element.ALIGN_CENTER);
            banner.addCell(bc);
            doc.add(banner);
            doc.add(new Paragraph(" ", FONT_SMALL));

            PdfPTable table = new PdfPTable(2);
            table.setWidthPercentage(100);
            table.setWidths(new float[]{1, 2});
            addRow(table, "BULTO",   bulto.getCodBulto(), false);
            addRow(table, "PEDIDO",  bulto.getNroDocSalida(), false);
            addRow(table, "ALMACÉN", bulto.getCodAlmacen(), false);
            addRow(table, "ESTADO",  bulto.getCodEstado(), false);
            if (bulto.getPesoTotal() != null)
                addRow(table, "PESO", bulto.getPesoTotal().toPlainString() + " kg", false);
            doc.add(table);

            doc.close();
            return out.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Error generando etiqueta bulto", e);
        }
    }

    // ─────────────────────────────────────────────
    //  ETIQUETA LPN
    // ─────────────────────────────────────────────
    public byte[] etiquetaLpn(String codLpn) {
        Lpn lpn = lpnRepo.findById(codLpn)
                .orElseThrow(() -> WmsException.notFound("LPN", codLpn));

        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Rectangle pageSize = new Rectangle(283, 170);
            Document doc = new Document(pageSize, 10, 10, 10, 10);
            PdfWriter.getInstance(doc, out);
            doc.open();

            PdfPTable banner = new PdfPTable(1);
            banner.setWidthPercentage(100);
            PdfPCell bc = new PdfPCell(new Phrase("ETIQUETA LPN — WMS Essential", FONT_HEADER));
            bc.setBackgroundColor(new Color(234, 88, 12));
            bc.setPadding(6); bc.setBorder(Rectangle.NO_BORDER);
            bc.setHorizontalAlignment(Element.ALIGN_CENTER);
            banner.addCell(bc);
            doc.add(banner);
            doc.add(new Paragraph(" ", FONT_SMALL));

            Paragraph codP = new Paragraph(lpn.getCodLpn(), new Font(Font.HELVETICA, 20, Font.BOLD, new Color(30, 41, 59)));
            codP.setAlignment(Element.ALIGN_CENTER);
            doc.add(codP);
            doc.add(new Paragraph(" ", FONT_SMALL));

            PdfPTable table = new PdfPTable(2);
            table.setWidthPercentage(100);
            table.setWidths(new float[]{1, 2});
            addRow(table, "ALMACÉN",    lpn.getCodAlmacen(), false);
            addRow(table, "UBICACIÓN",  lpn.getCodUbicacion(), false);
            addRow(table, "TIPO",       "S".equals(lpn.getTipoLpn()) ? "Single" : "Multi", false);
            addRow(table, "ESTADO",     lpn.getCodEstado(), false);
            addRow(table, "CREADO",     FMT.format(lpn.getFechaCreacion()), false);
            doc.add(table);

            doc.close();
            return out.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Error generando etiqueta LPN", e);
        }
    }

    // ─────────────────────────────────────────────
    //  Helpers
    // ─────────────────────────────────────────────
    private void addRow(PdfPTable table, String label, String value, boolean alt) {
        PdfPCell cellLabel = new PdfPCell(new Phrase(label, FONT_LABEL));
        cellLabel.setBorder(Rectangle.BOTTOM);
        cellLabel.setBorderColor(new Color(226, 232, 240));
        cellLabel.setPadding(4);
        if (alt) cellLabel.setBackgroundColor(COLOR_ALT);
        table.addCell(cellLabel);

        PdfPCell cellValue = new PdfPCell(new Phrase(value != null ? value : "—", FONT_VALUE));
        cellValue.setBorder(Rectangle.BOTTOM);
        cellValue.setBorderColor(new Color(226, 232, 240));
        cellValue.setPadding(4);
        if (alt) cellValue.setBackgroundColor(COLOR_ALT);
        table.addCell(cellValue);
    }

    private void addRowHeader(PdfPTable table, String label, String value) {
        PdfPCell cl = new PdfPCell(new Phrase(label, FONT_LABEL));
        cl.setBorder(Rectangle.BOTTOM); cl.setBorderColor(new Color(226, 232, 240)); cl.setPadding(6);
        table.addCell(cl);
        PdfPCell cv = new PdfPCell(new Phrase(value, FONT_VALUE));
        cv.setBorder(Rectangle.BOTTOM); cv.setBorderColor(new Color(226, 232, 240)); cv.setPadding(6);
        table.addCell(cv);
    }

    private void addDetRow(PdfPTable table, String value, Color bg) {
        PdfPCell c = new PdfPCell(new Phrase(value != null ? value : "—", new Font(Font.HELVETICA, 9)));
        c.setBackgroundColor(bg);
        c.setPadding(5); c.setBorder(Rectangle.BOTTOM);
        c.setBorderColor(new Color(226, 232, 240));
        table.addCell(c);
    }

    private void addFirma(PdfPTable table, String label) {
        PdfPCell c = new PdfPCell();
        c.setBorder(Rectangle.TOP);
        c.setBorderColor(new Color(100, 116, 139));
        c.setPadding(8);
        c.addElement(new Paragraph(" "));
        c.addElement(new Paragraph(" "));
        c.addElement(new Paragraph(label, FONT_SMALL));
        table.addCell(c);
    }

    private String estadoLabel(String e) {
        if (e == null) return "—";
        return switch (e) {
            case "PE" -> "Pendiente"; case "LI" -> "Con Líneas"; case "EP" -> "En Picking";
            case "PC" -> "En Ola"; case "EE" -> "En Empaque"; case "EM" -> "Empacado";
            case "ED" -> "En Despacho"; case "DE" -> "Despachado"; case "CE" -> "Cerrado";
            default -> e;
        };
    }
}
