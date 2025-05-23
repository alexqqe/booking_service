package com.example.booking.service;

import com.example.booking.model.Entity.Announcement;
import com.example.booking.repository.AnnouncementRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

class AnnouncementServiceTest {

    private AnnouncementRepository repository;
    private AnnouncementService service;

    @BeforeEach
    void setUp() {
        repository = mock(AnnouncementRepository.class);
        service = new AnnouncementService(repository);
    }

    @Test
    void createAnnouncement_returnsSavedEntity() {
        String message = "Test announcement";
        Announcement saved = new Announcement(1L, message);

        when(repository.save(any())).thenReturn(saved);

        Announcement result = service.createAnnouncement(message);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals(message, result.getMessage());
    }

    @Test
    void deleteAnnouncementById_callsRepository() {
        service.deleteAnnouncementById(42L);

        verify(repository, times(1)).deleteById(42L);
    }

    @Test
    void getAllAnnouncements_returnsList() {
        List<Announcement> announcements = List.of(
                new Announcement(1L, "First"),
                new Announcement(2L, "Second")
        );

        when(repository.findAll()).thenReturn(announcements);

        List<Announcement> result = service.getAllAnnouncements();

        assertEquals(2, result.size());
    }
}
