package com.alicorp.wms.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;

public final class SecurityUtils {

    private SecurityUtils() {
    }

    public static Optional<UserDetailsImpl> getCurrentUserDetails() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof UserDetailsImpl) {
            return Optional.of((UserDetailsImpl) authentication.getPrincipal());
        }
        return Optional.empty();
    }

    public static Optional<Integer> getCurrentUserId() {
        return getCurrentUserDetails().map(ud -> ud.getUsuario().getIdUsuario());
    }

    public static Optional<String> getCurrentUsername() {
        return getCurrentUserDetails().map(UserDetailsImpl::getUsername);
    }
}
