package com.masaratx.infrastructure.tenant.repository;

import com.masaratx.infrastructure.softdelete.repository.SoftDeleteRepository;
import com.masaratx.infrastructure.tenant.entity.Portal;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PortalRepository extends SoftDeleteRepository<Portal, Long> {
    
    Optional<Portal> findByDomain(String domain);
    
    List<Portal> findByIsActive(Boolean isActive);
    
    boolean existsByDomain(String domain);
}

