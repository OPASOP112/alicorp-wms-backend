package com.alicorp.wms.service;
import com.alicorp.wms.dto.*;
import com.alicorp.wms.entity.Cliente;
import com.alicorp.wms.repository.*;
import com.alicorp.wms.mapper.ClienteMapper;
import com.alicorp.wms.exception.*;
import com.alicorp.wms.security.ResourceAccess;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.BeanUtils;
import java.util.*;

@Service
@RequiredArgsConstructor
public class ClienteMaintenanceService {
    private final ClienteRepository clientes;
    private final OrdenRepository ordenes;
    private final ClienteMapper mapper;
    private final ResourceAccess access;
    private final LogAuditoriaService audit;

    @Transactional
    public ClienteResponseDTO actualizar(Integer id, ClienteDTO dto, String ip, String dispositivo) {
        Cliente cliente = clientes.findForUpdate(id).orElseThrow(() -> new ResourceNotFoundException("Cliente no encontrado"));
        if (!Boolean.TRUE.equals(cliente.getEstado())) throw new BusinessException("El cliente está inactivo");
        if (dto.getEstado() != null && !Boolean.TRUE.equals(dto.getEstado())) throw new BusinessException("Usa la operación de desactivación para cambiar el estado");
        validar(dto);
        clientes.findByRuc(dto.getRuc()).filter(c -> !Objects.equals(c.getIdCliente(), id)).ifPresent(c -> { throw new BusinessException("El RUC pertenece a otro cliente"); });
        clientes.findByDni(dto.getDni()).filter(c -> !Objects.equals(c.getIdCliente(), id)).ifPresent(c -> { throw new BusinessException("El DNI pertenece a otro cliente"); });
        BeanUtils.copyProperties(dto, cliente, "idCliente", "estado", "fechaRegistro");
        clientes.save(cliente);
        audit.registrar(access.currentId(), "EDITAR_CLIENTE", "cliente", id, "Activo", "Activo", ip, dispositivo, "Datos de cliente actualizados; identidad conservada");
        return mapper.toDto(cliente);
    }

    @Transactional
    public ClienteResponseDTO desactivar(Integer id, String ip, String dispositivo) {
        Cliente cliente = clientes.findForUpdate(id).orElseThrow(() -> new ResourceNotFoundException("Cliente no encontrado"));
        if (!Boolean.TRUE.equals(cliente.getEstado())) throw new BusinessException("El cliente ya está inactivo");
        if (ordenes.existsByClienteIdClienteAndEstadoNotIn(id, List.of("Entregado", "No Entregado"))) {
            throw new BusinessException("El cliente tiene pedidos abiertos; finalízalos antes de desactivarlo");
        }
        cliente.setEstado(false); clientes.save(cliente);
        audit.registrar(access.currentId(), "DESACTIVAR_CLIENTE", "cliente", id, "Activo", "Inactivo", ip, dispositivo, "Registro conservado para consultas históricas");
        return mapper.toDto(cliente);
    }

    private void validar(ClienteDTO dto) {
        if (dto.getRuc() == null || !dto.getRuc().matches("[0-9]{11}") || dto.getDni() == null || !dto.getDni().matches("[0-9]{8}")) throw new BusinessException("RUC debe tener 11 dígitos y DNI 8 dígitos");
        text(dto.getNombre(),100,true); text(dto.getApellido(),100,true); text(dto.getRazonSocial(),150,true);
        text(dto.getDireccion(),255,true); text(dto.getTelefono(),15,true); text(dto.getDistrito(),100,false); text(dto.getReferencia(),255,false);
    }
    private void text(String value, int max, boolean required) {
        if ((required && (value == null || value.isBlank())) || (value != null && value.length() > max)) throw new BusinessException("Revisa los campos obligatorios y sus longitudes");
    }
}
