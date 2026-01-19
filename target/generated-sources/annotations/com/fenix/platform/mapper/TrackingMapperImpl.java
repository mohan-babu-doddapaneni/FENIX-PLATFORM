package com.fenix.platform.mapper;

import com.fenix.platform.dto.request.TrackingCreateRequest;
import com.fenix.platform.dto.request.TrackingPatchRequest;
import com.fenix.platform.dto.request.TrackingUpdateRequest;
import com.fenix.platform.dto.response.TrackingResponse;
import com.fenix.platform.entity.Fulfillment;
import com.fenix.platform.entity.Tracking;
import java.util.UUID;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-01-19T12:38:36-0500",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 17.0.12 (Oracle Corporation)"
)
@Component
public class TrackingMapperImpl implements TrackingMapper {

    @Override
    public TrackingResponse toResponse(Tracking tracking) {
        if ( tracking == null ) {
            return null;
        }

        TrackingResponse.TrackingResponseBuilder trackingResponse = TrackingResponse.builder();

        trackingResponse.fulfillmentId( trackingFulfillmentId( tracking ) );
        trackingResponse.id( tracking.getId() );
        trackingResponse.trackingNumber( tracking.getTrackingNumber() );
        trackingResponse.carrier( tracking.getCarrier() );
        trackingResponse.trackingUrl( tracking.getTrackingUrl() );
        trackingResponse.status( tracking.getStatus() );
        trackingResponse.isPrimary( tracking.getIsPrimary() );
        trackingResponse.lastEventAt( tracking.getLastEventAt() );
        trackingResponse.createdAt( tracking.getCreatedAt() );
        trackingResponse.updatedAt( tracking.getUpdatedAt() );

        return trackingResponse.build();
    }

    @Override
    public Tracking toEntity(TrackingCreateRequest request) {
        if ( request == null ) {
            return null;
        }

        Tracking.TrackingBuilder tracking = Tracking.builder();

        if ( request.getStatus() != null ) {
            tracking.status( request.getStatus() );
        }
        else {
            tracking.status( com.fenix.platform.enums.TrackingStatus.UNKNOWN );
        }
        if ( request.getIsPrimary() != null ) {
            tracking.isPrimary( request.getIsPrimary() );
        }
        else {
            tracking.isPrimary( false );
        }
        tracking.trackingNumber( request.getTrackingNumber() );
        tracking.trackingUrl( request.getTrackingUrl() );
        tracking.carrier( request.getCarrier() );
        tracking.lastEventAt( request.getLastEventAt() );

        return tracking.build();
    }

    @Override
    public void updateEntity(Tracking tracking, TrackingUpdateRequest request) {
        if ( request == null ) {
            return;
        }

        if ( request.getTrackingNumber() != null ) {
            tracking.setTrackingNumber( request.getTrackingNumber() );
        }
        if ( request.getTrackingUrl() != null ) {
            tracking.setTrackingUrl( request.getTrackingUrl() );
        }
        if ( request.getCarrier() != null ) {
            tracking.setCarrier( request.getCarrier() );
        }
        if ( request.getStatus() != null ) {
            tracking.setStatus( request.getStatus() );
        }
        if ( request.getIsPrimary() != null ) {
            tracking.setIsPrimary( request.getIsPrimary() );
        }
        if ( request.getLastEventAt() != null ) {
            tracking.setLastEventAt( request.getLastEventAt() );
        }
    }

    @Override
    public void patchEntity(Tracking tracking, TrackingPatchRequest request) {
        if ( request == null ) {
            return;
        }

        if ( request.getTrackingUrl() != null ) {
            tracking.setTrackingUrl( request.getTrackingUrl() );
        }
        if ( request.getCarrier() != null ) {
            tracking.setCarrier( request.getCarrier() );
        }
        if ( request.getStatus() != null ) {
            tracking.setStatus( request.getStatus() );
        }
        if ( request.getIsPrimary() != null ) {
            tracking.setIsPrimary( request.getIsPrimary() );
        }
        if ( request.getLastEventAt() != null ) {
            tracking.setLastEventAt( request.getLastEventAt() );
        }
    }

    private UUID trackingFulfillmentId(Tracking tracking) {
        if ( tracking == null ) {
            return null;
        }
        Fulfillment fulfillment = tracking.getFulfillment();
        if ( fulfillment == null ) {
            return null;
        }
        UUID id = fulfillment.getId();
        if ( id == null ) {
            return null;
        }
        return id;
    }
}
