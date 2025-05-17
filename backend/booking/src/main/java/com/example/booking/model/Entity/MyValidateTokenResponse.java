package com.example.booking.model.Entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@AllArgsConstructor
@Getter
@Setter
public class MyValidateTokenResponse {
    String role;
    String username;
    long id;
    Boolean valid;
}
