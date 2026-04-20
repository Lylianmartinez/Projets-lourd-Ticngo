package com.ticngo.ticngo.repository;

import com.ticngo.ticngo.entity.Show;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface ShowRepository extends JpaRepository<Show, Long> {

    List<Show> findByTitleContainingIgnoreCase(String title);
    List<Show> findByVenueId(Long venueId);

    @Query("SELECT DISTINCT s FROM Show s LEFT JOIN FETCH s.venue LEFT JOIN FETCH s.tags ORDER BY s.title")
    List<Show> findAllWithDetails();

    @Query("SELECT DISTINCT s FROM Show s LEFT JOIN FETCH s.venue LEFT JOIN FETCH s.tags WHERE s.id = :id")
    Optional<Show> findByIdWithDetails(Long id);
}
