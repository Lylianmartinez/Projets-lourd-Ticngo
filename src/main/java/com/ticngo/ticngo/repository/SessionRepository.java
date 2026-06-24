package com.ticngo.ticngo.repository;

import com.ticngo.ticngo.entity.Session;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface SessionRepository extends JpaRepository<Session, Long> {
    List<Session> findByShowId(Long showId);
    List<Session> findByShowIdOrderByDateTimeAsc(Long showId);
    List<Session> findByShowIdAndDateTimeAfterOrderByDateTimeAsc(Long showId, LocalDateTime after);
}
