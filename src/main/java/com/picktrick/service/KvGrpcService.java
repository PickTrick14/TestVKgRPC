package com.picktrick.service;

import com.google.protobuf.Empty;
import com.picktrick.db.DeleteResult;
import com.picktrick.db.GetResult;
import com.picktrick.proto.*;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import org.springframework.stereotype.Service;

import static com.picktrick.mapper.ProtoResponseMapper.toNullableValue;
import static com.picktrick.mapper.ProtoResponseMapper.toValue;

@Service
public class KvGrpcService extends KvGRPCServiceGrpc.KvGRPCServiceImplBase {

    private final KvService service;

    public KvGrpcService(KvService service) {
        this.service = service;
    }

    @Override
    public void put(PutRequest request, StreamObserver<PutResponse> responseObserver) {
        try {
            service.put(request.getData().getKey(), request.getData().getData().toByteArray());
            responseObserver.onNext(PutResponse.getDefaultInstance());
            responseObserver.onCompleted();
        } catch (Exception e) {
            responseObserver.onError(Status.INTERNAL.withDescription("put failed: " + e.getLocalizedMessage())
                    .asRuntimeException());
        }
    }

    @Override
    public void get(GetRequest request, StreamObserver<GetResponse> responseObserver) {
        try {
            GetResult res = service.get(request.getKey());
            GetResponse.Builder builder = GetResponse.newBuilder();

            builder.setFound(res.found());

            if (res.found()) {
                builder.setData(toNullableValue(res.data()));
            }

            responseObserver.onNext(GetResponse.newBuilder().build());
            responseObserver.onCompleted();
        } catch (Exception e) {
            responseObserver.onError(Status.INTERNAL.withDescription("get failed: " + e.getLocalizedMessage())
                    .asRuntimeException());
        }
    }

    @Override
    public void delete(DeleteRequest request, StreamObserver<DeleteResponse> responseObserver) {
        try {
            DeleteResult res = service.delete(request.getKey());
            DeleteResponse.Builder builder = DeleteResponse.newBuilder();

            builder.setDeleted(res.deleted());

            if (res.deleted()) {
                builder.setData(toValue(res.value().key(), res.value().data()));
            }

            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        } catch (Exception e) {
            responseObserver.onError(Status.INTERNAL.withDescription("delete failed: " + e.getLocalizedMessage())
                    .asRuntimeException());
        }
    }

    @Override
    public void range(RangeRequest request, StreamObserver<Value> responseObserver) {
        try {
            service.range(request.getKeyStart(), request.getKeyEnd(), value -> {
                Value.Builder builder = Value.newBuilder();
                builder.setKey(value.getKey());
                builder.setData(value.getData());
                responseObserver.onNext(builder.build());
            });

            responseObserver.onCompleted();
        } catch (Exception e) {
            responseObserver.onError(Status.INTERNAL.withDescription("range failed: " + e.getLocalizedMessage())
                    .asRuntimeException());
        }
    }

    @Override
    public void count(Empty request, StreamObserver<CountResponse> responseObserver) {
        try {
            long res = service.count();

            CountResponse.Builder builder = CountResponse.newBuilder();
            builder.setCount(res);

            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        } catch (Exception e) {
            responseObserver.onError(Status.INTERNAL.withDescription("count failed: " + e.getLocalizedMessage())
                    .asRuntimeException());
        }
    }
}
