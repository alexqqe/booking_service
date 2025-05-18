package com.example.booking.service;

import com.example.booking.model.Entity.Announcement;
import com.example.booking.repository.AnnouncementRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AnnouncementService {
    private final AnnouncementRepository announcementRepository;

    public Announcement createAnnouncement(String message) {
        return announcementRepository.save(new Announcement(null, message));
    }

    public void deleteAnnouncementById(Long id) {
        announcementRepository.deleteById(id);
    }

    public List<Announcement> getAllAnnouncements() {
        return announcementRepository.findAll();
    }

    public Announcement getAnnouncementById(Long id) {
        Optional<Announcement> announcement = announcementRepository.findById(id);
        if (announcement.isPresent()) {
            return announcement.get();
        }
        return null;
    }
}
