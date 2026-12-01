package com.alicorp.wms.controller;
import com.alicorp.wms.dto.NotificacionResponseDTO;
import com.alicorp.wms.service.NotificacionService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import java.util.List;
@RestController @RequestMapping("/api/notificaciones") @RequiredArgsConstructor
public class NotificacionController {
 private final NotificacionService service;
 @GetMapping @PreAuthorize("isAuthenticated()") public List<NotificacionResponseDTO> pendientes(){return service.pendientes();}
}
