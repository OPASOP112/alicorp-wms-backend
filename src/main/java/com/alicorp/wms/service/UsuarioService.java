package com.alicorp.wms.service;

import com.alicorp.wms.dto.UsuarioRequestDTO;
import com.alicorp.wms.dto.UsuarioResponseDTO;
import com.alicorp.wms.entity.Usuario;
import com.alicorp.wms.exception.BusinessException;
import com.alicorp.wms.exception.ResourceNotFoundException;
import com.alicorp.wms.mapper.UsuarioMapper;
import com.alicorp.wms.repository.UsuarioRepository;
import com.alicorp.wms.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final UsuarioMapper usuarioMapper;
    private final PasswordEncoder passwordEncoder;
    private final LogAuditoriaService logAuditoriaService;

    @Transactional
    public UsuarioResponseDTO crearUsuario(UsuarioRequestDTO request, String ip, String dispositivo) {
        String actor = SecurityUtils.getCurrentUserDetails().map(u -> u.getUsuario().getRol()).orElse("");
        String authorizedRole = com.alicorp.wms.security.UserRolePolicy.authorize(actor, request.getRol());
        if (usuarioRepository.existsByUsername(request.getUsername())) {
            throw new BusinessException("El nombre de usuario ya está registrado: " + request.getUsername());
        }
        if (usuarioRepository.existsByEmail(request.getEmail())) {
            throw new BusinessException("El correo electrónico ya está registrado: " + request.getEmail());
        }
        if (usuarioRepository.existsByDni(request.getDni())) {
            throw new BusinessException("El DNI ya está registrado: " + request.getDni());
        }

        Usuario usuario = Usuario.builder()
                .nombre(request.getNombre())
                .apellido(request.getApellido())
                .dni(request.getDni())
                .email(request.getEmail())
                .username(request.getUsername())
                .contrasenaHash(passwordEncoder.encode(request.getPassword()))
                .rol(authorizedRole)
                .estado(true)
                .intentosFallidos(0)
                .fechaCreacion(LocalDateTime.now())
                .build();

        SecurityUtils.getCurrentUserId().ifPresent(authUserId ->
                usuarioRepository.findById(authUserId).ifPresent(usuario::setCreadoPor));

        Usuario guardado = usuarioRepository.save(usuario);

        Integer autorId = SecurityUtils.getCurrentUserId().orElse(null);
        logAuditoriaService.registrar(autorId, "CREAR_USUARIO", "usuario", guardado.getIdUsuario(),
                null, "Activo", ip, dispositivo, "Usuario registrado: " + guardado.getUsername());

        return usuarioMapper.toDto(guardado);
    }

    @Transactional(readOnly = true)
    public List<UsuarioResponseDTO> listarUsuarios() {
        return usuarioMapper.toDtoList(usuarioRepository.findAll());
    }

    @Transactional(readOnly = true)
    public UsuarioResponseDTO obtenerPorId(Integer id) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con ID: " + id));
        return usuarioMapper.toDto(usuario);
    }
}

