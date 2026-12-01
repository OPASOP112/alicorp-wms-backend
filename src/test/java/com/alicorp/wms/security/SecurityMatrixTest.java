package com.alicorp.wms.security;

import com.alicorp.wms.dto.ProductoDTO;
import com.alicorp.wms.entity.Usuario;
import com.alicorp.wms.service.ProductoService;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.GrantedAuthority;

import java.util.Collection;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;

public class SecurityMatrixTest {

    @Test
    public void testRoleNormalizationAndAuthorities() {
        Usuario ventas = Usuario.builder()
                .username("carlos_ventas")
                .rol("Representante de Ventas")
                .estado(true)
                .build();

        UserDetailsImpl userDetailsVentas = new UserDetailsImpl(ventas);
        Collection<? extends GrantedAuthority> authoritiesVentas = userDetailsVentas.getAuthorities();

        assertTrue(authoritiesVentas.stream().anyMatch(a -> a.getAuthority().equals("ROLE_REPRESENTANTE_DE_VENTAS")));
        assertFalse(authoritiesVentas.stream().anyMatch(a -> a.getAuthority().equals("ROLE_ENCARGADO_DE_ALMACEN")));
        assertFalse(authoritiesVentas.stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMINISTRADOR")));

        Usuario almacen = Usuario.builder()
                .username("roberto_almacen")
                .rol("Encargado de Almacén")
                .estado(true)
                .build();

        UserDetailsImpl userDetailsAlmacen = new UserDetailsImpl(almacen);
        Collection<? extends GrantedAuthority> authoritiesAlmacen = userDetailsAlmacen.getAuthorities();

        assertTrue(authoritiesAlmacen.stream().anyMatch(a -> a.getAuthority().equals("ROLE_ENCARGADO_DE_ALMACEN")));

        Usuario picking = Usuario.builder()
                .username("luis_picking")
                .rol("Operario de Picking")
                .estado(true)
                .build();

        UserDetailsImpl userDetailsPicking = new UserDetailsImpl(picking);
        assertTrue(userDetailsPicking.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_OPERARIO_DE_PICKING")));

        Usuario consolidacion = Usuario.builder()
                .username("maria_consolidacion")
                .rol("Operario de Consolidación")
                .estado(true)
                .build();

        UserDetailsImpl userDetailsConsol = new UserDetailsImpl(consolidacion);
        assertTrue(userDetailsConsol.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_OPERARIO_DE_CONSOLIDACION")));
    }

    @Test
    public void testEstadoStockCalculation() {
        assertEquals("SIN_STOCK", ProductoService.calcularEstadoStock(0, 10));
        assertEquals("BAJO_STOCK", ProductoService.calcularEstadoStock(5, 10));
        assertEquals("DISPONIBLE", ProductoService.calcularEstadoStock(10, 10));
        assertEquals("DISPONIBLE", ProductoService.calcularEstadoStock(25, 10));
    }

    @Test
    public void testPasswordPolicyPattern() {
        String regex = "^(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$";
        Pattern pattern = Pattern.compile(regex);

        assertTrue(pattern.matcher("Password123!").matches());
        assertTrue(pattern.matcher("Alicorp2026Password!").matches());
        assertFalse(pattern.matcher("simple").matches());       // Corta y sin mayúsculas/números/especiales
        assertFalse(pattern.matcher("password123").matches());  // Sin mayúscula ni especial
        assertFalse(pattern.matcher("Password123").matches());  // Sin especial
    }
}
