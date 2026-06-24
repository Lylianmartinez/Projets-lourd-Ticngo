package com.ticngo.ticngo.service;

import com.ticngo.ticngo.entity.Venue;
import com.ticngo.ticngo.repository.VenueRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class VenueService {

    @Autowired
    private VenueRepository venueRepository;

    public List<Venue> findAll() {
        return venueRepository.findAll();
    }

    public Venue findById(Long id) {
        return venueRepository.findById(id)
            .orElseThrow(() -> new NoSuchElementException("Lieu introuvable : " + id));
    }

    public Venue save(Venue venue) {
        return venueRepository.save(venue);
    }

    public void delete(Long id) {
        venueRepository.deleteById(id);
    }

    public List<Venue> search(String name) {
        if (name == null || name.isBlank()) return findAll();
        return venueRepository.findByNameContainingIgnoreCase(name);
    }
}
