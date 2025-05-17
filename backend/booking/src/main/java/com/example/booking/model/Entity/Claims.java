package com.example.booking.model.Entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@AllArgsConstructor
@Getter
@Setter
public class Claims {
    private long userId;
    private String login;
    private String role;
}
