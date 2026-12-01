package com.alicorp.wms.service;

import com.alicorp.wms.dto.LogAuditoriaResponseDTO;
import com.alicorp.wms.entity.LogAuditoria;
import com.alicorp.wms.mapper.LogAuditoriaMapper;
import com.alicorp.wms.repository.LogAuditoriaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class LogAuditoriaService {
	
	private static final int MAX_DISPOSITIVO = 1024;
	private static final String MARCA_RECORTE = " [recortado]";

    private final LogAuditoriaRepository logAuditoriaRepository;
    private final LogAuditoriaMapper logAuditoriaMapper;
    private final org.springframework.transaction.PlatformTransactionManager transactionManager;

    /** Security attempts are independent; commit failures must not mask an authentication error. */
    public void registrarSeguridad(Integer idUsuario, String accion, String entidad, Integer idEntidad,
            String estadoAnterior, String estadoNuevo, String ip, String dispositivo, String observaciones) {
        var transaction = new org.springframework.transaction.support.TransactionTemplate(transactionManager);
        transaction.setPropagationBehavior(Propagation.REQUIRES_NEW.value());
        try {
            transaction.executeWithoutResult(status -> registrar(idUsuario, accion, entidad, idEntidad,
                    estadoAnterior, estadoNuevo, ip, dispositivo, observaciones));
        } catch (RuntimeException ex) {
            log.error("No se pudo registrar un evento de seguridad; revisar el almacenamiento de auditoría");
        }
    }

    @Transactional(propagation = Propagation.REQUIRED)
    public void registrar(Integer idUsuario, String accion, String entidad, Integer idEntidad,
                          String estadoAnterior, String estadoNuevo, String ip, String dispositivo) {
        registrar(idUsuario, accion, entidad, idEntidad, estadoAnterior, estadoNuevo, ip, dispositivo, null);
    }

    @Transactional(propagation = Propagation.REQUIRED)
    public void registrar(Integer idUsuario, String accion, String entidad, Integer idEntidad,
                          String estadoAnterior, String estadoNuevo, String ip, String dispositivo,
                          String observaciones) {
        try {
            LogAuditoria audit = LogAuditoria.builder()
                    .idUsuario(idUsuario != null ? idUsuario : 0)
                    .accion(accion)
                    .entidadAfectada(entidad)
                    .idEntidad(idEntidad)
                    .estadoAnterior(estadoAnterior)
                    .estadoNuevo(estadoNuevo)
                    .direccionIp(ip)
                    .dispositivo(limitarDispositivo(dispositivo))                    .observaciones(observaciones)
                    .fechaHora(LocalDateTime.now())
                    .build();

            logAuditoriaRepository.save(audit);
            log.info("Auditoría registrada: {} sobre {} (ID: {}) por usuario ID: {}", accion, entidad, idEntidad, idUsuario);
        } catch (RuntimeException e) {
            log.error("La auditoría de negocio falló; la operación debe revertirse");
            throw e;
        }
    }

    @Transactional(readOnly = true)
    public List<LogAuditoriaResponseDTO> listarTodos() {
        return logAuditoriaMapper.toDtoList(logAuditoriaRepository.findAllByOrderByFechaHoraDesc());
    }
    private String limitarDispositivo(String dispositivo) {
        if (dispositivo == null || dispositivo.length() <= MAX_DISPOSITIVO) {
            return dispositivo;
        }

        int fin = MAX_DISPOSITIVO - MARCA_RECORTE.length();

        if (Character.isHighSurrogate(dispositivo.charAt(fin - 1))
                && Character.isLowSurrogate(dispositivo.charAt(fin))) {
            fin--;
        }

        return dispositivo.substring(0, fin) + MARCA_RECORTE;
    }
    
}
