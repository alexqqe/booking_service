package com.example.booking.service;

import com.example.booking.model.Dto.ReservationDto;
import com.example.booking.model.Entity.CoworkPlace;
import com.example.booking.model.Entity.Reservation;
import com.example.booking.model.Entity.ReservedPlace;
import com.example.booking.repository.CoworkPlacesRepository;
import com.example.booking.repository.ReservationsRepository;
import org.springframework.stereotype.Service;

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

    public Long reservePlace(Long userID, Timestamp start, Timestamp end) {
        List<CoworkPlace> targetPlaces = coworkPlacesRepository.findAvailablePlaces(start, end);
        if (targetPlaces.isEmpty()) {
            return (long) -1; // обработать значение на фронте как отсутствие мест
        }
        CoworkPlace first = targetPlaces.getFirst();
        Reservation res = new Reservation(null, start, end, userID, first);
        reservationsRepository.save(res);
        return reservationsRepository.save(res).getId();
    }

    public void deleteReservation(Long reservationId) {
        reservationsRepository.deleteById(reservationId);
    }

    public Reservation findById(Long id) {
        Optional<Reservation> reservation = reservationsRepository.findById(id);
        if (reservation.isPresent()) {
            return reservation.get();
        } else {
            return null;
        }
    }
}
