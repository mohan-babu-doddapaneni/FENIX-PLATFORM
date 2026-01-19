package com.fenix.platform.mapper;

import com.fenix.platform.dto.request.OrganizationCreateRequest;
import com.fenix.platform.dto.request.OrganizationPatchRequest;
import com.fenix.platform.dto.request.OrganizationUpdateRequest;
import com.fenix.platform.dto.response.OrganizationResponse;
import com.fenix.platform.entity.Tenant;
import com.fenix.platform.enums.OrgStatus;
import org.mapstruct.*;

/**
 * MapStruct mapper for Organization (Tenant) entity.
 */
@Mapper(componentModel = "spring", 
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface OrganizationMapper {

    OrganizationResponse toResponse(Tenant tenant);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "stores", ignore = true)
    @Mapping(target = "status", source = "status", defaultExpression = "java(com.fenix.platform.enums.OrgStatus.ACTIVE)")
    Tenant toEntity(OrganizationCreateRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "stores", ignore = true)
    void updateEntity(@MappingTarget Tenant tenant, OrganizationUpdateRequest request);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "stores", ignore = true)
    void patchEntity(@MappingTarget Tenant tenant, OrganizationPatchRequest request);
}
