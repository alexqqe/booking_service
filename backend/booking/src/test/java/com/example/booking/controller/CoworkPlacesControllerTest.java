package com.example.booking.controller;

import com.example.booking.model.Entity.CoworkPlace;
import com.example.booking.model.Entity.MyValidateTokenResponse;
import com.example.booking.repository.CoworkPlacesRepository;
import com.example.booking.service.AuthenticationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CoworkPlacesControllerTest {

    private CoworkPlacesRepository coworkPlacesRepository;
    private AuthenticationService authenticationService;
    private CoworkPlacesController controller;

    private MyValidateTokenResponse admin;
    private MyValidateTokenResponse user;

    @BeforeEach
    void setUp() {
        coworkPlacesRepository = mock(CoworkPlacesRepository.class);
        authenticationService = mock(AuthenticationService.class);
        controller = new CoworkPlacesController(coworkPlacesRepository, authenticationService);

        admin = new MyValidateTokenResponse("admin", "adminUser", 1L, true);
        user = new MyValidateTokenResponse("user", "user1", 2L, true);
    }


    @Test
    void getAllPlaces_asAdmin_returnsPlaces() {
        when(authenticationService.extractToken("Bearer token")).thenReturn(admin);

        CoworkPlace cp = new CoworkPlace();
        cp.setId(1L);
        when(coworkPlacesRepository.findAll()).thenReturn(List.of(cp));

        ResponseEntity<List<CoworkPlace>> response = controller.getAllPlaces("Bearer token");

        assertEquals(200, response.getStatusCodeValue());
        assertEquals(1, response.getBody().size());
    }

    @Test
    void getAllPlaces_noToken_returns401() {
        when(authenticationService.extractToken("Bearer token")).thenReturn(null);

        var response = controller.getAllPlaces("Bearer token");

        assertEquals(401, response.getStatusCodeValue());
    }

    @Test
    void getAllPlaces_asUser_returns403() {
        when(authenticationService.extractToken("Bearer token")).thenReturn(user);

        var response = controller.getAllPlaces("Bearer token");

        assertEquals(403, response.getStatusCodeValue());
    }

    @Test
    void createPlace_asAdmin_createsAndReturnsId() {
        when(authenticationService.extractToken("Bearer token")).thenReturn(admin);

        CoworkPlace place = new CoworkPlace();
        place.setId(42L);
        when(coworkPlacesRepository.save(any())).thenReturn(place);

        var response = controller.createPlace("Bearer token");

        assertEquals(201, response.getStatusCodeValue());
        assertEquals(42L, response.getBody());
    }

    @Test
    void deletePlace_asAdmin_deletesSuccessfully() {
        when(authenticationService.extractToken("Bearer token")).thenReturn(admin);

        var response = controller.deletePlace("Bearer token", 5L);

        verify(coworkPlacesRepository).deleteById(5L);
        assertEquals(200, response.getStatusCodeValue());
        assertEquals(1L, response.getBody());
    }
}

