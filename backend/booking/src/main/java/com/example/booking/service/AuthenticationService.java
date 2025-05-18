package com.example.booking.service;

import com.example.booking.*;
import com.example.booking.model.Entity.MyValidateTokenResponse;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;

@Component
public class AuthenticationService {

    private final ManagedChannel channel;
    private final AuthServiceGrpc.AuthServiceBlockingStub stub;

    public AuthenticationService() {
        String host = System.getenv().getOrDefault("AUTH_HOST", "auth-service");
        int port = Integer.parseInt(System.getenv().getOrDefault("AUTH-PORT", "50051"));

        this.channel = ManagedChannelBuilder.forAddress(host, port)
                .usePlaintext()
                .build();

        this.stub = AuthServiceGrpc.newBlockingStub(channel);
    }

    public MyValidateTokenResponse extractToken(String authorizationHeader) {
        if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
            String token = authorizationHeader.substring(7);
            return ValidateToken(token).getBody();
        }
        return null;
    }

    @Transactional
    public ResponseEntity<Long> Register(String login, String password) {
        try {
            RegisterRequest req = RegisterRequest.newBuilder()
                    .setUsername(login)
                    .setPassword(password)
                    .build();

            long id = stub.register(req).getId();
            return new ResponseEntity<>(id, HttpStatus.CREATED);

        } catch (StatusRuntimeException e) {
            Status.Code code = e.getStatus().getCode();
            String description = e.getStatus().getDescription();
            if (code == Status.Code.ALREADY_EXISTS && "username already exists".equalsIgnoreCase(description)) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
            }
            return handleGrpcException("Register", e);
        }
    }

    public ResponseEntity<Map<String, String>> Login(String login, String password) {
        try {
            LoginRequest req = LoginRequest.newBuilder()
                    .setUsername(login)
                    .setPassword(password)
                    .build();

            String token = stub.login(req).getToken();
            Map<String, String> response = new HashMap<>();
            response.put("token", token);

            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(response);

        } catch (StatusRuntimeException e) {
            Status.Code code = e.getStatus().getCode();
            String description = e.getStatus().getDescription();

            if (code == Status.Code.UNAUTHENTICATED && "invalid password".equalsIgnoreCase(description)) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
            }
            if (code == Status.Code.NOT_FOUND && "user not found".equalsIgnoreCase(description)) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
            }
            if (code == Status.Code.INVALID_ARGUMENT && "username and password are required".equalsIgnoreCase(description)) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
            }

            return handleGrpcException("Login", e);
        }
    }

    public ResponseEntity<MyValidateTokenResponse> ValidateToken(String token) {
        try {
            ValidateTokenRequest req = ValidateTokenRequest.newBuilder().setToken(token).build();
            ValidateTokenResponse res = stub.validateToken(req);

            MyValidateTokenResponse response = new MyValidateTokenResponse(
                    res.getRole(),
                    res.getUsername(),
                    res.getId(),
                    res.getValid()
            );
            return new ResponseEntity<>(response, HttpStatus.OK);

        } catch (StatusRuntimeException e) {
            Status.Code code = e.getStatus().getCode();
            String description = e.getStatus().getDescription();

            if (code == Status.Code.UNAUTHENTICATED && "invalid token".equalsIgnoreCase(description)) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
            }

            return handleGrpcException("ValidateToken", e);
        }
    }

    @Transactional
    public ResponseEntity<Boolean> AddAdmin(String token, long id) {
        try {
            AddAdminRequest req = AddAdminRequest.newBuilder()
                    .setToken(token)
                    .setId(id)
                    .build();

            boolean success = stub.addAdmin(req).getSuccess();
            return new ResponseEntity<>(success, HttpStatus.OK);

        } catch (StatusRuntimeException e) {
            Status.Code code = e.getStatus().getCode();
            String description = e.getStatus().getDescription();

            if (code == Status.Code.PERMISSION_DENIED && "only admin can add admins".equalsIgnoreCase(description)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
            }
            if (code == Status.Code.UNAUTHENTICATED && "invalid token".equalsIgnoreCase(description)) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
            }

            return handleGrpcException("AddAdmin", e);
        }
    }

    private <T> ResponseEntity<T> handleGrpcException(String method, StatusRuntimeException e) {
        System.err.println("gRPC error during " + method + ": " +
                e.getStatus().getCode() + " - " +
                e.getStatus().getDescription());

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
    }

    public void Close() {
        channel.shutdown();
    }
}
