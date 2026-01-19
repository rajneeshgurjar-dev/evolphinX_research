package com.example.enterprise_search.grpc;

import com.example.enterprise_search.service.QdrantRestDirectService;
import com.example.enterprise_search.service.QdrantVectorService;
import com.example.enterprise_search.service.QdrantSearchService;
import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import net.devh.boot.grpc.server.service.GrpcService;

@GrpcService
@RequiredArgsConstructor
public class VectorIndexGrpcService
        extends VectorIndexServiceGrpc.VectorIndexServiceImplBase {

    private final QdrantRestDirectService qdrantRestService;
    private final QdrantSearchService qdrantSearchService;

    @Override
    public void searchVector(
            SearchVectorRequest request,
            StreamObserver<SearchVectorResponse> responseObserver
    ) {

        System.out.println(">>> gRPC SERVER received SearchVector");

        var results = qdrantRestService.searchDirectly(
                request.getEmbeddingList(),
                request.getDomain(),
                request.getTopK()
        );

        SearchVectorResponse.Builder response =
                SearchVectorResponse.newBuilder();

        results.forEach(hit ->
                response.addHits(
                        SearchHit.newBuilder()
                                .setMongoCollection(hit.getMongoCollection())
                                .setMongoId(hit.getMongoId())
                                .setField(hit.getField())
                                .setScore(hit.getScore())
                                .build()
                )
        );

        responseObserver.onNext(response.build());
        responseObserver.onCompleted();
    }
}

