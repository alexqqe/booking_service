package com.example.booking.model.Entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import jakarta.persistence.Id;
import java.sql.Timestamp;

@Entity
@Table(name = "reservations")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Reservation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Timestamp start;

    @Column(name = "\"end\"", nullable = false)
    private Timestamp end;

    @Column(nullable = false)
    private Long userId;

    @ManyToOne
    @JoinColumn(name = "coworkPlace_id", nullable = false)
    private CoworkPlace workplace;
}
