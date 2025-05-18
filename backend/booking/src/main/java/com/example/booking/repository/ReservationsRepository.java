package com.example.booking.repository;

import com.example.booking.model.Entity.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReservationsRepository extends JpaRepository<Reservation, Long> {
    List<Reservation> findByUserId(Long userId);
}
