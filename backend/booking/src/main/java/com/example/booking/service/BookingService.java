package com.example.booking.service;

import com.example.booking.model.Entity.CoworkPlace;
import com.example.booking.model.Entity.Reservation;
import com.example.booking.repository.CoworkPlacesRepository;
import com.example.booking.repository.ReservationsRepository;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

@Service
public class BookingService {
    private final ReservationsRepository reservationsRepository;
    private final CoworkPlacesRepository coworkPlacesRepository;

    public BookingService(ReservationsRepository reservationsRepository, CoworkPlacesRepository coworkPlacesRepository) {
        this.reservationsRepository = reservationsRepository;
        this.coworkPlacesRepository = coworkPlacesRepository;
    }
    @Transactional
    public Long reservePlace(Long userID, Timestamp start, Timestamp end) {
        List<CoworkPlace> targetPlaces = coworkPlacesRepository.findAvailablePlaces(start, end);
        if (targetPlaces.isEmpty()) {
            return -1L;
        }
        CoworkPlace first = targetPlaces.get(0);
        Reservation res = new Reservation(null, start, end, userID, first);
        Reservation saved = reservationsRepository.save(res);
        return saved.getId();
    }

    public void deleteReservation(Long reservationId) {
        reservationsRepository.deleteById(reservationId);
    }

    public Reservation findById(Long id) {
        Optional<Reservation> reservation = reservationsRepository.findById(id);
        return reservation.orElse(null);
    }

    public ResponseEntity<List<Reservation>> getAllByUserId(Long userId) {
        return new ResponseEntity<>(reservationsRepository.findByUserId(userId), HttpStatus.OK);
    }

    public ResponseEntity<List<Reservation>> getAll() {
        return new ResponseEntity<>(reservationsRepository.findAll(), HttpStatus.OK);
    }
}
