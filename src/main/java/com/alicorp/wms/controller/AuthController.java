package com.alicorp.wms.controller;

import com.alicorp.wms.dto.AuthRequestDTO;
import com.alicorp.wms.dto.AuthResponseDTO;
import com.alicorp.wms.security.SecurityUtils;
import com.alicorp.wms.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<AuthResponseDTO> login(@Valid @RequestBody AuthRequestDTO request,
                                                 HttpServletRequest httpRequest) {
        String ip = httpRequest.getRemoteAddr();
        String dispositivo = httpRequest.getHeader("User-Agent");
        return ResponseEntity.ok(authService.login(request, ip, dispositivo));
    }

    @PostMapping("/logout")
    public ResponseEntity<Map<String, String>> logout(HttpServletRequest httpRequest) {
        String authHeader = httpRequest.getHeader("Authorization");
        String ip = httpRequest.getRemoteAddr();
        String dispositivo = httpRequest.getHeader("User-Agent");
        Integer idUsuario = SecurityUtils.getCurrentUserId().orElse(null);
        authService.logout(authHeader, ip, dispositivo, idUsuario);
        return ResponseEntity.ok(Collections.singletonMap("mensaje", "Sesión cerrada exitosamente"));
    }
}
