package com.example.booking.service;

import com.example.booking.AuthServiceGrpc;
import com.example.booking.LoginRequest;
import com.example.booking.AddAdminRequest;
import com.example.booking.RegisterRequest;
import com.example.booking.ValidateTokenRequest;
import com.example.booking.ValidateTokenResponse;

import com.example.booking.model.Entity.MyValidateTokenResponse;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import io.grpc.StatusRuntimeException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;


@Component
public class AuthenticationService {

    private final ManagedChannel channel;
    private final AuthServiceGrpc.AuthServiceBlockingStub stub;

    public AuthenticationService() {
        String host = System.getenv().getOrDefault("AUTH-HOST", "auth_host");
        int port = Integer.parseInt(System.getenv().getOrDefault("AUTH-PORT", "50051"));

        this.channel = ManagedChannelBuilder.forAddress(host, port)
                .usePlaintext()
                .build();

        this.stub = AuthServiceGrpc.newBlockingStub(channel);
    }

    public ResponseEntity<Long> Register(String login, String password) {
        try {
            RegisterRequest req = RegisterRequest.newBuilder().setUsername(login).setPassword(password).build();
            return new ResponseEntity<>(stub.register(req).getId(), HttpStatus.CREATED);
        } catch (StatusRuntimeException e) {
            handleGrpcError("Register:", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    public ResponseEntity<String> Login(String login, String password) {
        try {
            LoginRequest req = LoginRequest.newBuilder().setUsername(login).setPassword(password).build();
            return new ResponseEntity<>(stub.login(req).getToken(), HttpStatus.CREATED);
        } catch (StatusRuntimeException e) {
            handleGrpcError("Login:", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    public ResponseEntity<MyValidateTokenResponse> ValidateToken(String token) {
        try {
            ValidateTokenRequest req = ValidateTokenRequest.newBuilder().setToken(token).build();
            ValidateTokenResponse res = stub.validateToken(req);
            return new ResponseEntity<>(new MyValidateTokenResponse(
                    res.getRole(),
                    res.getUsername(),
                    res.getId(),
                    res.getValid()),
                    HttpStatus.CREATED);
        } catch (StatusRuntimeException e) {
            handleGrpcError("ValidateToken", e);
            if (e.getMessage().equals("invalid token")) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
            }
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    public ResponseEntity<Boolean> AddAdmin(String token, long id) {
        try {
            AddAdminRequest req = AddAdminRequest.newBuilder()
                    .setToken(token)
                    .setId(id)
                    .build();
            return new ResponseEntity<>(stub.addAdmin(req).getSuccess(), HttpStatus.CREATED);
        } catch (StatusRuntimeException e) {
            handleGrpcError("PromoteToAdmin", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    private void handleGrpcError(String method, StatusRuntimeException e) {
        System.err.println("gRPC error during " + method + ": " +
                e.getStatus().getCode() + " - " +
                e.getStatus().getDescription());
    }

    public void Close() {
        channel.shutdown();
    }
}
