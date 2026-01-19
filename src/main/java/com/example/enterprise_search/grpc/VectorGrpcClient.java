package com.example.enterprise_search.grpc;

import io.grpc.stub.StreamObserver;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

@Service
public class VectorGrpcClient {

    // ✅ ASYNC stub → indexing
    @GrpcClient("vector-service")
    private VectorIndexServiceGrpc.VectorIndexServiceStub asyncStub;

    // ✅ BLOCKING stub → search
    @GrpcClient("vector-service")
    private VectorIndexServiceGrpc.VectorIndexServiceBlockingStub blockingStub;

    /* ================= INDEXING ================= */

//    public void insertVector(
//            List<Float> embedding,
//            String collection,
//            String mongoId,
//            String field
//    ) {
//
//        asyncStub.insertVector(
//                InsertVectorRequest.newBuilder()
//                        .addAllEmbedding(embedding)
//                        .setMongoCollection(collection)
//                        .setMongoId(mongoId)
//                        .setField(field)
//                        .build(),
//                new StreamObserver<>() {
//                    @Override
//                    public void onNext(InsertVectorResponse value) {
//                        // success
//                    }
//
//                    @Override
//                    public void onError(Throwable t) {
//                        System.err.println("gRPC insert failed: " + t.getMessage());
//                    }
//
//                    @Override
//                    public void onCompleted() {
//                        // done
//                    }
//                }
//        );
//    }
public void insertVector(
        List<Float> embedding,
        String collection,
        String mongoId,
        String field
) {

    System.out.println(">>> gRPC client: sending insert request");

    InsertVectorResponse response =
            blockingStub.insertVector(
                    InsertVectorRequest.newBuilder()
                            .addAllEmbedding(embedding)
                            .setMongoCollection(collection)
                            .setMongoId(mongoId)
                            .setField(field)
                            .build()
            );

    System.out.println(">>> gRPC response success = " + response.getSuccess());
}
    /* ================= SEARCH ================= */

//    public SearchVectorResponse search(
//            List<Float> embedding,
//            String domain,
//            int topK
//    ) {
//        return blockingStub.searchVector(
//                SearchVectorRequest.newBuilder()
//                        .addAllEmbedding(embedding)
//                        .setDomain(domain == null ? "" : domain)
//                        .setTopK(topK)
//                        .build()
//        );
//    }
public CompletableFuture<SearchVectorResponse> searchAsync(
        List<Float> embedding,
        String domain,
        int topK
) {

    CompletableFuture<SearchVectorResponse> future = new CompletableFuture<>();

    asyncStub.searchVector(
            SearchVectorRequest.newBuilder()
                    .addAllEmbedding(embedding)
                    .setDomain(domain == null ? "" : domain)
                    .setTopK(topK)
                    .build(),
            new StreamObserver<>() {

                @Override
                public void onNext(SearchVectorResponse value) {
                    future.complete(value);
                }

                @Override
                public void onError(Throwable t) {
                    future.completeExceptionally(t);
                }

                @Override
                public void onCompleted() {
                    // no-op
                }
            }
    );

    return future;
}
}
