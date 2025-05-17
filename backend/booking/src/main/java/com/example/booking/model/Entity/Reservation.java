package com.example.booking.model.Entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;

import java.sql.Timestamp;

@Entity
@Table(name = "reservations")
@Getter
@Setter
@AllArgsConstructor
public class Reservation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Timestamp start;

    @Column(nullable = false)
    private Timestamp end;

    @Column(nullable = false)
    private Long userId;

//    private String description;

    @ManyToOne
    @JoinColumn(name = "coworkPlace_id", nullable = false)
    private CoworkPlace workplace;
}
