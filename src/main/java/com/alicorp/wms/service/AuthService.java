package com.alicorp.wms.service;

import com.alicorp.wms.dto.AuthRequestDTO;
import com.alicorp.wms.dto.AuthResponseDTO;
import com.alicorp.wms.entity.Usuario;
import com.alicorp.wms.exception.AccountLockedException;
import com.alicorp.wms.exception.InvalidCredentialsException;
import com.alicorp.wms.repository.UsuarioRepository;
import com.alicorp.wms.security.JwtUtils;
import com.alicorp.wms.security.TokenBlacklistService;
import com.alicorp.wms.security.UserDetailsImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;
    private final TokenBlacklistService tokenBlacklistService;
    private final LogAuditoriaService logAuditoriaService;

    @Transactional(noRollbackFor = {InvalidCredentialsException.class, AccountLockedException.class})
    public AuthResponseDTO login(AuthRequestDTO request, String ip, String dispositivo) {
        Usuario usuario = usuarioRepository.findByUsername(request.getUsername()).orElse(null);

        if (usuario == null) {
            logAuditoriaService.registrarSeguridad(null, "INTENTO_FALLIDO_LOGIN", "usuario", null, null, null, ip, dispositivo,
                    "Usuario no existente: " + request.getUsername());
            throw new InvalidCredentialsException("Usuario o contraseña fallida. Le quedan 2 intentos");
        }

        if (!Boolean.TRUE.equals(usuario.getEstado())) {
            throw new InvalidCredentialsException("Usuario o contraseña incorrectos");
        }

        if (usuario.getBloqueadoHasta() != null) {
            if (usuario.getBloqueadoHasta().isAfter(LocalDateTime.now())) {
                logAuditoriaService.registrarSeguridad(usuario.getIdUsuario(), "INTENTO_EN_BLOQUEO", "usuario",
                        usuario.getIdUsuario(), "Bloqueado", "Bloqueado", ip, dispositivo, null);
                throw new AccountLockedException("Tu cuenta ha sido bloqueada temporalmente por seguridad debido a demasiados intentos fallidos");
            } else {
                usuario.setBloqueadoHasta(null);
                usuario.setIntentosFallidos(0);
                usuarioRepository.save(usuario);
            }
        }


        if (!passwordEncoder.matches(request.getPassword(), usuario.getContrasenaHash())) {
            int intentos = usuario.getIntentosFallidos() == null ? 0 : usuario.getIntentosFallidos();
            intentos++;
            usuario.setIntentosFallidos(intentos);

            if (intentos >= 3) {
                usuario.setBloqueadoHasta(LocalDateTime.now().plusMinutes(3));
                usuarioRepository.save(usuario);
                logAuditoriaService.registrarSeguridad(usuario.getIdUsuario(), "BLOQUEO_CUENTA", "usuario",
                        usuario.getIdUsuario(), "Activo", "Bloqueado", ip, dispositivo,
                        "Cuenta bloqueada 3 min por 3 intentos fallidos");
                throw new AccountLockedException("Tu cuenta ha sido bloqueada temporalmente por seguridad debido a demasiados intentos fallidos");
            } else {
                int restantes = 3 - intentos;
                usuarioRepository.save(usuario);
                logAuditoriaService.registrarSeguridad(usuario.getIdUsuario(), "INTENTO_FALLIDO_LOGIN", "usuario",
                        usuario.getIdUsuario(), null, null, ip, dispositivo, "Intento fallido " + intentos + " de 3");
                throw new InvalidCredentialsException("Usuario o contraseña fallida. Le quedan " + restantes + " intentos");
            }
        }

        usuario.setIntentosFallidos(0);
        usuario.setBloqueadoHasta(null);
        usuario.setUltimoAcceso(LocalDateTime.now());
        usuarioRepository.save(usuario);

        logAuditoriaService.registrarSeguridad(usuario.getIdUsuario(), "LOGIN_EXITOSO", "usuario",
                usuario.getIdUsuario(), null, null, ip, dispositivo, "Sesión iniciada correctamente");

        UserDetailsImpl userDetails = new UserDetailsImpl(usuario);
        String jwtToken = jwtUtils.generateToken(userDetails);

        return new AuthResponseDTO(jwtToken, usuario.getUsername(), usuario.getRol());
    }

    public void logout(String authHeader, String ip, String dispositivo, Integer idUsuario) {
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            tokenBlacklistService.blacklistToken(token, System.currentTimeMillis() + 3600000);
            logAuditoriaService.registrarSeguridad(idUsuario, "LOGOUT", "usuario", idUsuario,
                    "Activo", "Sesion_Cerrada", ip, dispositivo, "Cierre de sesión / Token revocado");
        }
    }
}
