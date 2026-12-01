package com.alicorp.wms.service;

import com.alicorp.wms.dto.BultoConsolidadoRequestDTO;
import com.alicorp.wms.dto.BultoConsolidadoResponseDTO;
import com.alicorp.wms.entity.BultoConsolidado;
import com.alicorp.wms.entity.DetalleOrden;
import com.alicorp.wms.entity.Orden;
import com.alicorp.wms.entity.Usuario;
import com.alicorp.wms.exception.BusinessException;
import com.alicorp.wms.exception.ResourceNotFoundException;
import com.alicorp.wms.mapper.BultoConsolidadoMapper;
import com.alicorp.wms.repository.BultoConsolidadoRepository;
import com.alicorp.wms.repository.DetalleOrdenRepository;
import com.alicorp.wms.repository.OrdenRepository;
import com.alicorp.wms.repository.UsuarioRepository;
import com.alicorp.wms.security.SecurityUtils;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class BultoConsolidadoService {

    private final BultoConsolidadoRepository bultoConsolidadoRepository;
    private final OrdenRepository ordenRepository;
    private final DetalleOrdenRepository detalleOrdenRepository;
    private final UsuarioRepository usuarioRepository;
    private final BultoConsolidadoMapper bultoConsolidadoMapper;
    private final LogAuditoriaService logAuditoriaService;
    private final VerificacionConsolidacionService verification;

    @Transactional
    public BultoConsolidadoResponseDTO empaquetar(Integer idOrden,
                                                 BultoConsolidadoRequestDTO request,
                                                 String ip,
                                                 String dispositivo) {
        Orden orden = ordenRepository.findForUpdate(idOrden)
                .orElseThrow(() -> new ResourceNotFoundException("Orden no encontrada con ID: " + idOrden));

        if (!"En Consolidación".equalsIgnoreCase(orden.getEstado()) && !"Listo para Consolidar".equalsIgnoreCase(orden.getEstado())) {
            throw new BusinessException("Solo se pueden consolidar órdenes en estado 'En Consolidación'. Estado actual: " + orden.getEstado());
        }

        if (!bultoConsolidadoRepository.findByOrdenIdOrden(idOrden).isEmpty()) {
            throw new BusinessException("La orden ya tiene un bulto consolidado");
        }
        if (request == null || request.getPesoTotal() == null || request.getPesoTotal().signum() <= 0) {
            throw new BusinessException("Registra un peso medido mayor que cero");
        }
        verification.exigirCompleta(idOrden);
        Integer idOperario = SecurityUtils.getCurrentUserId()
                .orElseThrow(() -> new BusinessException("Operario de consolidación no autenticado"));
        Usuario operario = usuarioRepository.findById(idOperario)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con ID: " + idOperario));

        List<DetalleOrden> detalles = detalleOrdenRepository.findByOrdenIdOrden(idOrden);
        int totalProductos = detalles.stream().mapToInt(DetalleOrden::getCantidadSolicitada).sum();

        String codigoBulto = generarCodigoBultoUnico(idOrden);
        String codigoBarras = generarCodigoBarrasBase64(codigoBulto);
        if (codigoBarras == null || codigoBarras.isBlank()) throw new BusinessException("No se pudo generar la etiqueta; el empaquetado no fue confirmado");

        BigDecimal pesoTotal = (request != null && request.getPesoTotal() != null)
                ? request.getPesoTotal()
                : BigDecimal.valueOf(totalProductos * 0.5);

        String observaciones = request != null ? request.getObservaciones() : null;

        BultoConsolidado bulto = BultoConsolidado.builder()
                .orden(orden)
                .codigoBulto(codigoBulto)
                .cantidadTotalProductos(totalProductos)
                .pesoTotal(pesoTotal)
                .operarioConsolidacion(operario)
                .fechaConsolidacion(LocalDateTime.now())
                .estado("Empaquetado")
                .observaciones(observaciones)
                .build();

        bulto = bultoConsolidadoRepository.save(bulto);

        String estadoAnterior = orden.getEstado();
        orden.setEstado("Listo para Despacho");
        ordenRepository.save(orden);

        logAuditoriaService.registrar(idOperario, "CONSOLIDAR_BULTO", "orden", idOrden,
                estadoAnterior, "Listo para Despacho", ip, dispositivo, "Bulto generado: " + codigoBulto);

        BultoConsolidadoResponseDTO response = bultoConsolidadoMapper.toDto(bulto);
        response.setCodigoBarrasBase64(codigoBarras);
        return response;
    }

    @Transactional(readOnly = true)
    public List<BultoConsolidadoResponseDTO> consultarBultos(Integer idOrden) {
        if (!ordenRepository.existsById(idOrden)) throw new ResourceNotFoundException("Orden no encontrada: " + idOrden);
        return bultoConsolidadoRepository.findByOrdenIdOrden(idOrden).stream().map(bulto -> {
            BultoConsolidadoResponseDTO dto = bultoConsolidadoMapper.toDto(bulto);
            String barcode = generarCodigoBarrasBase64(bulto.getCodigoBulto());
            if (barcode == null) throw new BusinessException("No se pudo recuperar la etiqueta");
            dto.setCodigoBarrasBase64(barcode);
            return dto;
        }).toList();
    }

    private String generarCodigoBultoUnico(Integer idOrden) {
        return String.format("BULK-ORD-%010d", idOrden);
    }

    public String generarCodigoBarrasBase64(String codigo) {
        try {
            BitMatrix bitMatrix = new MultiFormatWriter().encode(codigo, BarcodeFormat.CODE_128, 900, 220);
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            MatrixToImageWriter.writeToStream(bitMatrix, "PNG", outputStream);
            return Base64.getEncoder().encodeToString(outputStream.toByteArray());
        } catch (Exception e) {
            log.error("Error al generar código de barras ZXing para {}: {}", codigo, e.getMessage());
            return null;
        }
    }
}
