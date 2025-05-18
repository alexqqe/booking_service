package com.example.booking.controller;

import com.example.booking.model.Dto.UserDto;
import com.example.booking.model.Entity.MyValidateTokenResponse;
import com.example.booking.service.AuthenticationService;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

import java.util.Map;

@RestController
@RequestMapping("/auth")
@CrossOrigin(origins = "http://localhost:5173")
public class AuthenticationController {
    public MyValidateTokenResponse extractToken(String authorizationHeader) {
        if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
            String token = authorizationHeader.substring(7);
            return authenticationService.ValidateToken(token).getBody();
        }
        return null;
    }

    private final AuthenticationService authenticationService;

    public AuthenticationController(AuthenticationService authenticationService) {
        this.authenticationService = authenticationService;
    }

    @PostMapping("/register")
    public ResponseEntity<Long> registration(@Valid @RequestBody UserDto user) {
        return authenticationService.Register(user.getUsername(), user.getPassword());
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> signIn(@Valid @RequestBody UserDto user) {
        return authenticationService.Login(user.getUsername(), user.getPassword());
    }

    @PostMapping("/valid")
    public ResponseEntity<MyValidateTokenResponse> validateToken(@RequestHeader("Authorization") String header) {
        MyValidateTokenResponse claims = extractToken(header);
        if (claims == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        return new ResponseEntity<>(claims, HttpStatus.OK);
    }

    @PostMapping("/admin/{id}")
    public ResponseEntity<Boolean> addNewAdmin(
            @PathVariable long id,
            @RequestHeader("Authorization") String header
            ){
        MyValidateTokenResponse claims = extractToken(header);
        if (claims == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        if (!claims.getRole().equals("admin")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return authenticationService.AddAdmin(header.substring(7), id);
    }

}
