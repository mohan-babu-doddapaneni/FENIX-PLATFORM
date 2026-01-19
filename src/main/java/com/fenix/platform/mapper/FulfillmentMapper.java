package com.fenix.platform.mapper;

import com.fenix.platform.dto.request.FulfillmentCreateRequest;
import com.fenix.platform.dto.request.FulfillmentPatchRequest;
import com.fenix.platform.dto.request.FulfillmentUpdateRequest;
import com.fenix.platform.dto.response.FulfillmentResponse;
import com.fenix.platform.entity.Fulfillment;
import org.mapstruct.*;

/**
 * MapStruct mapper for Fulfillment entity.
 */
@Mapper(componentModel = "spring",
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface FulfillmentMapper {

    @Mapping(target = "orderId", source = "order.id")
    FulfillmentResponse toResponse(Fulfillment fulfillment);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "tenant", ignore = true)
    @Mapping(target = "order", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "rawPayloadJson", ignore = true)
    @Mapping(target = "trackings", ignore = true)
    @Mapping(target = "shipFromLocation", ignore = true)
    @Mapping(target = "status", source = "status", defaultExpression = "java(com.fenix.platform.enums.FulfillmentStatus.UNKNOWN)")
    Fulfillment toEntity(FulfillmentCreateRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "tenant", ignore = true)
    @Mapping(target = "order", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "rawPayloadJson", ignore = true)
    @Mapping(target = "trackings", ignore = true)
    @Mapping(target = "shipFromLocation", ignore = true)
    void updateEntity(@MappingTarget Fulfillment fulfillment, FulfillmentUpdateRequest request);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "tenant", ignore = true)
    @Mapping(target = "order", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "rawPayloadJson", ignore = true)
    @Mapping(target = "trackings", ignore = true)
    @Mapping(target = "externalFulfillmentId", ignore = true)
    @Mapping(target = "shipFromLocation", ignore = true)
    void patchEntity(@MappingTarget Fulfillment fulfillment, FulfillmentPatchRequest request);
}
