package com.fenix.platform.mapper;

import com.fenix.platform.dto.request.WebsiteCreateRequest;
import com.fenix.platform.dto.request.WebsitePatchRequest;
import com.fenix.platform.dto.request.WebsiteUpdateRequest;
import com.fenix.platform.dto.response.WebsiteResponse;
import com.fenix.platform.entity.Store;
import com.fenix.platform.entity.Tenant;
import java.util.UUID;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-01-19T12:38:36-0500",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 17.0.12 (Oracle Corporation)"
)
@Component
public class WebsiteMapperImpl implements WebsiteMapper {

    @Override
    public WebsiteResponse toResponse(Store store) {
        if ( store == null ) {
            return null;
        }

        WebsiteResponse.WebsiteResponseBuilder websiteResponse = WebsiteResponse.builder();

        websiteResponse.orgId( storeTenantId( store ) );
        websiteResponse.id( store.getId() );
        websiteResponse.code( store.getCode() );
        websiteResponse.name( store.getName() );
        websiteResponse.platform( store.getPlatform() );
        websiteResponse.domain( store.getDomain() );
        websiteResponse.status( store.getStatus() );
        websiteResponse.createdAt( store.getCreatedAt() );
        websiteResponse.updatedAt( store.getUpdatedAt() );

        return websiteResponse.build();
    }

    @Override
    public Store toEntity(WebsiteCreateRequest request) {
        if ( request == null ) {
            return null;
        }

        Store.StoreBuilder store = Store.builder();

        if ( request.getStatus() != null ) {
            store.status( request.getStatus() );
        }
        else {
            store.status( com.fenix.platform.enums.WebsiteStatus.ACTIVE );
        }
        store.code( request.getCode() );
        store.name( request.getName() );
        store.platform( request.getPlatform() );
        store.domain( request.getDomain() );

        return store.build();
    }

    @Override
    public void updateEntity(Store store, WebsiteUpdateRequest request) {
        if ( request == null ) {
            return;
        }

        if ( request.getCode() != null ) {
            store.setCode( request.getCode() );
        }
        if ( request.getName() != null ) {
            store.setName( request.getName() );
        }
        if ( request.getPlatform() != null ) {
            store.setPlatform( request.getPlatform() );
        }
        if ( request.getDomain() != null ) {
            store.setDomain( request.getDomain() );
        }
        if ( request.getStatus() != null ) {
            store.setStatus( request.getStatus() );
        }
    }

    @Override
    public void patchEntity(Store store, WebsitePatchRequest request) {
        if ( request == null ) {
            return;
        }

        if ( request.getCode() != null ) {
            store.setCode( request.getCode() );
        }
        if ( request.getName() != null ) {
            store.setName( request.getName() );
        }
        if ( request.getPlatform() != null ) {
            store.setPlatform( request.getPlatform() );
        }
        if ( request.getDomain() != null ) {
            store.setDomain( request.getDomain() );
        }
        if ( request.getStatus() != null ) {
            store.setStatus( request.getStatus() );
        }
    }

    private UUID storeTenantId(Store store) {
        if ( store == null ) {
            return null;
        }
        Tenant tenant = store.getTenant();
        if ( tenant == null ) {
            return null;
        }
        UUID id = tenant.getId();
        if ( id == null ) {
            return null;
        }
        return id;
    }
}
