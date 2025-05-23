package com.example.booking.controller;

import com.example.booking.model.Entity.MyValidateTokenResponse;
import com.example.booking.model.Entity.Reservation;
import com.example.booking.model.Entity.ReservationRequest;
import com.example.booking.service.AuthenticationService;
import com.example.booking.service.BookingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class BookingControllerTest {

    private AuthenticationService authService;
    private BookingService bookingService;
    private BookingController bookingController;

    @BeforeEach
    public void setUp() {
        authService = mock(AuthenticationService.class);
        bookingService = mock(BookingService.class);
        bookingController = new BookingController(authService, bookingService);
    }

    @Test
    public void testGetAllUsersReservations_Unauthorized() {
        when(authService.extractToken("Bearer xyz")).thenReturn(null);
        ResponseEntity<?> response = bookingController.getAllUsersReservations("Bearer xyz");
        assertEquals(401, response.getStatusCodeValue());
    }

    @Test
    public void testGetAllUsersReservations_AsAdmin() {
        MyValidateTokenResponse admin = new MyValidateTokenResponse("admin", "admin", 1L, true);
        when(authService.extractToken("Bearer xyz")).thenReturn(admin);
        when(bookingService.getAll()).thenReturn(ResponseEntity.ok(Collections.emptyList()));

        ResponseEntity<?> response = bookingController.getAllUsersReservations("Bearer xyz");
        assertEquals(200, response.getStatusCodeValue());
    }

    @Test
    public void testGetReservationById_NotFound() {
        when(bookingService.findById(100L)).thenReturn(null);
        ResponseEntity<?> response = bookingController.getReservationById(100L);
        assertEquals(404, response.getStatusCodeValue());
    }

    @Test
    public void testCreateReservation_BadRequest_WhenStartAfterEnd() {
        ReservationRequest request = new ReservationRequest();
        request.setStart(Timestamp.valueOf("2025-05-24 12:00:00"));
        request.setEnd(Timestamp.valueOf("2025-05-24 10:00:00"));

        MyValidateTokenResponse user = new MyValidateTokenResponse("user", "user", 2L, true);
        when(authService.extractToken("Bearer xyz")).thenReturn(user);

        ResponseEntity<?> response = bookingController.createReservation("Bearer xyz", request);
        assertEquals(400, response.getStatusCodeValue());
    }

    @Test
    public void testCreateReservation_Success() {
        ReservationRequest request = new ReservationRequest();
        request.setStart(Timestamp.valueOf(LocalDateTime.now().plusMinutes(5)));
        request.setEnd(Timestamp.valueOf(LocalDateTime.now().plusMinutes(30)));

        MyValidateTokenResponse user = new MyValidateTokenResponse("user", "user", 2L, true);
        when(authService.extractToken("Bearer xyz")).thenReturn(user);
        when(bookingService.reservePlace(anyLong(), any(), any())).thenReturn(123L);

        ResponseEntity<?> response = bookingController.createReservation("Bearer xyz", request);
        assertEquals(201, response.getStatusCodeValue());
        assertEquals(123L, response.getBody());
    }

    @Test
    public void testDeleteReservation_NotAuthorized() {
        when(authService.extractToken("Bearer xyz")).thenReturn(null);
        ResponseEntity<?> response = bookingController.deleteReservation("Bearer xyz", 1L);
        assertEquals(401, response.getStatusCodeValue());
    }

    @Test
    public void testDeleteReservation_Forbidden() {
        MyValidateTokenResponse user = new MyValidateTokenResponse("user", "user", 2L, true);
        Reservation res = new Reservation(1L, Timestamp.valueOf("2025-05-24 10:00:00"),
                Timestamp.valueOf("2025-05-24 11:00:00"), 3L, null);
        when(authService.extractToken("Bearer xyz")).thenReturn(user);
        when(bookingService.findById(1L)).thenReturn(res);

        ResponseEntity<?> response = bookingController.deleteReservation("Bearer xyz", 1L);
        assertEquals(403, response.getStatusCodeValue());
    }
}
