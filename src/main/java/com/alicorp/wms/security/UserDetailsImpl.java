package com.alicorp.wms.security;

import com.alicorp.wms.entity.Usuario;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.text.Normalizer;
import java.util.*;

@AllArgsConstructor
@Getter
public class UserDetailsImpl implements UserDetails {

    private final Usuario usuario;

    public static String normalizeRole(String rawRole) {
        if (rawRole == null || rawRole.isBlank()) {
            return "";
        }
        String normalized = Normalizer.normalize(rawRole, Normalizer.Form.NFD);
        return normalized.replaceAll("\\p{M}", "")
                .toUpperCase()
                .trim()
                .replace(" ", "_");
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        Set<GrantedAuthority> authorities = new HashSet<>();
        String rawRole = usuario.getRol();
        if (rawRole != null && !rawRole.isBlank()) {
            String normalizedRole = normalizeRole(rawRole);
            
            // ROLE_ con formato estandar (ej: ROLE_ENCARGADO_DE_ALMACEN, ROLE_REPRESENTANTE_DE_VENTAS)
            authorities.add(new SimpleGrantedAuthority("ROLE_" + normalizedRole));
            authorities.add(new SimpleGrantedAuthority(normalizedRole));

            // Variantes para compatibilidad con hasRole/hasAuthority literales
            authorities.add(new SimpleGrantedAuthority("ROLE_" + rawRole));
            authorities.add(new SimpleGrantedAuthority(rawRole));
        }
        return authorities;
    }

    @Override
    public String getPassword() {
        return usuario.getContrasenaHash();
    }

    @Override
    public String getUsername() {
        return usuario.getUsername();
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return usuario.getBloqueadoHasta() == null || usuario.getBloqueadoHasta().isBefore(java.time.LocalDateTime.now());
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return usuario.getEstado() != null && usuario.getEstado();
    }
}
