package com.example.booking.repository;

import com.example.booking.model.Entity.CoworkPlace;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.util.List;

@Repository
public interface CoworkPlacesRepository extends JpaRepository<CoworkPlace, Long> {
    @Query("""
    SELECT cp
    FROM CoworkPlace cp
    WHERE cp.id NOT IN (
        SELECT r.workplace.id
        FROM Reservation r
        WHERE NOT (r.end <= :start OR r.start >= :end)
    )
    """)
    List<CoworkPlace> findAvailablePlaces(@Param("start") Timestamp start, @Param("end") Timestamp end);

}
