package com.example.booking.model.Dto;

import lombok.AllArgsConstructor;

import java.sql.Timestamp;

@AllArgsConstructor
public class ReservationDto {
    private Timestamp start;
    private Timestamp end;
    private Long placeId;
}
