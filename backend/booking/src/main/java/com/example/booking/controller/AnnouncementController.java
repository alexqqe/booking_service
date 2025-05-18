package com.example.booking.controller;

import com.example.booking.model.Entity.Announcement;
import com.example.booking.model.Entity.MyValidateTokenResponse;
import com.example.booking.service.AnnouncementService;
import com.example.booking.service.AuthenticationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Objects;

@RestController
@RequestMapping("/announcement")
@RequiredArgsConstructor
public class AnnouncementController {
    private final AnnouncementService announcementService;
    private final AuthenticationService authenticationService;

    public MyValidateTokenResponse extractToken(String authorizationHeader) {
        if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
            String token = authorizationHeader.substring(7);
            return authenticationService.ValidateToken(token).getBody();
        }
        return null;
    }

    @GetMapping
    public ResponseEntity<List<Announcement>> getAllAnnouncements(
            @RequestHeader("Authorization") String header
    ) {
        MyValidateTokenResponse claims = extractToken(header);
        if (claims == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        return new ResponseEntity<>(announcementService.getAllAnnouncements(), HttpStatus.OK);

    }

    @PostMapping
    public ResponseEntity<Announcement> createAnnouncement(
            @RequestHeader("Authorization") String header,
            @RequestBody String message
    ) {
        MyValidateTokenResponse claims = extractToken(header);
        if (claims == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        if (!claims.getRole().equals("admin")){
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return new ResponseEntity<>(announcementService.createAnnouncement(message), HttpStatus.CREATED);

    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Long> deleteAnnouncementById(
            @PathVariable Long id,
            @RequestHeader("Authorization") String header
            )
    {
        MyValidateTokenResponse claims = extractToken(header);
        if (claims == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        if (!claims.getRole().equals("admin")){
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        announcementService.deleteAnnouncementById(id);
        return new ResponseEntity<>(1L, HttpStatus.OK);
    }
}
