package com.groupeisi.authservice.config;

import org.springframework.core.convert.converter.Converter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class KeycloakRoleConverter implements Converter<Jwt, Collection<GrantedAuthority>> {

    private final String CLIENT_ID = "agri-client";
    private final String AUTHORITY_PREFIX = "ROLE_";

    @Override
    public Collection<GrantedAuthority> convert(Jwt jwt) {
        // 1. Lire la revendication "resource_access"
        Map<String, Object> resourceAccess = jwt.getClaim("resource_access");

        if (resourceAccess == null || !resourceAccess.containsKey(CLIENT_ID)) {
            return List.of(); // Pas de resource_access ou pas de client agri-client
        }

        Map<String, Object> clientAccess = (Map<String, Object>) resourceAccess.get(CLIENT_ID);
        List<String> clientRoles = (List<String>) clientAccess.get("roles");

        if (clientRoles == null) {
            return List.of(); // Pas de rôles spécifiques pour ce client
        }

        // 2. Mapper les rôles trouvés et ajouter le préfixe "ROLE_"
        return clientRoles.stream()
                .map(roleName -> new SimpleGrantedAuthority(AUTHORITY_PREFIX + roleName))
                .collect(Collectors.toList());
    }
}