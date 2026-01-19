package com.fenix.platform.mapper;

import com.fenix.platform.dto.request.FulfillmentCreateRequest;
import com.fenix.platform.dto.request.FulfillmentPatchRequest;
import com.fenix.platform.dto.request.FulfillmentUpdateRequest;
import com.fenix.platform.dto.response.FulfillmentResponse;
import com.fenix.platform.entity.Fulfillment;
import com.fenix.platform.entity.Order;
import java.util.UUID;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-01-19T12:38:36-0500",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 17.0.12 (Oracle Corporation)"
)
@Component
public class FulfillmentMapperImpl implements FulfillmentMapper {

    @Override
    public FulfillmentResponse toResponse(Fulfillment fulfillment) {
        if ( fulfillment == null ) {
            return null;
        }

        FulfillmentResponse.FulfillmentResponseBuilder fulfillmentResponse = FulfillmentResponse.builder();

        fulfillmentResponse.orderId( fulfillmentOrderId( fulfillment ) );
        fulfillmentResponse.id( fulfillment.getId() );
        fulfillmentResponse.externalFulfillmentId( fulfillment.getExternalFulfillmentId() );
        fulfillmentResponse.status( fulfillment.getStatus() );
        fulfillmentResponse.carrier( fulfillment.getCarrier() );
        fulfillmentResponse.serviceLevel( fulfillment.getServiceLevel() );
        fulfillmentResponse.shippedAt( fulfillment.getShippedAt() );
        fulfillmentResponse.deliveredAt( fulfillment.getDeliveredAt() );
        fulfillmentResponse.createdAt( fulfillment.getCreatedAt() );
        fulfillmentResponse.updatedAt( fulfillment.getUpdatedAt() );

        return fulfillmentResponse.build();
    }

    @Override
    public Fulfillment toEntity(FulfillmentCreateRequest request) {
        if ( request == null ) {
            return null;
        }

        Fulfillment.FulfillmentBuilder fulfillment = Fulfillment.builder();

        if ( request.getStatus() != null ) {
            fulfillment.status( request.getStatus() );
        }
        else {
            fulfillment.status( com.fenix.platform.enums.FulfillmentStatus.UNKNOWN );
        }
        fulfillment.externalFulfillmentId( request.getExternalFulfillmentId() );
        fulfillment.carrier( request.getCarrier() );
        fulfillment.serviceLevel( request.getServiceLevel() );
        fulfillment.shippedAt( request.getShippedAt() );
        fulfillment.deliveredAt( request.getDeliveredAt() );

        return fulfillment.build();
    }

    @Override
    public void updateEntity(Fulfillment fulfillment, FulfillmentUpdateRequest request) {
        if ( request == null ) {
            return;
        }

        if ( request.getExternalFulfillmentId() != null ) {
            fulfillment.setExternalFulfillmentId( request.getExternalFulfillmentId() );
        }
        if ( request.getStatus() != null ) {
            fulfillment.setStatus( request.getStatus() );
        }
        if ( request.getCarrier() != null ) {
            fulfillment.setCarrier( request.getCarrier() );
        }
        if ( request.getServiceLevel() != null ) {
            fulfillment.setServiceLevel( request.getServiceLevel() );
        }
        if ( request.getShippedAt() != null ) {
            fulfillment.setShippedAt( request.getShippedAt() );
        }
        if ( request.getDeliveredAt() != null ) {
            fulfillment.setDeliveredAt( request.getDeliveredAt() );
        }
    }

    @Override
    public void patchEntity(Fulfillment fulfillment, FulfillmentPatchRequest request) {
        if ( request == null ) {
            return;
        }

        if ( request.getStatus() != null ) {
            fulfillment.setStatus( request.getStatus() );
        }
        if ( request.getCarrier() != null ) {
            fulfillment.setCarrier( request.getCarrier() );
        }
        if ( request.getServiceLevel() != null ) {
            fulfillment.setServiceLevel( request.getServiceLevel() );
        }
        if ( request.getShippedAt() != null ) {
            fulfillment.setShippedAt( request.getShippedAt() );
        }
        if ( request.getDeliveredAt() != null ) {
            fulfillment.setDeliveredAt( request.getDeliveredAt() );
        }
    }

    private UUID fulfillmentOrderId(Fulfillment fulfillment) {
        if ( fulfillment == null ) {
            return null;
        }
        Order order = fulfillment.getOrder();
        if ( order == null ) {
            return null;
        }
        UUID id = order.getId();
        if ( id == null ) {
            return null;
        }
        return id;
    }
}
