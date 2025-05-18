package com.example.booking.controller;

import com.example.booking.model.Entity.MyValidateTokenResponse;
import com.example.booking.model.Entity.Reservation;
import com.example.booking.model.Entity.ReservationRequest;
import com.example.booking.service.AuthenticationService;
import com.example.booking.service.BookingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Timestamp;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.temporal.Temporal;
import java.util.List;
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

    @GetMapping
    public ResponseEntity<List<Reservation>> getAllUsersReservations(
            @RequestHeader("Authorization") String header
    ) {
        MyValidateTokenResponse claims = extractToken(header);
        if (claims == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        if (!claims.getRole().equals("admin")) {
            return bookingService.getAllByUserId(claims.getId());
        }
        return bookingService.getAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Reservation> getReservationById(@PathVariable Long id) {
        Reservation reservation = bookingService.findById(id);
        if (reservation == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        return new ResponseEntity<>(reservation, HttpStatus.OK);
    }

    @PostMapping
    public ResponseEntity<Long> createReservation(
            @RequestHeader("Authorization") String header,
            @RequestBody ReservationRequest request) {
            MyValidateTokenResponse claims = extractToken(header);
            if (claims == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
            }
            if (request.getStart() == null || request.getEnd() == null) {
                return ResponseEntity.badRequest().build();
            }
            if (request.getStart().after(request.getEnd())) {
                return ResponseEntity.badRequest().build();
            }

            Duration duration = Duration.between(
                    request.getStart().toLocalDateTime(),
                    request.getEnd().toLocalDateTime()
            );
            if (duration.toMinutes() > 60) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
            }

            Timestamp now = Timestamp.valueOf(LocalDateTime.now());
            if (request.getStart().before(now)) {
                return ResponseEntity.badRequest().build();
            }
            Long reservationId = bookingService.reservePlace(
                    claims.getId(),
                    request.getStart(),
                    request.getEnd()
            );
            if (reservationId == -1) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
            }

            return new ResponseEntity<>(reservationId, HttpStatus.CREATED);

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
        if (!claims.getRole().equals("admin")) {
            if (!Objects.equals(reservation.getUserId(), claims.getId())) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
            }
        }

        bookingService.deleteReservation(id);
        return ResponseEntity.status(HttpStatus.OK).build();
    }
}
