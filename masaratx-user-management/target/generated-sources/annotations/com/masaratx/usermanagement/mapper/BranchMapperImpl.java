package com.masaratx.usermanagement.mapper;

import com.masaratx.infrastructure.tenant.entity.Branch;
import com.masaratx.usermanagement.dto.BranchCreateRequest;
import com.masaratx.usermanagement.dto.BranchResponse;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2025-12-31T21:21:59+0200",
    comments = "version: 1.5.5.Final, compiler: Eclipse JDT (IDE) 3.44.0.v20251118-1623, environment: Java 21.0.9 (Eclipse Adoptium)"
)
@Component
public class BranchMapperImpl implements BranchMapper {

    @Override
    public Branch toEntity(BranchCreateRequest request) {
        if ( request == null ) {
            return null;
        }

        Branch.BranchBuilder<?, ?> branch = Branch.builder();

        branch.organizationId( request.getOrganizationId() );
        branch.code( request.getCode() );
        branch.name( request.getName() );
        branch.description( request.getDescription() );

        return branch.build();
    }

    @Override
    public BranchResponse toResponse(Branch branch) {
        if ( branch == null ) {
            return null;
        }

        BranchResponse.BranchResponseBuilder branchResponse = BranchResponse.builder();

        branchResponse.code( branch.getCode() );
        branchResponse.createdAt( branch.getCreatedAt() );
        branchResponse.description( branch.getDescription() );
        branchResponse.id( branch.getId() );
        branchResponse.isActive( branch.getIsActive() );
        branchResponse.name( branch.getName() );
        branchResponse.organizationId( branch.getOrganizationId() );
        branchResponse.updatedAt( branch.getUpdatedAt() );

        return branchResponse.build();
    }

    @Override
    public void updateEntityFromRequest(BranchCreateRequest request, Branch branch) {
        if ( request == null ) {
            return;
        }

        if ( request.getCode() != null ) {
            branch.setCode( request.getCode() );
        }
        if ( request.getName() != null ) {
            branch.setName( request.getName() );
        }
        if ( request.getDescription() != null ) {
            branch.setDescription( request.getDescription() );
        }
    }
}
