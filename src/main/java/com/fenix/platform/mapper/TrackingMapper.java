package com.fenix.platform.mapper;

import com.fenix.platform.dto.request.TrackingCreateRequest;
import com.fenix.platform.dto.request.TrackingPatchRequest;
import com.fenix.platform.dto.request.TrackingUpdateRequest;
import com.fenix.platform.dto.response.TrackingResponse;
import com.fenix.platform.entity.Tracking;
import org.mapstruct.*;

/**
 * MapStruct mapper for Tracking entity.
 */
@Mapper(componentModel = "spring",
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface TrackingMapper {

    @Mapping(target = "fulfillmentId", source = "fulfillment.id")
    TrackingResponse toResponse(Tracking tracking);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "tenant", ignore = true)
    @Mapping(target = "fulfillment", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "trackingEvents", ignore = true)
    @Mapping(target = "status", source = "status", defaultExpression = "java(com.fenix.platform.enums.TrackingStatus.UNKNOWN)")
    @Mapping(target = "isPrimary", source = "isPrimary", defaultValue = "false")
    Tracking toEntity(TrackingCreateRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "tenant", ignore = true)
    @Mapping(target = "fulfillment", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "trackingEvents", ignore = true)
    void updateEntity(@MappingTarget Tracking tracking, TrackingUpdateRequest request);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "tenant", ignore = true)
    @Mapping(target = "fulfillment", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "trackingEvents", ignore = true)
    @Mapping(target = "trackingNumber", ignore = true)
    void patchEntity(@MappingTarget Tracking tracking, TrackingPatchRequest request);
}
