package com.example.booking.controller;

import com.example.booking.model.Dto.UserDto;
import com.example.booking.model.Entity.MyValidateTokenResponse;
import com.example.booking.service.AuthenticationService;
import jakarta.validation.constraints.NotBlank;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/auth")
public class AuthenticationController {
    private final AuthenticationService authenticationService;

    public AuthenticationController(AuthenticationService authenticationService) {
        this.authenticationService = authenticationService;
    }

    @PostMapping("/reg")
    public long registration(@Valid @RequestBody UserDto user) {
        return authenticationService.Register(user.getUsername(), user.getPassword());
    }

    @PostMapping("/signin")
    public String signIn(@Valid @RequestBody UserDto user) {
        return authenticationService.Login(user.getUsername(), user.getPassword());
    }

    @PostMapping("/valid")
    public MyValidateTokenResponse validateToken(@NotBlank String token) {
        return authenticationService.ValidateToken(token);
    }

    @PostMapping("/newAdmin/{id}")
    public Boolean addNewAdmin(@PathVariable long id, @RequestBody String token){
        return authenticationService.AddAdmin(token, id);
    }

}
