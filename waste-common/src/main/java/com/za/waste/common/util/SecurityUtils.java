package com.za.waste.common.util;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Optional;

public final class SecurityUtils {
    
    private SecurityUtils() {
    }
    
    public static Optional<Authentication> getAuthentication() {
        return Optional.ofNullable(SecurityContextHolder.getContext().getAuthentication());
    }
    
    public static Optional<UserDetails> getCurrentUser() {
        return getAuthentication()
                .filter(auth -> auth.getPrincipal() instanceof UserDetails)
                .map(auth -> (UserDetails) auth.getPrincipal());
    }
    
    public static Optional<String> getCurrentUsername() {
        return getCurrentUser().map(UserDetails::getUsername);
    }
    
    public static Optional<Long> getCurrentUserId() {
        return getAuthentication()
                .flatMap(auth -> {
                    Object principal = auth.getPrincipal();
                    if (principal instanceof Long) {
                        return Optional.of((Long) principal);
                    }
                    if (principal instanceof UserDetails) {
                        String username = ((UserDetails) principal).getUsername();
                        try {
                            return Optional.of(Long.parseLong(username.split(":")[0]));
                        } catch (NumberFormatException e) {
                            return Optional.empty();
                        }
                    }
                    return Optional.empty();
                });
    }
    
    public static Optional<Collection<? extends GrantedAuthority>> getAuthorities() {
        return getAuthentication().map(Authentication::getAuthorities);
    }
    
    public static boolean hasAuthority(String authority) {
        return getAuthorities()
                .map(auths -> auths.stream()
                        .anyMatch(grantedAuth -> grantedAuth.getAuthority().equals(authority)))
                .orElse(false);
    }
    
    public static boolean hasRole(String role) {
        String roleWithPrefix = role.startsWith("ROLE_") ? role : "ROLE_" + role;
        return hasAuthority(roleWithPrefix);
    }
    
    public static boolean isAdmin() {
        return hasRole("ADMIN");
    }
    
    public static boolean isSupervisor() {
        return hasRole("SUPERVISOR");
    }
    
    public static boolean isResident() {
        return hasRole("RESIDENT");
    }
}
