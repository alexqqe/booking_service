package com.example.booking.controller;

import com.example.booking.model.Entity.MyValidateTokenResponse;
import com.example.booking.model.Entity.Reservation;
import com.example.booking.service.AuthenticationService;
import com.example.booking.service.BookingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.sql.Timestamp;
import java.util.Objects;

@RestController
@RequestMapping("/booking")
@RequiredArgsConstructor
public class BookingController {
    private final AuthenticationService authenticationService;
    private final BookingService bookingService;

    public MyValidateTokenResponse extractToken(String authorizationHeader) {
        if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
            String token = authorizationHeader.substring(7);
            return authenticationService.ValidateToken(token).getBody();
        }
        return null;
    }

    @PostMapping
    public ResponseEntity<Long> createReservation(
            @RequestHeader("Authorization") String header,
            @RequestBody Timestamp start,
            Timestamp end
    )
    {
        MyValidateTokenResponse claims = extractToken(header);
        if (claims == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        return new ResponseEntity<>(bookingService.reservePlace(claims.getId(), start, end), HttpStatus.CREATED);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteReservation(@RequestHeader("Authorization") String header, @PathVariable Long id)
    {
        MyValidateTokenResponse claims = extractToken(header);
        if (claims == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        Reservation reservation = bookingService.findById(id);

        if (Objects.equals(reservation, null)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        if (!Objects.equals(reservation.getUserId(), claims.getId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        bookingService.deleteReservation(id);
        return ResponseEntity.status(HttpStatus.OK).build();
    }
}
