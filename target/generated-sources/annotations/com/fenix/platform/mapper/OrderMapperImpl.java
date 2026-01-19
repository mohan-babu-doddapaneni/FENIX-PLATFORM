package com.fenix.platform.mapper;

import com.fenix.platform.dto.request.OrderCreateRequest;
import com.fenix.platform.dto.request.OrderPatchRequest;
import com.fenix.platform.dto.request.OrderUpdateRequest;
import com.fenix.platform.dto.response.OrderResponse;
import com.fenix.platform.entity.Order;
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
public class OrderMapperImpl implements OrderMapper {

    @Override
    public OrderResponse toResponse(Order order) {
        if ( order == null ) {
            return null;
        }

        OrderResponse.OrderResponseBuilder orderResponse = OrderResponse.builder();

        orderResponse.orgId( orderTenantId( order ) );
        orderResponse.websiteId( orderStoreId( order ) );
        orderResponse.createdAt( order.getIngestedAt() );
        orderResponse.updatedAt( order.getIngestedAt() );
        orderResponse.id( order.getId() );
        orderResponse.externalOrderId( order.getExternalOrderId() );
        orderResponse.externalOrderNumber( order.getExternalOrderNumber() );
        orderResponse.status( order.getStatus() );
        orderResponse.financialStatus( order.getFinancialStatus() );
        orderResponse.fulfillmentStatus( order.getFulfillmentStatus() );
        orderResponse.customerEmail( order.getCustomerEmail() );
        orderResponse.orderTotal( order.getOrderTotal() );
        orderResponse.currency( order.getCurrency() );
        orderResponse.orderCreatedAt( order.getOrderCreatedAt() );
        orderResponse.orderUpdatedAt( order.getOrderUpdatedAt() );
        orderResponse.ingestedAt( order.getIngestedAt() );

        return orderResponse.build();
    }

    @Override
    public Order toEntity(OrderCreateRequest request) {
        if ( request == null ) {
            return null;
        }

        Order.OrderBuilder order = Order.builder();

        if ( request.getStatus() != null ) {
            order.status( request.getStatus() );
        }
        else {
            order.status( com.fenix.platform.enums.OrderStatus.CREATED );
        }
        if ( request.getFinancialStatus() != null ) {
            order.financialStatus( request.getFinancialStatus() );
        }
        else {
            order.financialStatus( com.fenix.platform.enums.FinancialStatus.UNKNOWN );
        }
        if ( request.getFulfillmentStatus() != null ) {
            order.fulfillmentStatus( request.getFulfillmentStatus() );
        }
        else {
            order.fulfillmentStatus( com.fenix.platform.enums.FulfillmentOverallStatus.UNKNOWN );
        }
        order.externalOrderId( request.getExternalOrderId() );
        order.externalOrderNumber( request.getExternalOrderNumber() );
        order.customerEmail( request.getCustomerEmail() );
        order.orderTotal( request.getOrderTotal() );
        order.currency( request.getCurrency() );
        order.orderCreatedAt( request.getOrderCreatedAt() );
        order.orderUpdatedAt( request.getOrderUpdatedAt() );

        return order.build();
    }

    @Override
    public void updateEntity(Order order, OrderUpdateRequest request) {
        if ( request == null ) {
            return;
        }

        if ( request.getExternalOrderId() != null ) {
            order.setExternalOrderId( request.getExternalOrderId() );
        }
        if ( request.getExternalOrderNumber() != null ) {
            order.setExternalOrderNumber( request.getExternalOrderNumber() );
        }
        if ( request.getStatus() != null ) {
            order.setStatus( request.getStatus() );
        }
        if ( request.getFinancialStatus() != null ) {
            order.setFinancialStatus( request.getFinancialStatus() );
        }
        if ( request.getFulfillmentStatus() != null ) {
            order.setFulfillmentStatus( request.getFulfillmentStatus() );
        }
        if ( request.getCustomerEmail() != null ) {
            order.setCustomerEmail( request.getCustomerEmail() );
        }
        if ( request.getOrderTotal() != null ) {
            order.setOrderTotal( request.getOrderTotal() );
        }
        if ( request.getCurrency() != null ) {
            order.setCurrency( request.getCurrency() );
        }
        if ( request.getOrderCreatedAt() != null ) {
            order.setOrderCreatedAt( request.getOrderCreatedAt() );
        }
        if ( request.getOrderUpdatedAt() != null ) {
            order.setOrderUpdatedAt( request.getOrderUpdatedAt() );
        }
    }

    @Override
    public void patchEntity(Order order, OrderPatchRequest request) {
        if ( request == null ) {
            return;
        }

        if ( request.getExternalOrderNumber() != null ) {
            order.setExternalOrderNumber( request.getExternalOrderNumber() );
        }
        if ( request.getStatus() != null ) {
            order.setStatus( request.getStatus() );
        }
        if ( request.getFinancialStatus() != null ) {
            order.setFinancialStatus( request.getFinancialStatus() );
        }
        if ( request.getFulfillmentStatus() != null ) {
            order.setFulfillmentStatus( request.getFulfillmentStatus() );
        }
        if ( request.getCustomerEmail() != null ) {
            order.setCustomerEmail( request.getCustomerEmail() );
        }
        if ( request.getOrderTotal() != null ) {
            order.setOrderTotal( request.getOrderTotal() );
        }
        if ( request.getCurrency() != null ) {
            order.setCurrency( request.getCurrency() );
        }
        if ( request.getOrderCreatedAt() != null ) {
            order.setOrderCreatedAt( request.getOrderCreatedAt() );
        }
        if ( request.getOrderUpdatedAt() != null ) {
            order.setOrderUpdatedAt( request.getOrderUpdatedAt() );
        }
    }

    private UUID orderTenantId(Order order) {
        if ( order == null ) {
            return null;
        }
        Tenant tenant = order.getTenant();
        if ( tenant == null ) {
            return null;
        }
        UUID id = tenant.getId();
        if ( id == null ) {
            return null;
        }
        return id;
    }

    private UUID orderStoreId(Order order) {
        if ( order == null ) {
            return null;
        }
        Store store = order.getStore();
        if ( store == null ) {
            return null;
        }
        UUID id = store.getId();
        if ( id == null ) {
            return null;
        }
        return id;
    }
}
