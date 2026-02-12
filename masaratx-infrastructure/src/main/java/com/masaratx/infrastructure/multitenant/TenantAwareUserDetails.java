package com.masaratx.infrastructure.multitenant;

import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.User;

import java.util.Collection;

/**
 * UserDetails implementation that includes tenant information
 */
@Getter
public class TenantAwareUserDetails extends User implements TenantAwarePrincipal {
    
    private final Long portalId;
    private final Long organizationId;
    private final Long userId;

    public TenantAwareUserDetails(String username, String password, 
                                  Collection<? extends GrantedAuthority> authorities,
                                  Long portalId, Long organizationId, Long userId) {
        super(username, password, authorities);
        this.portalId = portalId;
        this.organizationId = organizationId;
        this.userId = userId;
    }

    public TenantAwareUserDetails(String username, String password,
                                  boolean enabled, boolean accountNonExpired,
                                  boolean credentialsNonExpired, boolean accountNonLocked,
                                  Collection<? extends GrantedAuthority> authorities,
                                  Long portalId, Long organizationId, Long userId) {
        super(username, password, enabled, accountNonExpired, credentialsNonExpired, accountNonLocked, authorities);
        this.portalId = portalId;
        this.organizationId = organizationId;
        this.userId = userId;
    }
}

