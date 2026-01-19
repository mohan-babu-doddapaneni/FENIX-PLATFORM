package com.fenix.platform.mapper;

import com.fenix.platform.dto.request.WebsiteCreateRequest;
import com.fenix.platform.dto.request.WebsitePatchRequest;
import com.fenix.platform.dto.request.WebsiteUpdateRequest;
import com.fenix.platform.dto.response.WebsiteResponse;
import com.fenix.platform.entity.Store;
import org.mapstruct.*;

/**
 * MapStruct mapper for Website (Store) entity.
 */
@Mapper(componentModel = "spring",
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface WebsiteMapper {

    @Mapping(target = "orgId", source = "tenant.id")
    WebsiteResponse toResponse(Store store);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "tenant", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "orders", ignore = true)
    @Mapping(target = "timezone", ignore = true)
    @Mapping(target = "currency", ignore = true)
    @Mapping(target = "status", source = "status", defaultExpression = "java(com.fenix.platform.enums.WebsiteStatus.ACTIVE)")
    Store toEntity(WebsiteCreateRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "tenant", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "orders", ignore = true)
    @Mapping(target = "timezone", ignore = true)
    @Mapping(target = "currency", ignore = true)
    void updateEntity(@MappingTarget Store store, WebsiteUpdateRequest request);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "tenant", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "orders", ignore = true)
    @Mapping(target = "timezone", ignore = true)
    @Mapping(target = "currency", ignore = true)
    void patchEntity(@MappingTarget Store store, WebsitePatchRequest request);
}
