package com.example.booking.controller;

import com.example.booking.model.Dto.UserDto;
import com.example.booking.model.Entity.MyValidateTokenResponse;
import com.example.booking.service.AuthenticationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AuthenticationControllerTest {

    private AuthenticationService authenticationService;
    private AuthenticationController controller;

    @BeforeEach
    void setUp() {
        authenticationService = mock(AuthenticationService.class);
        controller = new AuthenticationController(authenticationService);
    }

    @Test
    void registration_validUser_returnsCreated() {
        UserDto user = new UserDto("user", "pass");
        when(authenticationService.Register("user", "pass"))
                .thenReturn(ResponseEntity.status(HttpStatus.CREATED).body(1L));

        ResponseEntity<Long> response = controller.registration(user);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(1L, response.getBody());
    }

    @Test
    void signIn_validCredentials_returnsToken() {
        UserDto user = new UserDto("user", "pass");
        Map<String, String> tokenMap = Map.of("token", "abc123");

        when(authenticationService.Login("user", "pass"))
                .thenReturn(ResponseEntity.ok(tokenMap));

        ResponseEntity<Map<String, String>> response = controller.signIn(user);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("abc123", response.getBody().get("token"));
    }

    @Test
    void validateToken_validHeader_returnsClaims() {
        String header = "Bearer validtoken";
        MyValidateTokenResponse claims = new MyValidateTokenResponse("user", "user1", 1L, true);

        when(authenticationService.ValidateToken("validtoken"))
                .thenReturn(ResponseEntity.ok(claims));

        ResponseEntity<MyValidateTokenResponse> response = controller.validateToken(header);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("user", response.getBody().getRole());
    }

    @Test
    void validateToken_invalidHeader_returnsUnauthorized() {
        ResponseEntity<MyValidateTokenResponse> response = controller.validateToken("InvalidHeader");

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertNull(response.getBody());
    }

    @Test
    void addNewAdmin_adminToken_returnsOk() {
        String token = "adminToken";
        String header = "Bearer " + token;
        MyValidateTokenResponse claims = new MyValidateTokenResponse("admin", "admin1", 1L, true);

        when(authenticationService.ValidateToken(token))
                .thenReturn(ResponseEntity.ok(claims));
        when(authenticationService.AddAdmin(token, 99L))
                .thenReturn(ResponseEntity.ok(true));

        ResponseEntity<Boolean> response = controller.addNewAdmin(99L, header);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody());
    }

    @Test
    void addNewAdmin_userToken_returnsForbidden() {
        String header = "Bearer usertoken";
        MyValidateTokenResponse claims = new MyValidateTokenResponse("user", "user1", 2L, true);

        when(authenticationService.ValidateToken("usertoken"))
                .thenReturn(ResponseEntity.ok(claims));

        ResponseEntity<Boolean> response = controller.addNewAdmin(99L, header);

        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
        assertNull(response.getBody());
    }

    @Test
    void addNewAdmin_invalidToken_returnsUnauthorized() {
        when(authenticationService.ValidateToken("badtoken")).thenReturn(ResponseEntity.status(HttpStatus.UNAUTHORIZED).build());

        ResponseEntity<Boolean> response = controller.addNewAdmin(99L, "Bearer badtoken");

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertNull(response.getBody());
    }
}
