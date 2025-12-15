package com.rugid.account.core.adapter;

import com.google.common.util.concurrent.ListenableFuture;
import com.rugid.account.GrpcServiceGrpc;
import com.rugid.account.ImageDeleteRequest;
import com.rugid.account.ImageDeleteResponse;
import com.rugid.account.port.output.GRPCOutputManager;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.lognet.springboot.grpc.GRpcService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URL;

@Slf4j
@GRpcService
public class GRPCAdapter implements GRPCOutputManager {

    @Value("${grpc.server}")
    private String mediaServer;


    @Override
    public void sendDeletePictureMessage(URL url) {
        ManagedChannel channel = ManagedChannelBuilder
                .forTarget(mediaServer)
                .usePlaintext()
                .build();
        try {

            GrpcServiceGrpc.GrpcServiceFutureStub grpcOutputManagerStub
                    = GrpcServiceGrpc.newFutureStub(channel);

            ImageDeleteRequest request = ImageDeleteRequest
                    .newBuilder()
                    .setUrl(url.toString())
                    .build();

            grpcOutputManagerStub.delete(request);
            log.info("Url: is send to delete");
        } catch (Exception e) {
            log.error("Url: {} failed to delete", url);
        }
        channel.shutdownNow();
    }
}
