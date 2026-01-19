package com.fenix.platform.mapper;

import com.fenix.platform.dto.request.OrganizationCreateRequest;
import com.fenix.platform.dto.request.OrganizationPatchRequest;
import com.fenix.platform.dto.request.OrganizationUpdateRequest;
import com.fenix.platform.dto.response.OrganizationResponse;
import com.fenix.platform.entity.Tenant;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-01-19T12:38:36-0500",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 17.0.12 (Oracle Corporation)"
)
@Component
public class OrganizationMapperImpl implements OrganizationMapper {

    @Override
    public OrganizationResponse toResponse(Tenant tenant) {
        if ( tenant == null ) {
            return null;
        }

        OrganizationResponse.OrganizationResponseBuilder organizationResponse = OrganizationResponse.builder();

        organizationResponse.id( tenant.getId() );
        organizationResponse.externalId( tenant.getExternalId() );
        organizationResponse.name( tenant.getName() );
        organizationResponse.status( tenant.getStatus() );
        organizationResponse.createdAt( tenant.getCreatedAt() );
        organizationResponse.updatedAt( tenant.getUpdatedAt() );

        return organizationResponse.build();
    }

    @Override
    public Tenant toEntity(OrganizationCreateRequest request) {
        if ( request == null ) {
            return null;
        }

        Tenant.TenantBuilder tenant = Tenant.builder();

        if ( request.getStatus() != null ) {
            tenant.status( request.getStatus() );
        }
        else {
            tenant.status( com.fenix.platform.enums.OrgStatus.ACTIVE );
        }
        tenant.name( request.getName() );
        tenant.externalId( request.getExternalId() );

        return tenant.build();
    }

    @Override
    public void updateEntity(Tenant tenant, OrganizationUpdateRequest request) {
        if ( request == null ) {
            return;
        }

        if ( request.getName() != null ) {
            tenant.setName( request.getName() );
        }
        if ( request.getExternalId() != null ) {
            tenant.setExternalId( request.getExternalId() );
        }
        if ( request.getStatus() != null ) {
            tenant.setStatus( request.getStatus() );
        }
    }

    @Override
    public void patchEntity(Tenant tenant, OrganizationPatchRequest request) {
        if ( request == null ) {
            return;
        }

        if ( request.getName() != null ) {
            tenant.setName( request.getName() );
        }
        if ( request.getExternalId() != null ) {
            tenant.setExternalId( request.getExternalId() );
        }
        if ( request.getStatus() != null ) {
            tenant.setStatus( request.getStatus() );
        }
    }
}
