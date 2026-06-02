package ru.coffeecoder.user.repository.entity;

import org.springframework.security.core.GrantedAuthority;

public enum UserRole implements GrantedAuthority {
    USER("USER"),
    ADMIN("ADMIN"),
    SUPER_ADMIN("SUPER_ADMIN");

    private final String vale;

    @Override
    public String getAuthority() {
        return vale;
    }

    UserRole(String vale) {
        this.vale = vale;
    }
}
