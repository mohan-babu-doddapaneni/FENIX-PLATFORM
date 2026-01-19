package com.fenix.platform.mapper;

import com.fenix.platform.dto.request.OrderCreateRequest;
import com.fenix.platform.dto.request.OrderPatchRequest;
import com.fenix.platform.dto.request.OrderUpdateRequest;
import com.fenix.platform.dto.response.OrderResponse;
import com.fenix.platform.entity.Order;
import org.mapstruct.*;

/**
 * MapStruct mapper for Order entity.
 */
@Mapper(componentModel = "spring",
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface OrderMapper {

    @Mapping(target = "orgId", source = "tenant.id")
    @Mapping(target = "websiteId", source = "store.id")
    @Mapping(target = "createdAt", source = "ingestedAt")
    @Mapping(target = "updatedAt", source = "ingestedAt")
    OrderResponse toResponse(Order order);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "tenant", ignore = true)
    @Mapping(target = "store", ignore = true)
    @Mapping(target = "ingestedAt", ignore = true)
    @Mapping(target = "rawPayloadJson", ignore = true)
    @Mapping(target = "orderItems", ignore = true)
    @Mapping(target = "fulfillments", ignore = true)
    @Mapping(target = "status", source = "status", defaultExpression = "java(com.fenix.platform.enums.OrderStatus.CREATED)")
    @Mapping(target = "financialStatus", source = "financialStatus", defaultExpression = "java(com.fenix.platform.enums.FinancialStatus.UNKNOWN)")
    @Mapping(target = "fulfillmentStatus", source = "fulfillmentStatus", defaultExpression = "java(com.fenix.platform.enums.FulfillmentOverallStatus.UNKNOWN)")
    Order toEntity(OrderCreateRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "tenant", ignore = true)
    @Mapping(target = "store", ignore = true)
    @Mapping(target = "ingestedAt", ignore = true)
    @Mapping(target = "rawPayloadJson", ignore = true)
    @Mapping(target = "orderItems", ignore = true)
    @Mapping(target = "fulfillments", ignore = true)
    void updateEntity(@MappingTarget Order order, OrderUpdateRequest request);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "tenant", ignore = true)
    @Mapping(target = "store", ignore = true)
    @Mapping(target = "ingestedAt", ignore = true)
    @Mapping(target = "rawPayloadJson", ignore = true)
    @Mapping(target = "orderItems", ignore = true)
    @Mapping(target = "fulfillments", ignore = true)
    @Mapping(target = "externalOrderId", ignore = true)
    void patchEntity(@MappingTarget Order order, OrderPatchRequest request);
}
