package com.alicorp.wms.service;

import com.alicorp.wms.entity.Camion;
import com.alicorp.wms.entity.GuiaRemision;
import com.alicorp.wms.entity.Orden;
import com.alicorp.wms.repository.GuiaRemisionRepository;
import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Propagation;

import java.io.ByteArrayOutputStream;
import com.alicorp.wms.exception.BusinessException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class GuiaRemisionService {

    private final GuiaRemisionRepository guiaRemisionRepository;
    private final GuiaPdfStorage storage;

    @Transactional(propagation = Propagation.MANDATORY)
    public GuiaRemision generarGuiaRemision(Orden orden, Camion camion) {
        String numeroGrr = generarNumeroGrrUnico();
        String codigoVerificacion = UUID.randomUUID().toString();
        LocalDate fecha = LocalDate.now();
        LocalTime hora = LocalTime.now();

        String nombreConductor = camion.getConductor() != null
                ? camion.getConductor().getNombre() + " " + camion.getConductor().getApellido()
                : "Conductor Asignado";
        String dniConductor = camion.getConductor() != null ? camion.getConductor().getDni() : "00000000";

        String puntoPartida = "Centro de Distribución Alicorp - Callao (Av. Argentina 4793)";
        String puntoLlegada = orden.getCliente() != null ? orden.getCliente().getDireccion() : "Dirección de Entrega";
        BigDecimal montoTotal = orden.getMontoTotal() != null ? orden.getMontoTotal() : BigDecimal.ZERO;

        String rutaPdf = generarPdfGuia(numeroGrr, codigoVerificacion, fecha, hora, camion,
                nombreConductor, dniConductor, puntoPartida, puntoLlegada, montoTotal, orden);

        GuiaRemision guia = GuiaRemision.builder()
                .orden(orden)
                .camion(camion)
                .numeroGrr(numeroGrr)
                .codigoUnicoVerificacion(codigoVerificacion)
                .fechaEmision(fecha)
                .horaEmision(hora)
                .nombreConductor(nombreConductor)
                .dniConductor(dniConductor)
                .puntoPartida(puntoPartida)
                .puntoLlegada(puntoLlegada)
                .montoTotal(montoTotal)
                .estado("Emitida")
                .rutaPdf(rutaPdf)
                .build();

        return guiaRemisionRepository.save(guia);
    }

    private String generarNumeroGrrUnico() {
        long count = guiaRemisionRepository.countForNumberAllocation() + 1;
        String numero = String.format("GRR-%04d-%06d", LocalDate.now().getYear(), count);
        while (guiaRemisionRepository.existsByNumeroGrr(numero)) {
            count++;
            numero = String.format("GRR-%04d-%06d", LocalDate.now().getYear(), count);
        }
        return numero;
    }

    private String generarPdfGuia(String numeroGrr, String codigoVerificacion, LocalDate fecha, LocalTime hora,
                                  Camion camion, String nombreConductor, String dniConductor,
                                  String puntoPartida, String puntoLlegada, BigDecimal montoTotal, Orden orden) {
        try (ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            Document document = new Document(PageSize.A4, 36, 36, 36, 36);
            PdfWriter.getInstance(document, output);
            document.open();

            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18);
            Paragraph title = new Paragraph("ALICORP WMS - GUÍA ACADÉMICA DE REMISIÓN", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            document.add(title);

            Font subTitleFont = FontFactory.getFont(FontFactory.HELVETICA, 11);
            Paragraph sub = new Paragraph("PROYECTO ACADÉMICO | SIN VALIDEZ TRIBUTARIA", subTitleFont);
            sub.setAlignment(Element.ALIGN_CENTER);
            document.add(sub);
            document.add(new Paragraph(" "));

            PdfPTable table = new PdfPTable(2);
            table.setWidthPercentage(100);

            addCell(table, "NÚMERO DE GUÍA:", numeroGrr);
            addCell(table, "CÓDIGO DE VERIFICACIÓN (UUID):", codigoVerificacion);
            addCell(table, "NÚMERO DE ORDEN:", orden.getNumeroOrden() != null ? orden.getNumeroOrden() : "ORD-" + orden.getIdOrden());
            addCell(table, "FECHA Y HORA DE EMISIÓN:", fecha.format(DateTimeFormatter.ISO_DATE) + " " + hora.format(DateTimeFormatter.ofPattern("HH:mm:ss")));
            addCell(table, "CAMIÓN (PLACA):", camion.getPlaca() + " (" + (camion.getMarca() != null ? camion.getMarca() : "Estándar") + ")");
            addCell(table, "CONDUCTOR:", nombreConductor + " - DNI: " + dniConductor);
            addCell(table, "PUNTO DE PARTIDA:", puntoPartida);
            addCell(table, "PUNTO DE LLEGADA:", puntoLlegada);
            addCell(table, "MONTO TOTAL DECLARADO:", "S/ " + montoTotal.toString());
            addCell(table, "TIPO DE DOCUMENTO:", "SIMULACIÓN ACADÉMICA");

            document.add(table);
            document.add(new Paragraph(" "));

            Font footerFont = FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 9);
            Paragraph footer = new Paragraph(
                    "Documento de prueba para fines educativos. No constituye comprobante ni acredita validación tributaria.",
                    footerFont);
            footer.setAlignment(Element.ALIGN_CENTER);
            document.add(footer);

            document.close();
            return storage.save(numeroGrr, output.toByteArray());
        } catch (Exception e) {
            log.error("No se pudo generar el PDF de la guía");
            throw new BusinessException("No se pudo generar el PDF. La salida no fue confirmada.");
        }
    }

    private void addCell(PdfPTable table, String label, String value) {
        Font labelFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10);
        Font valueFont = FontFactory.getFont(FontFactory.HELVETICA, 10);

        PdfPCell c1 = new PdfPCell(new Phrase(label, labelFont));
        c1.setPadding(6);
        PdfPCell c2 = new PdfPCell(new Phrase(value != null ? value : "", valueFont));
        c2.setPadding(6);

        table.addCell(c1);
        table.addCell(c2);
    }
}

