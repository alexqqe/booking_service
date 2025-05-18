package com.example.booking.service;

import com.example.booking.model.Entity.Announcement;
import com.example.booking.repository.AnnouncementRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AnnouncementService {
    private final AnnouncementRepository announcementRepository;

    @Transactional
    public Announcement createAnnouncement(String message) {
        return announcementRepository.save(new Announcement(null, message));
    }

    public void deleteAnnouncementById(Long id) {
        announcementRepository.deleteById(id);
    }


    public List<Announcement> getAllAnnouncements() {
        return announcementRepository.findAll();
    }
}
