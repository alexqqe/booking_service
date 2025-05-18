package com.example.booking.controller;

import com.example.booking.model.Entity.CoworkPlace;
import com.example.booking.model.Entity.MyValidateTokenResponse;
import com.example.booking.repository.CoworkPlacesRepository;
import com.example.booking.service.AuthenticationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/places")
@RequiredArgsConstructor
public class CoworkPlacesController {
    private final CoworkPlacesRepository coworkPlacesRepository;
    private final AuthenticationService authenticationService;

    public MyValidateTokenResponse extractToken(String authorizationHeader) {
        if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
            String token = authorizationHeader.substring(7);
            return authenticationService.ValidateToken(token).getBody();
        }
        return null;
    }

    @GetMapping
    public  ResponseEntity<List<CoworkPlace>> getAllPlaces(
            @RequestHeader("Authorization") String header
    ) {
        MyValidateTokenResponse claims = extractToken(header);
        if (claims == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        if (!claims.getRole().equals("admin")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        return new ResponseEntity<>(coworkPlacesRepository.findAll(), HttpStatus.OK);
    }

    @PostMapping
    public ResponseEntity<Long> createPlace(
            @RequestHeader("Authorization") String header
    ) {
        MyValidateTokenResponse claims = extractToken(header);
        if (claims == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        if (!claims.getRole().equals("admin")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        CoworkPlace place = new CoworkPlace();
        return new ResponseEntity<>(coworkPlacesRepository.save(place).getId(), HttpStatus.CREATED);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Long> deletePlace(
            @RequestHeader("Authorization") String header,
            @PathVariable Long id
    ) {
        MyValidateTokenResponse claims = extractToken(header);
        if (claims == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        if (!claims.getRole().equals("admin")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        coworkPlacesRepository.deleteById(id);
        return new ResponseEntity<>(1L, HttpStatus.OK);
    }
}
