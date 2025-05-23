package com.example.booking.service;

import com.example.booking.model.Entity.CoworkPlace;
import com.example.booking.model.Entity.Reservation;
import com.example.booking.repository.CoworkPlacesRepository;
import com.example.booking.repository.ReservationsRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import java.sql.Timestamp;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class BookingServiceTest {

    private ReservationsRepository reservationsRepository;
    private CoworkPlacesRepository coworkPlacesRepository;
    private BookingService bookingService;

    @BeforeEach
    void setUp() {
        reservationsRepository = mock(ReservationsRepository.class);
        coworkPlacesRepository = mock(CoworkPlacesRepository.class);
        bookingService = new BookingService(reservationsRepository, coworkPlacesRepository);
    }

    @Test
    void reservePlace_withAvailablePlaces_returnsReservationId() {
        Long userId = 1L;
        Timestamp start = Timestamp.valueOf("2025-05-23 10:00:00");
        Timestamp end = Timestamp.valueOf("2025-05-23 12:00:00");

        CoworkPlace place = new CoworkPlace();
        place.setId(100L);
        List<CoworkPlace> available = List.of(place);

        Reservation saved = new Reservation(123L, start, end, userId, place);

        when(coworkPlacesRepository.findAvailablePlaces(start, end)).thenReturn(available);
        when(reservationsRepository.save(any())).thenReturn(saved);

        Long result = bookingService.reservePlace(userId, start, end);

        assertEquals(123L, result);
        verify(reservationsRepository, times(1)).save(any());
    }

    @Test
    void reservePlace_whenNoAvailablePlaces_returnsMinusOne() {
        Timestamp start = Timestamp.valueOf("2025-05-23 10:00:00");
        Timestamp end = Timestamp.valueOf("2025-05-23 12:00:00");

        when(coworkPlacesRepository.findAvailablePlaces(start, end)).thenReturn(Collections.emptyList());

        Long result = bookingService.reservePlace(1L, start, end);

        assertEquals(-1L, result);
        verify(reservationsRepository, never()).save(any());
    }

    @Test
    void deleteReservation_deletesById() {
        bookingService.deleteReservation(42L);

        verify(reservationsRepository, times(1)).deleteById(42L);
    }

    @Test
    void findById_whenExists_returnsReservation() {
        Reservation reservation = new Reservation();
        reservation.setId(10L);

        when(reservationsRepository.findById(10L)).thenReturn(Optional.of(reservation));

        Reservation result = bookingService.findById(10L);

        assertNotNull(result);
        assertEquals(10L, result.getId());
    }

    @Test
    void findById_whenNotFound_returnsNull() {
        when(reservationsRepository.findById(10L)).thenReturn(Optional.empty());

        Reservation result = bookingService.findById(10L);

        assertNull(result);
    }

    @Test
    void getAllByUserId_returnsList() {
        List<Reservation> list = List.of(new Reservation(), new Reservation());

        when(reservationsRepository.findByUserId(1L)).thenReturn(list);

        ResponseEntity<List<Reservation>> response = bookingService.getAllByUserId(1L);

        assertEquals(200, response.getStatusCodeValue());
        assertEquals(2, response.getBody().size());
    }

    @Test
    void getAll_returnsAllReservations() {
        List<Reservation> list = List.of(new Reservation(), new Reservation(), new Reservation());

        when(reservationsRepository.findAll()).thenReturn(list);

        ResponseEntity<List<Reservation>> response = bookingService.getAll();

        assertEquals(200, response.getStatusCodeValue());
        assertEquals(3, response.getBody().size());
    }
}
