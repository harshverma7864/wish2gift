package com.giftwish.user.security;

import com.giftwish.user.entity.User;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * UserPrincipal - Spring Security UserDetails implementation.
 * Bridges our User entity with Spring Security.
 */
@Getter
@AllArgsConstructor
public class UserPrincipal implements UserDetails {
    
    private UUID id;
    private String email;
    private String password;
    private String name;
    private Set<String> roles;
    private boolean emailVerified;
    private boolean active;
    private Collection<? extends GrantedAuthority> authorities;
    
    /**
     * Factory method to create UserPrincipal from User entity.
     */
    public static UserPrincipal create(User user) {
        Set<String> roleNames = user.getRoles().stream()
                .map(Enum::name)
                .collect(Collectors.toSet());
        
        Collection<GrantedAuthority> authorities = user.getRoles().stream()
                .map(role -> new SimpleGrantedAuthority("ROLE_" + role.name()))
                .collect(Collectors.toList());
        
        return new UserPrincipal(
                user.getId(),
                user.getEmail(),
                user.getPassword(),
                user.getFullName(),
                roleNames,
                user.isEmailVerified(),
                user.getStatus() == User.UserStatus.ACTIVE,
                authorities
        );
    }
    
    @Override
    public String getUsername() {
        return email;
    }
    
    @Override
    public boolean isAccountNonExpired() {
        return true;
    }
    
    @Override
    public boolean isAccountNonLocked() {
        return active;
    }
    
    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }
    
    @Override
    public boolean isEnabled() {
        return active;
    }
}
