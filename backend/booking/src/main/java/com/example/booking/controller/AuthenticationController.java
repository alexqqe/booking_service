package com.example.booking.controller;

import com.example.booking.model.Dto.UserDto;
import com.example.booking.model.Entity.Token;
import com.example.booking.service.AuthenticationService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/auth")
public class AuthenticationController {
    private final AuthenticationService authenticationService;

    @PostMapping("/signin")
    public Token signIn(@Valid @RequestBody UserDto user) {
        return authenticationService.signIn(user);
    }
}
