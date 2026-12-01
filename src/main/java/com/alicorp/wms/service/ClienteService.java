package com.alicorp.wms.service;

import com.alicorp.wms.dto.ClienteDTO;
import com.alicorp.wms.dto.ClienteResponseDTO;
import com.alicorp.wms.entity.Cliente;
import com.alicorp.wms.exception.BusinessException;
import com.alicorp.wms.exception.ResourceNotFoundException;
import com.alicorp.wms.mapper.ClienteMapper;
import com.alicorp.wms.repository.ClienteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ClienteService {

    private final ClienteRepository clienteRepository;
    private final ClienteMapper clienteMapper;

    @Transactional
    public ClienteResponseDTO crearCliente(ClienteDTO dto) {
        if (clienteRepository.existsByRuc(dto.getRuc())) {
            throw new BusinessException("Ya existe un cliente con el RUC: " + dto.getRuc());
        }
        if (clienteRepository.existsByDni(dto.getDni())) {
            throw new BusinessException("Ya existe un cliente con el DNI: " + dto.getDni());
        }

        Cliente cliente = new Cliente();
        BeanUtils.copyProperties(dto, cliente, "idCliente");
        cliente = clienteRepository.save(cliente);

        return clienteMapper.toDto(cliente);
    }

    @Transactional(readOnly = true)
    public List<ClienteResponseDTO> listarTodos(String search) {
        List<Cliente> clientes;
        if (search != null && !search.isBlank()) {
            clientes = clienteRepository.findByNombreContainingIgnoreCaseOrRazonSocialContainingIgnoreCase(search, search);
        } else {
            clientes = clienteRepository.findAll();
        }

        return clientes.stream().map(clienteMapper::toDto).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public ClienteResponseDTO obtenerPorId(Long id) {
        Cliente cliente = clienteRepository.findById(id.intValue())
                .orElseThrow(() -> new ResourceNotFoundException("Cliente no encontrado con ID: " + id));
        return clienteMapper.toDto(cliente);
    }
}
