package com.example.tariff;

import io.grpc.stub.StreamObserver;
import ccs.charging.ChargingServiceGrpc;
import ccs.charging.CcsCharging.CreateRequest;
import ccs.charging.CcsCharging.CreateResponse;
import ccs.charging.CcsCharging.UpdateRequest;
import ccs.charging.CcsCharging.UpdateResponse;
import ccs.charging.CcsCharging.ReleaseRequest;
import ccs.charging.CcsCharging.ReleaseResponse;
import ccs.charging.CcsCharging.RatingGroupResponse;
import ccs.charging.CcsCharging.RatingGroupRequest;
import java.util.Random;

/**
 * gRPC service implementation for the tariff simulator.
 */
public class TariffServiceImpl extends ChargingServiceGrpc.ChargingServiceImplBase {
    private static final Random RANDOM = new Random();
    private static final long MIN_BYTES = 4L * 1024 * 1024; // 4 MB
    private static final long MAX_BYTES = 5L * 1024 * 1024; // 5 MB
    private static final int VALIDITY_SECONDS = 3600;

    @Override
    public void createQuota(CreateRequest request, StreamObserver<CreateResponse> responseObserver) {
        CreateResponse.Builder respBuilder = CreateResponse.newBuilder()
                .setChargingDataReference(request.getChargingDataReference())
                .setInvocationSequenceNumber(request.getInvocationSequenceNumber());

        for (RatingGroupRequest rgReq : request.getRatingGroupsList()) {
            long granted = MIN_BYTES + (long) (RANDOM.nextDouble() * (MAX_BYTES - MIN_BYTES + 1));
            RatingGroupResponse rgResp = RatingGroupResponse.newBuilder()
                    .setRatingGroup(rgReq.getRatingGroup())
                    .setGrantedUnits(granted)
                    .setValidityTime(VALIDITY_SECONDS)
                    .build();
            respBuilder.addRatingGroups(rgResp);
        }
        responseObserver.onNext(respBuilder.build());
        responseObserver.onCompleted();
    }

    @Override
    public void updateQuota(UpdateRequest request, StreamObserver<UpdateResponse> responseObserver) {
        UpdateResponse.Builder respBuilder = UpdateResponse.newBuilder()
                .setChargingDataReference(request.getChargingDataReference())
                .setInvocationSequenceNumber(request.getInvocationSequenceNumber());

        for (RatingGroupRequest rgReq : request.getRatingGroupsList()) {
            long granted = MIN_BYTES + (long) (RANDOM.nextDouble() * (MAX_BYTES - MIN_BYTES + 1));
            RatingGroupResponse rgResp = RatingGroupResponse.newBuilder()
                    .setRatingGroup(rgReq.getRatingGroup())
                    .setGrantedUnits(granted)
                    .setValidityTime(VALIDITY_SECONDS)
                    .build();
            respBuilder.addRatingGroups(rgResp);
        }
        responseObserver.onNext(respBuilder.build());
        responseObserver.onCompleted();
    }

    @Override
    public void releaseQuota(ReleaseRequest request, StreamObserver<ReleaseResponse> responseObserver) {
        ReleaseResponse resp = ReleaseResponse.newBuilder()
                .setChargingDataReference(request.getChargingDataReference())
                .setInvocationSequenceNumber(request.getInvocationSequenceNumber())
                .build();
        responseObserver.onNext(resp);
        responseObserver.onCompleted();
    }
}
