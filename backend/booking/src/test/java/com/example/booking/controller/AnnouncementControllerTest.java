package com.example.booking.controller;

import com.example.booking.model.Entity.Announcement;
import com.example.booking.model.Entity.MyValidateTokenResponse;
import com.example.booking.service.AnnouncementService;
import com.example.booking.service.AuthenticationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AnnouncementControllerTest {

    private AnnouncementService announcementService;
    private AuthenticationService authenticationService;
    private AnnouncementController announcementController;

    @BeforeEach
    void setUp() {
        announcementService = mock(AnnouncementService.class);
        authenticationService = mock(AuthenticationService.class);
        announcementController = new AnnouncementController(announcementService, authenticationService);
    }

    @Test
    void getAllAnnouncements_validToken_returnsAnnouncements() {
        MyValidateTokenResponse mockToken = new MyValidateTokenResponse("user", "john", 1L, true);
        List<Announcement> announcements = List.of(new Announcement(1L, "Test message"));

        when(authenticationService.extractToken("Bearer token")).thenReturn(mockToken);
        when(announcementService.getAllAnnouncements()).thenReturn(announcements);

        ResponseEntity<List<Announcement>> response = announcementController.getAllAnnouncements("Bearer token");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(announcements, response.getBody());
    }

    @Test
    void getAllAnnouncements_invalidToken_returnsUnauthorized() {
        when(authenticationService.extractToken("Bearer token")).thenReturn(null);

        ResponseEntity<List<Announcement>> response = announcementController.getAllAnnouncements("Bearer token");

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertNull(response.getBody());
    }

    @Test
    void createAnnouncement_asAdmin_returnsCreated() {
        MyValidateTokenResponse mockToken = new MyValidateTokenResponse("admin", "adminuser", 1L, true);
        Announcement createdAnnouncement = new Announcement(1L, "Important update");

        when(authenticationService.extractToken("Bearer token")).thenReturn(mockToken);
        when(announcementService.createAnnouncement("Important update")).thenReturn(createdAnnouncement);

        ResponseEntity<Announcement> response = announcementController.createAnnouncement("Bearer token", "Important update");

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(createdAnnouncement, response.getBody());
    }

    @Test
    void createAnnouncement_asUser_returnsForbidden() {
        MyValidateTokenResponse mockToken = new MyValidateTokenResponse("user", "regularUser", 2L, true);

        when(authenticationService.extractToken("Bearer token")).thenReturn(mockToken);

        ResponseEntity<Announcement> response = announcementController.createAnnouncement("Bearer token", "Hello");

        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
        assertNull(response.getBody());
    }

    @Test
    void createAnnouncement_invalidToken_returnsUnauthorized() {
        when(authenticationService.extractToken("Bearer token")).thenReturn(null);

        ResponseEntity<Announcement> response = announcementController.createAnnouncement("Bearer token", "Hello");

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertNull(response.getBody());
    }

    @Test
    void deleteAnnouncementById_asAdmin_returnsOk() {
        MyValidateTokenResponse mockToken = new MyValidateTokenResponse("admin", "adminuser", 1L, true);

        when(authenticationService.extractToken("Bearer token")).thenReturn(mockToken);

        ResponseEntity<Long> response = announcementController.deleteAnnouncementById(1L, "Bearer token");

        verify(announcementService).deleteAnnouncementById(1L);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1L, response.getBody());
    }

    @Test
    void deleteAnnouncementById_asUser_returnsForbidden() {
        MyValidateTokenResponse mockToken = new MyValidateTokenResponse("user", "regularUser", 2L, true);

        when(authenticationService.extractToken("Bearer token")).thenReturn(mockToken);

        ResponseEntity<Long> response = announcementController.deleteAnnouncementById(1L, "Bearer token");

        verify(announcementService, never()).deleteAnnouncementById(anyLong());
        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
        assertNull(response.getBody());
    }

    @Test
    void deleteAnnouncementById_invalidToken_returnsUnauthorized() {
        when(authenticationService.extractToken("Bearer token")).thenReturn(null);

        ResponseEntity<Long> response = announcementController.deleteAnnouncementById(1L, "Bearer token");

        verify(announcementService, never()).deleteAnnouncementById(anyLong());
        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertNull(response.getBody());
    }
}

